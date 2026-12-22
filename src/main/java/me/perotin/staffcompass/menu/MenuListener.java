package me.perotin.staffcompass.menu;

import me.perotin.staffcompass.Roster;
import me.perotin.staffcompass.network.ProxyBridge;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.plugin.Plugin;

public final class MenuListener implements Listener {
    private final Plugin plugin;
    private final Roster roster;
    private final ProxyBridge bridge;

    public MenuListener(Plugin plugin, Roster roster, ProxyBridge bridge) {
        this.bridge = bridge;
        this.plugin = plugin;
        this.roster = roster;
    }

    @EventHandler public void close(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof StaffMenu menu) menu.close();
    }

    @EventHandler public void drag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof StaffMenu) event.setCancelled(true);
    }

    @EventHandler public void click(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof StaffMenu menu)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player viewer) || !menu.owns(viewer)
                || event.getClickedInventory() == null || event.getClickedInventory().getHolder() != menu) return;
        var click = event.getClick();
        if (click != ClickType.LEFT && click != ClickType.RIGHT) return;
        int slot = event.getRawSlot();
        int page = menu.requestedPage(slot);
        if (page < 0 && menu.target(slot).isEmpty()) return;
        // Bukkit requires opening or closing a view outside the click transaction.
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!menu.owns(viewer) || !viewer.isOnline() || !viewer.hasPermission("staffcompass.use")) return;
            if (page >= 0) {
                viewer.openInventory(new StaffMenu(viewer, roster, page).getInventory());
                return;
            }
            menu.target(slot).flatMap(id -> roster.forViewer(viewer).find(id)).ifPresent(target -> {
                if (click == ClickType.RIGHT) {
                    bridge.join(viewer, target);
                    return;
                }
                if (!viewer.hasPermission("staffcompass.message")
                        || !target.status().acceptsMessages() || target.id().equals(viewer.getUniqueId())) return;
                viewer.closeInventory();
                var prompt = new TextComponent("Click to write to " + target.name());
                prompt.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/staff msg " + target.name() + " "));
                viewer.spigot().sendMessage(prompt);
            });
        });
    }
}
