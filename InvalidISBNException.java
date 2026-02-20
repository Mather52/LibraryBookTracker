
public class InvalidISBNException  extends BookCatalogException{
    /**
 * Thrown when ISBN is not exactly 13 numeric digits.
 */ 
    public InvalidISBNException(String message) {
        super(message);
    }
}

