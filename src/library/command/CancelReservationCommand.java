package library.command;

import java.util.Objects;
import library.service.LibraryService;

/**
 * Concrete Command that encapsulates a reservation-cancellation request.
 */
public class CancelReservationCommand implements LibraryCommand {

    private final LibraryService service;
    private final String memberId;
    private final String itemId;

    public CancelReservationCommand(LibraryService service, String memberId, String itemId) {
        this.service = Objects.requireNonNull(service, "service");
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member id must not be empty.");
        }
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Item id must not be empty.");
        }
        this.memberId = memberId;
        this.itemId = itemId;
    }

    @Override
    public void execute() {
        service.cancelReservation(memberId, itemId);
    }

    @Override
    public String getDescription() {
        return "Cancel reservation on item " + itemId + " for member " + memberId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getItemId() {
        return itemId;
    }
}
