package model.bo;

import model.bean.Catalog;
import model.bean.Movie;
import model.bean.MovieQuery;
import model.dao.MovieDAO;
import model.dao.DataAccessException;
import java.util.List;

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

    private int number(String value, int fallback) {
        try { return Integer.parseInt(value); }
        catch (NumberFormatException e) { return fallback; }
    }
}
