package library.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A member's hold on an item that is currently on loan. Created ACTIVE;
 * ends either CANCELLED (member withdrew it) or FULFILLED (member
 * borrowed the item).
 */
public class Reservation {

    public enum Status {
        ACTIVE, CANCELLED, FULFILLED
    }

    private static int nextNumber = 1;

    private final String id;
    private final LibraryItem item;
    private final Member member;
    private final LocalDate reservationDate;
    private Status status = Status.ACTIVE;

    public Reservation(LibraryItem item, Member member, LocalDate reservationDate) {
        this.id = String.format("R-%03d", nextNumber++);
        this.item = Objects.requireNonNull(item, "item");
        this.member = Objects.requireNonNull(member, "member");
        this.reservationDate = Objects.requireNonNull(reservationDate, "reservationDate");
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

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == Status.ACTIVE;
    }

    public void cancel() {
        requireActive("cancel");
        status = Status.CANCELLED;
    }

    public void fulfill() {
        requireActive("fulfill");
        status = Status.FULFILLED;
    }

    private void requireActive(String action) {
        if (!isActive()) {
            throw new IllegalStateException("Cannot " + action + " reservation " + id + ": it is already " + status + ".");
        }
    }

    @Override
    public String toString() {
        return id + ": " + item.getTitle() + " held for " + member.getName()
                + " (since " + reservationDate + ", " + status + ")";
    }
}
