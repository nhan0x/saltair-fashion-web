package com.fashionweb.ui.base;

/**
 * Cấu hình chung cho bộ Selenium. Mọi giá trị đọc từ system property hoặc biến môi trường; chỉ rơi về tài khoản mẫu
 * (sql/saltair.sql) và địa chỉ mặc định (Tomcat cổng 8080, Mailpit cổng 8025) khi không được đặt.
 */
public final class UiConfig {

    private UiConfig() {
    }

    /** URL gốc của Saltair, ví dụ http://localhost:8080/saltair (không có dấu / ở cuối). */
    public static String baseUrl() {
        return trimSlash(System.getProperty("saltair.ui.url", "http://localhost:8080/saltair"));
    }

    /** URL của Mailpit (hộp thư giả chạy trên máy, xem README), dùng để đọc link đặt mật khẩu. */
    public static String mailpitUrl() {
        return trimSlash(System.getProperty("saltair.mailpit.url", "http://localhost:8025"));
    }

    public static String adminEmail() {
        return env("SALTAIR_UI_ADMIN_EMAIL", "admin@saltair.vn");
    }

    public static String adminPassword() {
        return env("SALTAIR_UI_ADMIN_PASSWORD", "Admin@123");
    }

    public static String customerEmail() {
        return env("SALTAIR_UI_CUSTOMER_EMAIL", "khach@saltair.vn");
    }

    public static String customerPassword() {
        return env("SALTAIR_UI_CUSTOMER_PASSWORD", "Khach@123");
    }

    /** Chạy Chrome ẩn khi ở CI (GitHub Actions luôn đặt CI=true) hoặc khi truyền -Dheadless=true. */
    public static boolean headless() {
        return System.getenv("CI") != null || Boolean.getBoolean("headless");
    }

    private static String env(String name, String fallback) {
        String v = System.getenv(name);
        return v == null || v.isBlank() ? fallback : v;
    }

    private static String trimSlash(String url) {
        return url.replaceFirst("/+$", "");
    }
}
