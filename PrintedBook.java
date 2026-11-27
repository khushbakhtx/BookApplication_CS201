import java.util.ArrayList;

// Inheritance - extends AbstractBook, so title/author/genre/bookType and all the
// parent methods come for free. Only the page stuff is written here.
// $0.50 per page.
public class PrintedBook extends AbstractBook {

    private int pages;   // encapsulation, private

    // separate list for printed books only - needed for the average and last 3
    private static ArrayList<PrintedBook> allPrintedBooks = new ArrayList<>();

    public PrintedBook(String title, String author, String genre, int pages) {
        super(title, author, genre, "Printed");   // parent constructor runs first
        this.pages = pages;
        allPrintedBooks.add(this);
    }

    // Polymorphism - this is the printed version of the parent's abstract getCost()
    @Override
    public double getCost() {
        return pages * 0.50;
    }

    public int getPages() { return pages; }

    public void setPages(int pages) {
        if (pages >= 0) {
            this.pages = pages;
        } else {
            System.out.println("Pages cannot be negative - value not changed.");
        }
    }

    public static double averagePages() {
        if (allPrintedBooks.isEmpty()) return 0;   // avoid divide by zero
        int total = 0;
        for (PrintedBook b : allPrintedBooks) {
            total += b.getPages();
        }
        // (double) so it doesn't do whole number division
        return (double) total / allPrintedBooks.size();
    }

    // books are stored in the order they were added so the last 3 are at the end
    public static void displayLast3PrintedBooks() {
        System.out.println("\n--- Last 3 Printed Books Added ---");
        int size  = allPrintedBooks.size();
        int start = Math.max(0, size - 3);
        if (size == 0) {
            System.out.println("  No printed books stored.");
            return;
        }
        for (int i = start; i < size; i++) {
            System.out.println("  " + allPrintedBooks.get(i));
        }
    }

    public static ArrayList<PrintedBook> getAllPrintedBooks() { return allPrintedBooks; }

    // reuse the parent's text then add the pages on the end
    @Override
    public String toString() {
        return super.toString() + String.format(" | Pages: %d", pages);
    }
}
