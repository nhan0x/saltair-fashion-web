package com.fashionweb.service.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test kiểm tra chữ ký file ảnh: chỉ nhận file đúng định dạng thật, không tin Content-Type do trình duyệt khai. */
class ImageUploadUtilTest {

    private static boolean check(byte[] head, String ext) throws IOException {
        return ImageUploadUtil.hasImageSignature(new ByteArrayInputStream(head), ext);
    }

    private static byte[] bytes(int... values) {
        byte[] b = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            b[i] = (byte) values[i];
        }
        return b;
    }

    @Test
    @DisplayName("JPEG bắt đầu bằng FF D8 FF")
    void jpeg() throws IOException {
        assertTrue(check(bytes(0xFF, 0xD8, 0xFF, 0xE0, 0, 0x10), ".jpg"));
    }

    @Test
    @DisplayName("PNG bắt đầu bằng 89 'PNG'")
    void png() throws IOException {
        assertTrue(check(bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A), ".png"));
    }

    @Test
    @DisplayName("WebP có dạng RIFF....WEBP")
    void webp() throws IOException {
        assertTrue(check("RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.ISO_8859_1), ".webp"));
    }

    @Test
    @DisplayName("File văn bản khai là ảnh JPG bị từ chối")
    void textPretendingToBeImage() throws IOException {
        assertFalse(check("<?php echo 1; ?>".getBytes(StandardCharsets.UTF_8), ".jpg"));
    }

    @Test
    @DisplayName("Ảnh PNG thật nhưng khai là JPG bị từ chối (đuôi phải khớp nội dung)")
    void mismatchedType() throws IOException {
        assertFalse(check(bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A), ".jpg"));
    }

    @Test
    @DisplayName("File rỗng hoặc quá ngắn bị từ chối")
    void tooShort() throws IOException {
        assertFalse(check(new byte[0], ".png"));
        assertFalse(check(bytes(0xFF, 0xD8), ".jpg"));
    }
}
