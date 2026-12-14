package library.strategy;

import java.util.Objects;
import library.model.ItemType;
import library.model.LibraryItem;
import library.model.Member;
import library.model.MembershipType;

public interface BorrowingPolicy {

    String getPolicyName();

    int getLoanDays();

    int getMaxLoans();

    boolean isItemTypeAllowed(ItemType type);

    boolean canBorrow(Member member, LibraryItem item);

    String getDenialReason(Member member, LibraryItem item);

    default void validateBorrow(Member member, LibraryItem item) {
        String reason = getDenialReason(member, item);
        if (reason != null) {
            throw new IllegalStateException(reason);
        }
    }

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
