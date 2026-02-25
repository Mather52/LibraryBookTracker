

public class BookMul implements Comparable<BookMul> {
    private final String title;
    private final String author;
    private final String isbn;
    private final int copies;

    public BookMul(String title, String author, String isbn, int copies) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.copies = copies;
    }
    public String getTitle() { return title; }
    public String getAuthor(){return author;}
    public String getIsbn() { return isbn; }
    public int getCopies(){return copies;}

    @Override
    public int compareTo(BookMul other) {
        return this.title.compareToIgnoreCase(other.title);
    }
    public String toFileString() {
        return title + ":" + author + ":" + isbn + ":" + copies;
    }
    @Override
    public String toString() {
        return String.format("%-30s %-20s %-15s %5d", title, author, isbn, copies);
    }
 
    
}
