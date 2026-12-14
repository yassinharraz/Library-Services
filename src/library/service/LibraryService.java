package library.service;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import library.iterator.CatalogIterator;
import library.model.ItemType;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;
import library.model.MembershipType;
import library.model.Reservation;
import library.observer.EventManager;
import library.observer.LibraryEvent;
import library.observer.LibraryEventType;
import library.repository.Catalog;
import library.repository.MemberRegistry;
import library.strategy.BorrowingPolicy;

public class LibraryService {

    private final Catalog catalog;
    private final MemberRegistry memberRegistry;
    private final EventManager eventManager;
    private final Map<MembershipType, BorrowingPolicy> policyOverrides =
            new EnumMap<>(MembershipType.class);

    public LibraryService(Catalog catalog, MemberRegistry memberRegistry) {
        this(catalog, memberRegistry, new EventManager());
    }

    public LibraryService(
            Catalog catalog,
            MemberRegistry memberRegistry,
            EventManager eventManager) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.memberRegistry = Objects.requireNonNull(memberRegistry, "memberRegistry");
        this.eventManager = Objects.requireNonNull(eventManager, "eventManager");
    }

    public void setPolicyOverride(MembershipType membershipType, BorrowingPolicy policy) {
        Objects.requireNonNull(membershipType, "membershipType");
        Objects.requireNonNull(policy, "policy");
        policyOverrides.put(membershipType, policy);
    }

    public void clearPolicyOverride(MembershipType membershipType) {
        Objects.requireNonNull(membershipType, "membershipType");
        policyOverrides.remove(membershipType);
    }

    public BorrowingPolicy getPolicyFor(Member member) {
        Objects.requireNonNull(member, "member");
        BorrowingPolicy override = policyOverrides.get(member.getMembershipType());
        return override != null
                ? override
                : BorrowingPolicy.forMembershipType(member.getMembershipType());
    }

    public Loan borrowItem(String memberId, String itemId) {
        return borrowItem(memberId, itemId, LocalDate.now());
    }

    public Loan borrowItem(String memberId, String itemId, LocalDate borrowDate) {
        Objects.requireNonNull(borrowDate, "borrowDate");
        Member member = requireMember(memberId);
        LibraryItem item = requireItem(itemId);

        BorrowingPolicy policy = getPolicyFor(member);
        policy.validateBorrow(member, item);

        item.borrow(member);

        Loan loan = new Loan(item, member, borrowDate, policy.getLoanDays());
        member.addLoan(loan);

        eventManager.notifyListeners(new LibraryEvent(
                LibraryEventType.BORROWED,
                item,
                member,
                "Borrowed '" + item.getTitle() + "' (" + loan.getId()
                        + ", due " + loan.getDueDate() + ", policy: "
                        + policy.getPolicyName() + ")."));
        return loan;
    }

    public Loan returnItem(String itemId) {
        return returnItem(itemId, LocalDate.now());
    }

    public Loan returnItem(String itemId, LocalDate returnDate) {
        Objects.requireNonNull(returnDate, "returnDate");
        LibraryItem item = requireItem(itemId);

        Member borrower = item.getCurrentBorrower();
        Loan activeLoan = borrower != null ? borrower.findActiveLoan(item) : null;

        item.returnItem();

        if (activeLoan != null) {
            activeLoan.markReturned(returnDate);
        }

        eventManager.notifyListeners(new LibraryEvent(
                LibraryEventType.RETURNED,
                item,
                borrower,
                "Returned '" + item.getTitle() + "' ("
                        + (activeLoan != null ? activeLoan.getId() : item.getId()) + ")."));

        if (item.isReadyForPickup()) {
            Reservation reservation = item.getActiveReservation();
            Member reserver = reservation.getMember();
            eventManager.notifyListeners(new LibraryEvent(
                    LibraryEventType.READY_FOR_PICKUP,
                    item,
                    reserver,
                    "'" + item.getTitle() + "' is now ready for pickup (reservation "
                            + reservation.getId() + ")."));
        }

        return activeLoan;
    }

    public Reservation reserveItem(String memberId, String itemId) {
        return reserveItem(memberId, itemId, LocalDate.now());
    }

    public Reservation reserveItem(String memberId, String itemId, LocalDate reservationDate) {
        Objects.requireNonNull(reservationDate, "reservationDate");
        Member member = requireMember(memberId);
        LibraryItem item = requireItem(itemId);

        Reservation reservation = item.reserve(member, reservationDate);

        eventManager.notifyListeners(new LibraryEvent(
                LibraryEventType.RESERVED,
                item,
                member,
                "Reserved '" + item.getTitle() + "' (" + reservation.getId() + ")."));
        return reservation;
    }

    public void cancelReservation(String memberId, String itemId) {
        Member member = requireMember(memberId);
        LibraryItem item = requireItem(itemId);

        item.cancelReservation(member);

        eventManager.notifyListeners(new LibraryEvent(
                LibraryEventType.RESERVATION_CANCELLED,
                item,
                member,
                "Cancelled reservation on '" + item.getTitle() + "'."));
    }

    public CatalogIterator getAllItemsIterator() {
        return catalog.createAllItemsIterator();
    }

    public CatalogIterator getAvailableItemsIterator() {
        return catalog.createAvailableItemsIterator();
    }

    public CatalogIterator getTypeFilterIterator(ItemType type) {
        return catalog.createTypeFilterIterator(type);
    }

    public List<LibraryItem> searchItems(String query) {
        return catalog.search(query);
    }

    public LibraryItem findItemById(String itemId) {
        return catalog.findById(itemId);
    }

    public Member findMemberById(String memberId) {
        return memberRegistry.findById(memberId);
    }

    public List<Member> getAllMembers() {
        return memberRegistry.getAllMembers();
    }

    public Catalog getCatalog() {
        return catalog;
    }

    public MemberRegistry getMemberRegistry() {
        return memberRegistry;
    }

    public EventManager getEventManager() {
        return eventManager;
    }

    private Member requireMember(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member id must not be empty.");
        }
        Member member = memberRegistry.findById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("No member found with id '" + memberId + "'.");
        }
        return member;
    }

    private LibraryItem requireItem(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Item id must not be empty.");
        }
        LibraryItem item = catalog.findById(itemId);
        if (item == null) {
            throw new IllegalArgumentException("No item found with id '" + itemId + "'.");
        }
        return item;
    }
}
