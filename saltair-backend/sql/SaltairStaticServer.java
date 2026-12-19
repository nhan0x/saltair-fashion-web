import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Static HTTP Server tích hợp sẵn bằng JDK 17+ cho Frontend SALTAIR.
 * Dùng làm phương án dự phòng tự động trên Windows khi máy không có Python/Node.js
 * hoặc python.exe là stub giả của Microsoft Store.
 */
public class SaltairStaticServer {
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger("SaltairStaticServer");

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            LOG.severe("Usage: java SaltairStaticServer <rootDir> <port>");
            System.exit(1);
        }
        Path root = Path.of(args[0]).toAbsolutePath().normalize();
        int port = Integer.parseInt(args[1]);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", exchange -> handle(exchange, root));
        server.setExecutor(null);
        server.start();
        LOG.info("SALTAIR Frontend (Java Static Server) running at http://localhost:" + port);
        LOG.info("Serving directory: " + root);
    }

    private static void handle(HttpExchange ex, Path root) throws IOException {
        try {
            String rawPath = ex.getRequestURI().getRawPath();
            String path = URLDecoder.decode(rawPath != null ? rawPath : "/", StandardCharsets.UTF_8);
            if (path.isEmpty() || "/".equals(path)) {
                path = "/index.html";
            }
            Path file = root.resolve(path.substring(1)).normalize();
            if (Files.isDirectory(file)) {
                file = file.resolve("index.html");
            }
            if (!file.startsWith(root) || !Files.isRegularFile(file)) {
                byte[] msg = "404 Not Found".getBytes(StandardCharsets.UTF_8);
                ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
                ex.sendResponseHeaders(404, msg.length);
                try (OutputStream os = ex.getResponseBody()) {
                    os.write(msg);
                }
                return;
            }

            String contentType = detectContentType(file);
            ex.getResponseHeaders().set("Content-Type", contentType);
            ex.getResponseHeaders().set("Cache-Control", "no-cache");

            byte[] data = Files.readAllBytes(file);
            if ("HEAD".equalsIgnoreCase(ex.getRequestMethod())) {
                ex.sendResponseHeaders(200, -1);
                ex.close();
                return;
            }
            ex.sendResponseHeaders(200, data.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(data);
            }
        } catch (Exception e) {
            byte[] msg = ("500 Internal Server Error: " + e.getMessage()).getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(500, msg.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(msg);
            }
        }
    }

    private static String detectContentType(Path file) {
        String name = file.getFileName().toString().toLowerCase();
        if (name.endsWith(".html") || name.endsWith(".htm")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js") || name.endsWith(".mjs")) return "application/javascript; charset=utf-8";
        if (name.endsWith(".json")) return "application/json; charset=utf-8";
        if (name.endsWith(".svg")) return "image/svg+xml";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        if (name.endsWith(".webp")) return "image/webp";
        if (name.endsWith(".gif")) return "image/gif";
        if (name.endsWith(".ico")) return "image/x-icon";
        if (name.endsWith(".woff2")) return "font/woff2";
        if (name.endsWith(".woff")) return "font/woff";
        if (name.endsWith(".ttf")) return "font/ttf";
        try {
            String probed = Files.probeContentType(file);
            if (probed != null) return probed;
        } catch (IOException ignored) {
        }
        return "application/octet-stream";
    }
}
