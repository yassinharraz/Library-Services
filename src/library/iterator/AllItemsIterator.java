package library.iterator;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import library.model.LibraryItem;

/**
 * Iterates over every {@link LibraryItem} in a catalog snapshot in
 * insertion order.
 */
public class AllItemsIterator implements CatalogIterator {

    private final List<LibraryItem> items;
    private int index = 0;

    public AllItemsIterator(List<LibraryItem> items) {
        Objects.requireNonNull(items, "items");
        this.items = new ArrayList<>(items);
    }

    @Override
    public boolean hasNext() {
        return index < items.size();
    }

    @Override
    public LibraryItem next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more items in catalog iterator.");
        }
        return items.get(index++);
    }
}
