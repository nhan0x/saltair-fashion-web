package com.fashionweb.service.auth;

import com.fashionweb.dao.auth.PasswordResetDAO;
import com.fashionweb.dao.auth.UserDAO;
import com.fashionweb.exception.ValidationException;
import com.fashionweb.model.User;
import com.fashionweb.util.MailUtil;
import com.fashionweb.util.PasswordUtil;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Quên mật khẩu: gửi link đặt lại mật khẩu qua email, link dùng được một lần và hết hạn sau {@link #TOKEN_MINUTES} phút.
 *
 * <p>Token ngẫu nhiên 32 byte, chỉ lưu SHA-256 của token trong bảng password_reset_tokens. Yêu cầu với email không tồn tại
 * (hoặc tài khoản bị khóa) vẫn không báo lỗi, để không lộ email nào đã có tài khoản.
 * <p>Auth.devCode bật thì không gửi mail mà ghi link vào log Tomcat (chỉ dùng khi thử trên máy).
 */
public class PasswordResetService {

    public static final int TOKEN_MINUTES = 30;

    private static final Logger LOG = Logger.getLogger(PasswordResetService.class.getName());
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthService authService = new AuthService();
    private final UserDAO userDAO = new UserDAO();
    private final PasswordResetDAO resetDAO = new PasswordResetDAO();

    /**
     * Tạo token và gửi link {@code baseUrl}/reset-password?token=... cho email. Sai định dạng email thì ném
     * ValidationException field "email". Email không có tài khoản thì không làm gì và không báo lỗi.
     */
    public void requestReset(String email, String baseUrl) {
        String e = authService.normalizeEmail(email);
        User user = userDAO.findByEmail(e);
        if (user == null || !user.isActive()) {
            return;
        }
        String token = newToken();
        resetDAO.invalidateAllForUser(user.getId());
        resetDAO.insert(user.getId(), hash(token), TOKEN_MINUTES);

        String link = baseUrl + "/reset-password?token=" + token;
        if (MailUtil.isDevCode()) {
            LOG.info("[DEV] Link đặt lại mật khẩu cho " + e + ": " + link);
            return;
        }
        String body = "Chào " + user.getFullName() + ",\n\n"
                + "Bạn (hoặc ai đó) vừa yêu cầu đặt lại mật khẩu tài khoản Saltair của bạn.\n"
                + "Bấm link sau để đặt mật khẩu mới (có hiệu lực trong " + TOKEN_MINUTES + " phút, chỉ dùng được một lần):\n\n"
                + link + "\n\n"
                + "Nếu không phải bạn yêu cầu, hãy bỏ qua mail này. Mật khẩu của bạn vẫn không thay đổi.\n";
        Thread t = new Thread(() -> {
            try {
                MailUtil.send(e, "Đặt lại mật khẩu Saltair", body);
            } catch (Exception ex) {
                LOG.log(Level.WARNING, "Không gửi được mail đặt lại mật khẩu", ex);
            }
        }, "password-reset-mail");
        t.setDaemon(true);
        t.start();
    }

    /** true nếu token còn hiệu lực (chưa dùng, chưa hết hạn). */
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
        if (user == null || !user.isActive()) {
            throw new ValidationException("token", "Tài khoản không thể đặt lại mật khẩu. Vui lòng liên hệ Saltair để được hỗ trợ.");
        }
        userDAO.updatePasswordHash(userId, PasswordUtil.hash(password));
        resetDAO.invalidateAllForUser(userId);
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** SHA-256 dạng hex (64 ký tự), khớp cột CHAR(64). */
    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
