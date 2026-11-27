import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;

// Main class with the menu.
// Abstraction - this class never calculates a price or touches a file itself,
// it just asks AbstractBook and FileHandler to do it.
// Encapsulation - everything except main() is private.
public class BookApplication {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("       CS 201 - Book Application           ");
        System.out.println("       Illinois Institute of Technology    ");
        System.out.println("===========================================");

        FileHandler.loadFromCSV("sample.txt");

        int choice;
        // do-while so the menu always shows at least once
        do {
            printMenu();
            choice = readInt("Enter choice: ");
            switch (choice) {
                case 1: addBook();           break;
                case 2: searchBooks();       break;
                case 3: sortBooks();         break;
                case 4: displayStatistics(); break;
                case 5: saveData();          break;
                case 6: loadData();          break;
                case 7: displayAllBooks();   break;
                case 8: showLastBooks();     break;
                case 9: editBook();          break;
                case 0: System.out.println("\nGoodbye!"); break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n------- MAIN MENU -------");
        System.out.println("1. Add Book");
        System.out.println("2. Search Books");
        System.out.println("3. Sort Books");
        System.out.println("4. Display Statistics");
        System.out.println("5. Save Data to File");
        System.out.println("6. Load Data from File");
        System.out.println("7. Display All Books");
        System.out.println("8. Show Last Books Added");
        System.out.println("9. Edit a Book");
        System.out.println("0. Exit");
        System.out.println("-------------------------");
    }

    private static void addBook() {
        System.out.println("\n--- Add Book ---");
        System.out.print("Title  : ");
        String title = scanner.nextLine().trim();

        System.out.print("Author : ");
        String author = scanner.nextLine().trim();

        System.out.print("Genre  : ");
        String genre = scanner.nextLine().trim();

        System.out.println("Type   : 1 = Printed Book,  2 = Audio Book");
        int type = readInt("Choice : ");

        if (type == 1) {
            int pages = readInt("Number of pages: ");
            new PrintedBook(title, author, genre, pages);
            System.out.printf("Printed book added! Computed cost: $%.2f%n", pages * 0.50);

        } else if (type == 2) {
            int duration = readInt("Duration (minutes): ");
            new AudioBook(title, author, genre, duration);
            System.out.printf("Audio book added! Computed cost: $%.2f%n", duration * 0.25);

        } else {
            System.out.println("Invalid type. Book not added.");
        }
    }

    private static void searchBooks() {
        System.out.println("\n--- Search Books ---");
        System.out.println("1. By Title  (partial match allowed)");
        System.out.println("2. By Author");
        System.out.println("3. By Genre");
        System.out.println("4. By Type  (Printed / Audio)");
        int choice = readInt("Choice: ");

        System.out.print("Search term: ");
        String term = scanner.nextLine().trim().toLowerCase();

        ArrayList<AbstractBook> results = new ArrayList<>();

        for (AbstractBook book : AbstractBook.getAllBooks()) {
            boolean match = false;
            switch (choice) {
                // contains() = partial match, toLowerCase so caps don't matter
                case 1: match = book.getTitle().toLowerCase().contains(term);    break;
                case 2: match = book.getAuthor().toLowerCase().contains(term);   break;
                case 3: match = book.getGenre().toLowerCase().contains(term);    break;
                case 4: match = book.getBookType().toLowerCase().contains(term); break;
            }
            if (match) results.add(book);
        }

        if (results.isEmpty()) {
            System.out.println("No books matched your search.");
        } else {
            System.out.println("\n" + results.size() + " result(s) found:");
            for (AbstractBook book : results) {
                // polymorphism, prints the right version with the right cost
                System.out.println("  " + book);
            }
        }
    }

    private static void sortBooks() {
        System.out.println("\n--- Sort Books ---");
        System.out.println("1. By Title  (A -> Z)");
        System.out.println("2. By Author (A -> Z)");
        System.out.println("3. By Cost   (Low -> High)");
        System.out.println("4. By Genre  (A -> Z)");
        int choice = readInt("Choice: ");

        // copy the list, sorting the real one would break the "last 3 added" feature
        ArrayList<AbstractBook> sorted = new ArrayList<>(AbstractBook.getAllBooks());

        switch (choice) {
            case 1:
                sorted.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
                break;
            case 2:
                sorted.sort((a, b) -> a.getAuthor().compareToIgnoreCase(b.getAuthor()));
                break;
            case 3:
                sorted.sort((a, b) -> Double.compare(a.getCost(), b.getCost()));
                break;
            case 4:
                sorted.sort((a, b) -> a.getGenre().compareToIgnoreCase(b.getGenre()));
                break;
            default:
                System.out.println("Invalid choice.");
                return;
        }

        System.out.println("\nSorted results:");
        for (AbstractBook book : sorted) {
            System.out.println("  " + book);
        }
    }

    private static void displayStatistics() {
        ArrayList<AbstractBook> books = AbstractBook.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books stored yet.");
            return;
        }

        // getTotalCost and numberBooksPerGenre are instance methods so we call
        // them through any one book
        AbstractBook ref = books.get(0);

        System.out.println("\n============ STATISTICS ============");
        System.out.println("Total books stored      : " + books.size());
        System.out.printf( "Total cost of all books : $%.2f%n", ref.getTotalCost());

        System.out.println("\nBooks per genre:");
        Map<String, Integer> genreCounts = ref.numberBooksPerGenre();
        for (Map.Entry<String, Integer> entry : genreCounts.entrySet()) {
            System.out.printf("  %-20s : %d%n", entry.getKey(), entry.getValue());
        }

        System.out.printf("%nPrinted books : %d  |  Avg pages    : %.1f%n",
                PrintedBook.getAllPrintedBooks().size(), PrintedBook.averagePages());
        System.out.printf("Audio books   : %d  |  Avg duration : %.1f min%n",
                AudioBook.getAllAudioBooks().size(), AudioBook.averageDuration());

        PrintedBook.displayLast3PrintedBooks();
        AudioBook.displayLast3AudioBooks();
        System.out.println("====================================");
    }

