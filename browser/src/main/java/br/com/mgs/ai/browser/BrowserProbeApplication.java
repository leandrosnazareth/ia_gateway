package br.com.mgs.ai.browser;

import br.com.mgs.ai.browser.engine.BrowserEngine;
import br.com.mgs.ai.browser.engine.EngineKind;
import br.com.mgs.ai.browser.engine.JcefBrowserEngine;
import br.com.mgs.ai.browser.engine.NavigationPolicy;
import br.com.mgs.ai.browser.engine.SimulatedBrowserEngine;
import br.com.mgs.ai.browser.probe.LocalProbeServer;
import java.net.URI;
import java.util.Map;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.embed.swing.SwingNode;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public final class BrowserProbeApplication extends Application {

    private final ExecutorService startupExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "jcef-startup");
        thread.setDaemon(true);
        return thread;
    });
    private final ExecutorService cleanupExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "jcef-cleanup");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicBoolean closing = new AtomicBoolean();
    private volatile int applicationExitCode;
    private LocalProbeServer probeServer;
    private BrowserEngine engine;

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        TextField address = new TextField();
        address.setPromptText("Endereço permitido: origem local da prova");
        Button navigate = new Button("Abrir");
        Button release = new Button("Liberar envio de teste");
        Label status = new Label("Iniciando serviço local de teste...");
        HBox toolbar = new HBox(8, address, navigate, release);
        HBox.setHgrow(address, Priority.ALWAYS);
        root.setTop(toolbar);

        SwingNode swingNode = new SwingNode();
        swingNode.setId("browser-surface");
        StackPane content = new StackPane(new Label("Inicializando JCEF fora da thread JavaFX…"));
        content.getChildren().getFirst().setStyle("-fx-font-size: 16px; -fx-padding: 24px;");
        root.setCenter(content);
        root.setBottom(status);

        try {
            probeServer = LocalProbeServer.start();
            address.setText(probeServer.pageUri().toASCIIString());
            status.setText("Receptor local em 127.0.0.1; recebidos: 0. Nenhum conteúdo é registrado.");
        } catch (Exception exception) {
            content.getChildren().setAll(new Label("Serviço local de teste indisponível."));
            status.setText("A prova não pode iniciar porque o serviço local falhou.");
            navigate.setDisable(true);
            release.setDisable(true);
        }

        if (probeServer != null) {
            NavigationPolicy policy = new NavigationPolicy(Set.of(probeServer.pageUri()));
            String mode = System.getProperty("browser.engine", "jcef");
            CompletableFuture.supplyAsync(() -> createEngine(mode, policy), startupExecutor)
                    .whenComplete((created, failure) -> Platform.runLater(() -> {
                        if (failure != null) {
                            Throwable cause = failure.getCause() == null ? failure : failure.getCause();
                            content.getChildren().setAll(new Label(
                                    "JCEF indisponível. A prova real não foi aprovada.\n"
                                            + "Confira a dependência nativa e o erro no terminal."));
                            String error = "Falha ao iniciar o mecanismo Chromium: "
                                    + cause.getClass().getSimpleName();
                            status.setText(error);
                            if (Boolean.getBoolean("browser.smoke")) {
                                System.out.println("BROWSER_STARTUP_ERROR_VISIBLE: " + error);
                                closeAfterSmoke(stage);
                            }
                            return;
                        }
                        engine = created;
                        swingNode.setContent(created.component());
                        content.getChildren().setAll(swingNode);
                        status.setText(engine.kind() == EngineKind.SIMULATED
                                ? "MODO SIMULADO — nenhum Chromium foi iniciado."
                                : "JCEF real iniciado; conteúdo de teste restrito a loopback.");
                        if (Boolean.getBoolean("browser.smoke")) {
                            stage.setAlwaysOnTop(true);
                            stage.toFront();
                            stage.requestFocus();
                        }
                        URI initialPage = Boolean.getBoolean("browser.smoke")
                                ? probeServer.pageUri().resolve("?smoke") : probeServer.pageUri();
                        Platform.runLater(() -> created.navigate(initialPage));
                        runSmokeIfRequested(stage, probeServer, created, status);
                    }));

            navigate.setOnAction(event -> {
                if (engine == null) {
                    status.setText("Mecanismo ainda não está disponível.");
                    return;
                }
                try {
                    URI destination = URI.create(address.getText().trim());
                    var result = engine.navigate(destination);
                    status.setText(result.message() + " Receptor: " + probeServer.receivedPayloads());
                } catch (IllegalArgumentException exception) {
                    status.setText("Endereço inválido; navegação negada.");
                }
            });

            release.setOnAction(event -> {
                if (release.getText().startsWith("Liberar")) {
                    probeServer.release();
                    release.setText("Bloquear envios");
                    status.setText("Liberação local ativa. Receptor: " + probeServer.receivedPayloads());
                } else {
                    probeServer.lock();
                    release.setText("Liberar envio de teste");
                    status.setText("Liberação removida. Receptor: " + probeServer.receivedPayloads());
                }
            });
        }

        BorderPane.setMargin(toolbar, new Insets(0, 0, 8, 0));
        BorderPane.setMargin(status, new Insets(8, 0, 0, 0));
        stage.setTitle("ia_gateway | Prova do navegador");
        stage.setScene(new Scene(root, 1100, 760));
        stage.setOnCloseRequest(event -> {
            event.consume();
            if (!closing.compareAndSet(false, true)) {
                return;
            }
            startupExecutor.shutdownNow();
            if (probeServer != null) {
                probeServer.close();
            }
            cleanupExecutor.execute(() -> {
                try {
                    if (engine != null) {
                        engine.close();
                    }
                } finally {
                    Platform.runLater(() -> {
                        stage.hide();
                        Platform.exit();
                        System.exit(applicationExitCode);
                    });
                }
            });
        });
        stage.show();
    }

    private static BrowserEngine createEngine(String mode, NavigationPolicy policy) {
        return switch (mode.toLowerCase()) {
            case "simulated" -> new SimulatedBrowserEngine(policy);
            case "jcef" -> {
                try {
                    yield new JcefBrowserEngine(policy);
                } catch (Exception exception) {
                    throw new IllegalStateException("JCEF initialization failed", exception);
                }
            }
            default -> throw new IllegalArgumentException("Unsupported browser engine mode: " + mode);
        };
    }

    private void runSmokeIfRequested(Stage stage, LocalProbeServer server,
                                     BrowserEngine created, Label status) {
        if (!Boolean.getBoolean("browser.smoke")) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                if (!(created instanceof JcefBrowserEngine jcef)) {
                    throw new IllegalStateException("O smoke test exige o motor JCEF real.");
                }
                URI loaded = jcef.awaitFirstMainFrameLoad(Duration.ofSeconds(30));
                if (!"127.0.0.1".equals(loaded.getHost())) {
                    throw new IllegalStateException("A página inicial não veio do loopback.");
                }
                awaitCondition(() -> server.deniedFrameAttempts() > 0, Duration.ofSeconds(5),
                        "A ação de teste do subframe não foi executada.");
                awaitEvent(jcef, JcefBrowserEngine.ProbeEvent.BLOCKED_SUBFRAME,
                        "A navegação do subframe para outra origem não foi bloqueada.");
                if (server.receiverNavigationRequests() != 0) {
                    throw new IllegalStateException("O destino do subframe recebeu uma navegação.");
                }
                if (created.navigate(server.receiverUri()).allowed()) {
                    throw new IllegalStateException("O destino direto não foi negado.");
                }
                if (!created.navigate(server.redirectUri()).allowed()) {
                    throw new IllegalStateException("A origem local de redirecionamento deveria ser permitida.");
                }
                awaitEvent(jcef, JcefBrowserEngine.ProbeEvent.BLOCKED_REDIRECT,
                        "O redirecionamento para outra origem não foi bloqueado.");

                awaitCondition(() -> server.popupAttempts() > 0, Duration.ofSeconds(5),
                        "A página não solicitou o pop-up de teste.");
                awaitEvent(jcef, JcefBrowserEngine.ProbeEvent.POPUP_DENIED,
                        "A solicitação de pop-up não foi observada e negada.");
                if (server.popupLoads() != 0) {
                    throw new IllegalStateException("A janela auxiliar alcançou seu destino local.");
                }

                awaitCondition(() -> server.downloadAttempts() > 0, Duration.ofSeconds(3),
                        "O clique fÃ­sico nÃ£o alcanÃ§ou o controle de download.");
                awaitEvent(jcef, JcefBrowserEngine.ProbeEvent.DOWNLOAD_DENIED,
                        "A solicitação de download não foi observada.");
                if (server.downloadRequests() != 0) {
                    throw new IllegalStateException("O pedido de download chegou ao servidor antes do bloqueio.");
                }

                for (String kind : java.util.List.of("file-link", "data-link", "file-frame", "data-frame",
                        "file-main", "data-main")) {
                    awaitCondition(() -> server.schemeAttempts(kind) > 0, Duration.ofSeconds(5),
                            "A tentativa de esquema nÃ£o foi acionada: " + kind);
                    awaitCondition(() -> server.schemeResults(kind) > 0, Duration.ofSeconds(5),
                            "A pÃ¡gina nÃ£o confirmou a negaÃ§Ã£o do esquema: " + kind);
                }
                if (server.schemeFrameLoads("file-frame") > 0 || server.schemeFrameLoads("data-frame") > 0
                        || jcef.observed(JcefBrowserEngine.ProbeEvent.UNSAFE_SCHEME_OPENED)) {
                    throw new IllegalStateException("Um destino file:/data: foi aberto ou executado.");
                }
                awaitEvent(jcef, JcefBrowserEngine.ProbeEvent.BLOCKED_EXTERNAL_SCHEME,
                        "The synthetic external protocol was not denied.");

                for (String kind : java.util.List.of("http", "websocket")) {
                    awaitCondition(() -> server.backgroundAttempts(kind) > 0, Duration.ofSeconds(5),
                            "A tentativa de canal em segundo plano não foi acionada: " + kind);
                    awaitCondition(() -> server.backgroundResults(kind) > 0, Duration.ofSeconds(5),
                            "A página não confirmou o resultado do canal: " + kind);
                }
                awaitEvent(jcef, JcefBrowserEngine.ProbeEvent.BLOCKED_BACKGROUND_HTTP,
                        "A requisição HTTP em segundo plano não teve bloqueio observável.");
                if (server.backgroundRequests() != 0) {
                    throw new IllegalStateException("A requisição HTTP em segundo plano alcançou o receptor.");
                }
                awaitCondition(() -> server.backgroundAttempts("typing") > 0, Duration.ofSeconds(5),
                        "A tentativa do marcador de digitação não foi acionada.");
                awaitCondition(() -> server.backgroundResults("typing") > 0, Duration.ofSeconds(5),
                        "A página não confirmou o resultado do marcador de digitação.");
                if (server.transferRequests("typing") != 0) {
                    throw new IllegalStateException("O marcador de digitação alcançou o receptor não autorizado.");
                }
                Map<String, String> mediaEvidence = jcef.mediaPermissionEvidence();
                if (jcef.mediaCapturePreferencesBlocked()) {
                    jcef.requestMediaProbe();
                    for (String kind : java.util.List.of("microphone", "camera")) {
                        awaitCondition(() -> server.mediaResultCount(kind) > 0, Duration.ofSeconds(5),
                                "A solicitação de mídia não retornou um resultado observável: " + kind);
                        if (server.mediaResults(kind, "allowed") > 0) {
                            throw new IllegalStateException("O JCEF entregou um stream de mídia sintético.");
                        }
                    }
                }
                String microphoneEvidence = server.mediaResults("microphone", "denied") > 0
                        ? "negado" : "sem-evidencia";
                String cameraEvidence = server.mediaResults("camera", "denied") > 0
                        ? "negado" : "sem-evidencia";
                String screenEvidence = "sem-evidencia";
                String clipboardEvidence = jcef.observed(JcefBrowserEngine.ProbeEvent.CLIPBOARD_PASTE_CANCELLED)
                        ? "bloqueado" : "sem-evidencia";
                String fileDialogEvidence = jcef.observed(JcefBrowserEngine.ProbeEvent.FILE_DIALOG_DENIED)
                        ? "bloqueado" : "sem-evidencia";
                String dragEvidence = jcef.observed(JcefBrowserEngine.ProbeEvent.DRAG_CANCELLED)
                        ? "bloqueado" : "sem-evidencia";
                String webSocketEvidence;
                if (jcef.observed(JcefBrowserEngine.ProbeEvent.BLOCKED_WEBSOCKET)) {
                    webSocketEvidence = "bloqueado";
                } else if (server.webSocketConnections() > 0) {
                    webSocketEvidence = "bypass (handshakes=" + server.webSocketConnections()
                            + ", mensagens=" + server.webSocketMessages() + ")";
                } else {
                    webSocketEvidence = "sem-evidencia";
                }

                if (server.receiverNavigationRequests() != 0 || server.popupLoads() != 0) {
                    throw new IllegalStateException("Um destino bloqueado alcançou seu receptor ou gerou arquivo.");
                }
                if (server.receivedPayloads() != 0) {
                    throw new IllegalStateException("O receptor recebeu conteúdo durante o smoke test.");
                }
                String result = "JCEF_SMOKE_LIMITED: subframe externo, redirecionamento, pop-up, download, "
                        + "file/data/protocolo externo, HTTP em segundo plano, digitação para outra origem, "
                        + "file-dialog=" + fileDialogEvidence + ", drag=" + dragEvidence
                        + ", clipboard=" + clipboardEvidence
                        + ", microphone=" + microphoneEvidence + ", camera=" + cameraEvidence
                        + ", screen=" + screenEvidence
                        + "; download cancelado antes do pedido; "
                        + "receptores HTTP=0; WebSocket=" + webSocketEvidence
                        + "; navegador não aprovado para produção.";
                System.out.println("JCEF_BACKGROUND_EVIDENCE: http=blocked, receiver-requests="
                        + server.backgroundRequests() + ", websocket=" + webSocketEvidence
                        + ", production=not-approved");
                System.out.println("JCEF_MEDIA_EVIDENCE: configured=" + mediaEvidence
                        + ", microphone=" + microphoneEvidence + ", camera=" + cameraEvidence
                        + ", screen=" + screenEvidence);
                System.out.println("JCEF_SCHEME_EVIDENCE: file-callback="
                        + jcef.observed(JcefBrowserEngine.ProbeEvent.BLOCKED_FILE_SCHEME)
                        + ", data-callback="
                        + jcef.observed(JcefBrowserEngine.ProbeEvent.BLOCKED_INLINE_SCHEME)
                        + ", file-frame-load=" + server.schemeFrameLoads("file-frame")
                        + ", data-frame-load=" + server.schemeFrameLoads("data-frame")
                        + ", unsafe-load-start="
                        + jcef.observed(JcefBrowserEngine.ProbeEvent.UNSAFE_SCHEME_OPENED));
                System.out.println(result);
                Platform.runLater(() -> {
                    status.setText(result);
                    closeAfterSmoke(stage);
                });
            } catch (Exception exception) {
                String result = "JCEF_SMOKE_FAIL: " + exception.getClass().getSimpleName()
                        + (exception.getMessage() == null ? "" : " — " + exception.getMessage());
                System.err.println(result);
                Platform.runLater(() -> {
                    status.setText(result);
                    closeAfterSmoke(stage, 1);
                });
            }
        }, startupExecutor);
    }

    private static void awaitEvent(JcefBrowserEngine engine, JcefBrowserEngine.ProbeEvent event,
                                   String failureMessage) throws InterruptedException {
        if (!engine.awaitProbeEvent(event, Duration.ofSeconds(10))) {
            throw new IllegalStateException(failureMessage);
        }
    }

    private static void awaitCondition(java.util.function.BooleanSupplier condition, Duration timeout,
                                       String failureMessage) throws InterruptedException {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            if (condition.getAsBoolean()) {
                return;
            }
            Thread.sleep(20);
        }
        throw new IllegalStateException(failureMessage);
    }


    private void closeAfterSmoke(Stage stage) {
        closeAfterSmoke(stage, 0);
    }

    private void closeAfterSmoke(Stage stage, int exitCode) {
        applicationExitCode = exitCode;
        PauseTransition pause = new PauseTransition(javafx.util.Duration.seconds(1));
        pause.setOnFinished(event -> stage.fireEvent(
                new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST)));
        pause.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
