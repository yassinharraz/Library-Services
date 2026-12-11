package library.iterator;

import library.model.LibraryItem;

/**
 * Iterator interface for traversing {@link LibraryItem} entries in the
 * catalog without exposing the catalog's internal collection.
 */
public interface CatalogIterator {

    /** Returns true if there is at least one more matching item to visit. */
    boolean hasNext();

    /**
     * Returns the next matching {@link LibraryItem} in the iteration.
     *
     * @throws java.util.NoSuchElementException if no more items remain
     */
    LibraryItem next();
}
