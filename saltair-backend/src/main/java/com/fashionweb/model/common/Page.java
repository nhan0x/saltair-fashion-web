package com.fashionweb.model.common;

import java.util.List;

/**
 * Kết quả phân trang dùng chung cho mọi trang danh sách: DAO trả về, Servlet đưa vào JSP, thẻ pagination.tag vẽ thanh trang.
 * Bất biến (chỉ có getter) để JSP không sửa được dữ liệu.
 */
public class Page<T> {

    private final List<T> items;
    private final int page;
    private final int pageSize;
    private final long totalItems;

    /** Gói một trang dữ liệu cùng vị trí trang và tổng số dòng (DAO đã đếm COUNT(*) trước khi lấy trang). */
    public Page(List<T> items, int page, int pageSize, long totalItems) {
        this.items = items;
        this.page = page;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalItems() {
        return totalItems;
    }

    /**
     * Tổng số trang, làm tròn lên và tối thiểu 1 (danh sách trống vẫn có một trang trống).
     * pageSize không hợp lệ (&lt;= 0) cũng trả 1 thay vì chia cho 0.
     */
    public int getTotalPages() {
        if (pageSize <= 0) {
            return 1;
        }
        return (int) Math.max(1, (totalItems + pageSize - 1) / pageSize);
    }
}
