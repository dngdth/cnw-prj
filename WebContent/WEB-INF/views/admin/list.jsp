<%@ include file="../fragments/tags.jspf" %>
<%@ include file="../fragments/header.jspf" %>
<main id="main" class="container page-main admin-main">
    <div class="section-heading">
        <div class="page-intro"><p class="eyebrow muted">QUẢN LÝ NỘI DUNG</p><h1>Quản lý phim<span class="brand-dot">.</span></h1><p>Thêm, sửa, xóa và cập nhật thông tin phim trong cơ sở dữ liệu.</p></div>
        <a class="button primary" href="${ctx}/admin/movies/new"><svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#plus" /></svg>Thêm phim mới</a>
    </div>
    <c:if test="${not empty notice}"><div class="notice success" role="status"><c:out value="${notice}" /></div></c:if>
    <form action="${ctx}/admin/movies" method="get" class="filter-panel" role="search">
        <div class="search-field"><label class="sr-only" for="q">Tìm phim cần quản lý</label><svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#search" /></svg><input id="q" name="q" type="search" maxlength="100" value="${fn:escapeXml(catalog.query.keyword)}" placeholder="Tên phim hoặc đạo diễn..."></div>
        <div class="filter-field"><label for="genre">Thể loại</label><select id="genre" name="genre"><option value="">Tất cả thể loại</option><c:forEach var="genre" items="${catalog.genres}"><option value="${fn:escapeXml(genre.slug)}" ${catalog.query.genre == genre.slug ? 'selected' : ''}><c:out value="${genre.name}" /></option></c:forEach></select></div>
        <button class="button primary" type="submit">Tìm phim</button><a class="button outline" href="${ctx}/admin/movies">Xóa bộ lọc</a>
    </form>
    <div class="results-heading"><h2>${catalog.total} phim trong database</h2><a class="text-link" href="${ctx}/movies">Xem thư viện</a></div>
    <div class="table-scroll"><table class="admin-table">
        <caption class="sr-only">Danh sách phim và thao tác quản lý</caption>
        <thead><tr><th scope="col">ID</th><th scope="col">Bộ phim</th><th scope="col">Thể loại</th><th scope="col">Năm</th><th scope="col">Điểm</th><th scope="col">Thao tác</th></tr></thead>
        <tbody><c:forEach var="film" items="${catalog.movies}"><tr data-movie-id="${film.id}">
            <td>#${film.id}</td><td><div class="admin-movie"><img src="${ctx}/assets/images/${fn:escapeXml(film.poster)}" alt="" width="44" height="66"><div><a href="${ctx}/movie?id=${film.id}"><c:out value="${film.title}" /></a><span><c:out value="${film.originalTitle}" /></span><c:if test="${film.featured}"><small>Phim tiêu điểm</small></c:if></div></div></td>
            <td><c:out value="${film.genre.name}" /></td><td>${film.releaseYear}</td><td>${film.rating}</td>
            <td><div class="row-actions"><a href="${ctx}/admin/movies/edit?id=${film.id}">Sửa</a><a class="danger-link" href="${ctx}/admin/movies/delete?id=${film.id}">Xóa</a></div></td>
        </tr></c:forEach><c:if test="${empty catalog.movies}"><tr><td colspan="6">Không có phim phù hợp. Hãy thêm phim mới hoặc xóa bộ lọc.</td></tr></c:if></tbody>
    </table></div>
    <c:if test="${catalog.totalPages > 1}"><nav class="pagination" aria-label="Phân trang quản lý"><c:forEach var="pageNumber" begin="1" end="${catalog.totalPages}"><c:url var="pageUrl" value="/admin/movies"><c:param name="q" value="${catalog.query.keyword}" /><c:param name="genre" value="${catalog.query.genre}" /><c:param name="page" value="${pageNumber}" /></c:url><a class="${pageNumber == catalog.query.page ? 'current' : ''}" href="${pageUrl}" ${pageNumber == catalog.query.page ? 'aria-current="page"' : ''}>${pageNumber}</a></c:forEach><span>Trang ${catalog.query.page} / ${catalog.totalPages}</span></nav></c:if>
</main>
<%@ include file="../fragments/footer.jspf" %>
