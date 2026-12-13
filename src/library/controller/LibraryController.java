package library.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import library.command.BorrowItemCommand;
import library.command.CancelReservationCommand;
import library.command.CommandInvoker;
import library.command.LibraryCommand;
import library.command.ReserveItemCommand;
import library.command.ReturnItemCommand;
import library.iterator.CatalogIterator;
import library.model.ItemType;
import library.model.LibraryItem;
import library.model.Member;
import library.model.MembershipType;
import library.observer.AuditLogObserver;
import library.observer.MemberNotificationObserver;
import library.service.LibraryService;
import library.strategy.BorrowingPolicy;
import library.strategy.FacultyBorrowingPolicy;
import library.strategy.StudentBorrowingPolicy;
import library.view.ConsoleView;

/**
 * Controller in the MVC pattern. Mediates between {@link ConsoleView},
 * {@link LibraryService}, and {@link CommandInvoker}, keeping View and Model
 * decoupled.
 */
public class LibraryController {

    private final LibraryService service;
    private final CommandInvoker invoker;
    private final ConsoleView view;
    private final MemberNotificationObserver notificationObserver;
    private final AuditLogObserver auditLogObserver;
    private final DemoRunner demoRunner;

    public LibraryController(
            LibraryService service,
            CommandInvoker invoker,
            ConsoleView view,
            MemberNotificationObserver notificationObserver,
            AuditLogObserver auditLogObserver,
            DemoRunner demoRunner) {
        this.service = Objects.requireNonNull(service, "service");
        this.invoker = Objects.requireNonNull(invoker, "invoker");
        this.view = Objects.requireNonNull(view, "view");
        this.notificationObserver = Objects.requireNonNull(notificationObserver, "notificationObserver");
        this.auditLogObserver = Objects.requireNonNull(auditLogObserver, "auditLogObserver");
        this.demoRunner = Objects.requireNonNull(demoRunner, "demoRunner");
    }

    /** Entry loop for choosing Demo Mode or Interactive Console Mode. */
    public void start() {
        view.showWelcomeBanner();
        boolean running = true;
        while (running) {
            view.showStartupMenu();
            int choice = view.promptInt("Choose an option");
            switch (choice) {
                case 1:
                    demoRunner.run();
                    break;
                case 2:
                    runInteractiveMenu();
                    break;
                case 0:
                    running = false;
                    view.showMessage("Goodbye.");
                    break;
                default:
                    view.showError("Invalid option. Please choose 0, 1, or 2.");
            }
        }
    }

    /** Interactive console menu loop. */
    public void runInteractiveMenu() {
        boolean inMenu = true;
        while (inMenu) {
            view.showMainMenu();
            int choice = view.promptInt("Choose an action");
            switch (choice) {
                case 1:
                    view.showItems("All Catalog Items", collect(service.getAllItemsIterator()));
                    break;
                case 2:
                    view.showItems("Available Catalog Items", collect(service.getAvailableItemsIterator()));
                    break;
                case 3:
                    ItemType filterType = view.promptItemType();
                    view.showItems("Items of type " + filterType.getDisplayName(),
                            collect(service.getTypeFilterIterator(filterType)));
                    break;
                case 4:
                    String query = view.prompt("Enter search query (ID, title, or author)");
                    view.showItems("Search Results for '" + query + "'", service.searchItems(query));
                    break;
                case 5:
                    handleAddItem();
                    break;
                case 6:
                    handleRegisterMember();
                    break;
                case 7:
                    handleBorrow();
                    break;
                case 8:
                    handleReturn();
                    break;
                case 9:
                    handleReserve();
                    break;
                case 10:
                    handleCancelReservation();
                    break;
                case 11:
                    handleViewMembersAndLoans();
                    break;
                case 12:
                    handleSwitchPolicy();
                    break;
                case 13:
                    view.showListSection("Member Notifications", notificationObserver.getNotifications());
                    view.showListSection("Audit Log", auditLogObserver.getLogEntries());
                    break;
                case 14:
                    view.showListSection("Command Execution Log", invoker.getExecutionLog());
                    break;
                case 15:
                    demoRunner.run();
                    break;
                case 0:
                    inMenu = false;
                    break;
                default:
                    view.showError("Invalid menu option.");
            }
        }
    }

    private void handleAddItem() {
        try {
            String id = view.prompt("Item ID (e.g., I-009)");
            String title = view.prompt("Title");
            String author = view.prompt("Author");
            ItemType type = view.promptItemType();
            LibraryItem item = new LibraryItem(id, title, author, type);
            service.getCatalog().addItem(item);
            view.showSuccess("Added catalog item: " + item);
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    private void handleRegisterMember() {
        try {
            String id = view.prompt("Member ID (e.g., M-005)");
            String name = view.prompt("Member Name");
            MembershipType membershipType = view.promptMembershipType();
            Member member = new Member(id, name, membershipType);
            service.getMemberRegistry().registerMember(member);
            view.showSuccess("Registered member: " + member);
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    private void handleBorrow() {
        String memberId = view.prompt("Member ID");
        String itemId = view.prompt("Item ID");
        executeCommand(new BorrowItemCommand(service, memberId, itemId));
    }

    private void handleReturn() {
        String itemId = view.prompt("Item ID");
        executeCommand(new ReturnItemCommand(service, itemId));
    }

    private void handleReserve() {
        String memberId = view.prompt("Member ID");
        String itemId = view.prompt("Item ID");
        executeCommand(new ReserveItemCommand(service, memberId, itemId));
    }

    private void handleCancelReservation() {
        String memberId = view.prompt("Member ID");
        String itemId = view.prompt("Item ID");
        executeCommand(new CancelReservationCommand(service, memberId, itemId));
    }

    private void handleViewMembersAndLoans() {
        List<Member> members = service.getAllMembers();
        view.showMembers(members, demoRunner.buildPolicySummaries(members));
        view.showActiveLoans(members);
    }

    private void handleSwitchPolicy() {
        MembershipType target = view.promptMembershipType();
        view.showMessage("Select Borrowing Policy Strategy to apply to " + target.getDisplayName() + ":");
        view.showMessage("  1. Student Borrowing Policy (14 days, max 2 loans, no REFERENCE)");
        view.showMessage("  2. Faculty Borrowing Policy (30 days, max 5 loans, all types)");
        view.showMessage("  3. Restore Default Policy");
        int choice = view.promptInt("Choice");
        switch (choice) {
            case 1:
                BorrowingPolicy studentPolicy = new StudentBorrowingPolicy();
                service.setPolicyOverride(target, studentPolicy);
                view.showSuccess(target.getDisplayName() + " now uses " + studentPolicy.getPolicyName());
                break;
            case 2:
                BorrowingPolicy facultyPolicy = new FacultyBorrowingPolicy();
                service.setPolicyOverride(target, facultyPolicy);
                view.showSuccess(target.getDisplayName() + " now uses " + facultyPolicy.getPolicyName());
                break;
            case 3:
                service.clearPolicyOverride(target);
                view.showSuccess("Restored default borrowing policy for " + target.getDisplayName());
                break;
            default:
                view.showError("Invalid policy choice.");
        }
    }

    private void executeCommand(LibraryCommand command) {
        try {
            invoker.execute(command);
            view.showSuccess(command.getDescription());
        } catch (RuntimeException ex) {
            view.showError(ex.getMessage());
        }
    }

    private List<LibraryItem> collect(CatalogIterator iterator) {
        List<LibraryItem> items = new ArrayList<>();
        while (iterator.hasNext()) {
            items.add(iterator.next());
        }
        return items;
    }
}
