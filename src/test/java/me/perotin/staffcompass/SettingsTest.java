package me.perotin.staffcompass;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SettingsTest {
    @Test public void readsConfiguredRankAndServer() throws Exception {
        var yaml = new YamlConfiguration();
        yaml.loadFromString("server: hub\nmenu: {slots: [9]}\nranks:\n  mod: {permission: group.mod, label: Mod, priority: 5}");
        var settings = Settings.read(yaml);
        assertEquals("hub", settings.server());
        assertEquals(5, settings.ranks().get(0).priority());
        assertFalse(settings.dutyOnly());
    }

    @Test public void resolvesLuckPermsGroupNodesThroughThePermissionProvider() throws Exception {
        var yaml = new YamlConfiguration();
        yaml.loadFromString("menu: {slots: [9]}\nranks:\n  mod: {group: Helper, label: Mod, priority: 2}");
        assertEquals("group.helper", Settings.read(yaml).ranks().get(0).permission());
    }

    @Test public void rejectsSelfAndReservedPeerNames() throws Exception {
        for (String peer : new String[]{"hub", "ALL", "ONLINE"}) {
            var yaml = new YamlConfiguration();
            yaml.loadFromString("server: hub\nmenu: {slots: [9]}\nranks: {}\nnetwork:\n  peers: [" + peer + "]");
            assertThrows(IllegalArgumentException.class, () -> Settings.read(yaml));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsIncompleteRank() throws Exception {
        var yaml = new YamlConfiguration();
        yaml.loadFromString("ranks:\n  mod: {label: Moderator}");
        Settings.read(yaml);
    }
}
