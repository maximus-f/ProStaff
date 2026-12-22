package me.perotin.staffcompass.network;

import me.perotin.staffcompass.Roster;
import me.perotin.staffcompass.directory.Member;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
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

    public boolean request(Player sender, Member target, String text) {
        if (!sender.hasPermission("staffcompass.message") || !target.status().acceptsMessages()
                || !roster.settings().peers().contains(target.server()) || sender.getUniqueId().equals(target.id())
                || text.isBlank() || text.length() > 256 || text.chars().anyMatch(Character::isISOControl)) return false;
        var packet = new Wire.Request(roster.settings().server(), System.currentTimeMillis(),
                target.id(), sender.getName(), text);
        try {
            sender.sendPluginMessage(plugin, CHANNEL, Wire.forward(target.server(), Wire.encode(packet)));
            sender.sendMessage("Requested delivery to " + target.name() + " on " + target.server() + ".");
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    public void join(Player viewer, Member target) {
        if (!viewer.hasPermission("staffcompass.join") || !roster.settings().peers().contains(target.server())) return;
        var bytes = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(bytes)) {
            out.writeUTF("Connect");
            out.writeUTF(target.server());
            viewer.sendPluginMessage(plugin, CHANNEL, bytes.toByteArray());
        } catch (IOException ex) {
            viewer.sendMessage("Cannot switch servers right now.");
        }
    }

    private void deliver(Wire.Request request) {
        if (!roster.presence().accepts(request.server(), request.sentAt(), System.currentTimeMillis())) return;
        var target = plugin.getServer().getPlayer(request.recipient());
        if (target == null) return;
        boolean available = roster.publicMembers().stream().anyMatch(m ->
                m.id().equals(request.recipient()) && m.status().acceptsMessages());
        if (available) target.sendMessage("[Staff request • " + request.server() + "] "
                + request.sender() + " » " + request.message());
    }

    @Override public void onPluginMessageReceived(String channel, Player carrier, byte[] bytes) {
        if (!CHANNEL.equals(channel)) return;
        try {
            var packet = Wire.forwarded(bytes).orElse(null);
            if (packet instanceof Snapshot snapshot) {
                roster.presence().receive(snapshot, System.currentTimeMillis());
            } else if (packet instanceof Wire.Request request) {
                deliver(request);
            }
        } catch (IOException ex) {
            plugin.getLogger().fine("Discarded malformed proxy message");
        }
    }
}
