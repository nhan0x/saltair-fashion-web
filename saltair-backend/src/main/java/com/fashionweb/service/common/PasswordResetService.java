package com.fashionweb.service.common;

import com.fashionweb.model.common.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Quên mật khẩu: gửi link đặt lại mật khẩu qua email, link dùng được một lần và hết hạn sau {@link #TOKEN_MINUTES} phút.
 *
 * <p>Token ngẫu nhiên 32 byte, chỉ lưu SHA-256 của token (cột users.reset_token_hash), nên lộ CSDL cũng không dùng được
 * link. Yêu cầu với email không tồn tại vẫn không báo lỗi, để không lộ email nào đã có tài khoản.
 * <p>auth.devCode bật thì không gửi mail mà ghi nội dung mail (có link) vào log Tomcat (chỉ dùng khi thử trên máy).
 */
public class PasswordResetService {

    public static final int TOKEN_MINUTES = 30;

    /** Trang đặt mật khẩu của giao diện (saltair-frontend/auth/reset-password.html), tính từ địa chỉ gốc của giao diện. */
    public static final String RESET_PAGE = "/auth/reset-password.html";

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthService authService = new AuthService();
    private final UserDAO userDAO = new UserDAO();
    private final PasswordResetDAO resetDAO = new PasswordResetDAO();

    /**
     * Tạo token và gửi link {@code baseUrl}/auth/reset-password.html?token=... cho email. Sai định dạng email thì ném
     * ValidationException field "email". Email không có tài khoản thì không làm gì và không báo lỗi.
     */
    public void requestReset(String email, String baseUrl) {
        String e = authService.normalizeEmail(email);
        User user = userDAO.findByEmail(e);
        if (user == null) {
            return;
        }
        sendLink(user, baseUrl, false);
    }

    /**
     * Đăng ký: gửi link đặt mật khẩu lần đầu tới email của tài khoản vừa đăng ký (hoặc tài khoản khách vãng lai).
     * Dùng chung token và trang auth/reset-password.html với Quên mật khẩu.
     */
    public void sendSetPasswordLink(User user, String baseUrl) {
        sendLink(user, baseUrl, true);
    }

    /**
     * Tạo token mới (vô hiệu token cũ của user) rồi gửi mail chứa link. Dùng chung cho Quên mật khẩu và Đăng ký;
     * newAccount chỉ đổi tiêu đề và lời dẫn trong mail.
     */
    private void sendLink(User user, String baseUrl, boolean newAccount) {
        String e = user.getEmail();
        String token = newToken();
        resetDAO.invalidateAllForUser(user.getId());
        resetDAO.insert(user.getId(), hash(token), TOKEN_MINUTES);

        String link = baseUrl + RESET_PAGE + "?token=" + token;
        String validity = " (có hiệu lực trong " + TOKEN_MINUTES + " phút, chỉ dùng được một lần):\n\n";
        String subject;
        String body;
        if (newAccount) {
            subject = "Hoàn tất đăng ký Saltair";
            body = "Chào " + user.getFullName() + ",\n\n"
                    + "Email này vừa được dùng để đăng ký tài khoản Saltair.\n"
                    + "Bấm link sau để tự đặt mật khẩu và hoàn tất đăng ký" + validity
                    + link + "\n\n"
                    + "Sau khi đặt mật khẩu, bạn xem được cả các đơn đã đặt trước đây bằng email này.\n"
                    + "Nếu không phải bạn đăng ký, hãy bỏ qua mail này: không ai đăng nhập được khi chưa đặt mật khẩu.\n";
        } else {
            subject = "Đặt lại mật khẩu Saltair";
            body = "Chào " + user.getFullName() + ",\n\n"
                    + "Bạn (hoặc ai đó) vừa yêu cầu đặt lại mật khẩu tài khoản Saltair của bạn.\n"
                    + "Bấm link sau để đặt mật khẩu mới" + validity
                    + link + "\n\n"
                    + "Nếu không phải bạn yêu cầu, hãy bỏ qua mail này. Mật khẩu của bạn vẫn không thay đổi.\n";
        }
        MailUtil.sendAsync(e, subject, body);
    }

    /** true nếu token còn hiệu lực (chưa dùng, chưa hết hạn): trang auth/reset-password.html kiểm tra trước khi hiện form. */
    public boolean isValid(String token) {
        return token != null && !token.isBlank() && resetDAO.isValid(hash(token.trim()));
    }

    /**
     * Đặt mật khẩu mới bằng token. Mật khẩu sai quy tắc thì ném ValidationException theo ô (password, confirm) và token
     * chưa bị dùng. Token không hợp lệ thì ném ValidationException field "token".
     */
    public void resetPassword(String token, String password, String confirm) {
        Map<String, String> errors = new LinkedHashMap<>();
        AuthService.checkNewPassword(password, confirm, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        if (token == null || token.isBlank()) {
            throw new ValidationException("token", "Liên kết không hợp lệ hoặc đã hết hạn. Vui lòng yêu cầu link mới.");
        }
        int userId = resetDAO.consume(hash(token.trim()));
        if (userId < 0) {
            throw new ValidationException("token", "Liên kết không hợp lệ hoặc đã hết hạn. Vui lòng yêu cầu link mới.");
        }
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new ValidationException("token", "Tài khoản không thể đặt lại mật khẩu. Vui lòng liên hệ Saltair để được hỗ trợ.");
        }
        userDAO.updatePasswordHash(userId, PasswordUtil.hash(password));
        resetDAO.invalidateAllForUser(userId);
    }

    /** Token ngẫu nhiên 32 byte (SecureRandom) mã hóa Base64 an toàn cho URL, đoán thử là không khả thi. */
    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** SHA-256 dạng hex (64 ký tự, khớp cột CHAR(64)): chỉ lưu bản băm để lộ CSDL cũng không dùng được link. */
    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
