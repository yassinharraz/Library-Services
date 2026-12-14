package library.iterator;

import library.model.LibraryItem;

public interface CatalogIterator {

    boolean hasNext();

    LibraryItem next();
}
