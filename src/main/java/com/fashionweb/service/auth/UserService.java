package com.fashionweb.service.auth;

import com.fashionweb.constant.Role;
import com.fashionweb.dao.auth.UserDAO;
import com.fashionweb.model.User;
import com.fashionweb.util.Page;

/**
 * Xem và tìm kiếm người dùng cho Admin.
 *
 * <p>Luồng gọi: Servlet -> Service -> DAO -> PostgreSQL.
 */
public class UserService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Tìm theo email hoặc tên, lọc role, mới tạo trước. Mỗi User có orderCount (view-only), không kèm mật khẩu băm.
     */
    public Page<User> search(String q, Role role, int page, int pageSize) {
        return userDAO.findPage(q, role, page, pageSize);
    }

}
