package model.dao;

import java.sql.SQLException;

public class DataAccessException extends RuntimeException {
    public DataAccessException(Throwable cause) { super("Database operation failed", cause); }

    public boolean isDuplicateKey() {
        Throwable cause = getCause();
        if (cause instanceof SQLException) {
            String state = ((SQLException) cause).getSQLState();
            return state != null && state.startsWith("23");
        }
        return false;
    }
}
