package library.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import library.model.Member;
import library.model.MembershipType;

/**
 * In-memory registry of {@link Member} records indexed by member ID.
 */
public class MemberRegistry {

    private final Map<String, Member> membersById = new LinkedHashMap<>();

    /** Registers a new member; rejects duplicate member IDs. */
    public void registerMember(Member member) {
        Objects.requireNonNull(member, "member");
        if (membersById.containsKey(member.getId())) {
            throw new IllegalArgumentException(
                    "A member with id '" + member.getId() + "' is already registered.");
        }
        membersById.put(member.getId(), member);
    }

    /** Removes the member with the given ID, returning true if they existed. */
    public boolean removeMember(String id) {
        if (id == null) {
            return false;
        }
        return membersById.remove(id) != null;
    }

    /** Returns the member with the given ID, or {@code null} if not found. */
    public Member findById(String id) {
        if (id == null) {
            return null;
        }
        return membersById.get(id);
    }

    /** All registered members in registration order, read-only. */
    public List<Member> getAllMembers() {
        return Collections.unmodifiableList(new ArrayList<>(membersById.values()));
    }

    /** All registered members belonging to the given membership category, read-only. */
    public List<Member> findByMembershipType(MembershipType type) {
        Objects.requireNonNull(type, "type");
        List<Member> matches = new ArrayList<>();
        for (Member member : membersById.values()) {
            if (member.getMembershipType() == type) {
                matches.add(member);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    public boolean contains(String id) {
        return id != null && membersById.containsKey(id);
    }

    public int size() {
        return membersById.size();
    }

    public boolean isEmpty() {
        return membersById.isEmpty();
    }
}
