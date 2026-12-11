<%@ include file="../fragments/tags.jspf" %>
<%@ include file="../fragments/header.jspf" %>
<main id="main" class="container page-main auth-main">
    <div class="page-intro">
        <p class="eyebrow muted">TÀI KHOẢN CINEVERSE</p>
        <h1>Đăng nhập<span class="brand-dot">.</span></h1>
        <p>Đăng nhập để lưu những bộ phim yêu thích theo tài khoản của bạn.</p>
    </div>
    <c:if test="${not empty notice}"><div class="notice success" role="status"><c:out value="${notice}" /></div></c:if>
    <c:if test="${not empty form.errors}">
        <div class="notice error-notice" role="alert">
            <strong>Chưa thể đăng nhập:</strong>
            <ul><c:forEach var="entry" items="${form.errors}"><li><c:out value="${entry.value}" /></li></c:forEach></ul>
        </div>
    </c:if>
    <form class="auth-card" action="${ctx}/login" method="post">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <c:if test="${not empty next}"><input type="hidden" name="next" value="${fn:escapeXml(next)}"></c:if>
        <div class="editor-grid">
            <div class="editor-field full-width">
                <label for="username">Tên đăng nhập *</label>
                <input id="username" name="username" type="text" maxlength="30" autocomplete="username" value="${fn:escapeXml(form.values.username)}" required>
            </div>
            <div class="editor-field full-width">
                <label for="password">Mật khẩu *</label>
                <input id="password" name="password" type="password" maxlength="128" autocomplete="current-password" required>
            </div>
        </div>
        <div class="auth-actions">
            <button class="button primary" type="submit">Đăng nhập</button>
        </div>
        <div class="auth-switch">
            <span>Chưa có tài khoản Cineverse?</span>
            <a href="${ctx}/register">Tạo tài khoản mới</a>
        </div>
    </form>
</main>
<%@ include file="../fragments/footer.jspf" %>
