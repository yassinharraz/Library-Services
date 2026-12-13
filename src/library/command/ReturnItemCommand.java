package library.command;

import java.time.LocalDate;
import java.util.Objects;
import library.service.LibraryService;

/**
 * Concrete Command that encapsulates a return-item request.
 */
public class ReturnItemCommand implements LibraryCommand {

    private final LibraryService service;
    private final String itemId;
    private final LocalDate returnDate;

    public ReturnItemCommand(LibraryService service, String itemId) {
        this(service, itemId, LocalDate.now());
    }

    public ReturnItemCommand(LibraryService service, String itemId, LocalDate returnDate) {
        this.service = Objects.requireNonNull(service, "service");
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Item id must not be empty.");
        }
        this.itemId = itemId;
        this.returnDate = Objects.requireNonNull(returnDate, "returnDate");
    }

    @Override
    public void execute() {
        service.returnItem(itemId, returnDate);
    }

    @Override
    public String getDescription() {
        return "Return item " + itemId + " (date: " + returnDate + ")";
    }

    public String getItemId() {
        return itemId;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }
}
