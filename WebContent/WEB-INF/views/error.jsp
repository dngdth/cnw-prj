<%@ include file="fragments/tags.jspf" %>
<%@ include file="fragments/header.jspf" %>
<main class="container page-main" id="main"><div class="empty-state error-state"><span class="error-number"><c:out value="${errorCode}" /></span><p class="eyebrow muted">TẠM DỪNG MỘT NHỊP</p><h1><c:out value="${errorMessage}" /></h1><p>Hãy quay về trang chủ hoặc khám phá một câu chuyện khác.</p><div class="button-row"><a class="button primary" href="${ctx}/">Về trang chủ</a><a class="button outline" href="${ctx}/movies">Khám phá phim</a></div></div></main>
<%@ include file="fragments/footer.jspf" %>
