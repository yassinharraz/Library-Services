package library.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class EventManager {

    private final List<LibraryEventListener> listeners = new ArrayList<>();

    public void subscribe(LibraryEventListener listener) {
        Objects.requireNonNull(listener, "listener");
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public boolean unsubscribe(LibraryEventListener listener) {
        if (listener == null) {
            return false;
        }
        return listeners.remove(listener);
    }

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
