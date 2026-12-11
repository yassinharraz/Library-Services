package library.state;

import java.time.LocalDate;
import library.model.LibraryItem;
import library.model.Member;
import library.model.Reservation;

/**
 * The item is on the shelf. It can be borrowed; it cannot be returned
 * (it is not on loan) or reserved (it can simply be borrowed instead).
 */
public final class AvailableState implements ItemState {

    private static final AvailableState INSTANCE = new AvailableState();

    private AvailableState() {
    }

    public static AvailableState getInstance() {
        return INSTANCE;
    }

    @Override
    public void borrow(LibraryItem item, Member member) {
        item.setCurrentBorrower(member);
        item.setState(BorrowedState.getInstance());
    }

    @Override
    public void returnItem(LibraryItem item) {
        throw new IllegalStateException("Cannot return '" + item.getTitle() + "': it is not on loan.");
    }

    @Override
    public Reservation reserve(LibraryItem item, Member member, LocalDate date) {
        throw new IllegalStateException("Cannot reserve '" + item.getTitle()
                + "': it is available and can be borrowed now.");
    }

    @Override
    public void cancelReservation(LibraryItem item, Member member) {
        throw new IllegalStateException("Cannot cancel: '" + item.getTitle() + "' has no active reservation.");
    }

    @Override
    public String getName() {
        return "Available";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public String toString() {
        return getName();
    }
}
