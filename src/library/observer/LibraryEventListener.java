package library.observer;

/**
 * Observer interface in the Observer pattern. Concrete observers implement
 * {@link #update(LibraryEvent)} to react independently to library events.
 */
public interface LibraryEventListener {

    /** Handles a published library circulation event. */
    void update(LibraryEvent event);
}
