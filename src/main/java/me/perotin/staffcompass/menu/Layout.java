package me.perotin.staffcompass.menu;

import org.bukkit.configuration.ConfigurationSection;

import java.util.*;

public record Layout(String title, int size, List<Integer> slots, int previous, int refresh, int next,
                     String head, List<String> lore, String empty, String back, String reload, String forward) {
    public static Layout read(ConfigurationSection config) {
        int size = config.getInt("menu.rows", 3) * 9;
        var slots = config.getIntegerList("menu.slots");
        int previous = config.getInt("menu.previous", 18);
        int refresh = config.getInt("menu.refresh", 22);
        int next = config.getInt("menu.next", 26);
        var occupied = new HashSet<>(List.of(previous, refresh, next));
        occupied.addAll(slots);
        if (size < 9 || size > 54 || slots.isEmpty() || occupied.size() != slots.size() + 3
                || occupied.stream().anyMatch(i -> i < 0 || i >= size)) {
            throw new IllegalArgumentException("Use 1–6 menu rows and unique, in-range content and control slots");
        }
        return new Layout(config.getString("menu.title", "Staff"), size, List.copyOf(slots),
                previous, refresh, next, config.getString("menu.head", "{name}"),
                List.copyOf(config.getStringList("menu.lore")), config.getString("menu.empty", "No staff online"),
                config.getString("menu.back-label", "Previous"), config.getString("menu.refresh-label", "Refresh"),
                config.getString("menu.next-label", "Next"));
    }
}
