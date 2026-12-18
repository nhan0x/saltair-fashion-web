package com.fashionweb.service.common;

import com.fashionweb.model.common.Role;
import com.fashionweb.model.common.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Đăng ký, đăng nhập bằng email + mật khẩu, đổi mật khẩu.
 *
 * <p>Khách và Admin dùng chung một form /login; vai trò quyết định trang đến sau khi đăng nhập. Sai email hay sai
 * mật khẩu đều báo cùng một câu để không lộ email nào đã có tài khoản.
 * <p>Luồng gọi: Servlet -> Service -> DAO -> MySQL.
 */
public class AuthService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");

    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 64;

    private static final String MSG_WRONG = "Email hoặc mật khẩu không đúng.";
    // Hash giả để email không tồn tại vẫn tốn thời gian băm như email có thật (xem login)
    private static final String DUMMY_HASH = PasswordUtil.hash("saltair-dummy-password");

    private final UserDAO userDAO = new UserDAO();

    /** Kết quả kiểm tra quyền truy cập khu vực quản trị (ADMIN). */
    public enum AdminAccessStatus {
        ALLOWED,
        UNAUTHENTICATED,
        FORBIDDEN
    }

    /**
     * Chuẩn hóa email (trim, chữ thường) để "A@Gmail.com" và "a@gmail.com" là cùng một tài khoản. Dùng chung cho đăng
     * nhập, đăng ký, quên mật khẩu, đặt hàng. Sai định dạng thì ném ValidationException field "email".
     */
    public String normalizeEmail(String email) {
        String e = TextUtil.trim(email).toLowerCase(Locale.ROOT);
        if (e.isEmpty()) {
            throw new ValidationException("email", "Vui lòng nhập email.");
        }
        if (e.length() > 150 || !EMAIL.matcher(e).matches()) {
            throw new ValidationException("email", "Email không đúng định dạng.");
        }
        return e;
    }

    /**
     * Đăng nhập (khách hoặc Admin). Sai thì ném ValidationException: field "email" nếu sai định dạng,
     * field "password" nếu thiếu hoặc sai mật khẩu. Tài khoản chưa đặt mật khẩu (khách vãng lai) không đăng nhập được.
     */
    public User login(String email, String password) {
        String e = normalizeEmail(email);
        if (password == null || password.isEmpty()) {
            throw new ValidationException("password", "Vui lòng nhập mật khẩu.");
        }
        User u = userDAO.findByEmail(e);
        // Email không tồn tại vẫn băm thử một lần, để thời gian phản hồi giống nhau và không đoán được email nào có tài khoản
        String stored = u == null ? null : userDAO.findPasswordHash(u.getId());
        boolean ok = PasswordUtil.verify(password, stored == null ? DUMMY_HASH : stored) && stored != null;
        if (!ok) {
            throw new ValidationException("password", MSG_WRONG);
        }
        return u;
    }

    /**
     * Kiểm tra quyền truy cập khu vực quản trị dựa trên user trong phiên.
     */
    public AdminAccessStatus checkAdminAccess(User user) {
        if (user == null) {
            return AdminAccessStatus.UNAUTHENTICATED;
        }
        if (user.getRole() != Role.ADMIN) {
            return AdminAccessStatus.FORBIDDEN;
        }
        return AdminAccessStatus.ALLOWED;
    }

    /** Việc cần làm khi có người đăng ký bằng một email (xem {@link #decideRegister}). */
    public enum RegisterAction {
        /** Email chưa có tài khoản: tạo tài khoản có mật khẩu sau khi khách nhập đúng mã OTP. */
        CREATE_AND_SEND_LINK,
        /** Email là tài khoản khách vãng lai (chưa có mật khẩu): chỉ đặt mật khẩu sau khi đúng mã OTP, giữ nguyên thông tin cũ. */
        SEND_LINK,
        /** Email đã có tài khoản dùng được (có mật khẩu) hoặc là Admin. */
        ALREADY_REGISTERED
    }

    /**
     * Quyết định cho một lượt đăng ký (không truy cập database, để test riêng được).
     *
     * <p>BUG-S01: trước đây đăng ký bằng email của khách vãng lai thì đặt luôn mật khẩu cho tài khoản đó, nên ai biết email
     * cũng xem được đơn cũ (tên, số điện thoại, địa chỉ). Nay mật khẩu chỉ được đặt qua link gửi tới chính email đó.
     */
    static RegisterAction decideRegister(User existing, boolean hasPassword) {
        if (existing == null) {
            return RegisterAction.CREATE_AND_SEND_LINK;
        }
        if (existing.getRole() != Role.CUSTOMER || hasPassword) {
            return RegisterAction.ALREADY_REGISTERED;
        }
        return RegisterAction.SEND_LINK;
    }

    /** Thông tin đăng ký đã kiểm tra hợp lệ, chờ khách nhập đúng mã OTP rồi mới ghi vào database. */
    public record RegistrationDraft(String email, String fullName, String passwordHash) {
    }

    /**
     * Bước 1 của đăng ký: kiểm tra email, họ tên, mật khẩu (KHÔNG ghi database). Lỗi theo từng ô: email, fullName, password.
     *
     * <p>Tài khoản chỉ được tạo sau khi khách nhập đúng mã OTP gửi tới email ({@link #completeRegistration}), nên:
     * <ul>
     *   <li>đăng ký bằng email của khách vãng lai không chiếm được tài khoản đó (sửa BUG-S01);</li>
     *   <li>đăng ký bằng email của người khác không đi tiếp được vì không có mã.</li>
     * </ul>
     */
    public RegistrationDraft prepareRegistration(String email, String fullName, String password) {
        Map<String, String> errors = new LinkedHashMap<>();
        String e = null;
        try {
            e = normalizeEmail(email);
            User existing = userDAO.findByEmail(e);
            if (decideRegister(existing, existing != null && userDAO.findPasswordHash(existing.getId()) != null)
                    == RegisterAction.ALREADY_REGISTERED) {
                errors.put("email", "Email này đã có tài khoản. Hãy đăng nhập hoặc dùng \"Quên mật khẩu\".");
            }
        } catch (ValidationException ex) {
            errors.putAll(ex.getErrors());
        }
        String name = TextUtil.trim(fullName);
        if (name.isEmpty()) {
            errors.put("fullName", "Vui lòng nhập họ tên.");
        } else if (name.length() > 100) {
            errors.put("fullName", "Họ tên tối đa 100 ký tự.");
        }
        checkNewPassword(password, password, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return new RegistrationDraft(e, name, PasswordUtil.hash(password));
    }

    /**
     * Bước 2 của đăng ký, gọi sau khi mã OTP đúng: tạo tài khoản CUSTOMER có mật khẩu. Email là khách vãng lai (đã có đơn,
     * chưa có mật khẩu) thì giữ nguyên tài khoản, chỉ đặt mật khẩu để khách xem lại được đơn cũ. Email đã có tài khoản
     * dùng được (hoặc của Admin) thì ném ValidationException field "email".
     */
    public User completeRegistration(RegistrationDraft d) {
        User existing = userDAO.findByEmail(d.email());
        RegisterAction action = decideRegister(existing, existing != null && userDAO.findPasswordHash(existing.getId()) != null);
        if (action == RegisterAction.ALREADY_REGISTERED) {
            throw new ValidationException("email", "Email này đã có tài khoản. Hãy đăng nhập hoặc dùng \"Quên mật khẩu\".");
        }
        if (action == RegisterAction.SEND_LINK) {
            userDAO.updatePasswordHash(existing.getId(), d.passwordHash());
            return userDAO.findById(existing.getId());
        }
        User u = new User();
        u.setEmail(d.email());
        u.setFullName(d.fullName());
        u.setRole(Role.CUSTOMER);
        return userDAO.findById(userDAO.insert(u, d.passwordHash()));
    }

    /**
     * Đổi mật khẩu khi đã đăng nhập; phải nhập đúng mật khẩu hiện tại để người mượn máy đang mở sẵn phiên không đổi được.
     * Lỗi theo ô: currentPassword, newPassword, confirm.
     */
    public void changePassword(int userId, String current, String password, String confirm) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (!PasswordUtil.verify(current, userDAO.findPasswordHash(userId))) {
            errors.put("currentPassword", "Mật khẩu hiện tại không đúng.");
        }
        Map<String, String> pwErrors = new LinkedHashMap<>();
        checkNewPassword(password, confirm, pwErrors);
        if (pwErrors.containsKey("password")) {
            errors.put("newPassword", pwErrors.get("password"));
        }
        if (pwErrors.containsKey("confirm")) {
            errors.put("confirm", pwErrors.get("confirm"));
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        userDAO.updatePasswordHash(userId, PasswordUtil.hash(password));
    }

    /** Quy tắc mật khẩu mới (độ dài, nhập lại khớp), dùng chung cho đổi mật khẩu và đặt mật khẩu qua link. */
    static void checkNewPassword(String password, String confirm, Map<String, String> errors) {
        if (password == null || password.length() < PASSWORD_MIN) {
            errors.put("password", "Mật khẩu tối thiểu " + PASSWORD_MIN + " ký tự.");
        } else if (password.length() > PASSWORD_MAX) {
            errors.put("password", "Mật khẩu tối đa " + PASSWORD_MAX + " ký tự.");
        } else if (!password.equals(confirm)) {
            errors.put("confirm", "Mật khẩu nhập lại không khớp.");
        }
    }

    /**
     * Tài khoản khách hàng để gắn đơn của khách chưa đăng nhập: email đã có thì dùng tài khoản đó, chưa có thì tạo mới
     * (chưa có mật khẩu, không đăng nhập được). KHÔNG đăng nhập khách vào tài khoản này. Email sai hoặc thuộc Admin
     * thì ném ValidationException field "email".
     */
    public User findOrCreateCustomer(String email, String fullName, String phone) {
        String e = normalizeEmail(email);
        User u = userDAO.findByEmail(e);
        if (u == null) {
            u = new User();
            u.setEmail(e);
            u.setFullName(fullName);
            u.setPhone(phone);
            u.setRole(Role.CUSTOMER);
            u.setId(userDAO.insert(u, null));
            return u;
        }
        if (u.getRole() == Role.ADMIN) {
            throw new ValidationException("email", "Email này không dùng để đặt hàng được. Vui lòng dùng email khác.");
        }
        return u;
    }

    /**
     * Gửi mail báo có lượt đăng nhập trang quản trị, để Admin biết ngay nếu mật khẩu bị lộ (chạy nền, lỗi chỉ ghi log).
     */
    public void notifyAdminLogin(User admin, String ip, String userAgent) {
        String time = LocalDateTime.now().format(TIME);
        String body = "Tài khoản quản trị " + admin.getEmail() + " vừa đăng nhập Saltair.\n\n"
                + "Thời gian: " + time + "\n"
                + "Địa chỉ IP: " + ip + "\n"
                + "Trình duyệt: " + (userAgent == null ? "không rõ" : userAgent) + "\n\n"
                + "Nếu không phải bạn, hãy đổi mật khẩu ngay.\n";
        MailUtil.sendAsync(admin.getEmail(), "Đăng nhập trang quản trị Saltair lúc " + time, body);
    }
}
