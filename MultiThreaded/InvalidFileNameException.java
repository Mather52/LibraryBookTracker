

public class InvalidFileNameException extends BookCatalogException {
    /**
 * Thrown when the catalog file name does not end with .txt
 */
    public InvalidFileNameException(String message) {
        super(message);
    }

}
