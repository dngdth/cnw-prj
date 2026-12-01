<%@ include file="../fragments/tags.jspf" %>
<%@ include file="../fragments/header.jspf" %>
<main id="main" class="container page-main admin-main">
    <nav class="breadcrumbs" aria-label="Vị trí trang"><a href="${ctx}/admin/movies">Quản lý phim</a><span>/</span><span>${form.id == 0 ? 'Thêm phim mới' : 'Cập nhật phim'}</span></nav>
    <div class="page-intro"><p class="eyebrow muted">BIÊN TẬP NỘI DUNG</p><h1>${form.id == 0 ? 'Thêm phim mới' : 'Cập nhật phim'}<span class="brand-dot">.</span></h1><p>Các trường có dấu * là bắt buộc. Thay đổi được lưu vào database sau khi nhấn Lưu.</p></div>
    <c:if test="${not empty form.errors}"><div class="notice error-notice" role="alert"><strong>Chưa lưu được phim. Vui lòng kiểm tra:</strong><ul><c:forEach var="entry" items="${form.errors}"><li><a href="#${fn:escapeXml(entry.key)}"><c:out value="${entry.value}" /></a></li></c:forEach></ul></div></c:if>
    <form class="movie-editor" action="${ctx}/admin/movies/${form.id == 0 ? 'new' : 'edit'}" method="post">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <c:if test="${form.id != 0}"><input type="hidden" name="id" value="${form.id}"></c:if>
        <section class="editor-section" aria-labelledby="general-title"><h2 id="general-title">Thông tin phim</h2><div class="editor-grid">
            <div class="editor-field"><label for="title">Tên phim tiếng Việt *</label><input id="title" name="title" value="${fn:escapeXml(form.values.title)}" maxlength="180" required></div>
            <div class="editor-field"><label for="originalTitle">Tên gốc</label><input id="originalTitle" name="originalTitle" value="${fn:escapeXml(form.values.originalTitle)}" maxlength="180"><small>Để trống để dùng tên phim tiếng Việt.</small></div>
            <div class="editor-field"><label for="genreId">Thể loại *</label><select id="genreId" name="genreId" required><option value="">Chọn thể loại</option><c:forEach var="genre" items="${genres}"><option value="${genre.id}" ${form.values.genreId == genre.id ? 'selected' : ''}><c:out value="${genre.name}" /></option></c:forEach></select></div>
            <div class="editor-field"><label for="releaseYear">Năm phát hành *</label><input id="releaseYear" name="releaseYear" type="number" min="1900" max="2100" value="${fn:escapeXml(form.values.releaseYear)}" required></div>
            <div class="editor-field"><label for="duration">Thời lượng (phút) *</label><input id="duration" name="duration" type="number" min="1" max="600" value="${fn:escapeXml(form.values.duration)}" required></div>
            <div class="editor-field"><label for="country">Quốc gia</label><input id="country" name="country" maxlength="100" value="${fn:escapeXml(form.values.country)}"></div>
            <div class="editor-field"><label for="director">Đạo diễn</label><input id="director" name="director" maxlength="160" value="${fn:escapeXml(form.values.director)}"></div>
            <div class="editor-field"><label for="castNames">Diễn viên</label><input id="castNames" name="castNames" maxlength="400" value="${fn:escapeXml(form.values.castNames)}"></div>
            <div class="editor-field full-width"><label for="tagline">Câu giới thiệu ngắn</label><input id="tagline" name="tagline" maxlength="200" value="${fn:escapeXml(form.values.tagline)}"></div>
            <div class="editor-field full-width"><label for="synopsis">Nội dung phim *</label><textarea id="synopsis" name="synopsis" rows="6" maxlength="10000" required><c:out value="${form.values.synopsis}" /></textarea></div>
        </div></section>
        <section class="editor-section" aria-labelledby="media-title"><h2 id="media-title">Hình ảnh và trailer</h2><div class="editor-grid">
            <div class="editor-field"><label for="poster">Poster</label><input id="poster" name="poster" list="image-files" maxlength="100" value="${fn:escapeXml(form.values.poster)}"><small>Chọn tên ảnh có sẵn; để trống dùng ảnh mặc định.</small></div>
            <div class="editor-field"><label for="backdrop">Ảnh nền ngang</label><input id="backdrop" name="backdrop" list="image-files" maxlength="100" value="${fn:escapeXml(form.values.backdrop)}"><small>Không bắt buộc. Ví dụ: dune-backdrop.jpg.</small></div>
            <div class="editor-field full-width"><label for="trailerId">ID video trailer YouTube</label><input id="trailerId" name="trailerId" maxlength="11" value="${fn:escapeXml(form.values.trailerId)}"><small>Nhập ID 11 ký tự sau v=, ví dụ Way9Dexny3w; để trống nếu chưa có trailer.</small></div>
        </div><datalist id="image-files"><c:forEach var="imageName" items="${imageNames}"><option value="${fn:escapeXml(imageName)}"></option></c:forEach></datalist><p class="editor-help">Để dùng ảnh mới, đặt file vào WebContent/assets/images rồi build lại và nhập tên file ở đây.</p></section>
        <section class="editor-section" aria-labelledby="display-title"><h2 id="display-title">Hiển thị trên website</h2><div class="editor-grid">
            <div class="editor-field"><label for="rating">Điểm tham khảo (0–10) *</label><input id="rating" name="rating" type="number" min="0" max="10" step="0.1" value="${fn:escapeXml(form.values.rating)}" required></div>
            <div class="editor-field"><label for="ageRating">Nhãn độ tuổi *</label><select id="ageRating" name="ageRating"><c:forTokens var="age" items="P,13+,16+,18+" delims=","><option value="${age}" ${form.values.ageRating == age ? 'selected' : ''}>${age}</option></c:forTokens></select></div>
            <div class="editor-field"><label for="popularity">Mức nổi bật *</label><input id="popularity" name="popularity" type="number" min="0" max="1000000" value="${fn:escapeXml(form.values.popularity)}" required><small>Số cao hơn được xếp trước khi chọn Nổi bật.</small></div>
            <div class="editor-field checkbox-field"><label for="featured"><input id="featured" name="featured" type="checkbox" value="1" ${form.values.featured == '1' ? 'checked' : ''}> Đặt làm phim tiêu điểm</label><small>Nếu chọn nhiều phim, phim có mức nổi bật cao nhất được ưu tiên.</small></div>
        </div></section>
        <div class="editor-actions"><button class="button primary" type="submit">${form.id == 0 ? 'Lưu phim mới' : 'Lưu cập nhật'}</button><a class="button outline" href="${ctx}/admin/movies">Hủy</a><c:if test="${form.id != 0}"><a class="text-link" href="${ctx}/movie?id=${form.id}">Xem trang giới thiệu</a></c:if></div>
    </form>
</main>
<%@ include file="../fragments/footer.jspf" %>
