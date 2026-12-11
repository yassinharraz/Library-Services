package library.iterator;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import library.model.ItemType;
import library.model.LibraryItem;

/**
 * Iterates only over catalog items matching a specified {@link ItemType}.
 */
public class TypeFilterIterator implements CatalogIterator {

    private final List<LibraryItem> items;
    private final ItemType targetType;
    private int index = 0;

    public TypeFilterIterator(List<LibraryItem> items, ItemType targetType) {
        Objects.requireNonNull(items, "items");
        this.targetType = Objects.requireNonNull(targetType, "targetType");
        this.items = new ArrayList<>(items);
        advanceToNextMatch();
    }

    private void advanceToNextMatch() {
        while (index < items.size() && items.get(index).getType() != targetType) {
            index++;
        }
    }

    @Override
    public boolean hasNext() {
        return index < items.size();
    }

    @Override
    public LibraryItem next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more " + targetType.getDisplayName() + " items in catalog iterator.");
        }
        LibraryItem current = items.get(index++);
        advanceToNextMatch();
        return current;
    }
}
