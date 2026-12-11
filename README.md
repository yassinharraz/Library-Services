# Smart Campus Services — Scenario A: Library Services

**Course:** CSE336s — Software Design Patterns (Fall 2026)  
**Scenario:** Scenario A — Library Services (Borrowing and returning library items)  
**Team ID:** `[TBD]`  
**Java Version:** Java 17+ (NetBeans-ready, console application)

---

## Team Members & Responsibilities

| Role | Name | Packages Owned | Patterns & Deliverables |
| :--- | :--- | :--- | :--- |
| **Member 1** | `[Name]` | `model/`, `state/` | **State** + Domain Model (`LibraryItem`, `Member`, `Loan`, `Reservation`), Domain + State UML, Problem Overview & State sections of report |
| **Member 2** | `[Name]` | `strategy/`, `iterator/`, `repository/` | **Strategy** + **Iterator**, `Catalog`, `MemberRegistry`, `SampleDataLoader`, Strategy + Iterator UML & report sections |
| **Member 3** | `[Name]` | `observer/`, `command/`, `service/` | **Observer** + **Command**, `LibraryService`, Observer + Command UML & report sections |
| **Member 4** | `[Name]` | `view/`, `controller/`, `Main.java` | **MVC** (View & Controller), `DemoRunner`, UML assembly, `README.md`, final Design Report assembly |

---

## Design Patterns Implemented (6 Required Patterns)

All three additional patterns are chosen from the breadth list (exceeding the "at least 2" breadth requirement):

| Category | Pattern | Role in Library Services |
| :--- | :--- | :--- |
| **Compulsory** | **MVC** | Separates domain data/logic (`model`, `state`, `strategy`, `iterator`, `repository`, `observer`, `command`, `service`), console UI (`view`), and input/action routing (`controller`). |
| **Compulsory** | **Strategy** | Interchangeable borrowing policies (`StudentBorrowingPolicy` vs. `FacultyBorrowingPolicy` with different loan durations, max active loans, and item-type rules). |
| **Compulsory** | **Observer** | Independent reactions to loan and reservation events (`MemberNotificationObserver` for member notices + `AuditLogObserver` for timestamped audit history). |
| **Additional 1** *(breadth)* | **State** | Manages `LibraryItem` lifecycle (`AvailableState`, `BorrowedState`, `ReservedState`) and rejects invalid transitions (e.g., borrowing an unavailable item, returning an item not on loan). |
| **Additional 2** *(breadth)* | **Command** | Encapsulates circulation actions (`BorrowItemCommand`, `ReturnItemCommand`, `ReserveItemCommand`, `CancelReservationCommand`) executed via `CommandInvoker` with command history. |
| **Additional 3** *(breadth)* | **Iterator** | Traverses and filters the catalog (`AllItemsIterator`, `AvailableItemsIterator`, `TypeFilterIterator`) without exposing its internal collection. |

---

## Project Architecture

