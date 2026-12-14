package library.state;

import library.model.LibraryItem;
import library.model.Member;
import library.model.Reservation;

final class StateRules {

    private StateRules() {
    }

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
