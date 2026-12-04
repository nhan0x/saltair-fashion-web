<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%--
  ĐẶT MẬT KHẨU bằng link trong mail: dùng cho Quên mật khẩu và cho tài khoản vừa đăng ký
    GET/POST /reset-password -> ResetPasswordServlet
  Request attributes:
    errors       : Map<String,String> - (tùy chọn) lỗi theo ô: password, confirm, token
    token        : String             - token trên link
    invalidToken : Boolean            - true khi link hết hạn, đã dùng hoặc sai
  Form fields: token, password, confirm
  app.js: data-pw-toggle (nút hiện/ẩn mật khẩu)
--%>
<t:layout title="Đặt mật khẩu" description="Đặt mật khẩu cho tài khoản Saltair.">
  <jsp:attribute name="head"><link rel="stylesheet" href="${ctx}/assets/css/pages/account.css?v=5"></jsp:attribute>
  <jsp:body>
    <div class="auth">
      <div class="auth__form">
        <div class="auth__box">
          <div class="auth__intro acc-enter">
            <span class="t-label t-muted">Tài khoản</span>
            <h1 class="h-1">Đặt mật khẩu</h1>
          </div>

          <div class="acc-enter" style="--d:1">
            <c:choose>
              <c:when test="${invalidToken}">
                <c:if test="${not empty errors.token}"><p class="field__error"><c:out value="${errors.token}"/></p></c:if>
                <c:if test="${empty errors.token}"><p class="t-muted">Liên kết không hợp lệ hoặc đã hết hạn.</p></c:if>
                <p class="t-muted"><a class="link-underline" href="${ctx}/forgot-password">Yêu cầu link mới</a></p>
              </c:when>
              <c:otherwise>
                <form class="auth-form" method="post" action="${ctx}/reset-password">
                  <input type="hidden" name="token" value="${fn:escapeXml(token)}">

                  <div class="field">
                    <label class="field__label" for="rp-password">Mật khẩu mới</label>
                    <div class="input-group">
                      <input class="input${not empty errors.password ? ' is-invalid' : ''}" id="rp-password" type="password" name="password"
                             autocomplete="new-password" minlength="8" maxlength="64" required autofocus>
                      <button type="button" class="icon-btn input-group__btn" data-pw-toggle aria-label="Hiện mật khẩu" aria-pressed="false"><t:icon name="eye"/></button>
                    </div>
                    <c:choose>
                      <c:when test="${not empty errors.password}"><span class="field__error"><c:out value="${errors.password}"/></span></c:when>
                      <c:otherwise><span class="field__hint">Tối thiểu 8 ký tự.</span></c:otherwise>
                    </c:choose>
                  </div>

                  <div class="field">
                    <label class="field__label" for="rp-confirm">Nhập lại mật khẩu mới</label>
                    <div class="input-group">
                      <input class="input${not empty errors.confirm ? ' is-invalid' : ''}" id="rp-confirm" type="password" name="confirm"
                             autocomplete="new-password" minlength="8" maxlength="64" required>
                      <button type="button" class="icon-btn input-group__btn" data-pw-toggle aria-label="Hiện mật khẩu" aria-pressed="false"><t:icon name="eye"/></button>
                    </div>
                    <c:if test="${not empty errors.confirm}"><span class="field__error"><c:out value="${errors.confirm}"/></span></c:if>
                  </div>

                  <button class="btn btn--primary btn--block" type="submit">Đặt mật khẩu mới</button>
                </form>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>
    </div>
  </jsp:body>
</t:layout>
