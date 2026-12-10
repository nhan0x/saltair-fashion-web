package com.fashionweb.service.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test băm và kiểm tra mật khẩu (PBKDF2-HMAC-SHA256, 600.000 vòng, salt ngẫu nhiên). */
class PasswordUtilTest {

    /** Chuỗi băm của admin@saltair.vn trong dữ liệu mẫu V2__du_lieu_mau.sql, mật khẩu Admin@123. */
    private static final String SEED_ADMIN_HASH =
            "pbkdf2_sha256$600000$Dz71phgT78RxebdMVnPhSg==$mjC7HZIMgD8ZiSW7gH21XsS2uzKcQj2S+CBCgl/0DgM=";

    @Test
    @DisplayName("Băm xong kiểm tra lại đúng mật khẩu thì khớp, sai mật khẩu thì không")
    void hashThenVerify() {
        String stored = PasswordUtil.hash("MatKhau@2026");
        assertTrue(PasswordUtil.verify("MatKhau@2026", stored));
        assertFalse(PasswordUtil.verify("matkhau@2026", stored));
        assertFalse(PasswordUtil.verify("", stored));
    }

    @Test
    @DisplayName("Chuỗi băm có dạng pbkdf2_sha256$600000$salt$key, không chứa mật khẩu gốc")
    void storedFormat() {
        String stored = PasswordUtil.hash("MatKhau@2026");
        assertTrue(stored.startsWith("pbkdf2_sha256$600000$"), stored);
        assertFalse(stored.contains("MatKhau@2026"));
    }

    @Test
    @DisplayName("Cùng một mật khẩu băm hai lần ra hai chuỗi khác nhau (salt ngẫu nhiên)")
    void saltMakesHashesDifferent() {
        assertNotEquals(PasswordUtil.hash("Khach@123"), PasswordUtil.hash("Khach@123"));
    }

    @Test
    @DisplayName("Tài khoản mẫu admin@saltair.vn đăng nhập được bằng Admin@123")
    void seedAdminPassword() {
        assertTrue(PasswordUtil.verify("Admin@123", SEED_ADMIN_HASH));
        assertFalse(PasswordUtil.verify("admin@123", SEED_ADMIN_HASH));
    }

    @ParameterizedTest(name = "Chuỗi lưu \"{0}\" -> không khớp, không ném lỗi")
    @NullAndEmptySource
    @ValueSource(strings = {
            "abc",
            "md5$600000$salt$key",
            "pbkdf2_sha256$600000$chỉ-có-3-phần",
            "pbkdf2_sha256$khong-phai-so$Dz71phgT78RxebdMVnPhSg==$mjC7HZIMgD8ZiSW7gH21XsS2uzKcQj2S+CBCgl/0DgM=",
            "pbkdf2_sha256$600000$@@khong-phai-base64@@$mjC7HZIMgD8ZiSW7gH21XsS2uzKcQj2S+CBCgl/0DgM=",
    })
    void malformedStoredHashIsFalse(String stored) {
        assertFalse(PasswordUtil.verify("Admin@123", stored));
    }

    @Test
    @DisplayName("Mật khẩu null thì không khớp")
    void nullPassword() {
        assertFalse(PasswordUtil.verify(null, SEED_ADMIN_HASH));
    }
}
