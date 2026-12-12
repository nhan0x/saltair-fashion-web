package com.fashionweb.api.common;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Danh sách địa chỉ giao diện (Frontend) được phép, dùng chung cho CORS và cho liên kết gửi qua mail.
 * <p>
 * Được phép: http(s)://localhost, http://127.0.0.1 (mọi cổng) và các địa chỉ khai trong biến môi trường
 * {@code CORS_ALLOWED_ORIGINS} (cách nhau bằng dấu phẩy, ví dụ {@code https://saltair.vn}).
 * <p>
 * Liên kết đặt mật khẩu chỉ được ghép với địa chỉ trong danh sách này. Nếu không, kẻ xấu có thể gửi yêu cầu quên mật
 * khẩu cho email của người khác kèm {@code frontendBaseUrl} (hoặc header {@code Origin}) trỏ về trang của họ: mail thật
 * của Saltair sẽ chứa liên kết sang trang đó và lộ token đặt lại mật khẩu.
 */
public final class FrontendOrigins {

    /** Địa chỉ giao diện khi chạy trên máy (README, start-saltair.command). */
    public static final String LOCAL_DEFAULT = "http://localhost:5500";

    private static final Set<String> EXTRA = parseList(System.getenv("CORS_ALLOWED_ORIGINS"));
    private static final String CONFIGURED_DEFAULT = System.getenv("FRONTEND_BASE_URL");

    private FrontendOrigins() {
    }

    /** Origin (scheme://host[:port]) có được gọi API kèm cookie không. */
    public static boolean isAllowedOrigin(String origin) {
        return isAllowedOrigin(origin, EXTRA);
    }

    /**
     * Địa chỉ gốc của giao diện để ghép vào liên kết trong mail: ưu tiên {@code requested} (frontendBaseUrl trong body),
     * rồi header {@code Origin}; địa chỉ nào không thuộc danh sách được phép thì bỏ qua. Không có địa chỉ hợp lệ thì dùng
     * {@code FRONTEND_BASE_URL} (nếu có) hoặc {@link #LOCAL_DEFAULT}.
     */
    public static String resolveBase(String requested, String originHeader) {
        return resolveBase(requested, originHeader, EXTRA, CONFIGURED_DEFAULT);
    }

    static boolean isAllowedOrigin(String origin, Set<String> extra) {
        if (origin == null) return false;
        if (origin.startsWith("http://localhost:") || origin.equals("http://localhost")
                || origin.startsWith("http://127.0.0.1:") || origin.equals("http://127.0.0.1")
                || origin.startsWith("https://localhost:") || origin.equals("https://localhost")) {
            return normalize(origin) != null;
        }
        return extra.contains(origin);
    }

    static String resolveBase(String requested, String originHeader, Set<String> extra, String configuredDefault) {
        for (String candidate : new String[]{requested, originHeader}) {
            String base = normalize(candidate);
            if (base != null && isAllowedOrigin(originOf(base), extra)) return base;
        }
        String configured = normalize(configuredDefault);
        return configured != null ? configured : LOCAL_DEFAULT;
    }

    /**
     * Chuẩn hóa một địa chỉ gốc: chỉ http/https, có host, không có user@, query, fragment; đường dẫn (nếu có) chỉ gồm
     * chữ, số, "/", "-", "_", "."; bỏ "/" ở cuối. Sai dạng thì trả null.
     */
    static String normalize(String url) {
        if (url == null || url.isBlank()) return null;
        URI u;
        try {
            u = new URI(url.trim());
        } catch (URISyntaxException e) {
            return null;
        }
        String scheme = u.getScheme() == null ? null : u.getScheme().toLowerCase(Locale.ROOT);
        if (!"http".equals(scheme) && !"https".equals(scheme)) return null;
        if (u.getHost() == null || u.getRawUserInfo() != null || u.getRawQuery() != null || u.getRawFragment() != null) {
            return null;
        }
        String path = u.getRawPath() == null ? "" : u.getRawPath();
        if (!path.matches("[A-Za-z0-9/_.-]*") || path.contains("..") || path.contains("//")) return null;
        path = path.replaceAll("/+$", "");
        String host = u.getHost().toLowerCase(Locale.ROOT);
        return scheme + "://" + host + (u.getPort() == -1 ? "" : ":" + u.getPort()) + path;
    }

    private static String originOf(String base) {
        URI u = URI.create(base);
        return u.getScheme() + "://" + u.getHost() + (u.getPort() == -1 ? "" : ":" + u.getPort());
    }

    static Set<String> parseList(String value) {
        if (value == null || value.isBlank()) return Collections.emptySet();
        Set<String> set = new HashSet<>();
        Arrays.stream(value.split(",")).map(String::trim).map(s -> s.replaceAll("/+$", "").toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty()).forEach(set::add);
        return Collections.unmodifiableSet(set);
    }
}
