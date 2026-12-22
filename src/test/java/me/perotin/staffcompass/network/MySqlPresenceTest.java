package me.perotin.staffcompass.network;

import me.perotin.staffcompass.directory.*;
import org.junit.Test;
import org.junit.Assume;
import java.util.*;
import static org.junit.Assert.*;

public class MySqlPresenceTest {
    @Test public void failsFastOnMissingCredentials() {
        assertThrows(IllegalArgumentException.class, () -> new MySqlPresence(Map.of()));
    }

    @Test public void twoBackendsCanRestartWithoutWipingEachOther() throws Exception {
        Assume.assumeTrue("Requires a disposable MySQL instance", "true".equals(System.getenv("STAFFCOMPASS_TEST_MYSQL")));
        var storage = new MySqlPresence(System.getenv());
        String first = "a-" + UUID.randomUUID();
        String second = "b-" + UUID.randomUUID();
        var mod = new Member(UUID.randomUUID(), "Sam", "Mod", 1, first, Availability.DUTY);
        long now = System.currentTimeMillis();
        var full = new Snapshot(first, now, List.of(mod));
        var empty = new Snapshot(second, now, List.of());
        storage.exchange(full, Set.of(second));
        assertEquals(List.of(full), storage.exchange(empty, Set.of(first)));
        var restarted = new MySqlPresence(System.getenv());
        assertEquals(List.of(empty), restarted.exchange(new Snapshot(first, now - 10, List.of()), Set.of(second)));
        assertEquals(List.of(full), storage.exchange(empty, Set.of(first)));
        var cleared = new Snapshot(first, now + 1, List.of());
        restarted.exchange(cleared, Set.of(second));
        assertEquals(List.of(cleared), storage.exchange(empty, Set.of(first)));
        assertTrue(storage.exchange(new Snapshot(second, now + 20000, List.of()), Set.of(first)).isEmpty());
    }
}
