// Custom checked exception: thrown when a business rule (BR-01..BR-08) is violated.
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}