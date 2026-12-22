package me.perotin.staffcompass.directory;

import java.util.*;

/** Local sessions always override remote sightings, including locally hidden players. */
public final class Directory {
    private final List<Member> entries;

    public Directory(Collection<Member> local, Collection<Member> remote, Set<UUID> connectedHere) {
        Map<UUID, Member> distinct = new HashMap<>();
        for (Member member : remote) {
            if (!connectedHere.contains(member.id())) distinct.put(member.id(), member);
        }
        for (Member member : local) distinct.put(member.id(), member);
        entries = distinct.values().stream()
                .filter(Member::visible)
                .sorted(Comparator.comparingInt(Member::priority)
                        .thenComparing(Member::name, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Member::id))
                .toList();
    }

    public List<Member> entries() {
        return entries;
    }

    public Optional<Member> find(UUID id) {
        return entries.stream().filter(m -> m.id().equals(id)).findFirst();
    }

    public Optional<Member> named(String name) {
        return entries.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst();
    }
}
