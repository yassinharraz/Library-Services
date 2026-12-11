package library.repository;

import java.util.Objects;
import library.model.ItemType;
import library.model.LibraryItem;
import library.model.Member;
import library.model.MembershipType;

/**
 * Seeds a {@link Catalog} and {@link MemberRegistry} with initial sample
 * items across all {@link ItemType} values and sample members across both
 * {@link MembershipType} categories.
 */
public final class SampleDataLoader {

    private SampleDataLoader() {
    }

    /** Populates both the catalog and the member registry with sample data. */
    public static void loadSampleData(Catalog catalog, MemberRegistry registry) {
        loadSampleItems(catalog);
        loadSampleMembers(registry);
    }

    /** Populates the catalog with sample books, reference works, and journals. */
    public static void loadSampleItems(Catalog catalog) {
        Objects.requireNonNull(catalog, "catalog");

        catalog.addItem(new LibraryItem(
                "I-001", "Design Patterns: Elements of Reusable Object-Oriented Software",
                "Erich Gamma et al.", ItemType.BOOK));
        catalog.addItem(new LibraryItem(
                "I-002", "Clean Code",
                "Robert C. Martin", ItemType.BOOK));
        catalog.addItem(new LibraryItem(
                "I-003", "Effective Java",
                "Joshua Bloch", ItemType.BOOK));
        catalog.addItem(new LibraryItem(
                "I-004", "Head First Design Patterns",
                "Eric Freeman & Elisabeth Robson", ItemType.BOOK));
        catalog.addItem(new LibraryItem(
                "I-005", "CRC Handbook of Computer Science",
                "Allen B. Tucker", ItemType.REFERENCE));
        catalog.addItem(new LibraryItem(
                "I-006", "Oxford Dictionary of Computer Science",
                "Andrew Butterfield", ItemType.REFERENCE));
        catalog.addItem(new LibraryItem(
                "I-007", "IEEE Transactions on Software Engineering (Vol. 52)",
                "IEEE Computer Society", ItemType.JOURNAL));
        catalog.addItem(new LibraryItem(
                "I-008", "Communications of the ACM (Vol. 69)",
                "ACM", ItemType.JOURNAL));
    }

    /** Populates the member registry with sample student and faculty members. */
    public static void loadSampleMembers(MemberRegistry registry) {
        Objects.requireNonNull(registry, "registry");

        registry.registerMember(new Member("M-001", "Yassin Harraz", MembershipType.STUDENT));
        registry.registerMember(new Member("M-002", "Youssef Hatem", MembershipType.STUDENT));
        registry.registerMember(new Member("M-003", "Dr. Nadia El-Masry", MembershipType.FACULTY));
        registry.registerMember(new Member("M-004", "Prof. Karim Mansour", MembershipType.FACULTY));
    }
}
