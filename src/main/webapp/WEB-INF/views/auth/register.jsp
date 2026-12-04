<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%--
  ĐĂNG KÝ TÀI KHOẢN KHÁCH
    GET/POST /register -> RegisterServlet
  Đăng ký chỉ cần họ tên và email. Hệ thống gửi link tới email để khách tự đặt mật khẩu (/reset-password), nên chỉ chủ
  hộp thư mới dùng được tài khoản (sửa BUG-S01).
  Request attributes:
    errors    : Map<String,String>   - (tùy chọn) lỗi theo ô: email, fullName
    sent      : Boolean              - (tùy chọn) true khi đã gửi link đặt mật khẩu
    sentEmail : String               - email đã gửi link
  Form fields: email, fullName
--%>
<t:layout title="Đăng ký" description="Tạo tài khoản Saltair.">
  <jsp:attribute name="head"><link rel="stylesheet" href="${ctx}/assets/css/pages/account.css?v=5"></jsp:attribute>
  <jsp:body>
    <div class="auth">
      <div class="auth__form">
        <div class="auth__box">
          <div class="auth__intro acc-enter">
            <span class="t-label t-muted">Tài khoản</span>
            <h1 class="h-1">Tạo tài khoản</h1>
            <p class="t-muted">Đã có tài khoản? <a class="link-underline" href="${ctx}/login">Đăng nhập</a></p>
          </div>

          <div class="acc-enter" style="--d:1">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>
            <c:choose>
              <c:when test="${sent}">
                <div class="alert alert--success mb-24" role="status" data-register-sent>
                  <t:icon name="check-circle"/>
                  <span>Đã gửi link đặt mật khẩu tới <strong><c:out value="${sentEmail}"/></strong>.</span>
                </div>
                <p class="t-muted">Mở email và bấm link để tự đặt mật khẩu, sau đó đăng nhập. Link có hiệu lực trong 30 phút và chỉ dùng được một lần. Chưa thấy mail? Hãy kiểm tra mục Spam.</p>
                <p class="t-muted">Nếu email này đã từng đặt hàng, sau khi đặt mật khẩu bạn sẽ xem được các đơn cũ.</p>
              </c:when>
              <c:otherwise>
                <form class="auth-form" method="post" action="${ctx}/register">
                  <div class="field">
                    <label class="field__label" for="reg-name">Họ tên</label>
                    <input class="input${not empty errors.fullName ? ' is-invalid' : ''}" id="reg-name" type="text" name="fullName"
                           value="${fn:escapeXml(param.fullName)}" autocomplete="name" maxlength="100" required autofocus>
                    <c:if test="${not empty errors.fullName}"><span class="field__error"><c:out value="${errors.fullName}"/></span></c:if>
                  </div>

                  <div class="field">
                    <label class="field__label" for="reg-email">Email</label>
                    <input class="input${not empty errors.email ? ' is-invalid' : ''}" id="reg-email" type="email" name="email"
                           value="${fn:escapeXml(param.email)}" placeholder="ban@gmail.com" autocomplete="email" maxlength="150" required>
                    <c:choose>
                      <c:when test="${not empty errors.email}"><span class="field__error"><c:out value="${errors.email}"/></span></c:when>
                      <c:otherwise><span class="field__hint">Chúng tôi gửi link tới email này để bạn tự đặt mật khẩu.</span></c:otherwise>
                    </c:choose>
                  </div>

                  <button class="btn btn--primary btn--block" type="submit">Tạo tài khoản</button>
                </form>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>
    </div>
  </jsp:body>
</t:layout>
