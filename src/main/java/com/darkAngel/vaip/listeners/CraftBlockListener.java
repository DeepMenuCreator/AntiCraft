package com.darkangel.vaip.listeners;

import com.darkangel.vaip.VaipPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class CraftBlockListener implements Listener {

    private final VaipPlugin plugin;

    public CraftBlockListener(VaipPlugin plugin) {
        this.plugin = plugin;
    }

    private ItemStack barrier() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Крафт заблокирован").color(NamedTextColor.RED));
        item.setItemMeta(meta);
        return item;
    }

    private void fillBarrier(CraftingInventory ci) {
        ItemStack[] matrix = ci.getMatrix();
        ItemStack b = barrier();
        for (int i = 0; i < matrix.length; i++) matrix[i] = b.clone();
        ci.setMatrix(matrix);
        ci.setResult(null);
    }

    @EventHandler
    public void onOpen(InventoryOpenEvent e) {
        if (e.getInventory() instanceof CraftingInventory ci) fillBarrier(ci);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (p.getOpenInventory().getTopInventory() instanceof CraftingInventory ci) fillBarrier(ci);
        });
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (p.getOpenInventory().getTopInventory() instanceof CraftingInventory ci) fillBarrier(ci);
        });
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getClickedInventory() instanceof CraftingInventory) {
            e.setCancelled(true);
            return;
        }
        if (e.getInventory() instanceof CraftingInventory && e.getSlotType() == InventoryType.SlotType.RESULT) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory() instanceof CraftingInventory) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPrepare(PrepareItemCraftEvent e) {
        e.getInventory().setResult(null);
    }
}
