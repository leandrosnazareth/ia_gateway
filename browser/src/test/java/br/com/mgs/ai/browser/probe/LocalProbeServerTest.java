package br.com.mgs.ai.browser.probe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class LocalProbeServerTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void servesOnlyLocalControlledPage() throws Exception {
        try (LocalProbeServer server = LocalProbeServer.start()) {
            HttpResponse<String> response = client.send(
                    HttpRequest.newBuilder(server.pageUri()).GET().build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            assertTrue(response.body().contains("Página local controlada"));
            assertTrue(server.pageUri().getHost().equals("127.0.0.1"));
            assertTrue(server.receiverUri().getHost().equals("127.0.0.1"));
        }
    }

    @Test
    void forwardsOnlyAfterReleaseAndFailsClosedWhenUnavailable() throws Exception {
        try (LocalProbeServer server = LocalProbeServer.start()) {
            URI gate = server.pageUri().resolve("gate");
            HttpResponse<String> blocked = post(gate);
            assertEquals(403, blocked.statusCode());
            assertEquals(0, server.receivedPayloads());

            server.setUnavailable();
            HttpResponse<String> unavailable = post(gate);
            assertEquals(503, unavailable.statusCode());
            assertEquals(0, server.receivedPayloads());

            server.release();
            HttpResponse<String> released = post(gate);
            assertEquals(202, released.statusCode());
            assertEquals(1, server.receivedPayloads());

            HttpResponse<String> count = client.send(
                    HttpRequest.newBuilder(server.receiverUri().resolve("/count")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals("1", count.body());
        }
    }

    private HttpResponse<String> post(URI gate) throws Exception {
        return client.send(HttpRequest.newBuilder(gate)
                        .header("Content-Type", "text/plain; charset=utf-8")
                        .POST(HttpRequest.BodyPublishers.ofString("DADO-SINTETICO", StandardCharsets.UTF_8))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
