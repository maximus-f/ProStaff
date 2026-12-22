package me.perotin.staffcompass;

import org.bukkit.plugin.PluginDescriptionFile;
import org.junit.Test;

import static org.junit.Assert.*;

public class PluginResourcesTest {
    @Test public void descriptorPointsToARealEntrypointAndUsesTheBuildVersion() throws Exception {
        try (var stream = getClass().getResourceAsStream("/plugin.yml")) {
            assertNotNull(stream);
            var description = new PluginDescriptionFile(stream);
            assertFalse(description.getVersion().contains("$"));
            Class.forName(description.getMain(), false, getClass().getClassLoader());
        }
        assertNotNull(getClass().getResource("/config.yml"));
    }
}
