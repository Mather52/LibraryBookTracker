

public class InsufficientArgumentsException extends Exception {
    /**
 * Thrown when fewer than required command-line arguments are provided.
 */
    public InsufficientArgumentsException(String message) {
        super(message);
    }

}