```text
SmartCampusLibrary/
├── README.md                                  [Member 4]
├── docs/
│   ├── uml-class-diagram.pdf                  [Member 4 merges; all contribute]
│   └── design-report.pdf                      [3–5 pages; all contribute]
└── src/
    └── library/
        ├── Main.java                          [Member 4 | Entry point: Interactive Menu or Demo Mode]
        │
        ├── model/                             [MVC: Model — Core Domain Entities]
        │   ├── ItemType.java                  [Member 1 | Enum: BOOK, REFERENCE, JOURNAL]
        │   ├── MembershipType.java            [Member 1 | Enum: STUDENT, FACULTY]
        │   ├── LibraryItem.java               [Member 1 | Item entity + State Context]
        │   ├── Member.java                    [Member 1 | Library member entity]
        │   ├── Loan.java                      [Member 1 | Active/returned loan record with due date]
        │   └── Reservation.java               [Member 1 | Active/cancelled/fulfilled reservation]
        │
        ├── state/                             [Pattern 1: State]
        │   ├── ItemState.java                 [Member 1 | State interface: borrow, returnItem, reserve, cancelReservation]
        │   ├── AvailableState.java            [Member 1 | Allows borrow; rejects return & reserve]
        │   ├── BorrowedState.java             [Member 1 | Allows return & reserve; rejects borrow]
        │   └── ReservedState.java             [Member 1 | Held for reserver; allows reserver borrow or cancel]
        │
        ├── strategy/                          [Pattern 2: Strategy]
        │   ├── BorrowingPolicy.java           [Member 2 | Strategy interface: getLoanDays, getMaxLoans, canBorrow]
        │   ├── StudentBorrowingPolicy.java    [Member 2 | e.g., 14 days, max 2 loans, no REFERENCE checkout]
        │   └── FacultyBorrowingPolicy.java    [Member 2 | e.g., 30 days, max 5 loans, all types allowed]
        │
        ├── iterator/                          [Pattern 3: Iterator]
        │   ├── CatalogIterator.java           [Member 2 | Iterator interface: hasNext(), next()]
        │   ├── AllItemsIterator.java          [Member 2 | Iterates all catalog items]
        │   ├── AvailableItemsIterator.java    [Member 2 | Iterates only items in AvailableState]
        │   └── TypeFilterIterator.java        [Member 2 | Iterates items matching a chosen ItemType]
        │
        ├── repository/                        [MVC: Model — In-Memory Data]
        │   ├── Catalog.java                   [Member 2 | Stores items; exposes iterator factory methods & search]
        │   ├── MemberRegistry.java            [Member 2 | Stores/retrieves registered members]
        │   └── SampleDataLoader.java          [Member 2 | Loads initial sample items and members]
        │
        ├── observer/                          [Pattern 4: Observer]
        │   ├── LibraryEventType.java          [Member 3 | Enum: BORROWED, RETURNED, RESERVED, RESERVATION_CANCELLED, READY_FOR_PICKUP]
        │   ├── LibraryEvent.java              [Member 3 | Event payload: type, item, member, message, timestamp]
        │   ├── LibraryEventListener.java      [Member 3 | Observer interface: update(LibraryEvent)]
        │   ├── EventManager.java              [Member 3 | Subject: subscribe, unsubscribe, notifyListeners]
        │   ├── MemberNotificationObserver.java[Member 3 | Concrete Observer #1: member notices/alerts]
        │   └── AuditLogObserver.java          [Member 3 | Concrete Observer #2: timestamped audit log]
        │
        ├── command/                           [Pattern 5: Command]
        │   ├── LibraryCommand.java            [Member 3 | Command interface: execute(), getDescription()]
        │   ├── BorrowItemCommand.java         [Member 3 | Encapsulates borrow request]
        │   ├── ReturnItemCommand.java         [Member 3 | Encapsulates return request]
        │   ├── ReserveItemCommand.java        [Member 3 | Encapsulates reservation request]
        │   ├── CancelReservationCommand.java  [Member 3 | Encapsulates cancellation request]
        │   └── CommandInvoker.java            [Member 3 | Executes commands & keeps command history]
        │
        ├── service/                           [MVC: Model — Application Logic]
        │   └── LibraryService.java            [Member 3 | Coordinates Catalog, Registry, Policy, State, Loans, Reservations, Events]
        │
        ├── view/                              [Pattern 6: MVC — View]
        │   └── ConsoleView.java               [Member 4 | Console menus, formatted tables, notices, error display]
        │
        └── controller/                        [Pattern 6: MVC — Controller]
            ├── LibraryController.java         [Member 4 | Reads input -> dispatches Commands/Iterators -> updates View]
            └── DemoRunner.java                [Member 4 | Scripted reproducible demo exercising all 6 patterns]
```

### Layer & Dependency Flow (No Circular Dependencies)

