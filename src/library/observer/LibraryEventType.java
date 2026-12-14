package library.observer;

public enum LibraryEventType {

    BORROWED("Borrowed"),
    RETURNED("Returned"),
    RESERVED("Reserved"),
    RESERVATION_CANCELLED("Reservation Cancelled"),
    READY_FOR_PICKUP("Ready for Pickup");

    private final String displayName;

    LibraryEventType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
