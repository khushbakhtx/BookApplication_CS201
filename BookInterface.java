import java.util.Map;

// Abstraction - the interface only says WHAT a book class must be able to do.
// It doesn't say how. AbstractBook writes the real code.
public interface BookInterface {

    // default method - it already has a body here.
    // AbstractBook overrides it with a proper one (polymorphism).
    default void displayAllBooks() {
        System.out.println("No books available.");
    }

    // no body, so whatever class implements this has to write them
    Map<String, Integer> numberBooksPerGenre();

    double getTotalCost();
}
