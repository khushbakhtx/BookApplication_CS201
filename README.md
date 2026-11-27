# Book Application System

**CS 201 · Illinois Institute of Technology · Fall 2026**

A menu-driven Java application that tracks books a user has read — both printed
books and audiobooks — with searching, sorting, statistics, and file persistence.

---

## Overview


**Group Number:** `CS201`

| Name | Role / Work Completed | Contribution |
|---|---|---|
| Khushbakht Shoymardonov | full Java implementation, testing, documentation |
| | | |

---

## How to Run

```bash
javac *.java
java BookApplication
```

The application loads `sample.txt` automatically on startup.

---

## Files

| File | Purpose |
|---|---|
| `BookInterface.java` | Interface defining the three required book operations |
| `AbstractBook.java` | Abstract parent class holding all shared book data and behaviour |
| `PrintedBook.java` | Printed books — priced at $0.50 per page |
| `AudioBook.java` | Audiobooks — priced at $0.25 per minute |
| `FileHandler.java` | Saves and loads book data in CSV format |
| `BookApplication.java` | Menu-driven command-line interface (`main` lives here) |
| `sample.txt` | Starter data — 10 books |
| `PROJECT_EXPLANATION.md` | Full explanation of every class and method |
| `UML_Diagram.pdf` | UML class diagram |
| `TEST_CASES.md` | Manual test cases for the required demonstrations |
| `TestRunner.java` | Automated test harness — writes its results into this README |

---

## Design Explanation

The system is built as a four-level hierarchy so that everything shared between
the two kinds of book is written exactly once.

**1. `BookInterface` — the contract.**
It declares the three operations the assignment requires: a `default`
`displayAllBooks()` that already has a body, plus `numberBooksPerGenre()` and
`getTotalCost()`, which are abstract. Any class that implements this interface
is guaranteed to provide all three.

**2. `AbstractBook` — the shared parent.**
This class implements the interface and holds everything common to all books:
the private `title`, `author`, `genre` and `bookType` fields, their getters and
validating setters, and a `protected static ArrayList<AbstractBook> allBooks`
that every book registers itself into from the constructor. Because the list is
`static`, there is one copy shared by the whole program rather than one per
object.

`getTotalCost()` and `numberBooksPerGenre()` are implemented here, once, and
both subclasses inherit them. `getCost()` is declared `abstract` — the parent
knows every book has a cost but has no way to compute it, so each subclass is
forced to supply its own version.

**3. `PrintedBook` and `AudioBook` — the two concrete types.**
Each `extends AbstractBook`, calls `super(...)` to let the parent fill in the
shared fields, and then adds the one field that makes it different: `pages` or
`durationMinutes`. Each overrides `getCost()` with its own formula, and each
keeps a second static list of just its own type so it can compute an average
and show the last three books of that type.

**4. `FileHandler` and `BookApplication` — the outer layer.**
`FileHandler` holds all file I/O in two static methods, so no model class
contains reading or writing code. `BookApplication` holds `main()` and the
menu; it reads input, calls the model classes, and prints results. Neither
model class knows these two exist, so the data design and the interface can
change independently.

### Why this structure

The payoff shows in `getTotalCost()`:

```java
for (AbstractBook book : allBooks) {
    total += book.getCost();
}
```

The loop variable is typed as the parent, so the list can hold both kinds of
book at once. At run time Java picks the correct `getCost()` for each object —
the page formula for a printed book, the minute formula for an audiobook.
Adding a third book type later would mean writing one new subclass; this loop
and every other shared method would keep working untouched.

---

## Features

| # | Feature |
|---|---|
| 1 | Add a printed book or an audiobook |
| 2 | Search by title (partial match), author, genre, or type |
| 3 | Sort by title, author, cost, or genre |
| 4 | Statistics — totals, cost, genre counts, averages, last-3 lists |
| 5 | Save all books to a file |
| 6 | Load books from a file |
| 7 | Display all books |
| 8 | Show last 6 overall / last 3 printed / last 3 audio |
| 9 | Edit a book (validated through setters) |

---

## OOP Concepts

