<%@ include file="fragments/tags.jspf" %>
<%@ include file="fragments/header.jspf" %>
<main id="main">
    <c:if test="${not empty featured}">
        <section class="hero" aria-labelledby="hero-title">
            <img class="hero-art" src="${ctx}/assets/images/${fn:escapeXml(empty featured.backdrop ? featured.poster : featured.backdrop)}" alt="Hình ảnh phim ${fn:escapeXml(featured.originalTitle)}" fetchpriority="high" width="1920" height="1080">
            <div class="hero-shade"></div>
            <div class="container hero-inner">
                <div class="hero-copy">
                    <div class="eyebrow"><span class="small-line"></span> TIÊU ĐIỂM ĐIỆN ẢNH</div>
                    <h1 id="hero-title"><c:out value="${featured.originalTitle}" /></h1>
                    <p class="hero-subtitle"><c:out value="${featured.title}" /></p>
                    <div class="hero-meta"><span class="inline-rating"><svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#star" /></svg>${featured.rating}</span><span>${featured.releaseYear}</span><span>${featured.duration} phút</span><span class="age"><c:out value="${featured.ageRating}" /></span><span><c:out value="${featured.genre.name}" /></span></div>
                    <p class="hero-description"><c:out value="${featured.synopsis}" /></p>
                    <div class="button-row"><a class="button primary" href="${ctx}/movie?id=${featured.id}"><svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#film" /></svg>Khám phá phim</a><c:if test="${not empty featured.trailerId}"><a class="button glass" href="https://www.youtube.com/watch?v=${fn:escapeXml(featured.trailerId)}" target="_blank" rel="noopener noreferrer" data-trailer="${fn:escapeXml(featured.trailerId)}" data-title="${fn:escapeXml(featured.originalTitle)}"><svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#play" /></svg>Xem trailer</a></c:if></div>
                </div>
                <div class="hero-caption"><span>LỰA CHỌN CỦA CINEVERSE</span><p>Những câu chuyện lớn.<br>Những trải nghiệm khó quên.</p></div>
            </div>
            <div class="container hero-bottom"><span>ĐIỆN ẢNH MỞ RA NHỮNG THẾ GIỚI MỚI</span><a href="#discover">Tìm bộ phim tiếp theo <svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#chevron-down" /></svg></a></div>
        </section>
    </c:if>
    <section class="container section" id="discover" aria-labelledby="discover-title">
        <div class="section-heading"><div><p class="eyebrow muted">DÀNH CHO NGƯỜI YÊU ĐIỆN ẢNH</p><h2 id="discover-title">Hôm nay, xem gì?</h2><p class="section-description">Một chút phiêu lưu, một chút rung động. Tìm câu chuyện dành cho bạn.</p></div><a class="text-link" href="${ctx}/movies">Xem tất cả phim <span class="link-count">${catalog.total}</span></a></div>
        <nav class="genre-pills" aria-label="Khám phá theo thể loại"><a class="pill selected" href="${ctx}/movies">Tất cả phim</a><c:forEach var="genre" items="${catalog.genres}"><a class="pill" href="${ctx}/movies?genre=${fn:escapeXml(genre.slug)}"><c:out value="${genre.name}" /></a></c:forEach></nav>
        <div class="movie-grid"><c:forEach var="film" items="${catalog.movies}"><%@ include file="fragments/card.jspf" %></c:forEach></div>
        <c:if test="${empty catalog.movies}"><div class="empty-state"><h3>Thư viện đang được cập nhật</h3><p>Những câu chuyện mới sẽ sớm xuất hiện ở đây.</p></div></c:if>
        <div class="section-bottom"><span>Còn nhiều thế giới đang chờ bạn khám phá.</span><a class="button outline" href="${ctx}/movies">Khám phá thư viện</a></div>
    </section>
    <section class="editorial-banner container"><div class="editorial-icon"><svg aria-hidden="true"><use href="${ctx}/assets/icons.svg#bookmark" /></svg></div><div><p class="eyebrow muted">ĐỪNG ĐỂ MỘT BỘ PHIM HAY TRÔI QUA</p><h2>Một danh sách nhỏ.<br>Cho những buổi xem thật hay.</h2><p>Lưu bộ phim khiến bạn tò mò theo tài khoản. Quay lại khi bạn sẵn sàng.</p></div><c:choose><c:when test="${not empty sessionScope.currentUser}"><a class="button primary" href="${ctx}/watchlist">Danh sách của tôi</a></c:when><c:otherwise><a class="button primary" href="${ctx}/login?next=%2Fwatchlist">Đăng nhập để lưu phim</a></c:otherwise></c:choose></section>
</main>
<%@ include file="fragments/footer.jspf" %>
