package library.state;

import java.time.LocalDate;
import library.model.LibraryItem;
import library.model.Member;
import library.model.Reservation;

public interface ItemState {

    void borrow(LibraryItem item, Member member);

    void returnItem(LibraryItem item);

    Reservation reserve(LibraryItem item, Member member, LocalDate date);

    void cancelReservation(LibraryItem item, Member member);

    String getName();

    boolean isAvailable();
}
