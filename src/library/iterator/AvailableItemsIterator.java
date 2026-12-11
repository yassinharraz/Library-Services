package library.iterator;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import library.model.LibraryItem;

/**
 * Iterates only over catalog items that are currently available
 * ({@link LibraryItem#isAvailable()}).
 */
public class AvailableItemsIterator implements CatalogIterator {

    private final List<LibraryItem> items;
    private int index = 0;

    public AvailableItemsIterator(List<LibraryItem> items) {
        Objects.requireNonNull(items, "items");
        this.items = new ArrayList<>(items);
        advanceToNextAvailable();
    }

    private void advanceToNextAvailable() {
        while (index < items.size() && !items.get(index).isAvailable()) {
            index++;
        }
    }

    @Override
    public boolean hasNext() {
        advanceToNextAvailable();
        return index < items.size();
    }

    @Override
    public LibraryItem next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more available items in catalog iterator.");
        }
        LibraryItem current = items.get(index++);
        advanceToNextAvailable();
        return current;
    }
}
