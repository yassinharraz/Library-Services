package library.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Subject / publisher in the Observer pattern. Manages listener
 * subscriptions and broadcasts {@link LibraryEvent}s to all registered
 * {@link LibraryEventListener} instances.
 */
public class EventManager {

    private final List<LibraryEventListener> listeners = new ArrayList<>();

    /** Registers a listener if it is not already subscribed. */
    public void subscribe(LibraryEventListener listener) {
        Objects.requireNonNull(listener, "listener");
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /** Removes a previously registered listener. */
    public boolean unsubscribe(LibraryEventListener listener) {
        if (listener == null) {
            return false;
        }
        return listeners.remove(listener);
    }

    /** Notifies all subscribed listeners in registration order. */
    public void notifyListeners(LibraryEvent event) {
        Objects.requireNonNull(event, "event");
        for (LibraryEventListener listener : new ArrayList<>(listeners)) {
            listener.update(event);
        }
    }

    public List<LibraryEventListener> getListeners() {
        return Collections.unmodifiableList(listeners);
    }

    public int getListenerCount() {
        return listeners.size();
    }
}
