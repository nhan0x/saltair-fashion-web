package com.fashionweb.service.order;

import com.fashionweb.dao.order.OrderDetailDAO;
import com.fashionweb.dao.order.ReviewDAO;
import com.fashionweb.dto.RatingSummary;
import com.fashionweb.exception.DataAccessException;
import com.fashionweb.exception.ValidationException;
import com.fashionweb.model.Review;
import com.fashionweb.util.DBContext;
import com.fashionweb.util.Page;
import com.fashionweb.util.TextUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Đánh giá sản phẩm và quản lý bình luận.
 *
 * <p>Chỉ khách đã mua (có đơn Hoàn thành chứa sản phẩm) mới đánh giá được; mỗi khách một đánh giá cho mỗi sản phẩm.
 * Bình luận bị Admin ẩn không hiện ở trang sản phẩm và không tính vào điểm trung bình.
 * <p>Luồng gọi: Servlet -> Service -> DAO -> PostgreSQL.
 */
public class ReviewService {

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final OrderDetailDAO orderDetailDAO = new OrderDetailDAO();

    /**
     * Được viết (hoặc sửa) đánh giá khi có đơn COMPLETED của chính mình chứa sản phẩm.
     * Đã đánh giá rồi thì form dùng để sửa (xem findMine).
     */
    public boolean canReview(int userId, int productId) {
        return orderDetailDAO.hasPurchased(userId, productId);
    }

    /**
     * Đánh giá của chính user cho sản phẩm (kể cả đang bị ẩn), null nếu chưa có.
     */
    public Review findMine(int userId, int productId) {
        return reviewDAO.findByUserAndProduct(userId, productId);
    }

    /**
     * Thêm hoặc sửa đánh giá của chính user (UNIQUE user_id, product_id): đã có thì sửa, chưa có thì thêm.
     * rating 1 đến 5, nhận xét 10 đến 1000 ký tự. Trả true nếu là sửa.
     */
    public boolean save(Review r) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (r.getRating() < 1 || r.getRating() > 5) {
            errors.put("rating", "Hãy chọn từ 1 đến 5 sao.");
        }
        String comment = TextUtil.trim(r.getComment());
        if (comment.length() < 10 || comment.length() > 1000) {
            errors.put("comment", "Nhận xét cần từ 10 đến 1000 ký tự.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        if (!canReview(r.getUserId(), r.getProductId())) {
            throw new ValidationException(null, "Bạn chỉ đánh giá được sản phẩm nằm trong đơn đã hoàn thành của mình.");
        }
        r.setComment(comment);
        if (reviewDAO.findByUserAndProduct(r.getUserId(), r.getProductId()) != null) {
            reviewDAO.update(r);
            return true;
        }
        try {
            reviewDAO.insert(r);
            return false;
        } catch (DataAccessException e) {
            // Hai lần gửi cùng lúc: lần sau vướng UNIQUE (user_id, product_id) thì chuyển sang sửa
            if (DBContext.isUniqueViolation(e)) {
                reviewDAO.update(r);
                return true;
            }
            throw e;
        }
    }

    /**
     * Khách xóa đánh giá của mình. DAO xóa theo cả user_id nên không xóa được đánh giá của người khác.
     */
    public void delete(int userId, int productId) {
        reviewDAO.delete(userId, productId);
    }

    /**
     * Đánh giá chưa bị ẩn, kèm userName, mới nhất trước.
     */
    public List<Review> listVisibleByProduct(int productId) {
        return reviewDAO.findVisibleByProduct(productId);
    }

    /**
     * Thống kê sao cho khối đánh giá ở trang chi tiết (số lượt mỗi mức sao, tổng, điểm trung bình). Tính ở Service từ
     * danh sách Servlet đã đọc, để Servlet không tự tính nghiệp vụ và không phải đọc DB lần hai.
     */
    public static RatingSummary summarize(List<Review> visibleReviews) {
        int[] breakdown = new int[6];
        int sum = 0;
        for (Review r : visibleReviews) {
            int star = Math.min(5, Math.max(1, r.getRating()));
            breakdown[star]++;
            sum += star;
        }
        int total = visibleReviews.size();
        double average = total == 0 ? 0 : Math.round(sum * 10.0 / total) / 10.0;
        return new RatingSummary(breakdown, total, average);
    }

    /**
     * n đánh giá mới nhất cho trang chủ.
     */
    public List<Review> latestVisible(int n) {
        return reviewDAO.findLatestVisible(n);
    }

    /**
     * {số đánh giá chưa ẩn, điểm trung bình làm tròn 1 chữ số} trên toàn cửa hàng.
     */
    public double[] overallStats() {
        double[] s = reviewDAO.visibleStats();
        return new double[]{s[0], Math.round(s[1] * 10) / 10.0};
    }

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
