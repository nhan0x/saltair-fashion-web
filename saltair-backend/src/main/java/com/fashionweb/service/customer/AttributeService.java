package com.fashionweb.service.customer;

import com.fashionweb.model.common.Color;
import com.fashionweb.model.common.Size;
import com.fashionweb.service.common.ColorDAO;
import com.fashionweb.service.common.SizeDAO;

import java.util.List;

/**
 * Màu và size phía khách hàng (bộ lọc ở trang /products).
 *
 * <p>Luồng gọi: ProductListServlet -> AttributeService -> ColorDAO / SizeDAO -> MySQL.
 */
public class AttributeService {

    private final ColorDAO colorDAO = new ColorDAO();
    private final SizeDAO sizeDAO = new SizeDAO();

    /**
     * Màu chưa xóa mềm, cho bộ lọc màu ở trang /products.
     */
    public List<Color> findColors() {
        return colorDAO.findAll();
    }

    /**
     * Size chưa xóa mềm, sắp theo sortOrder (S, M, L, XL thay vì theo chữ cái).
     */
    public List<Size> findSizes() {
        return sizeDAO.findAll();
    }
}
