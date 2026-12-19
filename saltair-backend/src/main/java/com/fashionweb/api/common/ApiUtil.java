package com.fashionweb.api.common;

import com.fashionweb.model.common.AppConstant;
import com.fashionweb.model.common.Role;
import com.fashionweb.model.common.User;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.service.customer.CartService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TimeZone;

/**
 * Tiện ích JSON, Session và xử lý lỗi dùng chung cho toàn bộ REST API Servlet.
 */
public final class ApiUtil {

    public static final ObjectMapper JSON = createMapper();

    private ApiUtil() {}

    private static ObjectMapper createMapper() {
        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());
        om.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        df.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        om.setDateFormat(df);
        return om;
    }

    public static void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json; charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        JSON.writeValue(resp.getOutputStream(), body);
    }

    public static void ok(HttpServletResponse resp, Object body) throws IOException {
        writeJson(resp, HttpServletResponse.SC_OK, body);
    }

    /**
     * Như {@link #ok} nhưng cho phép CDN (Netlify) và trình duyệt cache {@code seconds} giây, rồi tiếp tục phục vụ bản cũ
     * trong lúc tải bản mới ngầm (stale-while-revalidate). CHỈ dùng cho dữ liệu công khai, không phụ thuộc người dùng.
     */
    public static void okPublicCached(HttpServletResponse resp, Object body, int seconds) throws IOException {
        // Header phải đặt TRƯỚC khi ghi body: body lớn hơn buffer sẽ commit response và header đặt sau bị bỏ qua.
        String policy = "public, max-age=0, s-maxage=" + seconds + ", stale-while-revalidate=" + (seconds * 2);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json; charset=UTF-8");
        resp.setHeader("Cache-Control", policy);
        resp.setHeader("Netlify-CDN-Cache-Control", policy);
        JSON.writeValue(resp.getOutputStream(), body);
    }

    public static void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("error", message);
        writeJson(resp, status, err);
    }

    public static void writeValidation(HttpServletResponse resp, ValidationException e) throws IOException {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("error", e.getMessage());
        if (e.getErrors() != null && !e.getErrors().isEmpty()) {
            err.put("errors", e.getErrors());
        }
        writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, err);
    }

    public static JsonNode readJson(HttpServletRequest req) throws IOException {
        try (InputStream in = req.getInputStream()) {
            byte[] bytes = in.readAllBytes();
            if (bytes.length == 0) {
                return JSON.createObjectNode();
            }
            return parseJson(new String(bytes, StandardCharsets.UTF_8));
        }
    }

    /** Đọc chuỗi JSON khách gửi lên; sai cú pháp thì ném ValidationException (ErrorMappingFilter trả 400). */
    public static JsonNode parseJson(String text) {
        try {
            return JSON.readTree(text);
        } catch (JsonProcessingException e) {
            throw new ValidationException(null, "Dữ liệu gửi lên không đúng định dạng.");
        }
    }

    public static String str(JsonNode node, String field) {
        if (node == null || !node.has(field) || node.get(field).isNull()) return null;
        return node.get(field).asText();
    }

    public static int intVal(JsonNode node, String field, int def) {
        if (node == null || !node.has(field) || node.get(field).isNull()) return def;
        return node.get(field).asInt(def);
    }

    public static long longVal(JsonNode node, String field, long def) {
        if (node == null || !node.has(field) || node.get(field).isNull()) return def;
        return node.get(field).asLong(def);
    }

    public static boolean boolVal(JsonNode node, String field, boolean def) {
        if (node == null || !node.has(field) || node.get(field).isNull()) return def;
        return node.get(field).asBoolean(def);
    }

    public static int parseInt(String s, int def) {
        if (s == null || s.isBlank()) return def;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return def; }
    }

    public static Long parseLongObj(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    public static Integer parseIntObj(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    public static User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(AppConstant.SESSION_USER);
    }

    @SuppressWarnings("unchecked")
    public static Map<Integer, Integer> guestCart(HttpServletRequest req, boolean create) {
        HttpSession session = req.getSession(create);
        if (session == null) return null;
        Map<Integer, Integer> map = (Map<Integer, Integer>) session.getAttribute(AppConstant.SESSION_GUEST_CART);
        if (map == null && create) {
            map = new LinkedHashMap<>();
            session.setAttribute(AppConstant.SESSION_GUEST_CART, map);
        }
        return map;
    }

    public static int cartCount(HttpServletRequest req, CartService cartService) {
        User u = currentUser(req);
        if (u != null) {
            if (u.getRole() == Role.ADMIN) return 0;
            return cartService.countItems(u.getId());
        }
        Map<Integer, Integer> guest = guestCart(req, false);
        // Đếm số dòng như giỏ của khách đã đăng nhập, để số trên biểu tượng giỏ không đổi giữa các trang
        return guest == null ? 0 : guest.size();
    }

    public static String pathSegment(HttpServletRequest req) {
        String pi = req.getPathInfo();
        if (pi == null || pi.equals("/") || pi.isBlank()) return "";
        return pi.startsWith("/") ? pi.substring(1) : pi;
    }

    public static String clientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        return req.getRemoteAddr();
    }
}
