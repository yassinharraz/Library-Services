package library.state;

import java.time.LocalDate;
import library.model.LibraryItem;
import library.model.Member;
import library.model.Reservation;

/**
 * State interface for a {@link LibraryItem}. Each concrete state decides
 * which circulation requests are allowed, performs the transition, and
 * rejects the rest by throwing {@link IllegalStateException} with a
 * message that can be shown to the user.
 *
 * <p>The states keep no data of their own (the item holds the borrower and
 * reservation), so each one is a shared singleton.
 */
public interface ItemState {

    /** Lends the item to the member. */
    void borrow(LibraryItem item, Member member);

    /** Takes the item back from its current borrower. */
    void returnItem(LibraryItem item);

    /** Places a hold on the item for the member and returns it. */
    Reservation reserve(LibraryItem item, Member member, LocalDate date);

    /** Withdraws the member's hold on the item. */
    void cancelReservation(LibraryItem item, Member member);

    /** Short display name, e.g. "Available". */
    String getName();

    /** True if any member may borrow the item right now. */
    boolean isAvailable();
}
