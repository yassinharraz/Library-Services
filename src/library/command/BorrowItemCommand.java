package library.command;

import java.time.LocalDate;
import java.util.Objects;
import library.service.LibraryService;

/**
 * Concrete Command that encapsulates a borrow-item request.
 */
public class BorrowItemCommand implements LibraryCommand {

    private final LibraryService service;
    private final String memberId;
    private final String itemId;
    private final LocalDate borrowDate;

    public BorrowItemCommand(LibraryService service, String memberId, String itemId) {
        this(service, memberId, itemId, LocalDate.now());
    }

    public BorrowItemCommand(LibraryService service, String memberId, String itemId, LocalDate borrowDate) {
        this.service = Objects.requireNonNull(service, "service");
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member id must not be empty.");
        }
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Item id must not be empty.");
        }
        this.memberId = memberId;
        this.itemId = itemId;
        this.borrowDate = Objects.requireNonNull(borrowDate, "borrowDate");
    }

    @Override
    public void execute() {
        service.borrowItem(memberId, itemId, borrowDate);
    }

    @Override
    public String getDescription() {
        return "Borrow item " + itemId + " for member " + memberId + " (date: " + borrowDate + ")";
    }

    public String getMemberId() {
        return memberId;
    }

    public String getItemId() {
        return itemId;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }
}
