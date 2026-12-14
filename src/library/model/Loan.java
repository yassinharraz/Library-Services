package library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Loan {

    private static int nextNumber = 1;

    private final String id;
    private final LibraryItem item;
    private final Member member;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(LibraryItem item, Member member, LocalDate borrowDate, int loanDays) {
        if (loanDays <= 0) {
            throw new IllegalArgumentException("Loan length must be at least one day.");
        }
        this.id = String.format("L-%03d", nextNumber++);
        this.item = Objects.requireNonNull(item, "item");
        this.member = Objects.requireNonNull(member, "member");
        this.borrowDate = Objects.requireNonNull(borrowDate, "borrowDate");
        this.dueDate = borrowDate.plusDays(loanDays);
    }

    public String getId() {
        return id;
    }

    public LibraryItem getItem() {
        return item;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public void markReturned(LocalDate date) {
        Objects.requireNonNull(date, "date");
        if (!isActive()) {
            throw new IllegalStateException("Loan " + id + " was already returned on " + returnDate + ".");
        }
        if (date.isBefore(borrowDate)) {
            throw new IllegalArgumentException("Return date cannot be before the borrow date.");
        }
        this.returnDate = date;
    }

    public boolean isOverdue(LocalDate today) {
        return isActive() && today.isAfter(dueDate);
    }

    public long getDaysOverdue(LocalDate today) {
        LocalDate end = isActive() ? today : returnDate;
        long days = ChronoUnit.DAYS.between(dueDate, end);
        return Math.max(0, days);
    }

    @Override
    public String toString() {
        String status = isActive() ? "ACTIVE" : "RETURNED " + returnDate;
        return id + ": " + item.getTitle() + " -> " + member.getName()
                + " (borrowed " + borrowDate + ", due " + dueDate + ", " + status + ")";
    }
}
