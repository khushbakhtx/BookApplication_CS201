# Test Cases — Book Application System

**CS 201 · Khushbakht Shoymardonov**

Manual test cases covering the six required categories. Run in the order listed —
each case builds on the state left by the previous one.

### Starting the application

```bash
javac *.java
java BookApplication
```

Expected on launch:

```
10 book(s) loaded from: sample.txt
```

---

## TC-1 — Edge Case: zero page count

**Category:** Edge Cases

| Step | Input |
|---|---|
| Menu | `1` |
| Title | `Zero Pages Test` |
| Author | `Demo Author` |
| Genre | `Testing` |
| Type | `1` |
| Pages | `0` |

**Expected:**
```
Printed book added! Computed cost: $0.00
```

Cost formula: `0 × $0.50 = $0.00`

---

## TC-2 — Edge Case: zero duration

**Category:** Edge Cases

| Step | Input |
|---|---|
| Menu | `1` |
| Title | `Zero Minutes Test` |
| Author | `Demo Author` |
| Genre | `Testing` |
| Type | `2` |
| Duration | `0` |

**Expected:**
```
Audio book added! Computed cost: $0.00
```

Cost formula: `0 × $0.25 = $0.00`

---

## TC-3 — Large Value: 1000-page book

**Category:** Large Values

| Step | Input |
|---|---|
| Menu | `1` |
| Title | `Big Book` |
| Author | `Demo Author` |
| Genre | `Reference` |
| Type | `1` |
| Pages | `1000` |

**Expected:**
```
Printed book added! Computed cost: $500.00
```

Cost formula: `1000 × $0.50 = $500.00`

---

## TC-4 — Large Value: 2000-minute audiobook

**Category:** Large Values

| Step | Input |
|---|---|
| Menu | `1` |
| Title | `Long Audio` |
| Author | `Demo Author` |
| Genre | `Reference` |
| Type | `2` |
| Duration | `2000` |

**Expected:**
```
Audio book added! Computed cost: $500.00
```

Cost formula: `2000 × $0.25 = $500.00`

Twice the quantity of TC-3 produces the same cost, since the per-minute rate is
half the per-page rate.

---

## TC-5 — Last N Logic

**Category:** Last N Logic
**Precondition:** 14 books stored (10 from `sample.txt` + TC-1 through TC-4)

**Input:** `8`

**Expected — last 6 books overall:**

| Title | Cost | Size |
|---|---|---|
| The Hobbit | $170.00 | 680 min |
| Design Patterns | $197.50 | 395 pages |
| Zero Pages Test | $0.00 | 0 pages |
| Big Book | $500.00 | 1000 pages |
| Zero Minutes Test | $0.00 | 0 min |
| Long Audio | $500.00 | 2000 min |

**Expected — last 3 printed books:**

| Title | Cost | Pages |
|---|---|---|
| Design Patterns | $197.50 | 395 |
| Zero Pages Test | $0.00 | 0 |
| Big Book | $500.00 | 1000 |

**Expected — last 3 audio books:**

| Title | Cost | Duration |
|---|---|---|
| The Hobbit | $170.00 | 680 min |
| Zero Minutes Test | $0.00 | 0 min |
| Long Audio | $500.00 | 2000 min |

The combined list preserves insertion order across both types. The per-type lists
are maintained separately in `PrintedBook` and `AudioBook`.

---

## TC-6 — Genre Counting

**Category:** Genre Counting

**Input:** `4`

**Expected:**

```
Total books stored      : 14
Total cost of all books : $3831.00

Books per genre:
  Programming          : 3
  Self-Help            : 1
  AI                   : 1
  Sci-Fi               : 1
  Finance              : 1
  Databases            : 1
  Fantasy              : 1
  Software Engineering : 1
  Testing              : 2
  Reference            : 2

Printed books : 8  |  Avg pages    : 689.0
Audio books   : 6  |  Avg duration : 716.7 min
```

