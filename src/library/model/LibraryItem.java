package library.model;

import java.time.LocalDate;
import java.util.Objects;
import library.state.AvailableState;
import library.state.ItemState;

/**
 * A catalog item and the Context of the State pattern. Every circulation
 * request is delegated to the current {@link ItemState}, which either
 * performs the transition or rejects it with an
 * {@link IllegalStateException}.
 *
 * <p>The item only tracks its own status (current borrower and active
 * reservation). Creating {@link Loan} records, applying borrowing policies
 * and publishing events is done by the service layer.
 */
public class LibraryItem {

    private final String id;
    private final String title;
    private final String author;
    private final ItemType type;

    private ItemState state = AvailableState.getInstance();
    private Member currentBorrower;
    private Reservation activeReservation;

    public LibraryItem(String id, String title, String author, ItemType type) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Item id must not be empty.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Item title must not be empty.");
        }
        this.id = id;
        this.title = title;
        this.author = author == null ? "" : author;
        this.type = Objects.requireNonNull(type, "type");
    }

    // ----- Circulation requests: delegated to the current state -----

    /** Lends the item to the member. */
    public void borrow(Member member) {
        state.borrow(this, Objects.requireNonNull(member, "member"));
    }

    /**
     * Takes the item back. Afterwards the item is either available, or held
     * for the reserving member (check {@link #isReadyForPickup()}).
     */
    public void returnItem() {
        state.returnItem(this);
    }

    /** Places a hold on the item for the member, using today's date. */
    public Reservation reserve(Member member) {
        return reserve(member, LocalDate.now());
    }

    /** Places a hold on the item for the member. */
    public Reservation reserve(Member member, LocalDate date) {
        return state.reserve(this, Objects.requireNonNull(member, "member"), Objects.requireNonNull(date, "date"));
    }

    /** Withdraws the member's hold on the item. */
    public void cancelReservation(Member member) {
        state.cancelReservation(this, Objects.requireNonNull(member, "member"));
    }

    // ----- Used by the state classes -----

    public void setState(ItemState state) {
        this.state = Objects.requireNonNull(state, "state");
    }

    public void setCurrentBorrower(Member member) {
        this.currentBorrower = member;
    }

    public void setActiveReservation(Reservation reservation) {
        this.activeReservation = reservation;
    }

    // ----- Queries -----

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public ItemType getType() {
        return type;
    }

    public ItemState getState() {
        return state;
    }

    public String getStateName() {
        return state.getName();
    }

    /** The member who has the item, or null if it is not on loan. */
    public Member getCurrentBorrower() {
        return currentBorrower;
    }

    /** The active hold on the item, or null if there is none. */
    public Reservation getActiveReservation() {
        return activeReservation;
    }

    public boolean isAvailable() {
        return state.isAvailable();
    }

    public boolean isBorrowed() {
        return currentBorrower != null;
    }

    public boolean hasActiveReservation() {
        return activeReservation != null && activeReservation.isActive();
    }

    /** True when the item is back on the shelf and held for a reserving member. */
    public boolean isReadyForPickup() {
        return !isBorrowed() && hasActiveReservation();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LibraryItem)) {
            return false;
        }
        return id.equals(((LibraryItem) o).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        String text = "[" + id + "] " + title + (author.isEmpty() ? "" : " by " + author)
                + " (" + type + ") - " + getStateName();
        if (currentBorrower != null) {
            text += ", borrowed by " + currentBorrower.getName();
        }
        if (hasActiveReservation()) {
            text += ", reserved for " + activeReservation.getMember().getName();
        }
        return text;
    }
}
