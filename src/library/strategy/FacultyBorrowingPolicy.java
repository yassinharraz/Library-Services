package library.strategy;

import java.util.Objects;
import library.model.ItemType;
import library.model.LibraryItem;
import library.model.Member;

/**
 * Borrowing policy for faculty members: 30-day loan period, at most 5
 * concurrent active loans, and all item types (including
 * {@link ItemType#REFERENCE}) are allowed.
 */
public class FacultyBorrowingPolicy implements BorrowingPolicy {

    public static final int LOAN_DAYS = 30;
    public static final int MAX_LOANS = 5;

    @Override
    public String getPolicyName() {
        return "Faculty Borrowing Policy";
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
        return true;
    }

    @Override
    public boolean canBorrow(Member member, LibraryItem item) {
        return getDenialReason(member, item) == null;
    }

    @Override
    public String getDenialReason(Member member, LibraryItem item) {
        Objects.requireNonNull(member, "member");
        Objects.requireNonNull(item, "item");

        int activeLoans = member.getActiveLoanCount();
        if (activeLoans >= MAX_LOANS) {
            return getPolicyName() + " allows at most " + MAX_LOANS + " active loans; "
                    + member.getName() + " already has " + activeLoans + ".";
        }
        return null;
    }

    @Override
    public String toString() {
        return getPolicyName() + " (" + LOAN_DAYS + " days, max " + MAX_LOANS + " loans, all item types)";
    }
}
