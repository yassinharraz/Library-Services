package library.state;

import library.model.LibraryItem;
import library.model.Member;
import library.model.Reservation;

/** Checks shared by more than one state. */
final class StateRules {

    private StateRules() {
    }

    /** Cancels the item's active reservation if it belongs to the member, otherwise rejects. */
    static void cancelOwnReservation(LibraryItem item, Member member) {
        if (!item.hasActiveReservation()) {
            throw new IllegalStateException("Cannot cancel: '" + item.getTitle() + "' has no active reservation.");
        }
        Reservation reservation = item.getActiveReservation();
        if (!reservation.getMember().equals(member)) {
            throw new IllegalStateException("Cannot cancel: the reservation on '" + item.getTitle()
                    + "' belongs to " + reservation.getMember().getName() + ".");
        }
        reservation.cancel();
        item.setActiveReservation(null);
    }
}
