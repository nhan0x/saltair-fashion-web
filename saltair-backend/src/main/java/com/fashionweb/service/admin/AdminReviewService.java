package com.fashionweb.service.admin;

import com.fashionweb.model.common.Page;
import com.fashionweb.model.common.Review;
import com.fashionweb.service.common.ReviewDAO;
import com.fashionweb.service.common.ValidationException;

/**
 * Quản lý bình luận / đánh giá phía Admin (lọc theo sản phẩm, ẩn hoặc hiện bình luận).
 *
 * <p>Luồng gọi: AdminReviewServlet -> AdminReviewService -> ReviewDAO -> MySQL.
 */
public class AdminReviewService {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    /**
     * Admin: lọc theo sản phẩm và ẩn hoặc hiện (status = visible | hidden).
     */
    public Page<Review> search(Integer productId, String status, int page, int pageSize) {
        Boolean hidden = "hidden".equals(status) ? Boolean.TRUE : "visible".equals(status) ? Boolean.FALSE : null;
        return reviewDAO.findPage(productId, hidden, page, pageSize);
    }

    /**
     * Admin: đảo hidden. Trả trạng thái mới (true = đang ẩn). Bình luận ẩn không hiện ở trang sản phẩm và không tính điểm.
     */
    public boolean toggleHidden(int id) {
        Boolean hidden = reviewDAO.findHidden(id);
        if (hidden == null) {
            throw new ValidationException(null, "Bình luận không tồn tại.");
        }
        reviewDAO.setHidden(id, !hidden);
        return !hidden;
    }
}
