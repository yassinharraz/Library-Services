package library.model;

import java.time.LocalDate;
import java.util.Objects;
import library.state.AvailableState;
import library.state.ItemState;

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

    public void borrow(Member member) {
        state.borrow(this, Objects.requireNonNull(member, "member"));
    }

    public void returnItem() {
        state.returnItem(this);
    }

    public Reservation reserve(Member member) {
        return reserve(member, LocalDate.now());
    }

    public Reservation reserve(Member member, LocalDate date) {
        return state.reserve(this, Objects.requireNonNull(member, "member"), Objects.requireNonNull(date, "date"));
    }

    public void cancelReservation(Member member) {
        state.cancelReservation(this, Objects.requireNonNull(member, "member"));
    }

    public void setState(ItemState state) {
        this.state = Objects.requireNonNull(state, "state");
    }

    public void setCurrentBorrower(Member member) {
        this.currentBorrower = member;
    }

    public void setActiveReservation(Reservation reservation) {
        this.activeReservation = reservation;
    }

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

    public Member getCurrentBorrower() {
        return currentBorrower;
    }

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
