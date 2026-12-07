package rwh.exception;

/** Checked exception: the tank does not hold enough water for the requested usage. */
public class InsufficientWaterException extends Exception {
    public InsufficientWaterException(String message) { super(message); }
}
