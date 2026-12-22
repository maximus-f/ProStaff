package me.perotin.staffcompass;

import org.bukkit.entity.Player;
import org.bukkit.metadata.MetadataValue;
import org.junit.Test;

import java.util.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RosterTest {
    private final Player viewer = mock(Player.class);
    private final Player mod = mock(Player.class);
    private final Roster roster = new Roster(new Settings("hub", List.of(), false, null, Set.of(), false), () -> List.of(mod));

    public RosterTest() {
        when(mod.getUniqueId()).thenReturn(UUID.randomUUID());
        when(mod.getName()).thenReturn("Alex");
        when(mod.hasPermission("staffcompass.listed")).thenReturn(true);
        when(mod.hasPermission("staffcompass.use")).thenReturn(true);
        when(viewer.canSee(mod)).thenReturn(true);
    }

    @Test public void aStaleMenuCannotMessageANowHiddenPlayer() {
        when(viewer.getUniqueId()).thenReturn(UUID.randomUUID());
        when(viewer.hasPermission("staffcompass.message")).thenReturn(true);
        var target = roster.forViewer(viewer).named("Alex").orElseThrow();
        assertTrue(roster.deliver(viewer, target, "help"));
        when(viewer.canSee(mod)).thenReturn(false);
        assertFalse(roster.deliver(viewer, target, "second"));
        verify(mod, times(1)).sendMessage(anyString());
    }

    @Test public void remoteListingsRequirePublicVisibility() {
        var other = mock(Player.class);
        var publicRoster = new Roster(roster.settings(), () -> List.of(mod, other));
        assertTrue(publicRoster.publicMembers().isEmpty());
        when(other.canSee(mod)).thenReturn(true);
        assertEquals(1, publicRoster.publicMembers().size());
        publicRoster.status(mod.getUniqueId(), me.perotin.staffcompass.directory.Availability.HIDDEN);
        assertTrue(publicRoster.publicMembers().isEmpty());
    }

    @Test public void statusIsSessionScopedAndDutyFilteringIsImmediate() {
        roster.settings(new Settings("hub", List.of(), true, null, Set.of(), false));
        assertTrue(roster.forViewer(viewer).entries().isEmpty());
        new StaffCommand(roster, null).onCommand(mod, null, "sl", new String[]{"status", "duty"});
        assertEquals(1, roster.forViewer(viewer).entries().size());
        roster.forget(mod.getUniqueId());
        assertTrue(roster.forViewer(viewer).entries().isEmpty());
    }

    @Test public void checksVisibilityAndListingPermissionOnEveryRead() {
        assertTrue(roster.forViewer(viewer).named("Alex").isPresent());
        when(viewer.canSee(mod)).thenReturn(false);
        assertTrue(roster.forViewer(viewer).entries().isEmpty());
        when(viewer.canSee(mod)).thenReturn(true);
        when(mod.hasPermission("staffcompass.listed")).thenReturn(false);
        assertTrue(roster.forViewer(viewer).entries().isEmpty());
    }

    @Test public void hidesVanishedPlayersEvenWhenTheViewerCanSeeThem() {
        var metadata = mock(MetadataValue.class);
        when(metadata.asBoolean()).thenReturn(true);
        when(mod.getMetadata("vanished")).thenReturn(List.of(metadata));
        assertTrue(roster.forViewer(viewer).entries().isEmpty());
    }
}
