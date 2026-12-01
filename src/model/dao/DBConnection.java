package model.dao;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Package-private: chỉ các DAO được mở kết nối. Mỗi truy vấn tự đóng tài nguyên. */
final class DBConnection {
    private static final Properties CONFIG = loadConfig();
    private DBConnection() { }

    private static Properties loadConfig() {
        Properties properties = new Properties();
        try (InputStream stream = DBConnection.class.getResourceAsStream("database.properties")) {
            if (stream != null) {
                properties.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
            }
            Class.forName("org.mariadb.jdbc.Driver");
            return properties;
        } catch (Exception e) { throw new DataAccessException(e); }
    }

    private static String setting(String key, String fallback) {
        String environment = System.getenv("CINE_" + key.toUpperCase());
        return environment == null ? CONFIG.getProperty("db." + key, fallback) : environment;
    }

    static Connection open() throws SQLException {
        return DriverManager.getConnection(
            setting("url", "jdbc:mariadb://localhost:3306/cineverse?connectTimeout=5000&socketTimeout=10000"),
            setting("user", "root"), setting("password", ""));
    }
}
