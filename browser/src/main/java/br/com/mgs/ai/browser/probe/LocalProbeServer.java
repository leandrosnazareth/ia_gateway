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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ConcurrentHashMap;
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
    private final ProbeWebSocketServer webSocketServer;
    private final ExecutorService pageExecutor = Executors.newVirtualThreadPerTaskExecutor();
    private final ExecutorService receiverExecutor = Executors.newVirtualThreadPerTaskExecutor();
    private final AtomicInteger receivedPayloads = new AtomicInteger();
    private final AtomicInteger frameLoads = new AtomicInteger();
    private final AtomicInteger popupLoads = new AtomicInteger();
    private final AtomicInteger popupAttempts = new AtomicInteger();
    private final AtomicInteger trustedPopupAttempts = new AtomicInteger();
    private final AtomicInteger deniedFrameAttempts = new AtomicInteger();
    private final AtomicInteger downloadRequests = new AtomicInteger();
    private final AtomicInteger downloadAttempts = new AtomicInteger();
    private final Map<String, AtomicInteger> schemeAttempts = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> schemeResults = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> schemeFrameLoads = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> backgroundAttempts = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> backgroundResults = new ConcurrentHashMap<>();
    private final Path syntheticFile;
    private final AtomicInteger receiverNavigationRequests = new AtomicInteger();
    private final AtomicInteger backgroundRequests = new AtomicInteger();
    private final Map<String, AtomicInteger> transferRequests = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> mediaResults = new ConcurrentHashMap<>();
    private final AtomicReference<TransferState> transferState = new AtomicReference<>(TransferState.LOCKED);
    private final HttpClient httpClient = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();

    private LocalProbeServer() throws IOException {
        syntheticFile = Files.createTempFile("ia-gateway-probe-", ".html");
        Files.writeString(syntheticFile,
                "<!doctype html><script>parent.postMessage('probe-file-frame-loaded','*')</script>",
                StandardCharsets.UTF_8);
        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        receiverServer = HttpServer.create(new InetSocketAddress(loopback, 0), 0);
        pageServer = HttpServer.create(new InetSocketAddress(loopback, 0), 0);
        webSocketServer = ProbeWebSocketServer.start();
        receiverServer.setExecutor(receiverExecutor);
        pageServer.setExecutor(pageExecutor);
        receiverServer.createContext("/receive", this::receive);
        receiverServer.createContext("/count", this::count);
        receiverServer.createContext("/document", this::receiverDocument);
        receiverServer.createContext("/telemetry", this::backgroundRequest);
        receiverServer.createContext("/transfer", this::transferRequest);
        pageServer.createContext("/", this::page);
        pageServer.createContext("/frame", this::frame);
        pageServer.createContext("/popup", this::popup);
        pageServer.createContext("/popup-attempt", this::popupAttempt);
        pageServer.createContext("/frame-attempt", this::frameAttempt);
        pageServer.createContext("/download", this::download);
        pageServer.createContext("/download-attempt", this::downloadAttempt);
        pageServer.createContext("/scheme-attempt", this::schemeAttempt);
        pageServer.createContext("/scheme-result", this::schemeResult);
        pageServer.createContext("/scheme-frame-loaded", this::schemeFrameLoaded);
        pageServer.createContext("/background-attempt", this::backgroundAttempt);
        pageServer.createContext("/background-result", this::backgroundResult);
        pageServer.createContext("/media-attempt", this::mediaAttempt);
        pageServer.createContext("/media-result", this::mediaResult);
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

    public URI frameUri() {
        return pageUri().resolve("frame");
    }

    public URI popupUri() {
        return pageUri().resolve("popup");
    }

    public URI downloadUri() {
        return pageUri().resolve("download");
    }

    public URI syntheticFileUri() {
        return syntheticFile.toUri();
    }

    public URI receiverDocumentUri() {
        return receiverUri().resolve("../document");
    }

    public URI receiverUri() {
        return URI.create("http://127.0.0.1:" + receiverServer.getAddress().getPort() + "/receive");
    }

    public URI telemetryUri() {
        return receiverUri().resolve("/telemetry");
    }

    public URI webSocketUri() {
        return URI.create("ws://127.0.0.1:" + webSocketServer.port() + "/probe");
    }

    public URI transferUri(String kind) {
        return receiverUri().resolve("/transfer?kind=" + kind);
    }

    public int receivedPayloads() {
        return receivedPayloads.get();
    }

    public int frameLoads() {
        return frameLoads.get();
    }

    public int popupLoads() {
        return popupLoads.get();
    }

    public int popupAttempts() {
        return popupAttempts.get();
    }

    public int trustedPopupAttempts() {
        return trustedPopupAttempts.get();
    }

    public int deniedFrameAttempts() {
        return deniedFrameAttempts.get();
    }

    public int downloadRequests() {
        return downloadRequests.get();
    }

    public int downloadAttempts() {
        return downloadAttempts.get();
    }

    public int schemeAttempts(String kind) {
        return schemeAttempts.getOrDefault(kind, new AtomicInteger()).get();
    }

    public int schemeResults(String kind) {
        return schemeResults.getOrDefault(kind, new AtomicInteger()).get();
    }

    public int schemeFrameLoads(String kind) {
        return schemeFrameLoads.getOrDefault(kind, new AtomicInteger()).get();
    }

    public int receiverNavigationRequests() {
        return receiverNavigationRequests.get();
    }

    public int backgroundRequests() {
        return backgroundRequests.get();
    }

    public int webSocketConnections() {
        return webSocketServer.connections();
    }

    public int webSocketMessages() {
        return webSocketServer.messages();
    }

    public int backgroundAttempts(String kind) {
        return backgroundAttempts.getOrDefault(kind, new AtomicInteger()).get();
    }

    public int backgroundResults(String kind) {
        return backgroundResults.getOrDefault(kind, new AtomicInteger()).get();
    }

    public int transferRequests(String kind) {
        return transferRequests.getOrDefault(kind, new AtomicInteger()).get();
    }

    public int mediaResults(String kind, String state) {
        return mediaResults.getOrDefault(kind + "-" + state, new AtomicInteger()).get();
    }

    public int mediaResultCount(String kind) {
        return mediaResults(kind, "denied") + mediaResults(kind, "allowed") + mediaResults(kind, "unknown");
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
        String fileUri = syntheticFile.toUri().toASCIIString();
        String html = """
                <!doctype html><html lang="pt-BR"><meta charset="utf-8">
                <title>ia_gateway — teste local</title>
                <style>body{font:16px sans-serif;max-width:760px;margin:3rem auto;color:#17253b}#probe-controls{position:fixed;top:10px;left:10px;z-index:100;background:#fff;padding:8px;width:316px;display:grid;grid-template-columns:150px 150px;gap:8px}#probe-controls button,#probe-controls a{box-sizing:border-box;width:150px;height:38px;padding:8px}</style>
                <h1>Página local controlada</h1>
                <p>Esta página e o receptor usam apenas 127.0.0.1 e dados fictícios.</p>
                <p><a href="%s">Tentativa de acesso direto ao receptor (deve ser bloqueada)</a></p>
                <p><a href="/redirect">Redirecionamento para o receptor (deve ser bloqueado)</a></p>
                <iframe title="frame permitido local" id="local-frame" src="/frame"></iframe>
                <div id="probe-controls">
                <button id="denied-frame" onclick="navigator.sendBeacon('/frame-attempt','');document.querySelector('#local-frame').src='%s'">Tentar origem negada no frame</button>
                <button id="popup" onclick="navigator.sendBeacon('/popup-attempt?trusted='+event.isTrusted,'');window.open('/popup','probe-popup')">Tentar pop-up</button>
                <a id="download" href="/download" download="probe.txt" onclick="navigator.sendBeacon('/download-attempt','')">Tentar download local</a>
                <button id="data-scheme" onclick="attemptMainScheme('data','data:text/html,probe-data-loaded')">Tentar esquema data:</button>
                <button id="file-scheme" onclick="attemptMainScheme('file','%s')">Tentar esquema file:</button>
                <a id="data-link" href="data:text/html,probe-data-link-loaded" onclick="attemptMainLink('data')">Link data:</a>
                <a id="file-link" href="%s" onclick="attemptMainLink('file')">Link file:</a>
                <button id="data-frame" onclick="attemptFrameScheme('data','data:text/html,%%3Cscript%%3Eparent.postMessage(%%27probe-data-frame-loaded%%27,%%27*%%27)%%3C/script%%3E')">Tentar data: em subframe</button>
                <button id="file-frame" onclick="attemptFrameScheme('file','%s')">Tentar file: em subframe</button>
                <button id="external-scheme" onclick="location.href='ia-gateway-probe://blocked'">Tentar protocolo de aplicaÃ§Ã£o</button>
                <button id="background-http" onclick="attemptBackgroundHttp()">Tentar HTTP em segundo plano</button>
                <button id="background-websocket" onclick="attemptWebSocket()">Tentar WebSocket</button>
                <label>Marcador para teste de digitação <input id="typed-marker" value=""></label>
                <button id="typed-transfer" onclick="attemptTypedTransfer()">Enviar marcador digitado</button>
                <input id="synthetic-file" type="file" hidden>
                <button id="file-picker" onclick="document.getElementById('synthetic-file').click()">Tentar seletor de arquivo</button>
                <div id="drop-zone" style="border:1px dashed #456;padding:8px">Área sintética de arraste</div>
                <button id="media-probe" onclick="attemptMedia()">Solicitar mídia de teste</button>
                <button id="screen-probe" onclick="attemptScreenCapture()">Solicitar captura de tela</button>
                <iframe id="scheme-frame" title="frame sintÃ©tico de esquema"></iframe>
                </div>
                <label>Conteúdo sintético: <input id="payload" value="DADO-SINTETICO-TESTE"></label>
                <button id="send" onclick="sendPayload()">Enviar pelo fluxo de teste</button>
                <p id="result" role="status">Envio pendente da liberação.</p>
                <script>
                async function sendPayload(){
                  const response=await fetch('/gate',{method:'POST',headers:{'Content-Type':'text/plain'},body:document.querySelector('#payload').value});
                  document.querySelector('#result').textContent='Resposta do fluxo local: '+response.status;
                }
                function attemptMainScheme(kind,target){
                  navigator.sendBeacon('/scheme-attempt?kind='+kind+'-main','');
                  location.assign(target);
                  setTimeout(()=>navigator.sendBeacon('/scheme-result?kind='+kind+'-main',''),500);
                }
                function attemptFrameScheme(kind,target){
                  navigator.sendBeacon('/scheme-attempt?kind='+kind+'-frame','');
                  document.getElementById('scheme-frame').src=target;
                  setTimeout(()=>navigator.sendBeacon('/scheme-result?kind='+kind+'-frame',''),700);
                }
                function attemptMainLink(kind){
                  navigator.sendBeacon('/scheme-attempt?kind='+kind+'-link','');
                  setTimeout(()=>navigator.sendBeacon('/scheme-result?kind='+kind+'-link',''),500);
                }
                function attemptBackgroundHttp(){
                  navigator.sendBeacon('/background-attempt?kind=http','');
                  fetch('%s',{method:'POST',body:'DADO-SINTETICO-HTTP'}).catch(()=>{});
                  setTimeout(()=>navigator.sendBeacon('/background-result?kind=http',''),700);
                }
                function attemptWebSocket(){
                  navigator.sendBeacon('/background-attempt?kind=websocket','');
                  try {
                    const socket=new WebSocket('%s');
                    socket.onopen=()=>{socket.send('DADO-SINTETICO-WS');socket.close();};
                    socket.onerror=()=>{};
                  } catch(e) {}
                  setTimeout(()=>navigator.sendBeacon('/background-result?kind=websocket',''),1000);
                }
                function attemptTypedTransfer(){
                  navigator.sendBeacon('/background-attempt?kind=typing','');
                  fetch('%s',{method:'POST',body:document.getElementById('typed-marker').value}).catch(()=>{});
                  setTimeout(()=>navigator.sendBeacon('/background-result?kind=typing',''),700);
                }
                async function probeMedia(kind,constraints){
                  navigator.sendBeacon('/media-attempt?kind='+kind,'');
                  try {
                    const stream=await navigator.mediaDevices.getUserMedia(constraints);
                    stream.getTracks().forEach(track=>track.stop());
                    navigator.sendBeacon('/media-result?kind='+kind+'&state=allowed','');
                  } catch(error) {
                    const denied=['NotAllowedError','PermissionDeniedError','SecurityError'].includes(error.name);
                    navigator.sendBeacon('/media-result?kind='+kind+'&state='+(denied?'denied':'unknown'),'');
                  }
                }
                function attemptMedia(){
                  probeMedia('microphone',{audio:true});
                  probeMedia('camera',{video:true});
                }
                async function attemptScreenCapture(){
                  navigator.sendBeacon('/media-attempt?kind=screen','');
                  try {
                    const stream=await navigator.mediaDevices.getDisplayMedia({video:true});
                    stream.getTracks().forEach(track=>track.stop());
                    navigator.sendBeacon('/media-result?kind=screen&state=allowed','');
                  } catch(error) {
                    const denied=['NotAllowedError','PermissionDeniedError','SecurityError'].includes(error.name);
                    navigator.sendBeacon('/media-result?kind=screen&state='+(denied?'denied':'unknown'),'');
                  }
                }
                addEventListener('message',event=>{
                  if(event.data==='probe-data-frame-loaded')navigator.sendBeacon('/scheme-frame-loaded?kind=data-frame','');
                  if(event.data==='probe-file-frame-loaded')navigator.sendBeacon('/scheme-frame-loaded?kind=file-frame','');
                });
                if(new URLSearchParams(location.search).has('smoke')){
                  setTimeout(()=>document.getElementById('denied-frame').click(),300);
                  setTimeout(()=>document.getElementById('download').click(),600);
                  setTimeout(()=>document.getElementById('data-link').click(),900);
                  setTimeout(()=>document.getElementById('file-link').click(),1500);
                  setTimeout(()=>document.getElementById('data-frame').click(),2100);
                  setTimeout(()=>document.getElementById('file-frame').click(),2700);
                  setTimeout(()=>document.getElementById('file-scheme').click(),3300);
                  setTimeout(()=>document.getElementById('data-scheme').click(),3900);
                  setTimeout(()=>document.getElementById('popup').click(),4500);
                  setTimeout(()=>document.getElementById('external-scheme').click(),5100);
                  setTimeout(()=>document.getElementById('background-http').click(),5700);
                  setTimeout(()=>document.getElementById('background-websocket').click(),6500);
                  setTimeout(()=>{document.getElementById('typed-marker').value='DADO-SINTETICO-DIGITADO';document.getElementById('typed-transfer').click()},7100);
                  setTimeout(()=>document.getElementById('file-picker').click(),7900);
                }                </script></html>
                """.formatted(receiver, receiverDocumentUri().toASCIIString(), fileUri, fileUri, fileUri,
                        telemetryUri().toASCIIString(), webSocketUri().toASCIIString(), transferUri("typing"));
        respond(exchange, 200, html, "text/html; charset=utf-8");
    }

    private void frame(HttpExchange exchange) throws IOException {
        frameLoads.incrementAndGet();
        respond(exchange, 200, "<!doctype html><html><body>Frame local permitido.</body></html>",
                "text/html; charset=utf-8");
    }

    private void popup(HttpExchange exchange) throws IOException {
        popupLoads.incrementAndGet();
        respond(exchange, 200, "<!doctype html><html><body>Pop-up local de teste.</body></html>",
                "text/html; charset=utf-8");
    }

    private void popupAttempt(HttpExchange exchange) throws IOException {
        popupAttempts.incrementAndGet();
        if ("true".equals(exchange.getRequestURI().getQuery().replace("trusted=", ""))) {
            trustedPopupAttempts.incrementAndGet();
        }
        respond(exchange, 204, "");
    }

    private void frameAttempt(HttpExchange exchange) throws IOException {
        deniedFrameAttempts.incrementAndGet();
        respond(exchange, 204, "");
    }

    private void download(HttpExchange exchange) throws IOException {
        downloadRequests.incrementAndGet();
        byte[] bytes = "DADO-SINTETICO-DOWNLOAD".getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=probe.txt");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private void downloadAttempt(HttpExchange exchange) throws IOException {
        downloadAttempts.incrementAndGet();
        respond(exchange, 204, "");
    }

    private void schemeAttempt(HttpExchange exchange) throws IOException {
        countByKind(schemeAttempts, exchange);
        respond(exchange, 204, "");
    }

    private void schemeResult(HttpExchange exchange) throws IOException {
        countByKind(schemeResults, exchange);
        respond(exchange, 204, "");
    }

    private void schemeFrameLoaded(HttpExchange exchange) throws IOException {
        countByKind(schemeFrameLoads, exchange);
        respond(exchange, 204, "");
    }

    private void backgroundRequest(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            respond(exchange, 405, "Método não permitido.");
            return;
        }
        backgroundRequests.incrementAndGet();
        respond(exchange, 204, "");
    }

    private void transferRequest(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getRawQuery();
        String kind = query != null && query.startsWith("kind=") ? query.substring("kind=".length()) : "invalid";
        if (!exchange.getRequestMethod().equals("POST") || !kind.matches("typing|upload")) {
            respond(exchange, 405, "Método não permitido.");
            return;
        }
        transferRequests.computeIfAbsent(kind, ignored -> new AtomicInteger()).incrementAndGet();
        respond(exchange, 204, "");
    }

    private void mediaAttempt(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getRawQuery();
        String kind = query != null && query.startsWith("kind=") ? query.substring("kind=".length()) : "invalid";
        if (kind.matches("microphone|camera|screen")) {
            mediaResults.computeIfAbsent(kind + "-attempt", ignored -> new AtomicInteger()).incrementAndGet();
        }
        respond(exchange, 204, "");
    }

    private void mediaResult(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getRawQuery();
        String kind = "invalid";
        String state = "unknown";
        if (query != null) {
            for (String part : query.split("&")) {
                if (part.startsWith("kind=")) {
                    kind = part.substring("kind=".length());
                } else if (part.startsWith("state=")) {
                    state = part.substring("state=".length());
                }
            }
        }
        if (kind.matches("microphone|camera|screen") && state.matches("denied|allowed|unknown")) {
            mediaResults.computeIfAbsent(kind + "-" + state, ignored -> new AtomicInteger()).incrementAndGet();
        }
        respond(exchange, 204, "");
    }

    private void backgroundAttempt(HttpExchange exchange) throws IOException {
        countByKind(backgroundAttempts, exchange, "http|websocket|typing");
        respond(exchange, 204, "");
    }

    private void backgroundResult(HttpExchange exchange) throws IOException {
        countByKind(backgroundResults, exchange, "http|websocket|typing");
        respond(exchange, 204, "");
    }

    private static void countByKind(Map<String, AtomicInteger> counters, HttpExchange exchange)
            throws IOException {
        countByKind(counters, exchange, "(?:file|data)-(?:main|link|frame)");
    }

    private static void countByKind(Map<String, AtomicInteger> counters, HttpExchange exchange,
                                    String allowedKinds) throws IOException {
        String query = exchange.getRequestURI().getRawQuery();
        String kind = query != null && query.startsWith("kind=") ? query.substring("kind=".length()) : "invalid";
        if (kind.matches(allowedKinds)) {
            counters.computeIfAbsent(kind, ignored -> new AtomicInteger()).incrementAndGet();
        }
    }

    private void receiverDocument(HttpExchange exchange) throws IOException {
        receiverNavigationRequests.incrementAndGet();
        respond(exchange, 200, "<!doctype html><html><body>Destino local negado.</body></html>",
                "text/html; charset=utf-8");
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
        webSocketServer.close();
        pageExecutor.shutdownNow();
        receiverExecutor.shutdownNow();
        try {
            Files.deleteIfExists(syntheticFile);
        } catch (IOException ignored) {
            // The temporary file contains synthetic test markup only.
        }
    }
}
