package me.perotin.staffcompass.directory;

import org.junit.Test;

import java.util.*;
import static org.junit.Assert.*;

public class DirectoryTest {
    private final Member sam = member("Sam", 1);
    private final Member alex = member("alex", 2);
    private final Member ben = member("Ben", 2);

    private Member member(String name, int priority) {
        return new Member(UUID.randomUUID(), name, "Mod", priority, "hub", Availability.ONLINE);
    }

    @Test public void sortsByRankThenNameAndShowsDuplicatesOnce() {
        var d = new Directory(List.of(ben, sam), List.of(ben, alex, alex), Set.of());
        assertEquals(List.of(sam, alex, ben), d.entries());
        assertEquals(Optional.of(alex), d.named("Alex"));
    }

    @Test public void locallyInvisibleOrDemotedPlayerCannotReappearFromAnotherServer() {
        var d = new Directory(List.of(), List.of(sam), Set.of(sam.id()));
        assertTrue(d.entries().isEmpty());
        assertTrue(d.find(sam.id()).isEmpty());
        assertTrue(d.named("Sam").isEmpty());
    }

    @Test public void hiddenSessionOverridesRemoteEntryEvenIfNotInConnectedSet() {
        var hidden = new Member(sam.id(), "Sam", "Mod", 1, "games", Availability.HIDDEN);
        assertTrue(new Directory(List.of(hidden), List.of(sam), Set.of()).entries().isEmpty());
    }
}
