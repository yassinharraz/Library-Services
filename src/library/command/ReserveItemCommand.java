package library.command;

import java.time.LocalDate;
import java.util.Objects;
import library.service.LibraryService;

/**
 * Concrete Command that encapsulates a reserve-item request.
 */
public class ReserveItemCommand implements LibraryCommand {

    private final LibraryService service;
    private final String memberId;
    private final String itemId;
    private final LocalDate reservationDate;

    public ReserveItemCommand(LibraryService service, String memberId, String itemId) {
        this(service, memberId, itemId, LocalDate.now());
    }

    public ReserveItemCommand(
            LibraryService service,
            String memberId,
            String itemId,
            LocalDate reservationDate) {
        this.service = Objects.requireNonNull(service, "service");
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member id must not be empty.");
        }
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Item id must not be empty.");
        }
        this.memberId = memberId;
        this.itemId = itemId;
        this.reservationDate = Objects.requireNonNull(reservationDate, "reservationDate");
    }

    @Override
    public void execute() {
        service.reserveItem(memberId, itemId, reservationDate);
    }

    @Override
    public String getDescription() {
        return "Reserve item " + itemId + " for member " + memberId + " (date: " + reservationDate + ")";
    }

    public String getMemberId() {
        return memberId;
    }

    public String getItemId() {
        return itemId;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }
}
