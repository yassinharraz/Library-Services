package library.model;

/**
 * Kinds of items held in the library catalog.
 */
public enum ItemType {
    BOOK("Book"),
    REFERENCE("Reference"),
    JOURNAL("Journal");

    private final String displayName;

    ItemType(String displayName) {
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
