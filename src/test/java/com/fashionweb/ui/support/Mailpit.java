package com.fashionweb.ui.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Đọc mail ứng dụng đã gửi vào Mailpit (hộp thư giả trong docker-compose.test.yml) qua REST API, để test lấy được link
 * đặt mật khẩu giống như người dùng mở email. Không cần Gmail thật, không gửi gì ra Internet.
 */
public final class Mailpit {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final Pattern RESET_LINK = Pattern.compile("https?://[!-~]+?/reset-password[?]token=[A-Za-z0-9_-]+");

    private final String baseUrl;

    public Mailpit(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /**
     * Chờ (tối đa {@code timeout}) mail mới nhất gửi tới {@code to} có tiêu đề chứa {@code subject}, rồi trả link
     * /reset-password?token=... trong nội dung. Mail gửi ở luồng nền nên có thể đến trễ vài giây.
     */
    public String waitForResetLink(String to, String subject, Duration timeout) {
        long deadline = System.nanoTime() + timeout.toNanos();
        String query = "to:\"" + to + "\" subject:\"" + subject + "\"";
        while (true) {
            JsonNode list = get("/api/v1/search?limit=1&query=" + URLEncoder.encode(query, StandardCharsets.UTF_8));
            JsonNode messages = list.path("messages");
            if (messages.size() > 0) {
                String id = messages.get(0).path("ID").asText();
                String text = get("/api/v1/message/" + id).path("Text").asText();
                Matcher m = RESET_LINK.matcher(text);
                if (m.find()) {
                    return m.group();
                }
                throw new AssertionError("Mail \"" + subject + "\" gửi tới " + to + " không có link đặt mật khẩu:\n" + text);
            }
            if (System.nanoTime() > deadline) {
                throw new AssertionError("Không thấy mail \"" + subject + "\" gửi tới " + to + " trong Mailpit (" + baseUrl + ")");
            }
            sleep();
        }
    }

    /** Số mail đã gửi tới {@code to}. */
    public int countTo(String to) {
        String query = "to:\"" + to + "\"";
        return get("/api/v1/search?limit=50&query=" + URLEncoder.encode(query, StandardCharsets.UTF_8))
                .path("messages_count").asInt();
    }

    private JsonNode get(String path) {
        try {
            HttpResponse<String> res = HTTP.send(HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(10)).GET().build(), HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                throw new AssertionError("Mailpit trả mã " + res.statusCode() + " cho " + path);
            }
            return JSON.readTree(res.body());
        } catch (IOException e) {
            throw new AssertionError("Không gọi được Mailpit tại " + baseUrl + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Bị ngắt khi gọi Mailpit", e);
        }
    }

    private static void sleep() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
