package library.model;

/**
 * Membership categories. The borrowing policy (Strategy) applied to a
 * member is chosen from this type.
 */
public enum MembershipType {
    STUDENT("Student"),
    FACULTY("Faculty");

    private final String displayName;

    MembershipType(String displayName) {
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
