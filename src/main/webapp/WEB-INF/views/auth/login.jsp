<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%--
  ĐĂNG NHẬP BẰNG EMAIL + MẬT KHẨU
    GET/POST /login        -> LoginServlet       (mode = "customer")
    GET/POST /admin/login  -> AdminLoginServlet  (mode = "admin")
  Request attributes:
    authImage : String               - ảnh nửa trái
    mode      : "customer" | "admin"
    errors    : Map<String,String>   - (tùy chọn) lỗi theo ô: email, password; admin (tài khoản quản trị ở trang khách)
  Tham số URL: redirect (trang quay lại sau khi đăng nhập), email (điền sẵn)
  Form fields: email, password, redirect
--%>
<c:set var="isAdmin" value="${mode eq 'admin'}"/>
<t:layout title="${isAdmin ? 'Đăng nhập quản trị' : 'Đăng nhập'}" description="Đăng nhập tài khoản Saltair.">
  <jsp:attribute name="head"><link rel="stylesheet" href="${ctx}/assets/css/pages/account.css?v=4"></jsp:attribute>
  <jsp:body>
    <div class="auth">
      <div class="auth__media${empty authImage ? '' : ' auth__media--photo'}">
        <t:img src="${authImage}" alt="Saltair - đồ basic cho những ngày nắng" eager="true"/>
        <div class="auth__caption">
          <span class="t-label">Saltair</span>
          <p class="h-1">Đồ basic cho những ngày nắng.</p>
        </div>
      </div>

      <div class="auth__form">
        <div class="auth__box">
          <div class="auth__intro acc-enter">
            <c:choose>
              <c:when test="${isAdmin}">
                <span class="t-label t-muted">Trang quản trị</span>
                <h1 class="h-1">Đăng nhập quản trị</h1>
                <p class="t-muted">Dùng email và mật khẩu của tài khoản quản trị.</p>
              </c:when>
              <c:otherwise>
                <span class="t-label t-muted">Tài khoản</span>
                <h1 class="h-1">Đăng nhập</h1>
                <p class="t-muted">Chưa có tài khoản? <a class="link-underline" href="${ctx}/register${empty param.redirect ? '' : '?redirect='}${fn:escapeXml(param.redirect)}">Đăng ký</a></p>
              </c:otherwise>
            </c:choose>
          </div>

          <div class="acc-enter" style="--d:1">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>
            <form class="auth-form" method="post" action="${ctx}${isAdmin ? '/admin/login' : '/login'}">
              <input type="hidden" name="redirect" value="${fn:escapeXml(param.redirect)}">

              <div class="field">
                <label class="field__label" for="login-email">Email</label>
                <input class="input${not empty errors.email or not empty errors.admin ? ' is-invalid' : ''}" id="login-email" type="email" name="email"
                       value="${fn:escapeXml(param.email)}" placeholder="ban@email.com" autocomplete="username" maxlength="150" required autofocus>
                <c:if test="${not empty errors.email}"><span class="field__error"><c:out value="${errors.email}"/></span></c:if>
                <c:if test="${not empty errors.admin}">
                  <span class="field__error"><c:out value="${errors.admin}"/> <a class="link-underline" href="${ctx}/admin/login">Tới trang đăng nhập quản trị</a></span>
                </c:if>
              </div>

              <div class="field">
                <label class="field__label" for="login-password">Mật khẩu</label>
                <input class="input${not empty errors.password ? ' is-invalid' : ''}" id="login-password" type="password" name="password"
                       autocomplete="current-password" maxlength="64" required>
                <c:if test="${not empty errors.password}"><span class="field__error"><c:out value="${errors.password}"/></span></c:if>
              </div>

              <button class="btn btn--primary btn--block" type="submit">Đăng nhập</button>
            </form>
          </div>
        </div>
      </div>
    </div>
  </jsp:body>
</t:layout>
