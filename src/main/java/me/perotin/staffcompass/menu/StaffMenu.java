package me.perotin.staffcompass.menu;

import me.perotin.staffcompass.Roster;
import me.perotin.staffcompass.directory.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.*;

/** Each inventory owns one immutable page and one viewer. No global player or page map. */
public final class StaffMenu implements InventoryHolder {
    private final UUID viewer;
    private final Page<Member> page;
    private final Layout layout;
    private final Inventory inventory;
    private final boolean canMessage;
    private final boolean canJoin;
    private final String server;
    private boolean closed;

    public StaffMenu(Player viewer, Roster roster, int requested) {
        this.viewer = viewer.getUniqueId();
        server = roster.settings().server();
        canJoin = viewer.hasPermission("staffcompass.join");
        canMessage = viewer.hasPermission("staffcompass.message");
        layout = roster.settings().layout();
        page = Page.of(roster.forViewer(viewer).entries(), requested, layout.slots().size());
        String title = layout.title().replace("{page}", String.valueOf(page.index() + 1))
                .replace("{pages}", String.valueOf(page.count()));
        inventory = Bukkit.createInventory(this, layout.size(), color(title));
        for (int i = 0; i < page.items().size(); i++) {
            inventory.setItem(layout.slots().get(i), head(page.items().get(i)));
        }
        if (page.items().isEmpty()) {
            inventory.setItem(layout.slots().get(layout.slots().size() / 2), button(Material.PAPER, layout.empty()));
        }
        if (page.index() > 0) inventory.setItem(layout.previous(), button(Material.ARROW, layout.back()));
        if (page.index() + 1 < page.count()) inventory.setItem(layout.next(), button(Material.ARROW, layout.forward()));
        inventory.setItem(layout.refresh(), button(Material.COMPASS, layout.reload()));
    }

    @Override public Inventory getInventory() {
        return inventory;
    }

    public void close() {
        closed = true;
    }

    public boolean owns(Player player) {
        return !closed && viewer.equals(player.getUniqueId());
    }

    public int requestedPage(int slot) {
        if (slot == layout.previous() && page.index() > 0) return page.index() - 1;
        if (slot == layout.next() && page.index() + 1 < page.count()) return page.index() + 1;
        if (slot == layout.refresh()) return page.index();
        return -1;
    }

    public Optional<UUID> target(int slot) {
        int index = layout.slots().indexOf(slot);
        if (index < 0 || index >= page.items().size()) return Optional.empty();
        return Optional.of(page.items().get(index).id());
    }

    private ItemStack head(Member member) {
        var item = new ItemStack(Material.PLAYER_HEAD);
        var meta = (SkullMeta) item.getItemMeta();
        meta.setOwningPlayer(Bukkit.getOfflinePlayer(member.id()));
        meta.setDisplayName(format(layout.head(), member));
        meta.setLore(layout.lore().stream().map(line -> format(line, member)).toList());
        item.setItemMeta(meta);
        return item;
    }

    private String format(String line, Member member) {
        return color(line.replace("{name}", member.name()).replace("{rank}", member.rank())
                .replace("{server}", member.server()).replace("{status}", member.status().name())
                .replace("{contact}", canMessage && member.status().acceptsMessages() && !viewer.equals(member.id())
                        ? "&aLeft-click to message" : "").replace("{join}", canJoin && !server.equals(member.server())
                        ? "&bRight-click to join server" : ""));
    }

    private ItemStack button(Material type, String title) {
        var item = new ItemStack(type);
        var meta = item.getItemMeta();
        meta.setDisplayName(color(title));
        item.setItemMeta(meta);
        return item;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
