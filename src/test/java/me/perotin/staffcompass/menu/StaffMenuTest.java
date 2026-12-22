package me.perotin.staffcompass.menu;

import me.perotin.staffcompass.*;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.SkullMeta;
import org.junit.*;
import org.mockito.ArgumentCaptor;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.logging.Logger;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StaffMenuTest {
    @BeforeClass public static void inventoryFactory() {
        var server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getAnonymousLogger());
        var factory = mock(ItemFactory.class);
        when(factory.getItemMeta(any(Material.class))).thenAnswer(invocation -> mock(SkullMeta.class));
        when(server.getItemFactory()).thenReturn(factory);
        when(server.createInventory(any(InventoryHolder.class), anyInt(), anyString())).thenAnswer(call -> {
            Inventory inventory = mock(Inventory.class);
            InventoryHolder holder = call.getArgument(0);
            when(inventory.getHolder()).thenReturn(holder);
            return inventory;
        });
        Bukkit.setServer(server);
    }

    private Player player(String name) {
        var player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn(name);
        when(player.hasPermission("staffcompass.use")).thenReturn(true);
        when(player.hasPermission("staffcompass.listed")).thenReturn(true);
        when(player.canSee(any(Player.class))).thenReturn(true);
        return player;
    }

    private Settings defaults() throws Exception {
        var yaml = new YamlConfiguration();
        try (var input = getClass().getResourceAsStream("/config.yml")) {
            yaml.load(new InputStreamReader(input, StandardCharsets.UTF_8));
        }
        return Settings.read(yaml);
    }

    @Test public void standaloneCommandOpensOneEmptyDirectory() throws Exception {
        var viewer = player("Alex");
        var roster = new Roster(defaults(), List::of);
        var command = new StaffCommand(roster, null);
        assertTrue(command.onCommand(viewer, null, "staff", new String[0]));
        var opened = ArgumentCaptor.forClass(Inventory.class);
        verify(viewer).openInventory(opened.capture());
        var empty = (StaffMenu) opened.getValue().getHolder();
        assertTrue(empty.target(13).isEmpty());
        assertEquals(-1, empty.requestedPage(26));
    }

    @Test public void twoViewersNavigateWithoutSharingPagesOrActions() throws Exception {
        var first = player("First");
        var second = player("Second");
        var members = new ArrayList<Player>();
        for (int i = 0; i < 10; i++) members.add(player("P" + i));
        var roster = new Roster(defaults(), () -> members);
        var a = new StaffMenu(first, roster, 0);
        var b = new StaffMenu(second, roster, 1);
        assertTrue(a.owns(first));
        assertFalse(a.owns(second));
        assertEquals(1, a.requestedPage(26));
        assertEquals(0, b.requestedPage(18));
        assertEquals(members.get(0).getUniqueId(), a.target(9).orElseThrow());
        assertEquals(members.get(9).getUniqueId(), b.target(9).orElseThrow());
        assertTrue(b.target(10).isEmpty());
        assertTrue(a.target(22).isEmpty());
        a.close();
        assertFalse(a.owns(first));
        assertTrue(b.owns(second));
    }
}
