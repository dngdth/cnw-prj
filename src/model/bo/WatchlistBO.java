package model.bo;

import model.bean.Movie;
import model.dao.DataAccessException;
import model.dao.MovieDAO;
import model.dao.WatchlistDAO;
import java.util.List;
import java.util.Set;

/** Nghiệp vụ lưu/bỏ lưu phim theo tài khoản; không phụ thuộc Servlet/JSP/JDBC. */
public class WatchlistBO {
    public static final int MAX_SAVED = 50;

    private final WatchlistDAO watchlistDAO = new WatchlistDAO();
    private final MovieDAO movieDAO = new MovieDAO();

    public Set<Integer> savedIds(int userId) {
        try { return watchlistDAO.findMovieIds(userId); }
        catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public List<Movie> savedMovies(int userId) {
        try { return watchlistDAO.findMovies(userId); }
        catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public void updateSaved(int userId, String rawMovieId, String action) {
        int movieId = parseId(rawMovieId);
        try {
            if (movieDAO.findById(movieId) == null) {
                throw new IllegalArgumentException("Phim không tồn tại.");
            }
            if ("remove".equals(action)) {
                watchlistDAO.remove(userId, movieId);
            } else if ("add".equals(action)) {
                if (!watchlistDAO.addWithinLimit(userId, movieId, MAX_SAVED)) {
                    throw new IllegalArgumentException("Bạn có thể lưu tối đa " + MAX_SAVED + " phim.");
                }
            } else {
                throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
        } catch (DataAccessException e) { throw new CatalogException(e); }
    }

    private int parseId(String rawId) {
        try {
            int id = Integer.parseInt(rawId);
            if (id > 0) { return id; }
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("Phim không tồn tại.");
    }
}
