<%@ include file="../fragments/tags.jspf" %>
<%@ include file="../fragments/header.jspf" %>
<main id="main" class="container page-main auth-main">
    <div class="page-intro">
        <p class="eyebrow muted">TÀI KHOẢN CINEVERSE</p>
        <h1>Đăng ký<span class="brand-dot">.</span></h1>
        <p>Tạo tài khoản miễn phí để lưu danh sách phim muốn xem lâu dài.</p>
    </div>
    <c:if test="${not empty form.errors}">
        <div class="notice error-notice" role="alert">
            <strong>Chưa thể tạo tài khoản. Vui lòng kiểm tra:</strong>
            <ul><c:forEach var="entry" items="${form.errors}"><li><a href="#${fn:escapeXml(entry.key)}"><c:out value="${entry.value}" /></a></li></c:forEach></ul>
        </div>
    </c:if>
    <form class="auth-card" action="${ctx}/register" method="post">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <div class="editor-grid">
            <div class="editor-field full-width">
                <label for="fullName">Họ tên *</label>
                <input id="fullName" name="fullName" type="text" minlength="2" maxlength="100" autocomplete="name" value="${fn:escapeXml(form.values.fullName)}" required>
            </div>
            <div class="editor-field full-width">
                <label for="username">Tên đăng nhập *</label>
                <input id="username" name="username" type="text" minlength="3" maxlength="30" autocomplete="username" value="${fn:escapeXml(form.values.username)}" required>
                <small>Từ 3–30 ký tự gồm chữ cái không dấu, số và dấu gạch dưới (_).</small>
            </div>
            <div class="editor-field">
                <label for="password">Mật khẩu *</label>
                <input id="password" name="password" type="password" minlength="8" maxlength="128" autocomplete="new-password" required>
                <small>Từ 8 đến 128 ký tự.</small>
            </div>
            <div class="editor-field">
                <label for="confirmPassword">Xác nhận mật khẩu *</label>
                <input id="confirmPassword" name="confirmPassword" type="password" minlength="8" maxlength="128" autocomplete="new-password" required>
            </div>
        </div>
        <div class="auth-actions">
            <button class="button primary" type="submit">Tạo tài khoản</button>
        </div>
        <div class="auth-switch">
            <span>Đã có tài khoản?</span>
            <a href="${ctx}/login">Đăng nhập ngay</a>
        </div>
    </form>
</main>
<%@ include file="../fragments/footer.jspf" %>
