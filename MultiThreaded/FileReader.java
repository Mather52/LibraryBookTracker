

import java.io.*;
import java.time.LocalDateTime;
import java.util.List;

public class FileReader implements Runnable {

    private File file;
    private List<BookMul> books;

    public FileReader(File file, List<BookMul> books) {
        this.file = file;
        this.books = books;
    }

    @Override
    public void run() {
     System.out.println("Thread 1: Starting to read catalog file...");
        try (BufferedReader reader = new BufferedReader(new java.io.FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                try {
                    String[] parts = line.split(":");

                    if (parts.length != 4)
                        throw new MalformedBookEntryException("Invalid line format");
                    
                    if (!parts[2].trim().matches("\\d{13}"))
                        throw new InvalidISBNException(
                                "ISBN must be exactly 13 digits.");

                    BookMul book = new BookMul(
                            parts[0].trim(),
                            parts[1].trim(),
                            parts[2].trim(),
                            Integer.parseInt(parts[3].trim())
                    );

                    books.add(book);
                    LibraryMultiThreaded.validRecords++;

                } catch (BookCatalogException e) {
                    LibraryMultiThreaded.errorCount++;
                    logError(line, e);
                }
            }

        } catch (IOException e) {
            System.err.println("File Reading Error: " + e.getMessage());
        }
        System.out.println("Thread 1: Finished reading.");
    }

    private void logError(String text, Exception e) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("errors.log", true))) {
           writer.println("[" + LocalDateTime.now() + "] INVALID: \"" + text + "\" " 
               + e.getClass().getSimpleName() + ": " + e.getMessage());
        } catch (IOException ignored) {}
    }
}