package me.perotin.staffcompass;

import me.perotin.staffcompass.directory.*;
import org.bukkit.entity.Player;
import org.bukkit.metadata.MetadataValue;

import java.util.*;
import java.util.function.Supplier;

/** Invoked on the server thread. Ranks and visibility are checked again on every read. */
public final class Roster {
    private final Supplier<? extends Collection<? extends Player>> players;
    private final Map<UUID, Availability> status = new HashMap<>();
    private Settings settings;

    public Roster(Settings settings, Supplier<? extends Collection<? extends Player>> players) {
        this.settings = settings;
        this.players = players;
    }

    public Settings settings() {
        return settings;
    }

    public void settings(Settings settings) {
        this.settings = settings;
    }

    public void status(UUID id, Availability next) {
        status.put(id, next);
    }

    public void forget(UUID id) {
        status.remove(id);
    }

    public Directory forViewer(Player viewer) {
        var connected = new HashSet<UUID>();
        var members = new ArrayList<Member>();
        for (Player player : players.get()) {
            connected.add(player.getUniqueId());
            if (viewer.canSee(player)) describe(player).ifPresent(members::add);
        }
        return new Directory(members, List.of(), connected);
    }

    public boolean deliver(Player sender, Member target, String text) {
        if (!sender.hasPermission("staffcompass.message") || sender.getUniqueId().equals(target.id())
                || !target.status().acceptsMessages() || text.isBlank() || text.length() > 256) return false;
        for (Player player : players.get()) {
            if (player.getUniqueId().equals(target.id()) && sender.canSee(player)
                    && describe(player).filter(target::equals).isPresent()) {
                player.sendMessage("[Staff request] " + sender.getName() + " » " + text);
                sender.sendMessage("Message sent to " + target.name() + ".");
                return true;
            }
        }
        return false;
    }

    private Optional<Member> describe(Player player) {
        if (!player.hasPermission("staffcompass.listed")
                || player.getMetadata("vanished").stream().anyMatch(MetadataValue::asBoolean)) {
            return Optional.empty();
        }
        var availability = status.getOrDefault(player.getUniqueId(), Availability.ONLINE);
        if (settings.dutyOnly() && availability != Availability.DUTY) return Optional.empty();
        var rank = Rank.resolve(settings.ranks(), player::hasPermission);
        return Optional.of(new Member(player.getUniqueId(), player.getName(), rank.label(),
                rank.priority(), settings.server(), availability));
    }
}
