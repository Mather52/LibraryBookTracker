
public class DuplicateISBNException extends BookCatalogException {
/**
 * Thrown when more than one book with same ISBN is found.
 */
    public DuplicateISBNException(String message) {
        super(message);
    }
}