package library.observer;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import library.model.Member;

/**
 * Concrete Observer #2: maintains a timestamped audit trail of every
 * circulation event published through {@link EventManager}.
 */
public class AuditLogObserver implements LibraryEventListener {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<String> logEntries = new ArrayList<>();

    @Override
    public void update(LibraryEvent event) {
        Objects.requireNonNull(event, "event");
        String timestamp = event.getTimestamp().format(TIMESTAMP_FORMAT);
        Member member = event.getMember();
        String memberPart = member != null ? " | Member: " + member.getId() : "";
        String entry = String.format(
                "%s | %-21s | Item: %s%s | %s",
                timestamp,
                event.getType().name(),
                event.getItem().getId(),
                memberPart,
                event.getMessage());
        logEntries.add(entry);
    }

    /** All timestamped audit log entries in chronological order, read-only. */
    public List<String> getLogEntries() {
        return Collections.unmodifiableList(logEntries);
    }

    public int getEntryCount() {
        return logEntries.size();
    }

    public void clear() {
        logEntries.clear();
    }
}
