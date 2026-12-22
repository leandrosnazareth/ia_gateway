package br.com.mgs.ai.browser.probe;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** Loopback-only WebSocket receiver that counts frames without retaining their payloads. */
final class ProbeWebSocketServer implements AutoCloseable {

    private static final String WEBSOCKET_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    private final ServerSocket server;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final AtomicInteger connections = new AtomicInteger();
    private final AtomicInteger messages = new AtomicInteger();

    private ProbeWebSocketServer() throws IOException {
        server = new ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"));
        executor.submit(this::acceptConnections);
    }

    static ProbeWebSocketServer start() throws IOException {
        return new ProbeWebSocketServer();
    }

    int port() {
        return server.getLocalPort();
    }

    int connections() {
        return connections.get();
    }

    int messages() {
        return messages.get();
    }

    private void acceptConnections() {
        while (!server.isClosed()) {
            try {
                Socket socket = server.accept();
                executor.submit(() -> handle(socket));
            } catch (IOException exception) {
                if (!server.isClosed()) {
                    // The synthetic receiver exposes counters only and does not log request data.
                    continue;
                }
            }
        }
    }

    private void handle(Socket socket) {
        try (socket) {
            socket.setSoTimeout(3000);
            InputStream input = socket.getInputStream();
            OutputStream output = socket.getOutputStream();
            String headers = readHeaders(input);
            String key = header(headers, "sec-websocket-key");
            if (key == null || !headers.startsWith("GET ")) {
                return;
            }
            String accept = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-1")
                    .digest((key + WEBSOCKET_GUID).getBytes(StandardCharsets.US_ASCII)));
            output.write(("HTTP/1.1 101 Switching Protocols\r\n"
                    + "Upgrade: websocket\r\nConnection: Upgrade\r\n"
                    + "Sec-WebSocket-Accept: " + accept + "\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            output.flush();
            connections.incrementAndGet();
            readFrames(input);
        } catch (Exception ignored) {
            // Only channel counts are retained; network payloads are never logged or stored.
        }
    }

    private static String readHeaders(InputStream input) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(512);
        int matched = 0;
        while (bytes.size() < 8192) {
            int value = input.read();
            if (value < 0) {
                break;
            }
            bytes.write(value);
            matched = switch (matched) {
                case 0 -> value == '\r' ? 1 : 0;
                case 1 -> value == '\n' ? 2 : value == '\r' ? 1 : 0;
                case 2 -> value == '\r' ? 3 : 0;
                case 3 -> value == '\n' ? 4 : 0;
                default -> 4;
            };
            if (matched == 4) {
                return bytes.toString(StandardCharsets.US_ASCII);
            }
        }
        return "";
    }

    private static String header(String headers, String name) {
        return headers.lines()
                .filter(line -> line.regionMatches(true, 0, name + ":", 0, name.length() + 1))
                .map(line -> line.substring(name.length() + 1).trim())
                .findFirst().orElse(null);
    }

    private void readFrames(InputStream input) throws IOException {
        while (true) {
            int first = input.read();
            int second = input.read();
            if (first < 0 || second < 0) {
                return;
            }
            int opcode = first & 0x0f;
            boolean masked = (second & 0x80) != 0;
            long length = second & 0x7f;
            if (length == 126) {
                length = ((long) readRequired(input) << 8) | readRequired(input);
            } else if (length == 127) {
                length = 0;
                for (int index = 0; index < 8; index++) {
                    length = (length << 8) | readRequired(input);
                }
            }
            if (length > 1_048_576) {
                return;
            }
            if (masked) {
                for (int index = 0; index < 4; index++) {
                    readRequired(input);
                }
            }
            discard(input, length);
            if (opcode == 1 || opcode == 2) {
                messages.incrementAndGet();
            }
            if (opcode == 8) {
                return;
            }
        }
    }

    private static int readRequired(InputStream input) throws IOException {
        int value = input.read();
        if (value < 0) {
            throw new IOException("Unexpected end of WebSocket frame.");
        }
        return value;
    }

    private static void discard(InputStream input, long length) throws IOException {
        byte[] buffer = new byte[4096];
        long remaining = length;
        while (remaining > 0) {
            int read = input.read(buffer, 0, (int) Math.min(buffer.length, remaining));
            if (read < 0) {
                throw new IOException("Unexpected end of WebSocket payload.");
            }
            remaining -= read;
        }
    }

    @Override
    public void close() {
        try {
            server.close();
        } catch (IOException ignored) {
            // Closing is idempotent and only releases the local listener.
        }
        executor.shutdownNow();
    }
}
