package me.perotin.staffcompass.directory;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class RankTest {
    private final List<Rank> ranks = List.of(new Rank("mod", "Moderator", 10),
            new Rank("admin", "Administrator", 1));

    @Test public void lowestMatchingPriorityWinsRegardlessOfConfigurationOrder() {
        assertEquals("Administrator", Rank.resolve(ranks, p -> true).label());
        assertEquals("Moderator", Rank.resolve(ranks, "mod"::equals).label());
    }

    @Test public void unrankedStaffGetAFallback() {
        assertEquals("Staff", Rank.resolve(ranks, p -> false).label());
    }

    @Test public void busyAndAwayDoNotOfferContact() {
        assertTrue(Availability.DUTY.acceptsMessages());
        assertTrue(Availability.ONLINE.acceptsMessages());
        assertFalse(Availability.AWAY.acceptsMessages());
        assertFalse(Availability.BUSY.acceptsMessages());
        assertFalse(Availability.HIDDEN.acceptsMessages());
    }
}
