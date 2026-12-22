package me.perotin.staffcompass.network;

import me.perotin.staffcompass.directory.Member;
import java.util.*;

/** Main-thread cache of complete, short-lived snapshots from explicitly configured peers. */
public final class Presence {
    public static final int TTL_MS = 15_000;
    private final Set<String> peers;
    private final Map<String, Snapshot> snapshots = new HashMap<>();

    public Presence(Set<String> peers) {
        this.peers = Set.copyOf(peers);
    }

    public boolean accepts(String server, long sentAt, long now) {
        return peers.contains(server) && sentAt > now - TTL_MS && sentAt <= now + 2_000;
    }

    public void receive(Snapshot update, long now) {
        if (!accepts(update.server(), update.sentAt(), now)) return;
        snapshots.merge(update.server(), update, (old, next) -> next.sentAt() > old.sentAt() ? next : old);
    }

    public List<Member> members(long now) {
        // Newest sighting wins when a player hops between two remote servers.
        return snapshots.values().stream()
                .filter(s -> accepts(s.server(), s.sentAt(), now))
                .sorted(Comparator.comparingLong(Snapshot::sentAt).thenComparing(Snapshot::server))
                .flatMap(s -> s.members().stream()).toList();
    }
}
