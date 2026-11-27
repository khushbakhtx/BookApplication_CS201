import java.util.ArrayList;

// Same idea as PrintedBook but measured in minutes instead of pages.
// Inheritance - extends AbstractBook. $0.25 per minute (half a page).
public class AudioBook extends AbstractBook {

    private int durationMinutes;   // private - encapsulation

    private static ArrayList<AudioBook> allAudioBooks = new ArrayList<>();

    public AudioBook(String title, String author, String genre, int durationMinutes) {
        super(title, author, genre, "Audio");
        this.durationMinutes = durationMinutes;
        allAudioBooks.add(this);
    }

    // Polymorphism - same method name as PrintedBook.getCost() but different formula
    @Override
    public double getCost() {
        return durationMinutes * 0.25;
    }

    public int getDurationMinutes() { return durationMinutes; }

    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes >= 0) {
            this.durationMinutes = durationMinutes;
        } else {
            System.out.println("Duration cannot be negative - value not changed.");
        }
    }

    public static double averageDuration() {
        if (allAudioBooks.isEmpty()) return 0;
        int total = 0;
        for (AudioBook b : allAudioBooks) {
            total += b.getDurationMinutes();
        }
        return (double) total / allAudioBooks.size();
    }

    public static void displayLast3AudioBooks() {
        System.out.println("\n--- Last 3 Audio Books Added ---");
        int size  = allAudioBooks.size();
        int start = Math.max(0, size - 3);
        if (size == 0) {
            System.out.println("  No audio books stored.");
            return;
        }
        for (int i = start; i < size; i++) {
            System.out.println("  " + allAudioBooks.get(i));
        }
    }

    public static ArrayList<AudioBook> getAllAudioBooks() { return allAudioBooks; }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Duration: %d min", durationMinutes);
    }
}
