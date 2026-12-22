package me.perotin.staffcompass;

import me.perotin.staffcompass.directory.Availability;
import me.perotin.staffcompass.menu.StaffMenu;
import me.perotin.staffcompass.network.ProxyBridge;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;

public final class StaffCommand implements TabExecutor {
    private static final String HELP = "/staff status <online|duty|away|busy|hidden>";
    private final Roster roster;
    private final ProxyBridge bridge;

    public StaffCommand(Roster roster, ProxyBridge bridge) {
        this.bridge = bridge;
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
        if (args.length >= 3 && args[0].equalsIgnoreCase("msg")) {
            var target = roster.forViewer(player).named(args[1]);
            String text = String.join(" ", Arrays.copyOfRange(args, 2, args.length)).strip();
            boolean accepted = target.map(member -> member.server().equals(roster.settings().server())
                    ? roster.deliver(player, member, text) : bridge.request(player, member, text)).orElse(false);
            if (!accepted) {
                player.sendMessage("Cannot contact this staff member right now.");
            }
            return true;
        }
        if (args.length == 0) {
            player.openInventory(new StaffMenu(player, roster, 0).getInventory());
        } else {
            player.sendMessage("/staff | /staff msg <name> <message> | " + HELP);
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
