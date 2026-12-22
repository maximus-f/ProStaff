package me.perotin.staffcompass.network;

import me.perotin.staffcompass.Roster;
import me.perotin.staffcompass.Settings;
import me.perotin.staffcompass.directory.*;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.*;
import java.util.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ProxyBridgeTest {
    private final Player viewer = mock(Player.class);
    private final Player mod = mock(Player.class);
    private final Plugin plugin = mock(Plugin.class);
    private final Settings settings = new Settings("hub", List.of(), false, null, Set.of("survival"), false);
    private final Roster roster = new Roster(settings, () -> List.of(mod));
    private final ProxyBridge bridge = new ProxyBridge(plugin, roster);
    private final UUID id = UUID.randomUUID();
    private final Member remote = new Member(id, "Alex", "Mod", 1, "survival", Availability.ONLINE);

    @Test public void joinRequiresPermissionAndAConfiguredTarget() throws Exception {
        bridge.join(viewer, remote);
        when(viewer.hasPermission("staffcompass.join")).thenReturn(true);
        bridge.join(viewer, new Member(id, "Alex", "Mod", 1, "other", Availability.ONLINE));
        bridge.join(viewer, remote);
        var packet = ArgumentCaptor.forClass(byte[].class);
        verify(viewer, times(1)).sendPluginMessage(eq(plugin), eq("BungeeCord"), packet.capture());
        var in = new DataInputStream(new ByteArrayInputStream(packet.getValue()));
        assertEquals("Connect", in.readUTF());
        assertEquals("survival", in.readUTF());
    }

    @Test public void receivingServerChecksCurrentAvailabilityAndMessageAge() throws Exception {
        Server server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        when(server.getPlayer(id)).thenReturn(mod);
        when(mod.hasPermission("staffcompass.listed")).thenReturn(true);
        when(mod.getUniqueId()).thenReturn(id);
        long now = System.currentTimeMillis();
        receive("other", now);
        receive("survival", now - Presence.TTL_MS);
        receive("survival", now);
        roster.status(id, Availability.BUSY);
        receive("survival", now);
        verify(mod, times(1)).sendMessage(contains("Where is spawn?"));
    }

    private void receive(String from, long time) throws Exception {
        var payload = Wire.encode(new Wire.Request(from, time, id, "Sam", "Where is spawn?"));
        var in = new DataInputStream(new ByteArrayInputStream(Wire.forward("hub", payload)));
        in.readUTF();
        in.readUTF();
        bridge.onPluginMessageReceived("BungeeCord", viewer, in.readAllBytes());
    }
}
