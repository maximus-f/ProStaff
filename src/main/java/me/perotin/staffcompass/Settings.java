package me.perotin.staffcompass;

import me.perotin.staffcompass.directory.Rank;
import me.perotin.staffcompass.menu.Layout;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public record Settings(String server, List<Rank> ranks, boolean dutyOnly, Layout layout) {
    public static Settings read(ConfigurationSection config) {
        String server = config.getString("server", "local");
        if (!server.matches("[a-zA-Z0-9_.-]{1,48}")) {
            throw new IllegalArgumentException("Use a proxy server name of 1–48 letters, digits, dots, dashes or underscores");
        }
        var ranks = new ArrayList<Rank>();
        ConfigurationSection rules = config.getConfigurationSection("ranks");
        if (rules == null) throw new IllegalArgumentException("Missing ranks section");
        for (String key : rules.getKeys(false)) {
            var rank = rules.getConfigurationSection(key);
            if (rank == null || !rank.isInt("priority") || rank.getInt("priority") == Integer.MAX_VALUE
                    || rank.getString("permission", "").isBlank()
                    || rank.getString("label", "").isBlank() || rank.getString("label").length() > 64) {
                throw new IllegalArgumentException("Invalid permission, label or priority for ranks." + key);
            }
            ranks.add(new Rank(rank.getString("permission"), rank.getString("label"), rank.getInt("priority")));
        }
        return new Settings(server, List.copyOf(ranks), config.getBoolean("duty-only", false), Layout.read(config));
    }
}
