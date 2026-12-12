package com.fashionweb.api.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test chọn địa chỉ giao diện cho liên kết trong mail (không cần database, không đọc biến môi trường thật).
 * Ca quan trọng: frontendBaseUrl hoặc Origin trỏ sang tên miền lạ không được lọt vào mail đặt lại mật khẩu.
 */
class FrontendOriginsTest {

    private static final Set<String> NONE = Set.of();
    private static final Set<String> SALTAIR = FrontendOrigins.parseList("https://saltair.vn/, https://Admin.Saltair.vn");
    private static final String LOCAL = FrontendOrigins.LOCAL_DEFAULT;

    @Test
    @DisplayName("Giao diện chạy trên máy: giữ nguyên địa chỉ, bỏ dấu / ở cuối")
    void keepsLocalFrontend() {
        assertEquals("http://localhost:5501", FrontendOrigins.resolveBase("http://localhost:5501/", null, NONE, null));
        assertEquals("http://127.0.0.1:5500/shop", FrontendOrigins.resolveBase("http://127.0.0.1:5500/shop/", null, NONE, null));
    }

    @Test
    @DisplayName("Tên miền khai trong CORS_ALLOWED_ORIGINS được dùng cho liên kết")
    void keepsConfiguredDomain() {
        assertEquals("https://saltair.vn", FrontendOrigins.resolveBase("https://saltair.vn", null, SALTAIR, null));
        assertEquals("https://admin.saltair.vn", FrontendOrigins.resolveBase(null, "https://admin.saltair.vn", SALTAIR, null));
    }

    @Test
    @DisplayName("frontendBaseUrl lạ bị bỏ qua, dùng Origin hợp lệ của trình duyệt")
    void foreignBodyFallsBackToOrigin() {
        assertEquals("http://localhost:5500",
                FrontendOrigins.resolveBase("https://saltair-phishing.example", "http://localhost:5500", NONE, null));
    }

    @Test
    @DisplayName("Cả frontendBaseUrl và Origin đều lạ: dùng địa chỉ mặc định, không dùng tên miền lạ")
    void foreignBodyAndOriginUseDefault() {
        assertEquals(LOCAL, FrontendOrigins.resolveBase("https://evil.example", "https://evil.example", NONE, null));
        assertEquals("https://saltair.vn",
                FrontendOrigins.resolveBase("https://evil.example", "https://evil.example", SALTAIR, "https://saltair.vn/"));
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("Các dạng địa chỉ đánh lừa đều bị từ chối")
    @ValueSource(strings = {
            "http://localhost:5500@evil.example",
            "http://localhost.evil.example",
            "http://localhost:5500.evil.example",
            "https://saltair.vn.evil.example",
            "//evil.example",
            "javascript:alert(1)",
            "ftp://localhost:5500",
            "http://localhost:5500/?next=https://evil.example",
            "http://localhost:5500/#https://evil.example",
            "http://localhost:5500/../evil",
            "http://localhost:5500/%2F%2Fevil.example",
            "không phải địa chỉ"
    })
    void rejectsTrickyUrls(String url) {
        assertEquals(LOCAL, FrontendOrigins.resolveBase(url, null, SALTAIR, null));
    }

    @Test
    @DisplayName("CORS: chỉ localhost, 127.0.0.1 và tên miền đã khai được gọi API kèm cookie")
    void corsAllowList() {
        assertTrue(FrontendOrigins.isAllowedOrigin("http://localhost:5500", NONE));
        assertTrue(FrontendOrigins.isAllowedOrigin("http://127.0.0.1:8080", NONE));
        assertTrue(FrontendOrigins.isAllowedOrigin("https://saltair.vn", SALTAIR));
        assertFalse(FrontendOrigins.isAllowedOrigin("https://saltair.vn", NONE));
        assertFalse(FrontendOrigins.isAllowedOrigin("https://evil.example", SALTAIR));
        assertFalse(FrontendOrigins.isAllowedOrigin("http://localhost:5500@evil.example", NONE));
        assertFalse(FrontendOrigins.isAllowedOrigin(null, NONE));
    }
}
