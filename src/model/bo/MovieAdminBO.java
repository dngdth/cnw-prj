package model.bo;

import model.bean.Genre;
import model.bean.Movie;
import model.bean.MovieForm;
import model.dao.DataAccessException;
import model.dao.MovieDAO;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Nghiệp vụ CRUD. Không biết HTTP, JSP hoặc JDBC. Chỉ Controller được gọi BO. */
public class MovieAdminBO {
    private final MovieDAO movieDAO = new MovieDAO();
    public static final List<String> FIELDS = java.util.Collections.unmodifiableList(Arrays.asList(
        "title", "originalTitle", "releaseYear", "duration", "country", "director", "castNames",
        "synopsis", "tagline", "poster", "backdrop", "trailerId", "rating", "ageRating", "genreId", "popularity", "featured"));

    public List<Genre> genres() {
        try { return movieDAO.findGenres(); }
        catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public MovieForm newForm() {
        MovieForm form = new MovieForm();
        for (String field : FIELDS) { form.getValues().put(field, ""); }
        form.getValues().put("releaseYear", String.valueOf(java.time.Year.now().getValue()));
        form.getValues().put("rating", "0.0"); form.getValues().put("popularity", "0");
        form.getValues().put("ageRating", "P"); form.getValues().put("poster", "placeholder.svg");
        return form;
    }

    public MovieForm editForm(String rawId) {
        int id = parseId(rawId);
        try {
            Movie movie = movieDAO.findById(id);
            if (movie == null) { return null; }
            MovieForm form = newForm(); form.setId(id);
            Map<String, String> values = form.getValues();
            values.put("title", movie.getTitle()); values.put("originalTitle", movie.getOriginalTitle());
            values.put("releaseYear", String.valueOf(movie.getReleaseYear())); values.put("duration", String.valueOf(movie.getDuration()));
            values.put("country", movie.getCountry()); values.put("director", movie.getDirector());
            values.put("castNames", movie.getCastNames()); values.put("synopsis", movie.getSynopsis());
            values.put("tagline", movie.getTagline()); values.put("poster", movie.getPoster());
            values.put("backdrop", movie.getBackdrop()); values.put("trailerId", movie.getTrailerId());
            values.put("rating", String.valueOf(movie.getRating())); values.put("ageRating", movie.getAgeRating());
            values.put("genreId", String.valueOf(movie.getGenre().getId()));
            values.put("popularity", String.valueOf(movie.getPopularity())); values.put("featured", movie.isFeatured() ? "1" : "");
            return form;
        } catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public MovieForm save(String rawId, Map<String, String> input) {
        MovieForm form = newForm();
        form.setId(rawId == null ? 0 : parseId(rawId));
        for (String field : FIELDS) {
            String value = input.get(field);
            form.getValues().put(field, value == null ? "" : value.trim());
        }
        Map<String, String> values = form.getValues();
        text(form, "title", "Tên phim", 180, true);
        if (values.get("originalTitle").isEmpty()) { values.put("originalTitle", values.get("title")); }
        text(form, "originalTitle", "Tên gốc", 180, true);
        text(form, "country", "Quốc gia", 100, false);
        text(form, "director", "Đạo diễn", 160, false);
        text(form, "castNames", "Diễn viên", 400, false);
        text(form, "synopsis", "Nội dung phim", 10000, true);
        text(form, "tagline", "Câu giới thiệu", 200, false);
        int year = integer(form, "releaseYear", "Năm phát hành", 1900, 2100);
        int duration = integer(form, "duration", "Thời lượng", 1, 600);
        int genreId = integer(form, "genreId", "Thể loại", 1, Integer.MAX_VALUE);
        int popularity = integer(form, "popularity", "Mức nổi bật", 0, 1000000);
        double rating = 0;
        if (!values.get("rating").matches("(?:[0-9](?:\\.[0-9])?|10(?:\\.0)?)")) {
            form.getErrors().put("rating", "Điểm phải từ 0 đến 10, tối đa một chữ số thập phân.");
        } else { rating = Double.parseDouble(values.get("rating")); }
        if (!Arrays.asList("P", "13+", "16+", "18+").contains(values.get("ageRating"))) {
            form.getErrors().put("ageRating", "Chọn nhãn độ tuổi hợp lệ.");
        }
        if (values.get("poster").isEmpty()) { values.put("poster", "placeholder.svg"); }
        asset(form, "poster"); asset(form, "backdrop");
        if (!values.get("trailerId").isEmpty() && !values.get("trailerId").matches("[A-Za-z0-9_-]{11}")) {
            form.getErrors().put("trailerId", "ID YouTube phải gồm 11 ký tự; có thể để trống.");
        }
        try {
            if (form.getId() != 0 && movieDAO.findById(form.getId()) == null) {
                throw new IllegalArgumentException("Phim cần cập nhật không còn tồn tại.");
            }
            boolean genreExists = false;
            for (Genre genre : movieDAO.findGenres()) { if (genre.getId() == genreId) { genreExists = true; break; } }
            if (!genreExists) { form.getErrors().put("genreId", "Chọn thể loại có trong danh sách."); }
            form.setValid(form.getErrors().isEmpty());
            if (!form.isValid()) { return form; }
            Movie movie = new Movie(); movie.setId(form.getId());
            movie.setTitle(values.get("title")); movie.setOriginalTitle(values.get("originalTitle"));
            movie.setReleaseYear(year); movie.setDuration(duration); movie.setCountry(values.get("country"));
            movie.setDirector(values.get("director")); movie.setCastNames(values.get("castNames"));
            movie.setSynopsis(values.get("synopsis")); movie.setTagline(values.get("tagline"));
            movie.setPoster(values.get("poster")); movie.setBackdrop(values.get("backdrop"));
            movie.setTrailerId(values.get("trailerId")); movie.setRating(rating); movie.setAgeRating(values.get("ageRating"));
            Genre genre = new Genre(); genre.setId(genreId); movie.setGenre(genre);
            movie.setPopularity(popularity); movie.setFeatured("1".equals(values.get("featured")));
            if (form.getId() == 0) { form.setId(movieDAO.insert(movie)); }
            else if (!movieDAO.update(movie)) { throw new IllegalArgumentException("Phim cần cập nhật không còn tồn tại."); }
            return form;
        } catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public void delete(String rawId) {
        try {
            if (!movieDAO.delete(parseId(rawId))) { throw new IllegalArgumentException("Phim đã bị xóa hoặc không tồn tại."); }
        } catch (DataAccessException e) { throw new CatalogException(e); }
    }

    private int parseId(String rawId) {
        try { int id = Integer.parseInt(rawId); if (id > 0) { return id; } }
        catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("Mã phim không hợp lệ.");
    }

    private void text(MovieForm form, String field, String label, int max, boolean required) {
        String value = form.getValues().get(field);
        if (required && value.isEmpty()) { form.getErrors().put(field, label + " không được để trống."); }
        else if (value.codePointCount(0, value.length()) > max) { form.getErrors().put(field, label + " tối đa " + max + " ký tự."); }
    }

    private int integer(MovieForm form, String field, String label, int min, int max) {
        try {
            int value = Integer.parseInt(form.getValues().get(field));
            if (value >= min && value <= max) { return value; }
        } catch (NumberFormatException ignored) { }
        form.getErrors().put(field, label + " phải là số nguyên từ " + min + " đến " + max + ".");
        return min;
    }

    private void asset(MovieForm form, String field) {
        String value = form.getValues().get(field);
        if (!value.isEmpty() && !value.matches("[A-Za-z0-9][A-Za-z0-9_-]{0,79}\\.(?:jpg|jpeg|png|webp|svg)")) {
            form.getErrors().put(field, "Dùng tên file ảnh trong assets/images, không dùng đường dẫn hoặc URL.");
        }
    }
}
