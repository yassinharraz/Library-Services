package library.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import library.command.BorrowItemCommand;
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
import library.view.ConsoleView;

/**
 * Reproducible scripted demonstration exercising all 6 required design
 * patterns (MVC, Strategy, Observer, State, Command, Iterator) and
 * Scenario A's functional requirements.
 */
public class DemoRunner {

    private final LibraryService service;
    private final CommandInvoker invoker;
    private final ConsoleView view;
    private final MemberNotificationObserver notificationObserver;
    private final AuditLogObserver auditLogObserver;

    public DemoRunner(
            LibraryService service,
            CommandInvoker invoker,
            ConsoleView view,
            MemberNotificationObserver notificationObserver,
            AuditLogObserver auditLogObserver) {
        this.service = Objects.requireNonNull(service, "service");
        this.invoker = Objects.requireNonNull(invoker, "invoker");
        this.view = Objects.requireNonNull(view, "view");
        this.notificationObserver = Objects.requireNonNull(notificationObserver, "notificationObserver");
        this.auditLogObserver = Objects.requireNonNull(auditLogObserver, "auditLogObserver");
    }

    /** Runs the end-to-end Scenario A demonstration. */
    public void run() {
        view.showSectionHeader("REPRODUCIBLE DEMO: SCENARIO A - LIBRARY SERVICES");

        // Step 1: Add new member & item + traverse catalog via Iterator pattern
        view.showDemoStep(1, "Add Member & Item + Traverse Catalog (MVC + Iterator)");
        addMemberIfAbsent(new Member("M-005", "Salma Tarek", MembershipType.STUDENT));
        addItemIfAbsent(new LibraryItem(
                "I-009", "Refactoring: Improving the Design of Existing Code",
                "Martin Fowler", ItemType.BOOK));

        view.showItems("All Catalog Items (AllItemsIterator)", collect(service.getAllItemsIterator()));
        view.showItems("Reference Items Only (TypeFilterIterator)",
                collect(service.getTypeFilterIterator(ItemType.REFERENCE)));

        // Step 2: Borrow under two different BorrowingPolicy strategies via CommandInvoker
        view.showDemoStep(2, "Borrow Under Two Policies (Strategy + Command + State + Observer)");
        executeCommand(new BorrowItemCommand(service, "M-001", "I-001"));
        executeCommand(new BorrowItemCommand(service, "M-003", "I-002"));
        view.showActiveLoans(service.getAllMembers());

        // Step 3: Attempt invalid operations (State rejections + Strategy policy rejection)
        view.showDemoStep(3, "Attempt Invalid Operations (State & Strategy Rejections)");
        view.showMessage("-> Attempting to borrow already-borrowed item I-001 (BorrowedState):");
        executeCommand(new BorrowItemCommand(service, "M-002", "I-001"));

        view.showMessage("-> Attempting Student checkout of REFERENCE item I-005 (StudentBorrowingPolicy):");
        executeCommand(new BorrowItemCommand(service, "M-001", "I-005"));

        view.showMessage("-> Attempting to return available item I-003 (AvailableState):");
        executeCommand(new ReturnItemCommand(service, "I-003"));

        // Step 4: Reserve an unavailable item
        view.showDemoStep(4, "Reserve Unavailable Item (Command + State + Observer)");
        executeCommand(new ReserveItemCommand(service, "M-002", "I-001"));

        // Step 5: Return the reserved item -> ReservedState & READY_FOR_PICKUP
        view.showDemoStep(5, "Return Reserved Item & Trigger Pickup Alert (Command + State + Observer)");
        executeCommand(new ReturnItemCommand(service, "I-001"));

        view.showMessage("-> Reserver M-002 picks up held item I-001 (ReservedState -> BorrowedState):");
        executeCommand(new BorrowItemCommand(service, "M-002", "I-001"));

        // Step 6: Show resulting notifications, audit log, command history, and final catalog state
        view.showDemoStep(6, "Final Notifications, Audit Log, Command History & Catalog State (MVC + Observer)");
        view.showListSection("Member Notifications (MemberNotificationObserver)",
                notificationObserver.getNotifications());
        view.showListSection("Audit Log (AuditLogObserver)",
                auditLogObserver.getLogEntries());
        view.showListSection("Command Execution Log (CommandInvoker)",
                invoker.getExecutionLog());
        view.showItems("Available Items Remaining (AvailableItemsIterator)",
                collect(service.getAvailableItemsIterator()));
        view.showItems("Full Catalog State", collect(service.getAllItemsIterator()));
        view.showActiveLoans(service.getAllMembers());
    }

    private void addMemberIfAbsent(Member member) {
        if (!service.getMemberRegistry().contains(member.getId())) {
            service.getMemberRegistry().registerMember(member);
            view.showSuccess("Registered member: " + member);
        } else {
            view.showMessage("[INFO] Member already exists: " + member.getId());
        }
    }

    private void addItemIfAbsent(LibraryItem item) {
        if (!service.getCatalog().contains(item.getId())) {
            service.getCatalog().addItem(item);
            view.showSuccess("Added catalog item: " + item.getTitle() + " (" + item.getId() + ")");
        } else {
            view.showMessage("[INFO] Item already exists: " + item.getId());
        }
    }

    private void executeCommand(LibraryCommand command) {
        try {
            invoker.execute(command);
            view.showSuccess(command.getDescription());
        } catch (RuntimeException ex) {
            view.showError(command.getDescription() + " -> " + ex.getMessage());
        }
    }

    private List<LibraryItem> collect(CatalogIterator iterator) {
        List<LibraryItem> items = new ArrayList<>();
        while (iterator.hasNext()) {
            items.add(iterator.next());
        }
        return items;
    }

    /** Builds policy summary strings for display in Member tables. */
    public List<String> buildPolicySummaries(List<Member> members) {
        List<String> summaries = new ArrayList<>();
        for (Member member : members) {
            BorrowingPolicy policy = service.getPolicyFor(member);
            summaries.add(policy.getPolicyName()
                    + " (" + policy.getLoanDays() + "d, max " + policy.getMaxLoans() + ")");
        }
        return summaries;
    }
}
