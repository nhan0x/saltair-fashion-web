package com.fashionweb.service.common;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Gửi email qua SMTP: link đặt mật khẩu (đăng ký, quên mật khẩu), mail cảm ơn đặt hàng, mail báo Admin đăng nhập.
 * Đọc thông tin từ src/main/resources/mail.properties (sao chép từ mail.properties.example).
 *
 * Không có mail.properties thì ứng dụng vẫn chạy bình thường; chỉ khi gọi {@link #send} mới báo lỗi.
 * Bật auth.devCode=true để không gửi mail mà chỉ ghi vào log Tomcat.
 */
public final class MailUtil {

    private static final Logger LOG = Logger.getLogger(MailUtil.class.getName());
    private static final Properties PROPS = new Properties();

    static {
        // mail.properties (có trong git, không chứa mật khẩu) rồi mail.local.properties của riêng từng máy ghi đè lên:
        // file thứ hai nằm trong .gitignore nên điền tài khoản Gmail thật vào đó mà không sợ lộ mật khẩu lên GitHub.
        for (String name : new String[] {"mail.properties", "mail.local.properties"}) {
            try (InputStream in = MailUtil.class.getClassLoader().getResourceAsStream(name)) {
                if (in != null) {
                    PROPS.load(in);
                }
            } catch (IOException e) {
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    // Lớp tiện ích chỉ có hàm static, không tạo đối tượng.
    private MailUtil() {
    }

    /** true khi mail.properties có auth.devCode=true (mặc định false): chạy thử trên máy không cần tài khoản SMTP. */
    public static boolean isDevCode() {
        return Boolean.parseBoolean(PROPS.getProperty("auth.devCode", "false").trim());
    }

    /**
     * Gửi một email văn bản thuần (UTF-8, có dấu tiếng Việt).
     *
     * @throws MessagingException nếu SMTP từ chối hoặc không kết nối được
     * @throws IllegalStateException nếu chưa có mail.properties hoặc thiếu username/password
     */
    public static void send(String to, String subject, String body) throws MessagingException {
        String host = PROPS.getProperty("mail.host");
        String username = PROPS.getProperty("mail.username");
        String password = PROPS.getProperty("mail.password");
        if (host == null || username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Thiếu mail.properties: hãy sao chép mail.properties.example thành mail.properties và điền thông tin");
        }

        Properties smtp = new Properties();
        smtp.put("mail.smtp.host", host);
        smtp.put("mail.smtp.port", PROPS.getProperty("mail.port", "587"));
        smtp.put("mail.smtp.auth", "true");
        smtp.put("mail.smtp.starttls.enable", "true");
        smtp.put("mail.smtp.connectiontimeout", "10000");
        smtp.put("mail.smtp.timeout", "10000");

        Session session = Session.getInstance(smtp, new Authenticator() {
            // Jakarta Mail gọi hàm này khi SMTP yêu cầu đăng nhập
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        MimeMessage message = new MimeMessage(session);
        try {
            message.setFrom(new InternetAddress(username, PROPS.getProperty("mail.from.name", "Saltair"), "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            throw new MessagingException("Tên người gửi không hợp lệ", e);
        }
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
        message.setSubject(subject, "UTF-8");
        message.setText(body, "UTF-8");
        Transport.send(message);
    }

    /**
     * Gửi mail trong luồng nền, lỗi chỉ ghi log. Có hàm này vì SMTP chậm vài giây hoặc lỗi không được làm chậm hay làm
     * hỏng thao tác chính (đăng ký, đặt hàng, webhook payOS). auth.devCode bật thì ghi nội dung mail vào log thay vì gửi.
     */
    public static void sendAsync(String to, String subject, String body) {
        if (isDevCode()) {
            LOG.info("[DEV] Mail tới " + to + ": " + subject + "\n" + body);
            return;
        }
        Thread t = new Thread(() -> {
            try {
                send(to, subject, body);
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Không gửi được mail \"" + subject + "\" tới " + to, e);
            }
        }, "mail-sender");
        t.setDaemon(true); // không giữ Tomcat lại khi tắt chỉ vì một mail đang gửi dở
        t.start();
    }
}
