package library.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import library.iterator.AllItemsIterator;
import library.iterator.AvailableItemsIterator;
import library.iterator.CatalogIterator;
import library.iterator.TypeFilterIterator;
import library.model.ItemType;
import library.model.LibraryItem;

/**
 * In-memory repository for {@link LibraryItem} instances and the Aggregate
 * in the Iterator pattern. Callers traverse the catalog via the
 * {@link CatalogIterator} factory methods without accessing its internal
 * collection directly.
 */
public class Catalog {

    private final Map<String, LibraryItem> itemsById = new LinkedHashMap<>();

    /** Adds an item to the catalog; rejects duplicate item IDs. */
    public void addItem(LibraryItem item) {
        Objects.requireNonNull(item, "item");
        if (itemsById.containsKey(item.getId())) {
            throw new IllegalArgumentException(
                    "An item with id '" + item.getId() + "' already exists in the catalog.");
        }
        itemsById.put(item.getId(), item);
    }

    /** Removes the item with the given ID, returning true if it existed. */
    public boolean removeItem(String id) {
        if (id == null) {
            return false;
        }
        return itemsById.remove(id) != null;
    }

    /** Returns the item with the given ID, or {@code null} if not found. */
    public LibraryItem findById(String id) {
        if (id == null) {
            return null;
        }
        return itemsById.get(id);
    }

    public boolean contains(String id) {
        return id != null && itemsById.containsKey(id);
    }

    public int size() {
        return itemsById.size();
    }

    public boolean isEmpty() {
        return itemsById.isEmpty();
    }

    // ----- Search methods -----

    /** Case-insensitive substring search against item titles. */
    public List<LibraryItem> searchByTitle(String query) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<LibraryItem> matches = new ArrayList<>();
        for (LibraryItem item : itemsById.values()) {
            if (item.getTitle().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(item);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    /** Case-insensitive substring search against item authors. */
    public List<LibraryItem> searchByAuthor(String query) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<LibraryItem> matches = new ArrayList<>();
        for (LibraryItem item : itemsById.values()) {
            if (item.getAuthor().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(item);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    /** Case-insensitive substring search across item ID, title, and author. */
    public List<LibraryItem> search(String query) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<LibraryItem> matches = new ArrayList<>();
        for (LibraryItem item : itemsById.values()) {
            if (item.getId().toLowerCase(Locale.ROOT).contains(needle)
                    || item.getTitle().toLowerCase(Locale.ROOT).contains(needle)
                    || item.getAuthor().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(item);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    // ----- Iterator factory methods -----

    /** Returns an iterator over all items currently in the catalog. */
    public CatalogIterator createAllItemsIterator() {
        return new AllItemsIterator(new ArrayList<>(itemsById.values()));
    }

    /** Returns an iterator over items currently in the Available state. */
    public CatalogIterator createAvailableItemsIterator() {
        return new AvailableItemsIterator(new ArrayList<>(itemsById.values()));
    }

    /** Returns an iterator over items matching the specified {@link ItemType}. */
    public CatalogIterator createTypeFilterIterator(ItemType type) {
        Objects.requireNonNull(type, "type");
        return new TypeFilterIterator(new ArrayList<>(itemsById.values()), type);
    }
}
