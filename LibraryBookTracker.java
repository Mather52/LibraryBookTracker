
import java.io.*;
import java.util.*;
import java.time.LocalDateTime;

public class LibraryBookTracker {
    
    private static int validRecords = 0;
    private static int searchResults = 0;
    private static int booksAdded = 0;
    private static int errorCount = 0;

    public static void main(String[] args) throws Exception{
        String catalogPath = "";

        try {
           
            if (args.length < 2) {
                throw new InsufficientArgumentsException("Fewer than two command-line arguments provided.");
            }

            catalogPath = args[0];
           
            if (!catalogPath.endsWith(".txt")) {
                throw new InvalidFileNameException("The catalog file must end with .txt");
            }

            File file = new File(catalogPath);
            
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            file.createNewFile();

           
            List<Book> books = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    try {
                        String[] parts = line.split(":");
                        if (parts.length != 4) throw new MalformedBookEntryException("Invalid line format.");
                        
                        
                        Book book = new Book(parts[0].trim(), parts[1].trim(), parts[2].trim(), Integer.parseInt(parts[3].trim()));
                        books.add(book);
                        validRecords++;
                    } catch (Exception e) {
                        errorCount++;
                        logError(file.getParent(), line, e); 
                    }
                }
            }

           
            executeOperation(file, books, args[1]);

        } catch (BookCatalogException e) {
            errorCount++;
            System.err.println("Error: " + e.getMessage());
            logError(new File(catalogPath).getParent(), args.length > 1 ? args[1] : "N/A", e);
        } catch (IOException e) {
            System.err.println("File Error: " + e.getMessage());
        } finally {
            printStatistics();
            System.out.println("Thank you for using the Library Book Tracker.");
        }
    }

    private static void executeOperation(File file, List<Book> books, String op) throws BookCatalogException, IOException {
      
        if (op.contains(":")) {
            String[] p = op.split(":");
            if (p.length != 4) throw new MalformedBookEntryException("Add format must be Title:Author:ISBN:Copies");

            Book newBook = new Book(p[0].trim(), p[1].trim(), p[2].trim(), Integer.parseInt(p[3].trim()));
            books.add(newBook);
            Collections.sort(books); //الترتيب الأبجدي  

            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                for (Book b : books) pw.println(b.toFileString());
            }
            booksAdded = 1;
            System.out.println("Book added successfully.");
            printHeader();
            System.out.println(newBook);
        } 
       
        else if (op.matches("\\d{13}")) {
            boolean found = false;
            for (Book b : books) {
                if (b.getIsbn().equals(op)) {
                    if (found) throw new DuplicateISBNException("Duplicate ISBN found: " + op);
                    if (!found) { printHeader(); found = true; }
                    System.out.println(b);
                    searchResults = 1;
                }
            }
        } 
   
        else {
            boolean headerPrinted = false;
            for (Book b : books) {
                if (b.getTitle().toLowerCase().contains(op.toLowerCase())) {
                    if (!headerPrinted) { printHeader(); headerPrinted = true; }
                    System.out.println(b);
                    searchResults++;
                }
            }
        }
    }

    private static void logError(String directory, String offendingText, Exception e) {
        File logFile = new File(directory, "errors.log"); 
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFile, true))) {
            writer.println("[" + LocalDateTime.now() + "] INVALID: \"" + offendingText + "\" " 
                           + e.getClass().getSimpleName() + ": " + e.getMessage()); 
        } catch (IOException ignored) {}
    }

    private static void printHeader() {
        System.out.printf("%-30s %-20s %-15s %5s%n", "Title", "Author", "ISBN", "Copies"); 
        System.out.println("---------------------------------------------------------------------------");
    }

    private static void printStatistics() {
        System.out.println("\nValid records processed: " + validRecords);
        System.out.println("Search results: " + searchResults);
        System.out.println("Books added: " + booksAdded);
        System.out.println("Errors encountered: " + errorCount);
    }
}
