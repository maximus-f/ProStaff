package me.perotin.staffcompass.network;

import me.perotin.staffcompass.directory.*;
import org.junit.Test;

import java.util.*;
import static org.junit.Assert.*;

public class PresenceTest {
    private final long now = 100_000;
    private final Presence cache = new Presence(Set.of("hub", "games"));
    private final Member mod = new Member(UUID.randomUUID(), "Sam", "Mod", 1, "hub", Availability.DUTY);
    private final Snapshot hub = new Snapshot("hub", now, List.of(mod));

    @Test public void silentServersExpireEvenWithoutNewPackets() {
        cache.receive(hub, now);
        assertEquals(List.of(mod), cache.members(now));
        assertTrue(cache.members(now + Presence.TTL_MS).isEmpty());
    }

    @Test public void aLateReplyCannotResurrectSomeoneWhoLeft() {
        cache.receive(new Snapshot("hub", now + 1, List.of()), now + 1);
        cache.receive(hub, now + 2);
        assertTrue(cache.members(now + 2).isEmpty());
    }

    @Test public void rejectsUnknownServersAndClockSkew() {
        cache.receive(new Snapshot("unknown", now, List.of(mod)), now);
        cache.receive(hub, now - 3000);
        assertTrue(cache.members(now).isEmpty());
    }

    @Test public void switchesServerWithoutDuplicatingPlayers() {
        var moved = new Member(mod.id(), mod.name(), mod.rank(), 1, "games", Availability.DUTY);
        cache.receive(new Snapshot("games", now + 500, List.of(moved)), now + 501);
        cache.receive(hub, now + 502);
        assertEquals(List.of(moved), new Directory(List.of(), cache.members(now + 502), Set.of()).entries());
    }
}
