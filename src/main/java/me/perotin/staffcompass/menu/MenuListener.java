package me.perotin.staffcompass.menu;

import me.perotin.staffcompass.Roster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.plugin.Plugin;

public final class MenuListener implements Listener {
    private final Plugin plugin;
    private final Roster roster;

    public MenuListener(Plugin plugin, Roster roster) {
        this.plugin = plugin;
        this.roster = roster;
    }

    @EventHandler public void drag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof StaffMenu) event.setCancelled(true);
    }

    @EventHandler public void click(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof StaffMenu menu)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player viewer) || !menu.owns(viewer)
                || event.getClickedInventory() != menu.getInventory()) return;
        var click = event.getClick();
        if (click != ClickType.LEFT && click != ClickType.RIGHT) return;
        int slot = event.getRawSlot();
        int page = menu.requestedPage(slot);
        // Bukkit requires opening or closing a view outside the click transaction.
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!viewer.isOnline() || !viewer.hasPermission("staffcompass.use")
                    || viewer.getOpenInventory().getTopInventory() != menu.getInventory()) return;
            if (page >= 0) {
                viewer.openInventory(new StaffMenu(viewer, roster, page).getInventory());
            }
        });
    }
}
