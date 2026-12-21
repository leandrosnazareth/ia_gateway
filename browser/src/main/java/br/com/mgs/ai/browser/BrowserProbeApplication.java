package br.com.mgs.ai.browser;

import br.com.mgs.ai.browser.engine.BrowserEngine;
import br.com.mgs.ai.browser.engine.EngineKind;
import br.com.mgs.ai.browser.engine.JcefBrowserEngine;
import br.com.mgs.ai.browser.engine.NavigationPolicy;
import br.com.mgs.ai.browser.engine.SimulatedBrowserEngine;
import br.com.mgs.ai.browser.probe.LocalProbeServer;
import java.net.URI;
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
                        Platform.runLater(() -> created.navigate(probeServer.pageUri()));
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
                        System.exit(0);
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
                if (created.navigate(server.receiverUri()).allowed()) {
                    throw new IllegalStateException("O destino direto não foi negado.");
                }
                if (!created.navigate(server.redirectUri()).allowed()) {
                    throw new IllegalStateException("A origem local de redirecionamento deveria ser permitida.");
                }
                if (!jcef.awaitBlockedNavigation(Duration.ofSeconds(15))) {
                    throw new IllegalStateException("O redirecionamento não autorizado não foi bloqueado.");
                }
                if (server.receivedPayloads() != 0) {
                    throw new IllegalStateException("O receptor recebeu conteúdo durante o smoke test.");
                }
                String result = "JCEF_SMOKE_PASS: página local carregada; destino direto e redirecionamento negados; receptor=0.";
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
                    closeAfterSmoke(stage);
                });
            }
        }, startupExecutor);
    }

    private static void closeAfterSmoke(Stage stage) {
        PauseTransition pause = new PauseTransition(javafx.util.Duration.seconds(1));
        pause.setOnFinished(event -> stage.fireEvent(
                new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST)));
        pause.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
