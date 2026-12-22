package me.perotin.staffcompass.network;

import me.perotin.staffcompass.Roster;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.IOException;

public final class ProxyBridge implements PluginMessageListener {
    private static final String CHANNEL = "BungeeCord";
    private final Plugin plugin;
    private final Roster roster;

    public ProxyBridge(Plugin plugin, Roster roster) {
        this.plugin = plugin;
        this.roster = roster;
    }

    public void start() {
        var server = plugin.getServer();
        server.getMessenger().registerOutgoingPluginChannel(plugin, CHANNEL);
        server.getMessenger().registerIncomingPluginChannel(plugin, CHANNEL, this);
        server.getScheduler().runTaskTimer(plugin, this::publish, 20L, 100L);
    }

    private void publish() {
        var carrier = plugin.getServer().getOnlinePlayers().stream().findFirst();
        if (carrier.isEmpty()) return;
        var snapshot = new Snapshot(roster.settings().server(), System.currentTimeMillis(), roster.publicMembers());
        try {
            var packet = Wire.forward("ONLINE", Wire.encode(snapshot));
            carrier.get().sendPluginMessage(plugin, CHANNEL, packet);
        } catch (IOException ex) {
            plugin.getLogger().warning("Could not publish directory: " + ex.getMessage());
        }
    }

    @Override public void onPluginMessageReceived(String channel, Player carrier, byte[] bytes) {
        if (!CHANNEL.equals(channel)) return;
        try {
            var packet = Wire.forwarded(bytes).orElse(null);
            if (packet instanceof Snapshot snapshot) {
                roster.presence().receive(snapshot, System.currentTimeMillis());
            }
        } catch (IOException ex) {
            plugin.getLogger().fine("Discarded malformed proxy message");
        }
    }
}
