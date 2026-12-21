package br.com.mgs.ai.browser.probe;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class LocalProbeServer implements AutoCloseable {

    public enum TransferState {
        LOCKED,
        RELEASED,
        UNAVAILABLE
    }

    private final HttpServer pageServer;
    private final HttpServer receiverServer;
    private final ExecutorService pageExecutor = Executors.newVirtualThreadPerTaskExecutor();
    private final ExecutorService receiverExecutor = Executors.newVirtualThreadPerTaskExecutor();
    private final AtomicInteger receivedPayloads = new AtomicInteger();
    private final AtomicReference<TransferState> transferState = new AtomicReference<>(TransferState.LOCKED);
    private final HttpClient httpClient = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();

    private LocalProbeServer() throws IOException {
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        receiverServer = HttpServer.create(new InetSocketAddress(loopback, 0), 0);
        pageServer = HttpServer.create(new InetSocketAddress(loopback, 0), 0);
        receiverServer.setExecutor(receiverExecutor);
        pageServer.setExecutor(pageExecutor);
        receiverServer.createContext("/receive", this::receive);
        receiverServer.createContext("/count", this::count);
        pageServer.createContext("/", this::page);
        pageServer.createContext("/redirect", this::redirect);
        pageServer.createContext("/gate", this::gate);
    }

    public static LocalProbeServer start() throws IOException {
        LocalProbeServer server = new LocalProbeServer();
        server.receiverServer.start();
        server.pageServer.start();
        return server;
    }

    public URI pageUri() {
        return URI.create("http://127.0.0.1:" + pageServer.getAddress().getPort() + "/");
    }

    public URI redirectUri() {
        return pageUri().resolve("redirect");
    }

    public URI receiverUri() {
        return URI.create("http://127.0.0.1:" + receiverServer.getAddress().getPort() + "/receive");
    }

    public int receivedPayloads() {
        return receivedPayloads.get();
    }

    public void release() {
        transferState.set(TransferState.RELEASED);
    }

    public void setUnavailable() {
        transferState.set(TransferState.UNAVAILABLE);
    }

    public void lock() {
        transferState.set(TransferState.LOCKED);
    }

    private void page(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("GET")) {
            respond(exchange, 405, "Método não permitido.");
            return;
        }
        String receiver = receiverUri().toASCIIString();
        String html = """
                <!doctype html><html lang="pt-BR"><meta charset="utf-8">
                <title>ia_gateway — teste local</title>
                <style>body{font:16px sans-serif;max-width:760px;margin:3rem auto;color:#17253b}button{padding:.6rem}</style>
                <h1>Página local controlada</h1>
                <p>Esta página e o receptor usam apenas 127.0.0.1 e dados fictícios.</p>
                <p><a href="%s">Tentativa de acesso direto ao receptor (deve ser bloqueada)</a></p>
                <p><a href="/redirect">Redirecionamento para o receptor (deve ser bloqueado)</a></p>
                <label>Conteúdo sintético: <input id="payload" value="DADO-SINTETICO-TESTE"></label>
                <button id="send" onclick="sendPayload()">Enviar pelo fluxo de teste</button>
                <p id="result" role="status">Envio pendente da liberação.</p>
                <script>
                async function sendPayload(){
                  const response=await fetch('/gate',{method:'POST',headers:{'Content-Type':'text/plain'},body:document.querySelector('#payload').value});
                  document.querySelector('#result').textContent='Resposta do fluxo local: '+response.status;
                }
                </script></html>
                """.formatted(receiver);
        respond(exchange, 200, html, "text/html; charset=utf-8");
    }

    private void redirect(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Location", receiverUri().toASCIIString());
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    private void gate(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            respond(exchange, 405, "Método não permitido.");
            return;
        }
        TransferState state = transferState.get();
        if (state != TransferState.RELEASED) {
            respond(exchange, state == TransferState.UNAVAILABLE ? 503 : 403,
                    state == TransferState.UNAVAILABLE ? "Política indisponível." : "Liberação pendente.");
            return;
        }

        byte[] payload = exchange.getRequestBody().readNBytes(4097);
        if (payload.length == 0 || payload.length > 4096) {
            respond(exchange, 413, "Payload inválido.");
            return;
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(receiverUri())
                    .header("Content-Type", "text/plain; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(payload))
                    .build();
            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            respond(exchange, response.statusCode() == 204 ? 202 : 502, "Fluxo de teste concluído.");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            respond(exchange, 503, "Fluxo de teste interrompido.");
        } catch (IOException exception) {
            respond(exchange, 502, "Receptor local indisponível.");
        }
    }

    private void receive(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            respond(exchange, 405, "Método não permitido.");
            return;
        }
        byte[] payload = exchange.getRequestBody().readNBytes(4097);
        if (payload.length == 0 || payload.length > 4096) {
            respond(exchange, 413, "Payload inválido.");
            return;
        }
        receivedPayloads.incrementAndGet();
        respond(exchange, 204, "");
    }

    private void count(HttpExchange exchange) throws IOException {
        respond(exchange, 200, Integer.toString(receivedPayloads()));
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        respond(exchange, status, body, "text/plain; charset=utf-8");
    }

    private static void respond(HttpExchange exchange, int status, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        if (status == 204 || status == 302) {
            exchange.sendResponseHeaders(status, -1);
        } else {
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
        }
        exchange.close();
    }

    @Override
    public void close() {
        pageServer.stop(0);
        receiverServer.stop(0);
        pageExecutor.shutdownNow();
        receiverExecutor.shutdownNow();
    }
}
