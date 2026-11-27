import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

// Parent class for both book types.
// Abstraction - class is abstract so you can't create it directly, and getCost()
// is left empty for the subclasses to fill in.
// Inheritance - PrintedBook and AudioBook extend this.
public abstract class AbstractBook implements BookInterface {

    // Encapsulation - all private, outside code has to use the getters/setters
    private String title;
    private String author;
    private String genre;
    private String bookType;

    // static = one single list shared by the whole program, not one per object
    protected static ArrayList<AbstractBook> allBooks = new ArrayList<>();

    public AbstractBook(String title, String author, String genre, String bookType) {
        this.title    = title;
        this.author   = author;
        this.genre    = genre;
        this.bookType = bookType;
        allBooks.add(this);   // every new book adds itself to the shared list
    }

    // Abstraction - no body. Each subclass must write its own price formula.
    public abstract double getCost();

    // Polymorphism - book is typed AbstractBook but getCost() runs whichever
    // version belongs to the real object (printed or audio).
    @Override
    public double getTotalCost() {
        double total = 0;
        for (AbstractBook book : allBooks) {
            total += book.getCost();
        }
        return total;
    }

    @Override
    public Map<String, Integer> numberBooksPerGenre() {
        Map<String, Integer> genreCount = new LinkedHashMap<>();
        for (AbstractBook book : allBooks) {
            String g = book.getGenre();
            // take current count (or 0 if genre is new) and add 1
            genreCount.put(g, genreCount.getOrDefault(g, 0) + 1);
        }
        return genreCount;
    }

    // overrides the default version from the interface - polymorphism
    @Override
    public void displayAllBooks() {
        if (allBooks.isEmpty()) {
            System.out.println("No books stored.");
            return;
        }
        System.out.println("\n========== ALL BOOKS ==========");
        for (AbstractBook book : allBooks) {
            System.out.println(book);
            System.out.println("--------------------------------");
        }
    }

    public static void displayLast6Books() {
        System.out.println("\n--- Last 6 Books Added (All Types) ---");
        int size  = allBooks.size();
        int start = Math.max(0, size - 6);   // max(0,..) so it can't go negative
        if (size == 0) {
            System.out.println("  No books stored.");
            return;
        }
        for (int i = start; i < size; i++) {
            System.out.println("  " + allBooks.get(i));
        }
    }

    // getters - the only way to read the private fields
    public String getTitle()    { return title;    }
    public String getAuthor()   { return author;   }
    public String getGenre()    { return genre;    }
    public String getBookType() { return bookType; }

    // setters check the value first, that's the point of keeping fields private
    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title;
        } else {
            System.out.println("Invalid title - value not changed.");
        }
    }

    public void setAuthor(String author) {
        if (author != null && !author.trim().isEmpty()) {
            this.author = author;
        } else {
            System.out.println("Invalid author - value not changed.");
        }
    }

    public void setGenre(String genre) {
        if (genre != null && !genre.trim().isEmpty()) {
            this.genre = genre;
        } else {
            System.out.println("Invalid genre - value not changed.");
        }
    }

    public static ArrayList<AbstractBook> getAllBooks() { return allBooks; }

    @Override
    public String toString() {
        return String.format(
            "Title: %-30s | Author: %-20s | Genre: %-20s | Type: %-7s | Cost: $%.2f",
            title, author, genre, bookType, getCost());
    }
}