```text
Main
 ├──► view (ConsoleView)
 └──► controller (LibraryController / DemoRunner)
        ├──► view (ConsoleView)                  [renders output]
        ├──► command (Commands + CommandInvoker) [executes circulation actions]
        │      └──► service (LibraryService)
        └──► service (LibraryService)            [queries, policy switching, catalog iteration]
               ├──► repository (Catalog, MemberRegistry)
               │      └──► iterator (CatalogIterator implementations)
               ├──► strategy (BorrowingPolicy implementations)
               ├──► observer (EventManager ──► MemberNotificationObserver, AuditLogObserver)
               └──► model (LibraryItem, Member, Loan, Reservation)
                      └──► state (ItemState implementations)
```

- **Model:** `model`, `state`, `strategy`, `iterator`, `repository`, `observer`, `command`, `service` (zero references to `ConsoleView` or `LibraryController`).
- **View:** `view` (displays formatted data and reads raw console input; zero business logic).
- **Controller:** `controller` (connects `ConsoleView` to `LibraryService` and `CommandInvoker`).

### State Transitions

- **`AvailableState`:** `borrow()` → `BorrowedState` | `returnItem()` → rejected | `reserve()` → rejected *(already available)*.
- **`BorrowedState`:** `borrow()` → rejected | `reserve()` → attaches active reservation | `returnItem()` → transitions to `ReservedState` if an active reservation exists (firing `READY_FOR_PICKUP`), otherwise transitions to `AvailableState`.
- **`ReservedState`:** `borrow()` → allowed only for the reserving member → `BorrowedState` | `cancelReservation()` → `AvailableState` | `returnItem()` → rejected *(not on loan)*.

---

## How to Build and Run

### Option 1: NetBeans IDE
1. Open the project folder in NetBeans.
2. Ensure JDK 17 (or later) is configured for the project.
3. Run `library.Main` (`src/library/Main.java`).
4. Choose **Demo Mode** from the console menu to run the scripted demonstration, or **Interactive Mode** to test operations manually.

### Option 2: Command Line (`javac` / `java`)
From the repository root:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out library.Main
```

*(On Windows PowerShell:)*
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out library.Main
```

---

## Demonstration Sequence (Exercising All 6 Patterns)

Running `DemoRunner` (via `Main.java`) executes the following reproducible sequence covering every requirement in Scenario A:

1. **Initialize & Seed Data (`repository` / `MVC`):** Load sample catalog items (`BOOK`, `REFERENCE`, `JOURNAL`) and register library members (`STUDENT`, `FACULTY`), then list/filter items using `CatalogIterator` (`AllItemsIterator`, `AvailableItemsIterator`, `TypeFilterIterator`).
2. **Borrow Under Two Policies (`Strategy` + `Command` + `State` + `Observer`):**
   - A `STUDENT` member borrows a book under `StudentBorrowingPolicy` (14-day loan, max 2 loans, no `REFERENCE` checkout).
   - A `FACULTY` member borrows an item under `FacultyBorrowingPolicy` (30-day loan, max 5 loans, all types allowed).
   - `CommandInvoker` records each `BorrowItemCommand`; `LibraryItem` transitions from `AvailableState` to `BorrowedState`; `EventManager` notifies `MemberNotificationObserver` and `AuditLogObserver`.
3. **Attempt Invalid Operations (`State` + `Strategy`):**
   - Attempt to borrow an already-borrowed item → rejected by `BorrowedState`.
   - Attempt to return an item that is not on loan → rejected by `AvailableState`.
   - Attempt a `STUDENT` checkout of a `REFERENCE` item (or exceeding max loans) → rejected by `StudentBorrowingPolicy`.
4. **Reserve an Unavailable Item (`Command` + `State` + `Observer`):**
   - Another member executes `ReserveItemCommand` on the borrowed item → reservation attached while in `BorrowedState`, triggering reservation notifications and audit log entries.
5. **Return the Item & Fulfill Pickup (`Command` + `State` + `Observer`):**
   - The borrower executes `ReturnItemCommand` → item transitions from `BorrowedState` to `ReservedState` and fires `READY_FOR_PICKUP` to notify the reserving member and record the audit log.
6. **Display Final State (`MVC` — `ConsoleView`):**
   - Print member notifications, the timestamped `AuditLogObserver` history, `CommandInvoker` command history, and the updated catalog/loan states.