    private static void saveData() {
        System.out.print("Enter filename to save (e.g., books.csv): ");
        String filename = scanner.nextLine().trim();
        if (filename.isEmpty()) filename = "books.csv";
        FileHandler.saveToCSV(filename);
    }

    private static void loadData() {
        System.out.print("Enter filename to load (e.g., sample.txt): ");
        String filename = scanner.nextLine().trim();
        if (filename.isEmpty()) filename = "sample.txt";
        FileHandler.loadFromCSV(filename);
    }

    private static void displayAllBooks() {
        ArrayList<AbstractBook> books = AbstractBook.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books stored.");
            return;
        }
        // runs AbstractBook's override, not the interface default - polymorphism
        books.get(0).displayAllBooks();
        System.out.printf("Total: %d book(s)  |  Total cost: $%.2f%n",
                books.size(), books.get(0).getTotalCost());
    }

    private static void showLastBooks() {
        AbstractBook.displayLast6Books();
        PrintedBook.displayLast3PrintedBooks();
        AudioBook.displayLast3AudioBooks();
    }

    private static void editBook() {
        ArrayList<AbstractBook> books = AbstractBook.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books stored.");
            return;
        }

        System.out.println("\n--- Edit a Book ---");
        for (int i = 0; i < books.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + books.get(i).getTitle());
        }

        int index = readInt("Book number to edit: ") - 1;
        if (index < 0 || index >= books.size()) {
            System.out.println("Invalid book number.");
            return;
        }
        AbstractBook book = books.get(index);

        System.out.println("1. Title   2. Author   3. Genre   4. Pages/Duration");
        int field = readInt("Field to change: ");

        // Encapsulation - fields are private so the setters are the only way in,
        // and they reject bad values
        switch (field) {
            case 1:
                System.out.print("New title: ");
                book.setTitle(scanner.nextLine().trim());
                break;
            case 2:
                System.out.print("New author: ");
                book.setAuthor(scanner.nextLine().trim());
                break;
            case 3:
                System.out.print("New genre: ");
                book.setGenre(scanner.nextLine().trim());
                break;
            case 4:
                if (book instanceof PrintedBook) {
                    ((PrintedBook) book).setPages(readInt("New page count: "));
                } else if (book instanceof AudioBook) {
                    ((AudioBook) book).setDurationMinutes(readInt("New duration (min): "));
                }
                break;
            default:
                System.out.println("Invalid field.");
                return;
        }

        System.out.println("Updated: " + book);
    }

    // keeps asking until the user actually types a number
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
