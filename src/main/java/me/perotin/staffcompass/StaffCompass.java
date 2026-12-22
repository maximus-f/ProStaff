package me.perotin.staffcompass;

import me.perotin.staffcompass.integration.StaffExpansion;
import me.perotin.staffcompass.menu.MenuListener;
import me.perotin.staffcompass.network.ProxyBridge;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class StaffCompass extends JavaPlugin implements Listener {
    private Runnable unregister = () -> {};
    private Roster roster;

    @Override public void onEnable() {
        saveDefaultConfig();
        Settings settings;
        try {
            settings = readSettings();
        } catch (Exception ex) {
            getLogger().severe("Cannot read config.yml: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        roster = new Roster(settings, getServer()::getOnlinePlayers);
        getServer().getPluginManager().registerEvents(this, this);
        var bridge = new ProxyBridge(this, roster);
        try {
            if (!settings.peers().isEmpty()) bridge.start();
        } catch (IllegalArgumentException ex) {
            getLogger().severe("Invalid network configuration: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getServer().getPluginManager().registerEvents(new MenuListener(this, roster, bridge), this);
        getCommand("staff").setExecutor(new StaffCommand(roster, bridge));
        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                unregister = StaffExpansion.install(roster, getDescription().getVersion());
            } catch (LinkageError | RuntimeException error) {
                getLogger().warning("PlaceholderAPI unavailable: " + error.getMessage());
            }
        }
    }

    @Override public void onDisable() {
        unregister.run();
    }

    @EventHandler public void onQuit(PlayerQuitEvent event) {
        roster.forget(event.getPlayer().getUniqueId());
    }

    private Settings readSettings() throws Exception {
        var config = new YamlConfiguration();
        config.load(new File(getDataFolder(), "config.yml"));
        return Settings.read(config);
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("staffcompass")) {
            var settings = roster.settings();
            if (!sender.hasPermission("staffcompass.admin")) return true;
            if (label.equalsIgnoreCase("prostaffreload") || (args.length == 1 && args[0].equalsIgnoreCase("reload"))) {
                try {
                    var next = readSettings();
                    if (!settings.server().equals(next.server()) || !settings.peers().equals(next.peers())
                            || settings.mysql() != next.mysql()) {
                        sender.sendMessage("Network changes need a restart. Keeping the previous settings.");
                        return true;
                    }
                    roster.settings(next);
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
        return true;
    }
}
