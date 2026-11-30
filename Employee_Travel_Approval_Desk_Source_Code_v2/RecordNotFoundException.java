// Custom checked exception: thrown when a requested record does not exist,
// or when an operation is not allowed in the record's current state.
public class RecordNotFoundException extends Exception {
    public RecordNotFoundException(String message) {
        super(message);
    }
}