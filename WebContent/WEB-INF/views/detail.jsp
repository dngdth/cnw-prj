<%@ include file="fragments/tags.jspf" %>
<%@ include file="fragments/header.jspf" %>
<main id="main">
    <div class="detail-cover ${empty movie.backdrop ? 'no-backdrop' : ''}"><c:if test="${not empty movie.backdrop}"><img src="${ctx}/assets/images/${fn:escapeXml(movie.backdrop)}" alt="Khung cảnh ${fn:escapeXml(movie.originalTitle)}" width="1920" height="1080"></c:if><div class="detail-cover-shade"></div></div>
    <div class="container detail-main">
        <nav class="breadcrumbs" aria-label="Vị trí trang"><a href="${ctx}/">Trang chủ</a><span>/</span><a href="${ctx}/movies">Khám phá phim</a><span>/</span><span><c:out value="${movie.originalTitle}" /></span></nav>
        <section class="detail-layout" aria-labelledby="movie-title">
            <div class="detail-poster"><img src="${ctx}/assets/images/${fn:escapeXml(movie.poster)}" alt="Poster ${fn:escapeXml(movie.originalTitle)}" width="500" height="750"><p>Poster phim · TMDB</p></div>
            <div class="detail-content"><p class="eyebrow"><c:out value="${movie.genre.name}" /> · ${movie.releaseYear}</p><h1 id="movie-title"><c:out value="${movie.title}" /></h1><p class="detail-original"><c:out value="${movie.originalTitle}" /></p><div class="hero-meta"><span class="inline-rating"><svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#star" /></svg>${movie.rating}<small>/ 10 · điểm mẫu</small></span><span>${movie.duration} phút</span><span class="age"><c:out value="${movie.ageRating}" /></span></div>
            <p class="tagline">“<c:out value="${movie.tagline}" />”</p>
            <div class="button-row"><c:if test="${not empty movie.trailerId}"><a class="button primary" href="https://www.youtube.com/watch?v=${fn:escapeXml(movie.trailerId)}" target="_blank" rel="noopener noreferrer" data-trailer="${fn:escapeXml(movie.trailerId)}" data-title="${fn:escapeXml(movie.originalTitle)}"><svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#play" /></svg>Xem trailer</a></c:if><c:choose><c:when test="${not empty sessionScope.currentUser}"><c:set var="detailSaved" value="${savedIds.contains(movie.id)}" /><form action="${ctx}/watchlist" method="post"><input type="hidden" name="csrf" value="${sessionScope.csrf}"><input type="hidden" name="id" value="${movie.id}"><input type="hidden" name="action" value="${detailSaved ? 'remove' : 'add'}"><button class="button outline" type="submit"><svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#${detailSaved ? 'check' : 'bookmark'}" /></svg>${detailSaved ? 'Bỏ lưu phim' : 'Lưu để xem sau'}</button></form></c:when><c:otherwise><c:url var="loginForMovie" value="/login"><c:param name="next" value="/movie?id=${movie.id}" /></c:url><a class="button outline" href="${loginForMovie}"><svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#bookmark" /></svg>Đăng nhập để lưu phim</a></c:otherwise></c:choose></div>
            <div class="synopsis"><h2>Nội dung phim</h2><p><c:out value="${movie.synopsis}" /></p></div>
            <dl class="movie-facts"><div><dt>Đạo diễn</dt><dd><c:out value="${movie.director}" /></dd></div><div><dt>Quốc gia</dt><dd><c:out value="${movie.country}" /></dd></div><div class="cast-fact"><dt>Diễn viên</dt><dd><c:out value="${movie.castNames}" /></dd></div></dl>
            </div>
        </section>
        <section class="section related-section" aria-labelledby="related-title"><div class="section-heading"><div><p class="eyebrow muted">TIẾP TỤC HÀNH TRÌNH</p><h2 id="related-title">Có thể bạn cũng thích</h2></div><a class="text-link" href="${ctx}/movies?genre=${fn:escapeXml(movie.genre.slug)}">Cùng thể loại</a></div><div class="movie-grid"><c:forEach var="film" items="${related}"><%@ include file="fragments/card.jspf" %></c:forEach></div></section>
    </div>
</main>
<%@ include file="fragments/footer.jspf" %>
