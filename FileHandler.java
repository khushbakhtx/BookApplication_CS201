import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// Handles writing books to a file and reading them back.
// Abstraction - the menu just calls saveToCSV/loadFromCSV and doesn't deal with
// any of the file stuff itself.
// Format: Title,Author,Genre,BookType,Pages,Duration_Minutes,Cost
public class FileHandler {

    private static final String HEADER =
        "Title,Author,Genre,BookType,Pages,Duration_Minutes,Cost";

    public static void saveToCSV(String filename) {
        // try-with-resources, closes the file automatically
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println(HEADER);

            for (AbstractBook book : AbstractBook.getAllBooks()) {
                // Polymorphism - instanceof finds out what the object really is
                // at runtime, so we know whether to write pages or minutes
                if (book instanceof PrintedBook) {
                    PrintedBook pb = (PrintedBook) book;
                    writer.printf("%s,%s,%s,Printed,%d,null,%.2f%n",
                            pb.getTitle(), pb.getAuthor(), pb.getGenre(),
                            pb.getPages(), pb.getCost());
                } else if (book instanceof AudioBook) {
                    AudioBook ab = (AudioBook) book;
                    writer.printf("%s,%s,%s,Audio,null,%d,%.2f%n",
                            ab.getTitle(), ab.getAuthor(), ab.getGenre(),
                            ab.getDurationMinutes(), ab.getCost());
                }
            }
            System.out.println("Data saved successfully to: " + filename);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    public static void loadFromCSV(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("File not found: " + filename);
            return;
        }

        // clear first, otherwise loading twice duplicates everything
        AbstractBook.getAllBooks().clear();
        PrintedBook.getAllPrintedBooks().clear();
        AudioBook.getAllAudioBooks().clear();

        try (Scanner fileScanner = new Scanner(file)) {
            if (fileScanner.hasNextLine()) {
                fileScanner.nextLine();   // skip header row
            }

            int count = 0;
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (line.isEmpty()) continue;

                // split the line into an array, parts[0]=title, parts[1]=author etc
                String[] parts = line.split(",");
                if (parts.length < 6) continue;

                String title    = parts[0].trim();
                String author   = parts[1].trim();
                String genre    = parts[2].trim();
                String bookType = parts[3].trim();

                try {
                    if (bookType.equalsIgnoreCase("Printed")) {
                        int pages = Integer.parseInt(parts[4].trim());
                        new PrintedBook(title, author, genre, pages);
                    } else if (bookType.equalsIgnoreCase("Audio")) {
                        int duration = Integer.parseInt(parts[5].trim());
                        new AudioBook(title, author, genre, duration);
                    }
                    count++;
                } catch (NumberFormatException e) {
                    System.out.println("Skipping invalid row: " + line);
                }
            }
            System.out.println(count + " book(s) loaded from: " + filename);
        } catch (IOException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }
}
