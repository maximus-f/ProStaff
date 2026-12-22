package me.perotin.staffcompass;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class StaffCompass extends JavaPlugin {
    private Roster roster;
    private Settings settings;

    @Override public void onEnable() {
        saveDefaultConfig();
        try {
            settings = readSettings();
        } catch (Exception ex) {
            getLogger().severe("Cannot read config.yml: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        roster = new Roster(settings, getServer()::getOnlinePlayers);
    }

    private Settings readSettings() throws Exception {
        var config = new YamlConfiguration();
        config.load(new File(getDataFolder(), "config.yml"));
        return Settings.read(config);
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("staffcompass")) {
            if (!sender.hasPermission("staffcompass.admin")) return true;
            if (label.equalsIgnoreCase("prostaffreload") || (args.length == 1 && args[0].equalsIgnoreCase("reload"))) {
                try {
                    var next = readSettings();
                    roster.settings(next);
                    settings = next;
                    sender.sendMessage("StaffCompass reloaded.");
                } catch (Exception ex) {
                    sender.sendMessage("Keeping the previous settings. " + ex.getMessage());
                }
            } else {
                sender.sendMessage("StaffCompass • " + settings.server() + " • " + settings.ranks().size()
                        + " rank rules. Grant staffcompass.listed to staff. Use /staffcompass reload to refresh.");
            }
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Open the directory in game.");
            return true;
        }
        if (!player.hasPermission("staffcompass.use")) return true;
        var directory = roster.forViewer(player);
        if (directory.entries().isEmpty()) player.sendMessage("No staff are available right now.");
        for (var member : directory.entries()) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', member.rank()) + " " + member.name());
        }
        return true;
    }
}
