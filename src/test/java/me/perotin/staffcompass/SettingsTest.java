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

    @Test(expected = IllegalArgumentException.class)
    public void rejectsIncompleteRank() throws Exception {
        var yaml = new YamlConfiguration();
        yaml.loadFromString("ranks:\n  mod: {label: Moderator}");
        Settings.read(yaml);
    }
}
