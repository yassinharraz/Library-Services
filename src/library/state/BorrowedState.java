package library.state;

import java.time.LocalDate;
import library.model.LibraryItem;
import library.model.Member;
import library.model.Reservation;

/**
 * The item is on loan. It can be returned and reserved by another member;
 * it cannot be borrowed. On return it moves to {@link ReservedState} if a
 * reservation is waiting, otherwise to {@link AvailableState}.
 *
 * <p>Only one active reservation per item is supported. The reserving
 * member may also cancel the reservation while the item is still on loan.
 */
public final class BorrowedState implements ItemState {

    private static final BorrowedState INSTANCE = new BorrowedState();

    private BorrowedState() {
    }

    public static BorrowedState getInstance() {
        return INSTANCE;
    }

    @Override
    public void borrow(LibraryItem item, Member member) {
        throw new IllegalStateException("Cannot borrow '" + item.getTitle()
                + "': it is already on loan to " + item.getCurrentBorrower().getName() + ".");
    }

    @Override
    public void returnItem(LibraryItem item) {
        item.setCurrentBorrower(null);
        if (item.hasActiveReservation()) {
            item.setState(ReservedState.getInstance());
        } else {
            item.setState(AvailableState.getInstance());
        }
    }

    @Override
    public Reservation reserve(LibraryItem item, Member member, LocalDate date) {
        if (member.equals(item.getCurrentBorrower())) {
            throw new IllegalStateException("Cannot reserve '" + item.getTitle()
                    + "': " + member.getName() + " is already borrowing it.");
        }
        if (item.hasActiveReservation()) {
            throw new IllegalStateException("Cannot reserve '" + item.getTitle()
                    + "': it is already reserved for " + item.getActiveReservation().getMember().getName() + ".");
        }
        Reservation reservation = new Reservation(item, member, date);
        item.setActiveReservation(reservation);
        return reservation;
    }

    @Override
    public void cancelReservation(LibraryItem item, Member member) {
        StateRules.cancelOwnReservation(item, member);
        // The item stays on loan.
    }

    @Override
    public String getName() {
        return "Borrowed";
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
