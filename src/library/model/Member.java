package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A registered library member. Keeps the history of the member's loans so
 * that borrowing policies can check how many loans are currently active.
 */
public class Member {

    private final String id;
    private final String name;
    private final MembershipType membershipType;
    private final List<Loan> loans = new ArrayList<>();

    public Member(String id, String name, MembershipType membershipType) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Member id must not be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Member name must not be empty.");
        }
        this.id = id;
        this.name = name;
        this.membershipType = Objects.requireNonNull(membershipType, "membershipType");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    /** Records a new loan for this member. */
    public void addLoan(Loan loan) {
        Objects.requireNonNull(loan, "loan");
        if (loan.getMember() != this) {
            throw new IllegalArgumentException("Loan " + loan.getId() + " does not belong to member " + id + ".");
        }
        loans.add(loan);
    }

    /** All loans (active and returned), read-only. */
    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    /** Loans that have not been returned yet. */
    public List<Loan> getActiveLoans() {
        List<Loan> active = new ArrayList<>();
        for (Loan loan : loans) {
            if (loan.isActive()) {
                active.add(loan);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public int getActiveLoanCount() {
        return getActiveLoans().size();
    }

    /** Returns the active loan for the given item, or null if this member has none. */
    public Loan findActiveLoan(LibraryItem item) {
        for (Loan loan : loans) {
            if (loan.isActive() && loan.getItem() == item) {
                return loan;
            }
        }
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Member)) {
            return false;
        }
        return id.equals(((Member) o).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return name + " (" + id + ", " + membershipType + ")";
    }
}