Genre counts sum to 14, matching the total book count. `Testing` and `Reference`
each hold the two books added in TC-1 through TC-4.

---

## TC-7 — Search by genre

**Category:** Searching Validation

| Step | Input |
|---|---|
| Menu | `2` |
| Search field | `3` |
| Search term | `programming` |

**Expected — 3 results:**

| Title | Author | Cost |
|---|---|---|
| Clean Code | Robert Martin | $232.00 |
| The Pragmatic Programmer | Andrew Hunt | $176.00 |
| Thinking in Java | Bruce Eckel | $575.00 |

---

## TC-8 — Search by author

**Category:** Searching Validation

| Step | Input |
|---|---|
| Menu | `2` |
| Search field | `2` |
| Search term | `martin` |

**Expected — 1 result:**

```
Title: Clean Code | Author: Robert Martin | Genre: Programming | Cost: $232.00 | Pages: 464
```

The term `martin` is lowercase and is only part of the author's full name. The
search lowercases both sides and uses `contains()`, so partial and
case-insensitive matches both succeed.

---

## TC-9 — Input validation on a private field

**Category:** Encapsulation

| Step | Input |
|---|---|
| Menu | `9` |
| Book number | `1` |
| Field | `4` |
| New page count | `-50` |

**Expected:**
```
Pages cannot be negative - value not changed.
Updated: Title: Clean Code ... | Pages: 464
```

The `pages` field is private, so `setPages()` is the only way to modify it. The
range check inside the setter rejects the value and the object retains 464 pages.

---

## TC-10 — File Persistence across a restart

**Category:** File Persistence

### Step 1 — Save

| Step | Input |
|---|---|
| Menu | `5` |
| Filename | `demo.csv` |

**Expected:**
```
Data saved successfully to: demo.csv
```

### Step 2 — Exit the program

**Input:** `0`

**Expected:**
```
Goodbye!
```

### Step 3 — Restart

```bash
java BookApplication
```

**Expected:**
```
10 book(s) loaded from: sample.txt
```

Memory is empty at startup; the application loads only the original sample file.
The four books from TC-1 through TC-4 are not present.

### Step 4 — Reload the saved file

| Step | Input |
|---|---|
| Menu | `6` |
| Filename | `demo.csv` |

**Expected:**
```
14 book(s) loaded from: demo.csv
```

### Step 5 — Verify a specific record

| Step | Input |
|---|---|
| Menu | `2` |
| Search field | `1` |
| Search term | `big book` |

**Expected:**
```
Title: Big Book | Author: Demo Author | Genre: Reference | Cost: $500.00 | Pages: 1000
```

### Step 6 — Verify totals

**Input:** `4`

**Expected:**
```
Total books stored      : 14
Total cost of all books : $3831.00
```

All 14 records, their field values and their computed costs survive the write,
the restart and the read.

---

## Coverage

| Required category | Test cases |
|---|---|
| Last N Logic | TC-5 |
| Edge Cases | TC-1, TC-2 |
| Large Values | TC-3, TC-4 |
| Genre Counting | TC-6 |
| Searching Validation | TC-7, TC-8 |
| File Persistence | TC-10 |
| Encapsulation / input validation | TC-9 |

---

## Menu reference

| Key | Option |
|---|---|
| 1 | Add Book |
| 2 | Search Books |
| 3 | Sort Books |
| 4 | Display Statistics |
| 5 | Save Data to File |
| 6 | Load Data from File |
| 7 | Display All Books |
| 8 | Show Last Books Added |
| 9 | Edit a Book |
| 0 | Exit |

## Cost rules

```
Printed book  =  pages    ×  $0.50
Audio book    =  minutes  ×  $0.25
```

## Cleanup after testing

```bash
rm demo.csv
```

## Automated equivalent

The same scenarios run automatically via `TestRunner.java`:

```bash
javac *.java
java TestRunner
```

Results are written to the Test Results section of `README.md`.
