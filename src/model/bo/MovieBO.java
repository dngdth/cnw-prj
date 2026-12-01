package model.bo;

import model.bean.Catalog;
import model.bean.Movie;
import model.bean.MovieQuery;
import model.dao.MovieDAO;
import model.dao.DataAccessException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Nghiệp vụ và kiểm tra dữ liệu; không phụ thuộc Servlet/JSP/JDBC. */
public class MovieBO {
    private final MovieDAO movieDAO = new MovieDAO();

    public Catalog browse(String keyword, String genre, String year, String sort, String page) {
        MovieQuery query = new MovieQuery();
        String normalized = keyword == null ? "" : keyword.trim().replaceAll("\\s+", " ");
        query.setKeyword(normalized.substring(0, Math.min(normalized.length(), 100)));
        query.setGenre(genre != null && genre.matches("[a-z-]{1,40}") ? genre : "");
        query.setSort("latest".equals(sort) || "rating".equals(sort) ? sort : "popular");
        int parsedYear = number(year, 0);
        query.setYear(parsedYear >= 1900 && parsedYear <= 2100 ? parsedYear : 0);
        try {
            Catalog catalog = new Catalog();
            int total = movieDAO.count(query);
            int pages = Math.max(1, (total + query.getPageSize() - 1) / query.getPageSize());
            query.setPage(Math.max(1, Math.min(number(page, 1), pages)));
            query.setOffset((query.getPage() - 1) * query.getPageSize());
            catalog.setTotal(total); catalog.setTotalPages(pages); catalog.setQuery(query);
            catalog.setMovies(movieDAO.find(query)); catalog.setGenres(movieDAO.findGenres());
            catalog.setYears(movieDAO.findYears());
            return catalog;
        } catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public Movie featured() {
        try { return movieDAO.findFeatured(); }
        catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public Movie detail(String rawId) {
        int id = number(rawId, 0);
        if (id < 1) { return null; }
        try { return movieDAO.findById(id); }
        catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public List<Movie> related(Movie movie) {
        try { return movieDAO.findRelated(movie.getGenre().getId(), movie.getId()); }
        catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public List<Movie> saved(Set<Integer> ids) {
        try { return movieDAO.findSaved(ids); }
        catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public Set<Integer> updateSaved(Set<Integer> current, String rawId, String action) {
        Set<Integer> result = new LinkedHashSet<>(current);
        Movie movie = detail(rawId);
        if (movie == null) { throw new IllegalArgumentException("Phim không tồn tại."); }
        if ("remove".equals(action)) { result.remove(movie.getId()); }
        else if ("add".equals(action)) {
            if (result.size() >= 50 && !result.contains(movie.getId())) {
                throw new IllegalArgumentException("Bạn có thể lưu tối đa 50 phim.");
            }
            result.add(movie.getId());
        } else { throw new IllegalArgumentException("Thao tác không hợp lệ."); }
        return result;
    }

    private int number(String value, int fallback) {
        try { return Integer.parseInt(value); }
        catch (NumberFormatException e) { return fallback; }
    }
}
