package model.dao;

import model.bean.Movie;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Chỉ BO gọi DAO. Mọi truy vấn JDBC của bảng user_watchlist nằm trong lớp này. */
public class WatchlistDAO {
    private static final String SELECT_MOVIES = "SELECT m.*, g.name AS genre_name, g.slug AS genre_slug "
        + "FROM user_watchlist w "
        + "JOIN movies m ON w.movie_id = m.id "
        + "JOIN genres g ON m.genre_id = g.id "
        + "WHERE w.user_id = ? "
        + "ORDER BY w.created_at DESC, m.id ASC";

    public Set<Integer> findMovieIds(int userId) {
        String sql = "SELECT movie_id FROM user_watchlist WHERE user_id = ? ORDER BY created_at DESC, movie_id ASC";
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            Set<Integer> ids = new LinkedHashSet<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) { ids.add(rs.getInt("movie_id")); }
            }
            return ids;
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public List<Movie> findMovies(int userId) {
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(SELECT_MOVIES)) {
            statement.setInt(1, userId);
            List<Movie> movies = new ArrayList<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) { movies.add(MovieDAO.readMovie(rs)); }
            }
            return movies;
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    /** Thêm phim trong 1 transaction và khóa dòng user để đảm bảo giới hạn không bị vượt khi gửi đồng thời. */
    public boolean addWithinLimit(int userId, int movieId, int maxSaved) {
        try (Connection connection = DBConnection.open()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement lock = connection.prepareStatement("SELECT id FROM users WHERE id = ? FOR UPDATE")) {
                    lock.setInt(1, userId);
                    try (ResultSet rs = lock.executeQuery()) {
                        if (!rs.next()) { connection.rollback(); return false; }
                    }
                }
                try (PreparedStatement exists = connection.prepareStatement(
                        "SELECT 1 FROM user_watchlist WHERE user_id = ? AND movie_id = ? LIMIT 1")) {
                    exists.setInt(1, userId);
                    exists.setInt(2, movieId);
                    try (ResultSet rs = exists.executeQuery()) {
                        if (rs.next()) { connection.commit(); return true; }
                    }
                }
                int count;
                try (PreparedStatement countStmt = connection.prepareStatement(
                        "SELECT COUNT(*) FROM user_watchlist WHERE user_id = ?")) {
                    countStmt.setInt(1, userId);
                    try (ResultSet rs = countStmt.executeQuery()) { rs.next(); count = rs.getInt(1); }
                }
                if (count >= maxSaved) {
                    connection.rollback();
                    return false;
                }
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT IGNORE INTO user_watchlist (user_id, movie_id) VALUES (?, ?)")) {
                    insert.setInt(1, userId);
                    insert.setInt(2, movieId);
                    insert.executeUpdate();
                }
                connection.commit();
                return true;
            } catch (SQLException e) {
                try { connection.rollback(); } catch (SQLException suppressed) { e.addSuppressed(suppressed); }
                throw e;
            }
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public void remove(int userId, int movieId) {
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM user_watchlist WHERE user_id = ? AND movie_id = ?")) {
            statement.setInt(1, userId);
            statement.setInt(2, movieId);
            statement.executeUpdate();
        } catch (SQLException e) { throw new DataAccessException(e); }
    }
}
