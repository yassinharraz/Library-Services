package library.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import library.model.Member;

/**
 * Concrete Observer #1: records user-facing notices and alerts for library
 * members (such as loan confirmations, reservation holds, and pickup alerts).
 */
public class MemberNotificationObserver implements LibraryEventListener {

    private final List<String> notifications = new ArrayList<>();
    private final Map<String, List<String>> notificationsByMemberId = new LinkedHashMap<>();

    @Override
    public void update(LibraryEvent event) {
        Objects.requireNonNull(event, "event");
        String formatted = formatNotification(event);
        notifications.add(formatted);

        Member member = event.getMember();
        if (member != null) {
            notificationsByMemberId
                    .computeIfAbsent(member.getId(), ignored -> new ArrayList<>())
                    .add(formatted);
        }
    }

    private String formatNotification(LibraryEvent event) {
        Member member = event.getMember();
        String recipient = member != null
                ? member.getName() + " (" + member.getId() + ")"
                : "Library";
        String prefix = event.getType() == LibraryEventType.READY_FOR_PICKUP
                ? "PICKUP ALERT"
                : event.getType().getDisplayName();
        return "[" + prefix + "] To " + recipient + ": " + event.getMessage();
    }

    /** All recorded member notifications in chronological order, read-only. */
    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    /** Notifications addressed to the specified member ID, read-only. */
    public List<String> getNotificationsForMember(String memberId) {
        if (memberId == null) {
            return Collections.emptyList();
        }
        List<String> memberList = notificationsByMemberId.get(memberId);
        return memberList == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(memberList);
    }

    public int getNotificationCount() {
        return notifications.size();
    }

    public void clear() {
        notifications.clear();
        notificationsByMemberId.clear();
    }
}
