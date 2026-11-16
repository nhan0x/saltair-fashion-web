/**
 * CHỨC NĂNG: Đăng nhập (email + mật khẩu), đăng ký, đăng xuất, đăng nhập trang quản trị.
 *
 * Servlet: LoginServlet (/login), RegisterServlet (/register), AdminLoginServlet (/admin/login), LogoutServlet.
 * Service: AuthService (đăng nhập, đăng ký, đổi mật khẩu). Mật khẩu băm bằng util/PasswordUtil.
 * Filter: AuthFilter (bắt buộc đăng nhập), AdminFilter (chỉ ADMIN vào /admin/*).
 * JSP: WEB-INF/views/auth/login.jsp, register.jsp.
 * Luồng: Servlet -> Service -> DAO -> MySQL.
 */
package com.fashionweb.controller.auth;
