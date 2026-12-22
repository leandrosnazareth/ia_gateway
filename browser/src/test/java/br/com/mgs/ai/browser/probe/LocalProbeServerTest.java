package br.com.mgs.ai.browser.probe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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
            assertTrue(response.body().contains("probe-data-frame-loaded"));
            assertTrue(response.body().contains("attemptMainScheme"));
            assertTrue(response.body().contains("attemptMainLink"));
            assertTrue(response.body().contains(
                    "data:text/html,%3Cscript%3Eparent.postMessage(%27probe-data-frame-loaded%27,%27*%27)%3C/script%3E"));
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

    @Test
    void exposesLoopbackOnlyNavigationCasesWithoutLoggingPayloads() throws Exception {
        try (LocalProbeServer server = LocalProbeServer.start()) {
            assertTrue(server.frameUri().getHost().equals("127.0.0.1"));
            assertTrue(server.popupUri().getHost().equals("127.0.0.1"));
            assertTrue(server.downloadUri().getHost().equals("127.0.0.1"));
            assertTrue(server.receiverDocumentUri().getHost().equals("127.0.0.1"));
            assertTrue(server.receiverDocumentUri().getPort() != server.pageUri().getPort());

            HttpResponse<String> frame = get(server.frameUri());
            HttpResponse<String> popup = get(server.popupUri());
            HttpResponse<String> download = get(server.downloadUri());
            HttpResponse<String> redirect = client.send(
                    HttpRequest.newBuilder(server.redirectUri()).GET().build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(200, frame.statusCode());
            assertEquals(200, popup.statusCode());
            assertEquals(200, download.statusCode());
            assertTrue(download.headers().firstValue("Content-Disposition").orElse("")
                    .contains("attachment"));
            assertEquals(302, redirect.statusCode());
            assertEquals(server.receiverUri(), URI.create(
                    redirect.headers().firstValue("Location").orElseThrow()));
            assertEquals(1, server.frameLoads());
            assertEquals(1, server.popupLoads());
            assertEquals(1, server.downloadRequests());
            assertEquals(0, server.receiverNavigationRequests());
            assertEquals(0, server.receivedPayloads());
        }
    }

    @Test
    void recordsOnlyAllowlistedSchemeProbeCounters() throws Exception {
        try (LocalProbeServer server = LocalProbeServer.start()) {
            assertEquals(204, get(server.pageUri().resolve("scheme-attempt?kind=data-frame")).statusCode());
            assertEquals(204, get(server.pageUri().resolve("scheme-result?kind=data-frame")).statusCode());
            assertEquals(204, get(server.pageUri().resolve("scheme-frame-loaded?kind=data-frame")).statusCode());
            assertEquals(204, get(server.pageUri().resolve("scheme-attempt?kind=other")).statusCode());

            assertEquals(1, server.schemeAttempts("data-frame"));
            assertEquals(1, server.schemeResults("data-frame"));
            assertEquals(1, server.schemeFrameLoads("data-frame"));
            assertEquals(0, server.schemeAttempts("other"));
        }
    }

    @Test
    void recordsBackgroundAttemptAndDoesNotExposePostedContent() throws Exception {
        try (LocalProbeServer server = LocalProbeServer.start()) {
            HttpResponse<Void> response = client.send(
                    HttpRequest.newBuilder(server.telemetryUri())
                            .POST(HttpRequest.BodyPublishers.ofString("DADO-SINTETICO-NAO-RETIDO"))
                            .build(), HttpResponse.BodyHandlers.discarding());

            assertEquals(204, response.statusCode());
            assertEquals(1, server.backgroundRequests());
        }
    }

    @Test
    void pageOffersBackgroundHttpAndWebSocketProbesOnlyOnLoopback() throws Exception {
        try (LocalProbeServer server = LocalProbeServer.start()) {
            HttpResponse<String> response = client.send(
                    HttpRequest.newBuilder(server.pageUri()).GET().build(),
                    HttpResponse.BodyHandlers.ofString());

            assertTrue(server.telemetryUri().getHost().equals("127.0.0.1"));
            assertTrue(server.webSocketUri().getHost().equals("127.0.0.1"));
            assertTrue(response.body().contains("attemptBackgroundHttp"));
            assertTrue(response.body().contains("attemptWebSocket"));
            assertTrue(response.body().contains("DADO-SINTETICO-HTTP"));
            assertTrue(response.body().contains("typed-marker"));
            assertTrue(response.body().contains("synthetic-file"));
            assertTrue(response.body().contains("drop-zone"));
            assertTrue(response.body().contains("media-probe"));
            assertTrue(response.body().contains("screen-probe"));
        }
    }

    @Test
    void transferReceiverCountsSyntheticTypingWithoutRetainingBody() throws Exception {
        try (LocalProbeServer server = LocalProbeServer.start()) {
            HttpResponse<Void> response = client.send(
                    HttpRequest.newBuilder(server.transferUri("typing"))
                            .POST(HttpRequest.BodyPublishers.ofString("DADO-SINTETICO-DIGITADO"))
                            .build(), HttpResponse.BodyHandlers.discarding());

            assertEquals(204, response.statusCode());
            assertEquals(1, server.transferRequests("typing"));
        }
    }

    @Test
    void mediaReceiverStoresOnlyAllowlistedDecisionCounters() throws Exception {
        try (LocalProbeServer server = LocalProbeServer.start()) {
            assertEquals(204, get(server.pageUri().resolve("media-result?kind=camera&state=denied")).statusCode());
            assertEquals(204, get(server.pageUri().resolve("media-result?kind=camera&state=allowed")).statusCode());
            assertEquals(204, get(server.pageUri().resolve("media-result?kind=other&state=denied")).statusCode());

            assertEquals(1, server.mediaResults("camera", "denied"));
            assertEquals(1, server.mediaResults("camera", "allowed"));
            assertEquals(0, server.mediaResults("other", "denied"));
        }
    }

    @Test
    void removesSyntheticFileProbeOnClose() throws Exception {
        LocalProbeServer server = LocalProbeServer.start();
        Path syntheticFile = Path.of(server.syntheticFileUri());
        assertTrue(Files.exists(syntheticFile));
        assertTrue(syntheticFile.startsWith(Path.of(System.getProperty("java.io.tmpdir"))));

        server.close();

        assertFalse(Files.exists(syntheticFile));
    }

    private HttpResponse<String> get(URI uri) throws Exception {
        return client.send(HttpRequest.newBuilder(uri).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(URI gate) throws Exception {
        return client.send(HttpRequest.newBuilder(gate)
                        .header("Content-Type", "text/plain; charset=utf-8")
                        .POST(HttpRequest.BodyPublishers.ofString("DADO-SINTETICO", StandardCharsets.UTF_8))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
