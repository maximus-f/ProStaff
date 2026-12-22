package me.perotin.staffcompass;

import me.perotin.staffcompass.directory.Rank;
import me.perotin.staffcompass.menu.Layout;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record Settings(String server, List<Rank> ranks, boolean dutyOnly, Layout layout, Set<String> peers, boolean mysql) {
    public static Settings read(ConfigurationSection config) {
        String server = config.getString("server", "local");
        if (!validServer(server)) {
            throw new IllegalArgumentException("Use a proxy server name of 1–48 letters, digits, dots, dashes or underscores");
        }
        var peers = Set.copyOf(config.getStringList("network.peers"));
        if (peers.stream().anyMatch(peer -> peer.equalsIgnoreCase(server) || !validServer(peer))) {
            throw new IllegalArgumentException("List only other proxy servers in network.peers");
        }
        boolean mysql = config.getBoolean("network.mysql", false);
        if (mysql && peers.isEmpty()) throw new IllegalArgumentException("MySQL synchronization requires network.peers");
        var ranks = new ArrayList<Rank>();
        ConfigurationSection rules = config.getConfigurationSection("ranks");
        if (rules == null) throw new IllegalArgumentException("Missing ranks section");
        for (String key : rules.getKeys(false)) {
            var rank = rules.getConfigurationSection(key);
            if (rank == null || rank.contains("group") == rank.contains("permission")) {
                throw new IllegalArgumentException("Give ranks." + key + " exactly one permission or group");
            }
            String permission = rank.getString("permission", "");
            if (rank.contains("group")) {
                String group = rank.getString("group", "");
                if (!group.matches("[a-zA-Z0-9_-]+")) throw new IllegalArgumentException("Invalid group " + key);
                permission = "group." + group.toLowerCase(java.util.Locale.ROOT);
            }
            if (!rank.isInt("priority") || rank.getInt("priority") == Integer.MAX_VALUE
                    || permission.isBlank()
                    || rank.getString("label", "").isBlank() || rank.getString("label").length() > 64) {
                throw new IllegalArgumentException("Invalid permission, label or priority for ranks." + key);
            }
            ranks.add(new Rank(permission, rank.getString("label"), rank.getInt("priority")));
        }
        return new Settings(server, List.copyOf(ranks), config.getBoolean("duty-only", false),
                Layout.read(config), peers, mysql);
    }

    private static boolean validServer(String name) {
        return name.matches("[a-zA-Z0-9_.-]{1,48}")
                && !name.equalsIgnoreCase("ALL") && !name.equalsIgnoreCase("ONLINE");
    }
}
