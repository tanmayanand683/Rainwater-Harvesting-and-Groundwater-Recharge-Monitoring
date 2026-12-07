package rwh.exception;

/** Wraps SQLException so the rest of the application does not depend on JDBC details. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
