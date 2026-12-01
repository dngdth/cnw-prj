package model.dao;

public class DataAccessException extends RuntimeException {
    public DataAccessException(Throwable cause) { super("Database operation failed", cause); }
}
