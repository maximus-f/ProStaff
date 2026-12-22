package me.perotin.staffcompass.integration;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.perotin.staffcompass.Roster;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.Locale;

/** Only loaded when PlaceholderAPI is active. Off-thread callers receive no player information. */
public final class StaffExpansion extends PlaceholderExpansion {
    private final Roster roster;
    private final String version;

    private StaffExpansion(Roster roster, String version) {
        this.roster = roster;
        this.version = version;
    }

    public static Runnable install(Roster roster, String version) {
        var expansion = new StaffExpansion(roster, version);
        if (!expansion.register()) throw new IllegalStateException("Placeholder namespace already registered");
        return expansion::unregister;
    }

    @Override public String getIdentifier() { return "staffcompass"; }
    @Override public String getAuthor() { return "Perotin"; }
    @Override public String getVersion() { return version; }
    @Override public boolean persist() { return true; }

    @Override public String onRequest(OfflinePlayer player, String params) {
        if (!Bukkit.isPrimaryThread() || player == null) return "";
        var viewer = player.getPlayer();
        if (viewer == null || !viewer.hasPermission("staffcompass.use")) return "";
        var visible = roster.forViewer(viewer).entries();
        return switch (params.toLowerCase(Locale.ROOT)) {
            case "count" -> Integer.toString(visible.size());
            case "available" -> Long.toString(visible.stream().filter(m -> m.status().acceptsMessages()).count());
            case "server" -> roster.settings().server();
            default -> null;
        };
    }
}
