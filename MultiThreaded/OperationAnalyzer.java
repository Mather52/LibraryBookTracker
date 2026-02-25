import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public class OperationAnalyzer implements Runnable {

    private File file;
    private List<BookMul> books;
    private String operation;

    public OperationAnalyzer(File file,
                             List<BookMul> books,
                             String operation) {
        this.file = file;
        this.books = books;
        this.operation = operation;
    }

    @Override
    public void run() {
      System.out.println("Thread 2: Starting analysis for operation: " + operation);
        try {

            //  ADD BOOK 
            if (operation.contains(":")) {

                String[] p = operation.split(":");

                if (p.length != 4)
                    throw new MalformedBookEntryException(
                            "Add format must be Title:Author:ISBN:Copies");

                if (!p[2].trim().matches("\\d{13}"))
                    throw new InvalidISBNException(
                            "ISBN must be exactly 13 digits.");

                // Check duplicate ISBN
                for (BookMul b : books) {
                    if (b.getIsbn().equals(p[2].trim()))
                        throw new DuplicateISBNException(
                                "Duplicate ISBN found: " + p[2]);
                }

                BookMul newBook = new BookMul(
                        p[0].trim(),
                        p[1].trim(),
                        p[2].trim(),
                        Integer.parseInt(p[3].trim())
                );

                books.add(newBook);
                Collections.sort(books);

                try (PrintWriter pw =
                             new PrintWriter(new FileWriter(file))) {
                    for (BookMul b : books)
                        pw.println(b.toFileString());
                }

                LibraryMultiThreaded.booksAdded = 1;

                System.out.println("Book added successfully.");
                printHeader();
                System.out.println(newBook);
            }

            // ===== SEARCH BY ISBN =====
            else if (operation.matches("\\d{13}")) {

                boolean found = false;

                for (BookMul b : books) {
                    if (b.getIsbn().equals(operation)) {

                        if (found)
                            throw new DuplicateISBNException(
                                    "Duplicate ISBN found: " + operation);

                        printHeader();
                        System.out.println(b);
                        LibraryMultiThreaded.searchResults++;
                        found = true;
                    }
                }
            }

            // SEARCH BY TITLE 
            else {

                boolean headerPrinted = false;

                for (BookMul b : books) {
                    if (b.getTitle()
                            .toLowerCase()
                            .contains(operation.toLowerCase())) {

                        if (!headerPrinted) {
                            printHeader();
                            headerPrinted = true;
                        }

                        System.out.println(b);
                        LibraryMultiThreaded.searchResults++;
                    }
                }
            }

        } catch (BookCatalogException e) {
            LibraryMultiThreaded.errorCount++;
            System.err.println("Operation Error: " + e.getMessage());
            logError(operation, e);
        } catch (Exception e) {
            System.err.println("Unexpected Error: " + e.getMessage());
        }
    }

    private void printHeader() {
        System.out.printf("%-30s %-20s %-15s %5s%n",
                "Title", "Author", "ISBN", "Copies");
        System.out.println("---------------------------------------------------------------");
    }
    private void logError(String text, Exception e) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("errors.log", true))) {
            writer.println("[" + LocalDateTime.now() + "] INVALID OPERATION: \"" + text + "\" "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
        } catch (IOException ignored) {}
       
}
}