| Concept | Where it appears |
|---|---|
| **Encapsulation** | Private fields in all three model classes; validating setters; private helper methods in `BookApplication` |
| **Inheritance** | `PrintedBook` and `AudioBook` both `extend AbstractBook`; `super()` in both constructors |
| **Polymorphism** | `getCost()` overridden differently in each child; `getTotalCost()` prices both types in one loop; `toString()` overrides; `instanceof` in `FileHandler` |
| **Abstraction** | `BookInterface` declares abilities without implementation; `AbstractBook` is abstract with an abstract `getCost()`; `FileHandler` hides all file I/O |

Every concept is also labelled in a comment block at the top of each source file.

---

## Price Rules

```
Printed book  =  pages   ×  $0.50
Audio book    =  minutes ×  $0.25
```

---

<!-- TEST-RESULTS:START -->
## Test Results

All automated tests pass. Reproduce with:

```bash
javac *.java
java TestRunner
```

**38 of 38 tests passed** &nbsp;·&nbsp; last run 2026-11-27 15:50

### 1. Last N Logic

| Test | Expected | Actual | Result |
|---|---|---|---|
| sample.txt provides 8 or more books | `>= 8` | `10 books` | PASS |
| last 6 includes Project Hail Mary (position 5) | `present` | `present` | PASS |
| last 6 includes Design Patterns (position 10) | `present` | `present` | PASS |
| last 6 excludes Clean Code (position 1) | `absent` | `absent` | PASS |
| last 6 excludes Atomic Habits (position 3) | `absent` | `absent` | PASS |
| last 3 printed includes Thinking in Java | `present` | `present` | PASS |
| last 3 printed includes Design Patterns | `present` | `present` | PASS |
| last 3 printed excludes Clean Code | `absent` | `absent` | PASS |
| last 3 audio includes The Hobbit | `present` | `present` | PASS |
| last 3 audio includes Project Hail Mary | `present` | `present` | PASS |
| last 3 audio excludes Atomic Habits | `absent` | `absent` | PASS |

### 2. Edge Cases

| Test | Expected | Actual | Result |
|---|---|---|---|
| printed book with 0 pages costs $0.00 | `$0.00` | `$0.00` | PASS |
| audiobook with 0 minutes costs $0.00 | `$0.00` | `$0.00` | PASS |
| 0-page book still stores 0 pages | `0` | `0` | PASS |
| 0-minute audiobook still stores 0 minutes | `0` | `0` | PASS |

### 3. Large Values

| Test | Expected | Actual | Result |
|---|---|---|---|
| 1000-page book costs 1000 x $0.50 | `$500.00` | `$500.00` | PASS |
| 2000-minute audiobook costs 2000 x $0.25 | `$500.00` | `$500.00` | PASS |
| audio minute rate is half the page rate | `0.25 x 2 = 0.50` | `confirmed` | PASS |

### 4. Genre Counting

| Test | Expected | Actual | Result |
|---|---|---|---|
| Programming has 3 books | `3` | `3` | PASS |
| Testing has 2 books | `2` | `2` | PASS |
| Reference has 2 books | `2` | `2` | PASS |
| Fantasy has 1 book | `1` | `1` | PASS |
| genre counts add up to the total book count | `14` | `14` | PASS |
| total cost of all 14 books | `$3831.00` | `$3831.00` | PASS |

### 5. Searching Validation

| Test | Expected | Actual | Result |
|---|---|---|---|
| search by genre 'programming' finds 3 | `3` | `3` | PASS |
| search by author 'martin' finds 1 | `1` | `1` | PASS |
| author search returns Clean Code | `Clean Code` | `Clean Code` | PASS |
| author search ignores capitals, finds 4 test books | `4` | `4` | PASS |
| search for a missing genre finds 0 | `0` | `0` | PASS |

### 6. File Persistence

| Test | Expected | Actual | Result |
|---|---|---|---|
| save produced a file | `file exists` | `exists` | PASS |
| after simulated restart memory is empty | `0` | `0` | PASS |
| all books reloaded | `14` | `14` | PASS |
| printed books reloaded | `8` | `8` | PASS |
| audio books reloaded | `6` | `6` | PASS |
| total cost unchanged after reload | `$3831.00` | `$3831.00` | PASS |
| the edited title survived the round trip | `1` | `1` | PASS |
| 1000-page book kept its page count after reload | `1000 pages` | `1000 pages` | PASS |
| 0-minute audiobook still costs $0.00 after reload | `$0.00` | `$0.00` | PASS |
<!-- TEST-RESULTS:END -->
