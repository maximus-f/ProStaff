package me.perotin.staffcompass.menu;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class LayoutTest {
    private YamlConfiguration defaults() throws Exception {
        var config = new YamlConfiguration();
        try (var input = getClass().getResourceAsStream("/config.yml")) {
            config.load(new InputStreamReader(input, StandardCharsets.UTF_8));
        }
        return config;
    }

    @Test public void bundledLayoutHasNineSlots() throws Exception {
        assertEquals(9, Layout.read(defaults()).slots().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsOverlappingSlots() throws Exception {
        var yaml = defaults();
        yaml.set("menu.previous", 10);
        Layout.read(yaml);
    }

    @Test(expected = IllegalArgumentException.class)
    public void refusesOutOfBoundsControls() throws Exception {
        var yaml = defaults();
        yaml.set("menu.rows", 2);
        Layout.read(yaml);
    }
}
