package rwh.exception;

/** Thrown when user input or a model value is invalid (negative area, bad date, ...). */
public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) { super(message); }
}
