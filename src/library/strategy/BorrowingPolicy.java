package library.strategy;

import java.util.Objects;
import library.model.ItemType;
import library.model.LibraryItem;
import library.model.Member;
import library.model.MembershipType;

/**
 * Strategy interface for library borrowing policies. Different concrete
 * policies define the loan duration, maximum number of active loans, and
 * which item types may be checked out.
 *
 * <p>The service layer can select a policy from a member's
 * {@link MembershipType} via {@link #forMembershipType(MembershipType)} or
 * swap policies at runtime.
 */
public interface BorrowingPolicy {

    /** Short display name of this policy (e.g., "Student Borrowing Policy"). */
    String getPolicyName();

    /** Number of days a borrowed item may be kept before it is due. */
    int getLoanDays();

    /** Maximum number of concurrent active loans permitted by this policy. */
    int getMaxLoans();

    /** True if items of the given type may be checked out under this policy. */
    boolean isItemTypeAllowed(ItemType type);

    /**
     * Returns true if the member is permitted to borrow the given item
     * according to this policy's rules (item type and active-loan limit).
     */
    boolean canBorrow(Member member, LibraryItem item);

    /**
     * Returns a user-readable explanation of why the member cannot borrow
     * the item under this policy, or {@code null} if borrowing is allowed.
     */
    String getDenialReason(Member member, LibraryItem item);

    /**
     * Enforces this policy, throwing an {@link IllegalStateException} with a
     * user-readable message if the member is not allowed to borrow the item.
     */
    default void validateBorrow(Member member, LibraryItem item) {
        String reason = getDenialReason(member, item);
        if (reason != null) {
            throw new IllegalStateException(reason);
        }
    }

    /** Returns the default borrowing policy for the given membership category. */
    static BorrowingPolicy forMembershipType(MembershipType membershipType) {
        Objects.requireNonNull(membershipType, "membershipType");
        switch (membershipType) {
            case STUDENT:
                return new StudentBorrowingPolicy();
            case FACULTY:
                return new FacultyBorrowingPolicy();
            default:
                throw new IllegalArgumentException("Unsupported membership type: " + membershipType);
        }
    }
}
