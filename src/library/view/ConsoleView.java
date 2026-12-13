package library.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import library.model.ItemType;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;
import library.model.MembershipType;
import library.model.Reservation;

/**
 * Console View in the MVC pattern. Responsible solely for rendering menus,
 * tables, notifications, and error messages, and reading raw user input.
 * Contains no business logic.
 */
public class ConsoleView {

    private static final String LINE =
            "================================================================================";
    private static final String THIN_LINE =
            "--------------------------------------------------------------------------------";

    private final Scanner scanner;

    public ConsoleView() {
        this(new Scanner(System.in));
    }

    public ConsoleView(Scanner scanner) {
        this.scanner = scanner;
    }

    // ----- Banners & Menus -----

    public void showWelcomeBanner() {
        System.out.println(LINE);
        System.out.println("              SMART CAMPUS SERVICES - SCENARIO A: LIBRARY SERVICES");
        System.out.println(LINE);
    }

    public void showStartupMenu() {
        System.out.println();
        System.out.println("Select Mode:");
        System.out.println("  1. Run Reproducible Demo (exercises all 6 design patterns)");
        System.out.println("  2. Interactive Library Menu");
        System.out.println("  0. Exit");
    }

    public void showMainMenu() {
        System.out.println();
        System.out.println(THIN_LINE);
        System.out.println("LIBRARY MENU");
        System.out.println(THIN_LINE);
        System.out.println("  1. View All Catalog Items          (Iterator: AllItemsIterator)");
        System.out.println("  2. View Available Items            (Iterator: AvailableItemsIterator)");
        System.out.println("  3. Filter Catalog by Type          (Iterator: TypeFilterIterator)");
        System.out.println("  4. Search Catalog");
        System.out.println("  5. Add Catalog Item");
        System.out.println("  6. Register Library Member");
        System.out.println("  7. Borrow Item                     (Command + Strategy + State + Observer)");
        System.out.println("  8. Return Item                     (Command + State + Observer)");
        System.out.println("  9. Reserve Unavailable Item        (Command + State + Observer)");
        System.out.println(" 10. Cancel Reservation              (Command + State + Observer)");
        System.out.println(" 11. View Members & Active Loans");
        System.out.println(" 12. Switch Borrowing Policy         (Strategy runtime override)");
        System.out.println(" 13. View Notifications & Audit Log  (Observer)");
        System.out.println(" 14. View Command Execution History  (CommandInvoker)");
        System.out.println(" 15. Run Reproducible Demo");
        System.out.println("  0. Exit");
    }

    public void showSectionHeader(String title) {
        System.out.println();
        System.out.println(LINE);
        System.out.println("  " + title);
        System.out.println(LINE);
    }

    public void showDemoStep(int stepNumber, String title) {
        System.out.println();
        System.out.println(THIN_LINE);
        System.out.println("[STEP " + stepNumber + "] " + title);
        System.out.println(THIN_LINE);
    }

    // ----- Input Helpers -----

    public String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    public int promptInt(String label) {
        while (true) {
            System.out.print(label + ": ");
            String raw = scanner.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                showError("Please enter a valid number.");
            }
        }
    }

    public ItemType promptItemType() {
        ItemType[] types = ItemType.values();
        System.out.println("Select Item Type:");
        for (int i = 0; i < types.length; i++) {
            System.out.println("  " + (i + 1) + ". " + types[i].getDisplayName());
        }
        while (true) {
            int choice = promptInt("Choice");
            if (choice >= 1 && choice <= types.length) {
                return types[choice - 1];
            }
            showError("Invalid choice. Select 1-" + types.length + ".");
        }
    }

    public MembershipType promptMembershipType() {
        MembershipType[] types = MembershipType.values();
        System.out.println("Select Membership Type:");
        for (int i = 0; i < types.length; i++) {
            System.out.println("  " + (i + 1) + ". " + types[i].getDisplayName());
        }
        while (true) {
            int choice = promptInt("Choice");
            if (choice >= 1 && choice <= types.length) {
                return types[choice - 1];
            }
            showError("Invalid choice. Select 1-" + types.length + ".");
        }
    }

    // ----- Display Helpers -----

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showSuccess(String message) {
        System.out.println("[OK] " + message);
    }

    public void showError(String message) {
        System.out.println("[REJECTED / ERROR] " + message);
    }

    public void showItems(String heading, List<LibraryItem> items) {
        System.out.println();
        System.out.println(heading + " (" + items.size() + "):");
        if (items.isEmpty()) {
            System.out.println("  (no items found)");
            return;
        }
        System.out.printf("  %-7s | %-42s | %-10s | %-10s | %s%n",
                "ID", "Title", "Type", "State", "Details");
        System.out.println("  " + THIN_LINE);
        for (LibraryItem item : items) {
            String title = truncate(item.getTitle(), 42);
            String details = buildItemDetails(item);
            System.out.printf("  %-7s | %-42s | %-10s | %-10s | %s%n",
                    item.getId(),
                    title,
                    item.getType().getDisplayName(),
                    item.getStateName(),
                    details);
        }
    }

    private String buildItemDetails(LibraryItem item) {
        List<String> parts = new ArrayList<>();
        if (item.getCurrentBorrower() != null) {
            parts.add("Borrower: " + item.getCurrentBorrower().getId());
        }
        if (item.hasActiveReservation()) {
            Reservation r = item.getActiveReservation();
            parts.add("Reserved by: " + r.getMember().getId());
        }
        return parts.isEmpty() ? "-" : String.join(", ", parts);
    }

    public void showMembers(List<Member> members, List<String> policySummaries) {
        System.out.println();
        System.out.println("Registered Members (" + members.size() + "):");
        if (members.isEmpty()) {
            System.out.println("  (no members registered)");
            return;
        }
        System.out.printf("  %-7s | %-22s | %-10s | %-12s | %s%n",
                "ID", "Name", "Category", "Active Loans", "Active Policy");
        System.out.println("  " + THIN_LINE);
        for (int i = 0; i < members.size(); i++) {
            Member m = members.get(i);
            String policyInfo = i < policySummaries.size() ? policySummaries.get(i) : "-";
            System.out.printf("  %-7s | %-22s | %-10s | %-12d | %s%n",
                    m.getId(),
                    truncate(m.getName(), 22),
                    m.getMembershipType().getDisplayName(),
                    m.getActiveLoanCount(),
                    policyInfo);
        }
    }

    public void showActiveLoans(List<Member> members) {
        List<Loan> activeLoans = new ArrayList<>();
        for (Member member : members) {
            activeLoans.addAll(member.getActiveLoans());
        }
        System.out.println();
        System.out.println("Current Active Loans (" + activeLoans.size() + "):");
        if (activeLoans.isEmpty()) {
            System.out.println("  (no active loans)");
            return;
        }
        for (Loan loan : activeLoans) {
            System.out.println("  - " + loan);
        }
    }

    public void showListSection(String title, List<String> entries) {
        System.out.println();
        System.out.println(title + " (" + entries.size() + "):");
        if (entries.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (String entry : entries) {
            System.out.println("  " + entry);
        }
    }

    private String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 3) + "...";
    }
}
