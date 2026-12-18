package com.fashionweb.api.common;

import com.fashionweb.model.common.Product;

import java.util.List;

/**
 * Cache dùng chung cho dữ liệu công khai (danh sách sản phẩm, trang chủ). TTL ngắn để dữ liệu luôn gần thời gian thực,
 * và {@link CacheInvalidationFilter} xóa cache ngay khi admin hoặc đặt hàng làm thay đổi dữ liệu.
 */
public final class PublicCache {

    /** Thời gian giữ cache (giây), dùng chung cho cache bộ nhớ và header CDN. */
    public static final int TTL_SECONDS = 30;

    public static final TtlCache CATALOG = new TtlCache(TTL_SECONDS);

    private PublicCache() {}

    /**
     * Bỏ mô tả dài khỏi sản phẩm trong danh sách: thẻ sản phẩm không hiển thị mô tả, chỉ trang chi tiết cần
     * (và trang chi tiết lấy từ API riêng). Mô tả chiếm khoảng 80% dung lượng JSON của danh sách.
     */
    public static void slim(List<Product> products) {
        if (products == null) return;
        for (Product p : products) {
            p.setDescription(null);
        }
    }
}
