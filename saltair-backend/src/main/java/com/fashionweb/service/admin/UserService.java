package com.fashionweb.service.admin;

import com.fashionweb.service.common.UserDAO;
import com.fashionweb.model.common.Role;
import com.fashionweb.model.common.User;
import com.fashionweb.model.common.Page;

/**
 * Xem và tìm kiếm người dùng cho Admin.
 *
 * <p>Luồng gọi: Servlet -> Service -> DAO -> MySQL.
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
