package library.state;

import java.time.LocalDate;
import library.model.LibraryItem;
import library.model.Member;
import library.model.Reservation;

/**
 * The item has been returned and is held for the member who reserved it.
 * Only that member can borrow it (fulfilling the reservation) or cancel
 * the hold (making it available). It cannot be returned (it is not on
 * loan) or reserved again.
 */
public final class ReservedState implements ItemState {

    private static final ReservedState INSTANCE = new ReservedState();

    private ReservedState() {
    }

    public static ReservedState getInstance() {
        return INSTANCE;
    }

    @Override
    public void borrow(LibraryItem item, Member member) {
        Reservation reservation = item.getActiveReservation();
        if (!reservation.getMember().equals(member)) {
            throw new IllegalStateException("Cannot borrow '" + item.getTitle()
                    + "': it is held for " + reservation.getMember().getName() + ".");
        }
        reservation.fulfill();
        item.setActiveReservation(null);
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
                + "': it is already held for " + item.getActiveReservation().getMember().getName() + ".");
    }

    @Override
    public void cancelReservation(LibraryItem item, Member member) {
        StateRules.cancelOwnReservation(item, member);
        item.setState(AvailableState.getInstance());
    }

    @Override
    public String getName() {
        return "Reserved";
    }

    @Override
    public boolean isAvailable() {
        return false;
    }

    @Override
    public String toString() {
        return getName();
    }
}
