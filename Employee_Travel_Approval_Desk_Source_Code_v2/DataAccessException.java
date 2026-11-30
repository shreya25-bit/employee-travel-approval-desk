// Custom checked exception: wraps any low-level database failure (SQLException)
// so that the console layer never has to deal with JDBC classes directly.
public class DataAccessException extends Exception {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}