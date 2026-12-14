package library.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import library.model.Member;
import library.model.MembershipType;

public class MemberRegistry {

    private final Map<String, Member> membersById = new LinkedHashMap<>();

    public void registerMember(Member member) {
        Objects.requireNonNull(member, "member");
        if (membersById.containsKey(member.getId())) {
            throw new IllegalArgumentException(
                    "A member with id '" + member.getId() + "' is already registered.");
        }
        membersById.put(member.getId(), member);
    }

    public boolean removeMember(String id) {
        if (id == null) {
            return false;
        }
        return membersById.remove(id) != null;
    }

    public Member findById(String id) {
        if (id == null) {
            return null;
        }
        return membersById.get(id);
    }

    public List<Member> getAllMembers() {
        return Collections.unmodifiableList(new ArrayList<>(membersById.values()));
    }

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
