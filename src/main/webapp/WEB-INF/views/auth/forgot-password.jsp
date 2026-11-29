<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%--
  QUÊN MẬT KHẨU, BƯỚC 1: nhập email để nhận link đặt lại mật khẩu
    GET/POST /forgot-password -> ForgotPasswordServlet
  Request attributes:
    errors : Map<String,String> - (tùy chọn) lỗi ô email
    sent   : Boolean            - (tùy chọn) true sau khi gửi yêu cầu
  Form fields: email
--%>
<t:layout title="Quên mật khẩu" description="Đặt lại mật khẩu tài khoản Saltair.">
  <jsp:attribute name="head"><link rel="stylesheet" href="${ctx}/assets/css/pages/account.css?v=5"></jsp:attribute>
  <jsp:body>
    <div class="auth">
      <div class="auth__form">
        <div class="auth__box">
          <div class="auth__intro acc-enter">
            <span class="t-label t-muted">Tài khoản</span>
            <h1 class="h-1">Quên mật khẩu</h1>
            <p class="t-muted">Nhập email đã đăng ký, Saltair sẽ gửi link đặt lại mật khẩu. <a class="link-underline" href="${ctx}/login">Quay lại đăng nhập</a></p>
          </div>

          <div class="acc-enter" style="--d:1">
            <c:choose>
              <c:when test="${sent}">
                <p class="t-muted">Nếu email đã đăng ký, bạn sẽ nhận được mail có link đặt lại mật khẩu trong vài phút. Link có hiệu lực trong 30 phút. Chưa thấy mail? Hãy kiểm tra mục Spam.</p>
              </c:when>
              <c:otherwise>
                <form class="auth-form" method="post" action="${ctx}/forgot-password">
                  <div class="field">
                    <label class="field__label" for="fp-email">Email</label>
                    <input class="input${not empty errors.email ? ' is-invalid' : ''}" id="fp-email" type="email" name="email"
                           value="${fn:escapeXml(param.email)}" placeholder="ban@email.com" autocomplete="username" maxlength="150" required autofocus>
                    <c:if test="${not empty errors.email}"><span class="field__error"><c:out value="${errors.email}"/></span></c:if>
                  </div>
                  <button class="btn btn--primary btn--block" type="submit">Gửi link đặt lại</button>
                </form>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>
    </div>
  </jsp:body>
</t:layout>
