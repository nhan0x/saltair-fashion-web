package com.fashionweb.api.common;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Cache bộ nhớ đơn giản có hạn sử dụng (TTL) cho dữ liệu công khai ít đổi (danh sách sản phẩm, trang chủ).
 * Chỉ dùng cho dữ liệu KHÔNG phụ thuộc người dùng; dữ liệu theo tài khoản (giỏ hàng, đơn hàng) không được đưa vào đây.
 */
public final class TtlCache {

    private static final int MAX_ENTRIES = 300;

    private record Entry(Object value, long expiresAt) {}

    private final ConcurrentHashMap<String, Entry> map = new ConcurrentHashMap<>();
    private final long ttlMillis;

    public TtlCache(long ttlSeconds) {
        this.ttlMillis = ttlSeconds * 1000L;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, Supplier<T> loader) {
        long now = System.currentTimeMillis();
        Entry e = map.get(key);
        if (e != null && e.expiresAt > now) {
            return (T) e.value;
        }
        T value = loader.get();
        if (map.size() >= MAX_ENTRIES) {
            map.entrySet().removeIf(en -> en.getValue().expiresAt <= now);
            if (map.size() >= MAX_ENTRIES) {
                map.clear();
            }
        }
        map.put(key, new Entry(value, now + ttlMillis));
        return value;
    }

    /** Xóa toàn bộ cache, gọi khi admin vừa đổi dữ liệu để khách thấy ngay. */
    public void clear() {
        map.clear();
    }
}
