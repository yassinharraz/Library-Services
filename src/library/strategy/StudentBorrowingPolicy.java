package library.strategy;

import java.util.Objects;
import library.model.ItemType;
import library.model.LibraryItem;
import library.model.Member;

/**
 * Borrowing policy for student members: 14-day loan period, at most 2
 * concurrent active loans, and {@link ItemType#REFERENCE} items may not be
 * checked out.
 */
public class StudentBorrowingPolicy implements BorrowingPolicy {

    public static final int LOAN_DAYS = 14;
    public static final int MAX_LOANS = 2;

    @Override
    public String getPolicyName() {
        return "Student Borrowing Policy";
    }

    @Override
    public int getLoanDays() {
        return LOAN_DAYS;
    }

    @Override
    public int getMaxLoans() {
        return MAX_LOANS;
    }

    @Override
    public boolean isItemTypeAllowed(ItemType type) {
        Objects.requireNonNull(type, "type");
        return type != ItemType.REFERENCE;
    }

    @Override
    public boolean canBorrow(Member member, LibraryItem item) {
        return getDenialReason(member, item) == null;
    }

    @Override
    public String getDenialReason(Member member, LibraryItem item) {
        Objects.requireNonNull(member, "member");
        Objects.requireNonNull(item, "item");

        if (!isItemTypeAllowed(item.getType())) {
            return getPolicyName() + " does not allow checking out "
                    + item.getType().getDisplayName() + " items ('" + item.getTitle() + "').";
        }
        int activeLoans = member.getActiveLoanCount();
        if (activeLoans >= MAX_LOANS) {
            return getPolicyName() + " allows at most " + MAX_LOANS + " active loans; "
                    + member.getName() + " already has " + activeLoans + ".";
        }
        return null;
    }

    @Override
    public String toString() {
        return getPolicyName() + " (" + LOAN_DAYS + " days, max " + MAX_LOANS + " loans, no Reference)";
    }
}
