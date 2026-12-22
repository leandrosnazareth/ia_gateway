package br.com.mgs.ai.browser.probe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class ProbeWebSocketServerTest {

    @Test
    void countsHandshakeAndMessagesWithoutRetainingPayload() throws Exception {
        try (ProbeWebSocketServer server = ProbeWebSocketServer.start()) {
            URI address = URI.create("ws://127.0.0.1:" + server.port() + "/probe");
            WebSocket socket = HttpClient.newHttpClient().newWebSocketBuilder()
                    .connectTimeout(Duration.ofSeconds(2))
                    .buildAsync(address, new WebSocket.Listener() {
                        @Override
                        public void onOpen(WebSocket webSocket) {
                            webSocket.sendText("DADO-SINTETICO-NAO-RETIDO", true);
                            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "done");
                        }
                    }).get(3, TimeUnit.SECONDS);
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "done").exceptionally(ignored -> null);

            await(() -> server.messages() == 1);
            assertEquals(1, server.connections());
            assertEquals(1, server.messages());
        }
    }

    private static void await(java.util.function.BooleanSupplier condition) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (System.nanoTime() < deadline) {
            if (condition.getAsBoolean()) {
                return;
            }
            Thread.sleep(10);
        }
        assertTrue(condition.getAsBoolean(), "WebSocket synthetic message was not counted.");
    }
}
