package me.perotin.staffcompass;

import me.perotin.staffcompass.directory.Availability;
import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;

public final class StaffCommand implements TabExecutor {
    private static final String HELP = "/staff status <online|duty|away|busy|hidden>";
    private final Roster roster;

    public StaffCommand(Roster roster) {
        this.roster = roster;
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Open the directory in game.");
            return true;
        }
        if (!player.hasPermission("staffcompass.use")) return true;
        if (args.length > 0 && args[0].equalsIgnoreCase("status")) {
            if (!player.hasPermission("staffcompass.listed")) {
                player.sendMessage("Only listed staff can change their availability.");
            } else if (args.length != 2) {
                player.sendMessage(HELP);
            } else {
                try {
                    var next = Availability.valueOf(args[1].toUpperCase(Locale.ROOT));
                    roster.status(player.getUniqueId(), next);
                    player.sendMessage("Your staff status is " + next.name().toLowerCase(Locale.ROOT) + ".");
                } catch (IllegalArgumentException ex) {
                    player.sendMessage(HELP);
                }
            }
            return true;
        }
        var directory = roster.forViewer(player);
        if (directory.entries().isEmpty()) player.sendMessage("No staff are available right now.");
        for (var member : directory.entries()) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', member.rank()) + " " + member.name());
        }
        return true;
    }

    @Override public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("staffcompass.listed")) return List.of();
        if (args.length == 1) return List.of("status");
        if (args.length == 2 && args[0].equalsIgnoreCase("status")) {
            return Arrays.stream(Availability.values()).map(s -> s.name().toLowerCase(Locale.ROOT))
                    .filter(s -> s.startsWith(args[1].toLowerCase(Locale.ROOT))).toList();
        }
        return List.of();
    }
}
