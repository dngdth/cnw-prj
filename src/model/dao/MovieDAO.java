package model.dao;

import model.bean.Genre;
import model.bean.Movie;
import model.bean.MovieQuery;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Chỉ BO gọi DAO. Mọi SQL và JDBC của ứng dụng nằm trong package này. */
public class MovieDAO {
    private static final String SELECT = "SELECT m.*, g.name AS genre_name, g.slug AS genre_slug "
        + "FROM movies m JOIN genres g ON m.genre_id = g.id ";

    private String where(MovieQuery query) {
        return " WHERE (? = '' OR m.title LIKE ? ESCAPE '!' OR m.original_title LIKE ? ESCAPE '!' "
            + "OR m.director LIKE ? ESCAPE '!') AND (? = '' OR g.slug = ?) AND (? = 0 OR m.release_year = ?) ";
    }

    private void bindQuery(PreparedStatement statement, MovieQuery query) throws SQLException {
        String search = "%" + query.getKeyword().replace("!", "!!").replace("%", "!%")
            .replace("_", "!_") + "%";
        statement.setString(1, query.getKeyword());
        statement.setString(2, search);
        statement.setString(3, search);
        statement.setString(4, search);
        statement.setString(5, query.getGenre());
        statement.setString(6, query.getGenre());
        statement.setInt(7, query.getYear());
        statement.setInt(8, query.getYear());
    }

    public int count(MovieQuery query) {
        String sql = "SELECT COUNT(*) FROM movies m JOIN genres g ON m.genre_id=g.id " + where(query);
        try (Connection connection = DBConnection.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bindQuery(statement, query);
            try (ResultSet rs = statement.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public List<Movie> find(MovieQuery query) {
        String order = "m.popularity DESC, m.id ASC";
        if ("latest".equals(query.getSort())) { order = "m.release_year DESC, m.id ASC"; }
        if ("rating".equals(query.getSort())) { order = "m.rating DESC, m.id ASC"; }
        // ORDER BY lấy từ danh sách hằng số, tuyệt đối không nối input người dùng vào SQL.
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(SELECT + where(query) + " ORDER BY " + order + " LIMIT ? OFFSET ?")) {
            bindQuery(statement, query);
            statement.setInt(9, query.getPageSize());
            statement.setInt(10, query.getOffset());
            return readMovies(statement);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public Movie findById(int id) {
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE m.id = ?")) {
            statement.setInt(1, id);
            List<Movie> movies = readMovies(statement);
            return movies.isEmpty() ? null : movies.get(0);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public Movie findFeatured() {
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(SELECT + " ORDER BY m.featured DESC, m.popularity DESC, m.id LIMIT 1")) {
            List<Movie> movies = readMovies(statement);
            return movies.isEmpty() ? null : movies.get(0);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public List<Movie> findRelated(int genreId, int excludedId) {
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE m.id <> ? ORDER BY (m.genre_id = ?) DESC, m.popularity DESC, m.id LIMIT 4")) {
            statement.setInt(1, excludedId);
            statement.setInt(2, genreId);
            return readMovies(statement);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public List<Movie> findSaved(Set<Integer> ids) {
        if (ids.isEmpty()) { return Collections.emptyList(); }
        String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE m.id IN (" + placeholders + ") ORDER BY m.popularity DESC, m.id")) {
            int index = 1;
            for (Integer id : ids) { statement.setInt(index++, id); }
            return readMovies(statement);
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public List<Genre> findGenres() {
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement("SELECT g.*, COUNT(m.id) AS movie_count FROM genres g LEFT JOIN movies m ON g.id=m.genre_id GROUP BY g.id, g.name, g.slug ORDER BY g.id");
             ResultSet rs = statement.executeQuery()) {
            List<Genre> genres = new ArrayList<>();
            while (rs.next()) {
                Genre genre = new Genre();
                genre.setId(rs.getInt("id")); genre.setName(rs.getString("name"));
                genre.setSlug(rs.getString("slug")); genre.setMovieCount(rs.getInt("movie_count"));
                genres.add(genre);
            }
            return genres;
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public List<Integer> findYears() {
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement("SELECT DISTINCT release_year FROM movies ORDER BY release_year DESC");
             ResultSet rs = statement.executeQuery()) {
            List<Integer> years = new ArrayList<>();
            while (rs.next()) { years.add(rs.getInt(1)); }
            return years;
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public int insert(Movie movie) {
        String sql = "INSERT INTO movies (title, original_title, release_year, duration, country, director, "
            + "cast_names, synopsis, tagline, poster, backdrop, trailer_id, rating, age_rating, genre_id, popularity, featured) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindMovie(statement, movie);
            if (statement.executeUpdate() != 1) { throw new SQLException("Movie was not inserted"); }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) { throw new SQLException("Missing generated movie ID"); }
                return keys.getInt(1);
            }
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public boolean update(Movie movie) {
        String sql = "UPDATE movies SET title=?, original_title=?, release_year=?, duration=?, country=?, director=?, "
            + "cast_names=?, synopsis=?, tagline=?, poster=?, backdrop=?, trailer_id=?, rating=?, age_rating=?, "
            + "genre_id=?, popularity=?, featured=? WHERE id=?";
        try (Connection connection = DBConnection.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bindMovie(statement, movie);
            statement.setInt(18, movie.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public boolean delete(int id) {
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM movies WHERE id=?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    private void bindMovie(PreparedStatement statement, Movie movie) throws SQLException {
        statement.setString(1, movie.getTitle()); statement.setString(2, movie.getOriginalTitle());
        statement.setInt(3, movie.getReleaseYear()); statement.setInt(4, movie.getDuration());
        statement.setString(5, movie.getCountry()); statement.setString(6, movie.getDirector());
        statement.setString(7, movie.getCastNames()); statement.setString(8, movie.getSynopsis());
        statement.setString(9, movie.getTagline()); statement.setString(10, movie.getPoster());
        statement.setString(11, movie.getBackdrop()); statement.setString(12, movie.getTrailerId());
        statement.setDouble(13, movie.getRating()); statement.setString(14, movie.getAgeRating());
        statement.setInt(15, movie.getGenre().getId()); statement.setInt(16, movie.getPopularity());
        statement.setBoolean(17, movie.isFeatured());
    }

    private List<Movie> readMovies(PreparedStatement statement) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Movie movie = new Movie();
                movie.setId(rs.getInt("id")); movie.setTitle(rs.getString("title"));
                movie.setOriginalTitle(rs.getString("original_title")); movie.setReleaseYear(rs.getInt("release_year"));
                movie.setDuration(rs.getInt("duration")); movie.setCountry(rs.getString("country"));
                movie.setDirector(rs.getString("director")); movie.setCastNames(rs.getString("cast_names"));
                movie.setSynopsis(rs.getString("synopsis")); movie.setTagline(rs.getString("tagline"));
                movie.setPoster(rs.getString("poster")); movie.setBackdrop(rs.getString("backdrop"));
                movie.setTrailerId(rs.getString("trailer_id")); movie.setRating(rs.getDouble("rating"));
                movie.setAgeRating(rs.getString("age_rating"));
                movie.setPopularity(rs.getInt("popularity")); movie.setFeatured(rs.getBoolean("featured"));
                Genre genre = new Genre(); genre.setId(rs.getInt("genre_id"));
                genre.setName(rs.getString("genre_name")); genre.setSlug(rs.getString("genre_slug"));
                movie.setGenre(genre); movies.add(movie);
            }
        }
        return movies;
    }
}
