package model.dao;

import model.bean.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Chỉ BO gọi DAO. Mọi truy vấn JDBC của bảng users nằm trong lớp này. */
public class UserDAO {
    private static final String SELECT = "SELECT id, username, full_name, password_hash, role, created_at FROM users ";

    public User findByUsername(String username) {
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE username = ?")) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? readUser(rs) : null;
            }
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public boolean existsByUsername(String username) {
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement("SELECT 1 FROM users WHERE username = ? LIMIT 1")) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    public int insert(User user) {
        String sql = "INSERT INTO users (username, full_name, password_hash, role) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getFullName());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole());
            if (statement.executeUpdate() != 1) { throw new SQLException("User was not inserted"); }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) { throw new SQLException("Missing generated user ID"); }
                return keys.getInt(1);
            }
        } catch (SQLException e) { throw new DataAccessException(e); }
    }

    private User readUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setFullName(rs.getString("full_name"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}
