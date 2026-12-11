package com.fashionweb.service.customer;

import com.fashionweb.model.common.Banner;
import com.fashionweb.service.common.BannerDAO;

import java.util.List;

/**
 * Banner trang chủ phía khách hàng (chỉ hiện banner đang bật, theo thứ tự sortOrder).
 *
 * <p>Luồng gọi: HomeServlet -> BannerService -> BannerDAO -> MySQL.
 */
public class BannerService {

    private final BannerDAO bannerDAO = new BannerDAO();

    /**
     * Banner đang bật, theo sortOrder (trang chủ).
     */
    public List<Banner> findActive() {
        return bannerDAO.findAll(true);
    }
}
