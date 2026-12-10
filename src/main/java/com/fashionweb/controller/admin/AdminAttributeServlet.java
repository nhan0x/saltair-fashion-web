package com.fashionweb.controller.admin;

import com.fashionweb.controller.common.AdminFilter;
import com.fashionweb.controller.common.WebUtil;
import com.fashionweb.service.common.ValidationException;
import com.fashionweb.model.common.Color;
import com.fashionweb.model.common.Size;
import com.fashionweb.service.admin.AdminAttributeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * GET /admin/attributes : quản lý Màu và Size (hai thẻ cạnh nhau, thêm và sửa bằng hộp thoại).
 * JSP: /WEB-INF/views/admin/catalog/attributes.jsp
 * Thuộc tính: colors, sizes. Khi lưu lỗi: errors, openDialog ("color-dialog" hoặc "size-dialog").
 * AdminFilter bảo vệ /admin/*.
 * <p>POST action: saveColor (id, name, code, hexCode), deleteColor (id), saveSize (id, name, sortOrder), deleteSize (id).
 * Xóa là xóa mềm; màu hoặc size đang có trong biến thể của sản phẩm thì bị chặn (xem AdminAttributeService).
 */
@WebServlet("/admin/attributes")
public class AdminAttributeServlet extends HttpServlet {

    private final AdminAttributeService attributeService = new AdminAttributeService();

    /** Hiện hai bảng Màu và Size của Admin. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp);
    }

    /** Thêm, sửa, xóa mềm màu hoặc size theo tham số action; lỗi nhập liệu thì mở lại hộp thoại kèm lỗi. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        int id = WebUtil.parseInt(req.getParameter("id"), 0);
        try {
            switch (action == null ? "" : action) {
                case "saveColor" -> {
                    Color c = new Color();
                    c.setId(id);
                    c.setName(req.getParameter("name"));
                    c.setCode(req.getParameter("code"));
                    c.setHexCode(req.getParameter("hexCode"));
                    attributeService.saveColor(c);
                    WebUtil.flash(req, "Đã lưu màu \"" + c.getName() + "\".", "success");
                }
                case "deleteColor" -> {
                    attributeService.deleteColor(id);
                    WebUtil.flash(req, "Đã chuyển màu vào Thùng rác.", "success");
                }
                case "saveSize" -> {
                    Size s = new Size();
                    s.setId(id);
                    s.setName(req.getParameter("name"));
                    s.setSortOrder(WebUtil.parseInt(req.getParameter("sortOrder"), -1));
                    attributeService.saveSize(s);
                    WebUtil.flash(req, "Đã lưu size \"" + s.getName() + "\".", "success");
                }
                case "deleteSize" -> {
                    attributeService.deleteSize(id);
                    WebUtil.flash(req, "Đã chuyển size vào Thùng rác.", "success");
                }
                default -> {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }
            }
        } catch (ValidationException e) {
            if (action.startsWith("save")) {
                // Lỗi khi lưu: mở lại đúng hộp thoại kèm lỗi theo ô
                req.setAttribute("errors", e.getErrors());
                req.setAttribute("openDialog", "saveColor".equals(action) ? "color-dialog" : "size-dialog");
                show(req, resp);
                return;
            }
            WebUtil.flash(req, e.getMessage(), "error");
        }
        resp.sendRedirect(req.getContextPath() + "/admin/attributes");
    }

    /** Đọc danh sách màu, size rồi forward sang attributes.jsp; dùng chung cho GET và POST có lỗi. */
    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("colors", attributeService.findColors());
        req.setAttribute("sizes", attributeService.findSizes());
        req.getRequestDispatcher("/WEB-INF/views/admin/catalog/attributes.jsp").forward(req, resp);
    }

}
