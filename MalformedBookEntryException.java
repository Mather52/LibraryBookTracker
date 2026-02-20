
public class MalformedBookEntryException extends BookCatalogException{
    /**
 * Thrown when a book entry is missing fields or contains invalid data.
 */
    public MalformedBookEntryException(String message) {
        super(message);
    }
}

