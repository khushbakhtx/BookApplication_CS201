import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;

// Automated test harness for the Book Application.
// Covers the six test categories required for the project demonstration.
// Run with:  java TestRunner
// When every test passes, the results table is written into README.md.
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;
    private static final StringBuilder table = new StringBuilder();
    private static final String TEST_FILE = "test_data.csv";

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   Book Application - Automated Tests    ");
        System.out.println("=========================================");

        testLastNLogic();
        testEdgeCases();
        testLargeValues();
        testGenreCounting();
        testSearching();
        testFilePersistence();

        cleanUp();
        summary();
    }

    // =====================================================================
    // 1. LAST N LOGIC - add 8+ books, verify last 6 / last 3 / last 3
    // =====================================================================
    private static void testLastNLogic() {
        group("1. Last N Logic");

        FileHandler.loadFromCSV("sample.txt");

        check("sample.txt provides 8 or more books",
              AbstractBook.getAllBooks().size() >= 8,
              ">= 8", AbstractBook.getAllBooks().size() + " books");

        // Capture what displayLast6Books() actually prints
        String out = capture(new Runnable() {
            public void run() { AbstractBook.displayLast6Books(); }
        });

        check("last 6 includes Project Hail Mary (position 5)",
              out.contains("Project Hail Mary"), "present", found(out, "Project Hail Mary"));
        check("last 6 includes Design Patterns (position 10)",
              out.contains("Design Patterns"), "present", found(out, "Design Patterns"));
        check("last 6 excludes Clean Code (position 1)",
              !out.contains("Clean Code"), "absent", found(out, "Clean Code"));
        check("last 6 excludes Atomic Habits (position 3)",
              !out.contains("Atomic Habits"), "absent", found(out, "Atomic Habits"));

        String printedOut = capture(new Runnable() {
            public void run() { PrintedBook.displayLast3PrintedBooks(); }
        });
        check("last 3 printed includes Thinking in Java",
              printedOut.contains("Thinking in Java"), "present", found(printedOut, "Thinking in Java"));
        check("last 3 printed includes Design Patterns",
              printedOut.contains("Design Patterns"), "present", found(printedOut, "Design Patterns"));
        check("last 3 printed excludes Clean Code",
              !printedOut.contains("Clean Code"), "absent", found(printedOut, "Clean Code"));

        String audioOut = capture(new Runnable() {
            public void run() { AudioBook.displayLast3AudioBooks(); }
        });
        check("last 3 audio includes The Hobbit",
              audioOut.contains("The Hobbit"), "present", found(audioOut, "The Hobbit"));
        check("last 3 audio includes Project Hail Mary",
              audioOut.contains("Project Hail Mary"), "present", found(audioOut, "Project Hail Mary"));
        check("last 3 audio excludes Atomic Habits",
              !audioOut.contains("Atomic Habits"), "absent", found(audioOut, "Atomic Habits"));
    }

    // =====================================================================
    // 2. EDGE CASES - 0 pages and 0 minutes must both cost exactly 0
    // =====================================================================
    private static void testEdgeCases() {
        group("2. Edge Cases");

        PrintedBook zeroPages = new PrintedBook("Zero Pages Test", "Test Author", "Testing", 0);
        AudioBook  zeroMins   = new AudioBook("Zero Minutes Test", "Test Author", "Testing", 0);

        checkCost("printed book with 0 pages costs $0.00", 0.00, zeroPages.getCost());
        checkCost("audiobook with 0 minutes costs $0.00", 0.00, zeroMins.getCost());

        check("0-page book still stores 0 pages",
              zeroPages.getPages() == 0, "0", String.valueOf(zeroPages.getPages()));
        check("0-minute audiobook still stores 0 minutes",
              zeroMins.getDurationMinutes() == 0, "0", String.valueOf(zeroMins.getDurationMinutes()));
    }

    // =====================================================================
    // 3. LARGE VALUES - 1000 pages and 2000 minutes
    // =====================================================================
    private static void testLargeValues() {
        group("3. Large Values");

        PrintedBook big  = new PrintedBook("Big Book", "Test Author", "Reference", 1000);
        AudioBook   lng  = new AudioBook("Long Audio", "Test Author", "Reference", 2000);

        checkCost("1000-page book costs 1000 x $0.50", 500.00, big.getCost());
        checkCost("2000-minute audiobook costs 2000 x $0.25", 500.00, lng.getCost());

        check("audio minute rate is half the page rate",
              Math.abs((lng.getCost() / 2000) * 2 - (big.getCost() / 1000)) < 0.0001,
              "0.25 x 2 = 0.50", "confirmed");
    }

    // =====================================================================
    // 4. GENRE COUNTING - books spread across several genres
    // =====================================================================
    private static void testGenreCounting() {
        group("4. Genre Counting");

        AbstractBook any = AbstractBook.getAllBooks().get(0);
        Map<String, Integer> counts = any.numberBooksPerGenre();

        checkInt("Programming has 3 books", 3, counts.get("Programming"));
        checkInt("Testing has 2 books", 2, counts.get("Testing"));
        checkInt("Reference has 2 books", 2, counts.get("Reference"));
        checkInt("Fantasy has 1 book", 1, counts.get("Fantasy"));

        int sum = 0;
        for (int n : counts.values()) sum += n;
        checkInt("genre counts add up to the total book count",
                 AbstractBook.getAllBooks().size(), sum);

        checkCost("total cost of all 14 books", 3831.00, any.getTotalCost());
    }

    // =====================================================================
    // 5. SEARCHING - by genre and by author
    // =====================================================================
    private static void testSearching() {
        group("5. Searching Validation");

        ArrayList<AbstractBook> byGenre = searchByGenre("programming");
        checkInt("search by genre 'programming' finds 3", 3, byGenre.size());

        ArrayList<AbstractBook> byAuthor = searchByAuthor("martin");
        checkInt("search by author 'martin' finds 1", 1, byAuthor.size());
        check("author search returns Clean Code",
              byAuthor.size() == 1 && byAuthor.get(0).getTitle().equals("Clean Code"),
              "Clean Code", byAuthor.isEmpty() ? "nothing" : byAuthor.get(0).getTitle());

        ArrayList<AbstractBook> partial = searchByAuthor("TEST AUTHOR");
        checkInt("author search ignores capitals, finds 4 test books", 4, partial.size());

        ArrayList<AbstractBook> none = searchByGenre("nonexistent");
        checkInt("search for a missing genre finds 0", 0, none.size());
    }

    // =====================================================================
    // 6. FILE PERSISTENCE - save, restart, reload, verify
    // =====================================================================
    private static void testFilePersistence() {
        group("6. File Persistence");

        int countBefore  = AbstractBook.getAllBooks().size();
        double costBefore = AbstractBook.getAllBooks().get(0).getTotalCost();

        // Change a title through the setter so we can prove the edit survives
        AbstractBook first = AbstractBook.getAllBooks().get(0);
        first.setTitle("Clean Code EDITED");

        FileHandler.saveToCSV(TEST_FILE);
        check("save produced a file", Files.exists(Paths.get(TEST_FILE)),
              "file exists", Files.exists(Paths.get(TEST_FILE)) ? "exists" : "missing");

        // Simulate restarting the program: wipe every list in memory
        AbstractBook.getAllBooks().clear();
        PrintedBook.getAllPrintedBooks().clear();
        AudioBook.getAllAudioBooks().clear();
        checkInt("after simulated restart memory is empty", 0, AbstractBook.getAllBooks().size());

        FileHandler.loadFromCSV(TEST_FILE);

        checkInt("all books reloaded", countBefore, AbstractBook.getAllBooks().size());
        checkInt("printed books reloaded", 8, PrintedBook.getAllPrintedBooks().size());
        checkInt("audio books reloaded", 6, AudioBook.getAllAudioBooks().size());
        checkCost("total cost unchanged after reload",
                  costBefore, AbstractBook.getAllBooks().get(0).getTotalCost());

        ArrayList<AbstractBook> edited = searchByTitle("edited");
        checkInt("the edited title survived the round trip", 1, edited.size());

        ArrayList<AbstractBook> bigBook = searchByTitle("Big Book");
        check("1000-page book kept its page count after reload",
              bigBook.size() == 1 && ((PrintedBook) bigBook.get(0)).getPages() == 1000,
              "1000 pages",
              bigBook.isEmpty() ? "not found" : ((PrintedBook) bigBook.get(0)).getPages() + " pages");
        check("0-minute audiobook still costs $0.00 after reload",
              searchByTitle("Zero Minutes").size() == 1
                  && searchByTitle("Zero Minutes").get(0).getCost() == 0.0,
              "$0.00",
              searchByTitle("Zero Minutes").isEmpty() ? "not found"
                  : String.format("$%.2f", searchByTitle("Zero Minutes").get(0).getCost()));
    }

    // =====================================================================
    // Search helpers - same matching rule BookApplication.searchBooks() uses
    // =====================================================================
    private static ArrayList<AbstractBook> searchByGenre(String term) {
        ArrayList<AbstractBook> hits = new ArrayList<>();
        for (AbstractBook b : AbstractBook.getAllBooks()) {
            if (b.getGenre().toLowerCase().contains(term.toLowerCase())) hits.add(b);
        }
        return hits;
    }

    private static ArrayList<AbstractBook> searchByAuthor(String term) {
        ArrayList<AbstractBook> hits = new ArrayList<>();
        for (AbstractBook b : AbstractBook.getAllBooks()) {
            if (b.getAuthor().toLowerCase().contains(term.toLowerCase())) hits.add(b);
        }
        return hits;
    }

    private static ArrayList<AbstractBook> searchByTitle(String term) {
        ArrayList<AbstractBook> hits = new ArrayList<>();
        for (AbstractBook b : AbstractBook.getAllBooks()) {
            if (b.getTitle().toLowerCase().contains(term.toLowerCase())) hits.add(b);
        }
        return hits;
    }

    // =====================================================================
    // Test plumbing
    // =====================================================================

    // Runs code with System.out redirected, returns whatever it printed
    private static String capture(Runnable r) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            r.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }

    private static String found(String haystack, String needle) {
        return haystack.contains(needle) ? "present" : "absent";
    }

    private static void group(String name) {
        System.out.println("\n--- " + name + " ---");
        table.append("\n### ").append(name).append("\n\n");
        table.append("| Test | Expected | Actual | Result |\n");
        table.append("|---|---|---|---|\n");
    }

    private static void check(String desc, boolean ok, String expected, String actual) {
        if (ok) passed++; else failed++;
        System.out.printf("  [%s] %s%n", ok ? "PASS" : "FAIL", desc);
        if (!ok) System.out.printf("         expected %s but got %s%n", expected, actual);
        table.append("| ").append(desc)
             .append(" | `").append(expected)
             .append("` | `").append(actual)
             .append("` | ").append(ok ? "PASS" : "**FAIL**").append(" |\n");
    }

    private static void checkInt(String desc, int expected, Integer actual) {
        int a = (actual == null) ? -1 : actual;
        check(desc, a == expected, String.valueOf(expected), String.valueOf(a));
    }

    private static void checkCost(String desc, double expected, double actual) {
        check(desc, Math.abs(expected - actual) < 0.001,
              String.format("$%.2f", expected), String.format("$%.2f", actual));
    }

    private static void cleanUp() {
        try {
            Files.deleteIfExists(Paths.get(TEST_FILE));
        } catch (IOException e) {
            System.out.println("Could not delete " + TEST_FILE + ": " + e.getMessage());
        }
    }

    private static void summary() {
        int total = passed + failed;
        System.out.println("\n=========================================");
        System.out.printf("  %d of %d tests passed%n", passed, total);
        System.out.println("=========================================");

        if (failed == 0) {
            System.out.println("All tests passed - writing results to README.md");
            writeReadme(total);
        } else {
            System.out.println(failed + " test(s) FAILED - README.md was not updated.");
        }
    }

    private static void writeReadme(int total) {
        String stamp = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());

        StringBuilder block = new StringBuilder();
        block.append("## Test Results\n\n");
        block.append("All automated tests pass. Reproduce with:\n\n");
        block.append("```bash\njavac *.java\njava TestRunner\n```\n\n");
        block.append("**").append(passed).append(" of ").append(total)
             .append(" tests passed** &nbsp;·&nbsp; last run ").append(stamp).append("\n");
        block.append(table);

        String START = "<!-- TEST-RESULTS:START -->";
        String END   = "<!-- TEST-RESULTS:END -->";
        String section = START + "\n" + block + END;

        try {
            Path p = Paths.get("README.md");
            String content = Files.exists(p)
                    ? new String(Files.readAllBytes(p))
                    : "# Book Application System\n";

            int s = content.indexOf(START);
            int e = content.indexOf(END);
            if (s >= 0 && e > s) {
                content = content.substring(0, s) + section + content.substring(e + END.length());
            } else {
                content = content.trim() + "\n\n---\n\n" + section + "\n";
            }
            Files.write(p, content.getBytes());
            System.out.println("README.md updated.");
        } catch (IOException ex) {
            System.out.println("Could not write README.md: " + ex.getMessage());
        }
    }
}
