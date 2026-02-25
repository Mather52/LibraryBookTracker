import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class LibraryMultiThreaded {

    public static int validRecords = 0;
    public static int searchResults = 0;
    public static int booksAdded = 0;
    public static int errorCount = 0;

    public static void main(String[] args) {

        try {

            if (args.length < 2)
                throw new InsufficientArgumentsException(
                        "Fewer than two command-line arguments provided.");

            String catalogPath = args[0];
            String operation = args[1];

            if (!catalogPath.endsWith(".txt"))
                throw new InvalidFileNameException(
                        "The catalog file must end with .txt");

            File file = new File(catalogPath);

            if (file.getParentFile() != null)
                file.getParentFile().mkdirs();

            file.createNewFile();

            List<BookMul> books = new ArrayList<>();

            // Thread 1 
            FileReader readerTask = new FileReader(file, books);

            Thread fileThread = new Thread(readerTask);
            fileThread.start();
            fileThread.join();   // WAIT until reading finishes

            // Thread 2 
            OperationAnalyzer analyzerTask = new OperationAnalyzer(file, books, operation);

            Thread opThread = new Thread(analyzerTask);
            opThread.start();
            opThread.join();     // WAIT until operation finishes

        } catch (BookCatalogException e) {
            errorCount++;
            System.err.println("Error: " + e.getMessage());
            logGlobalError(args.length > 1 ? args[1] : "N/A", e);
        } catch (Exception e) {
            System.err.println("Unexpected Error: " + e.getMessage());
        }

        printStatistics();
        System.out.println("Thank you for using the Library Book Tracker.");
    }

    public static void printStatistics() {
        System.out.println("\nValid records processed: " + validRecords);
        System.out.println("Search results: " + searchResults);
        System.out.println("Books added: " + booksAdded);
        System.out.println("Errors encountered: " + errorCount);
    }
    private static void logGlobalError(String text, Exception e) {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter("errors.log", true))) {
            writer.println("[" + java.time.LocalDateTime.now() + "] GLOBAL ERROR: \"" + text + "\" "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
        } catch (java.io.IOException ignored) {}
    }
}