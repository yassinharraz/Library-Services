package library.observer;

import java.time.LocalDateTime;
import java.util.Objects;
import library.model.LibraryItem;
import library.model.Member;

/**
 * Immutable event payload passed to {@link LibraryEventListener} instances
 * when a circulation action occurs.
 */
public class LibraryEvent {

    private final LibraryEventType type;
    private final LibraryItem item;
    private final Member member;
    private final String message;
    private final LocalDateTime timestamp;

    public LibraryEvent(LibraryEventType type, LibraryItem item, Member member, String message) {
        this(type, item, member, message, LocalDateTime.now());
    }

    public LibraryEvent(
            LibraryEventType type,
            LibraryItem item,
            Member member,
            String message,
            LocalDateTime timestamp) {
        this.type = Objects.requireNonNull(type, "type");
        this.item = Objects.requireNonNull(item, "item");
        this.member = member;
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Event message must not be empty.");
        }
        this.message = message;
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
    }

    public LibraryEventType getType() {
        return type;
    }

    public LibraryItem getItem() {
        return item;
    }

    /** The member associated with this event, or {@code null} if not applicable. */
    public Member getMember() {
        return member;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "[" + type.getDisplayName() + "] " + message;
    }
}
