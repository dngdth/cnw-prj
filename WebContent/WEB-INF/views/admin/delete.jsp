<%@ include file="../fragments/tags.jspf" %>
<%@ include file="../fragments/header.jspf" %>
<main id="main" class="container page-main admin-main">
    <nav class="breadcrumbs" aria-label="Vị trí trang"><a href="${ctx}/admin/movies">Quản lý phim</a><span>/</span><span>Xác nhận xóa</span></nav>
    <section class="delete-panel" aria-labelledby="delete-title">
        <p class="eyebrow muted">KIỂM TRA TRƯỚC KHI XÓA</p><h1 id="delete-title">Xóa bộ phim này?</h1>
        <div class="delete-movie"><img src="${ctx}/assets/images/${fn:escapeXml(movie.poster)}" alt="" width="100" height="150"><div><h2><c:out value="${movie.title}" /></h2><p><c:out value="${movie.originalTitle}" /> · ${movie.releaseYear}</p><p>Mã phim: #${movie.id}</p></div></div>
        <p>Phim sẽ bị xóa khỏi cơ sở dữ liệu và không còn xuất hiện trong thư viện. Thao tác này không thể hoàn tác trên website.</p>
        <form method="post" action="${ctx}/admin/movies/delete" class="button-row"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="id" value="${movie.id}"><button class="button danger" type="submit">Xác nhận xóa phim</button><a class="button outline" href="${ctx}/admin/movies">Giữ lại phim</a></form>
    </section>
</main>
<%@ include file="../fragments/footer.jspf" %>
