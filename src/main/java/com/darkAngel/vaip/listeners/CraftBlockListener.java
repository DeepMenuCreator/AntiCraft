package com.darkangel.vaip.listeners;

import com.darkangel.vaip.VaipPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import java.util.List;

/**
 * Не блокирует сетку крафта физически (барьер вызывал баги),
 * а просто подменяет итоговый предмет любого рецепта на бесполезный уголь.
 * Игрок может класть что угодно - выйдет всегда этот уголь.
 */
public class CraftBlockListener implements Listener {

    private final VaipPlugin plugin;
    private final NamespacedKey fakeCoalKey;

    public CraftBlockListener(VaipPlugin plugin) {
        this.plugin = plugin;
        this.fakeCoalKey = new NamespacedKey(plugin, "fake_craft_coal");
    }

    private ItemStack fakeCoal() {
        ItemStack item = new ItemStack(Material.COAL);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(
                Component.text("Уфффф.... Не получится схитрить")
                        .color(NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        );
        meta.lore(List.of(
                Component.text("Не пытайся сжулничать....это банально")
                        .color(NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(fakeCoalKey, PersistentDataType.BYTE, (byte) 1);

        item.setItemMeta(meta);
        return item;
    }

    private boolean hasIngredients(ItemStack[] matrix) {
        for (ItemStack item : matrix) {
            if (item != null && item.getType() != Material.AIR) return true;
        }
        return false;
    }

    @EventHandler
    public void onPrepare(PrepareItemCraftEvent e) {
        if (!hasIngredients(e.getInventory().getMatrix())) {
            e.getInventory().setResult(null);
            return;
        }
        e.getInventory().setResult(fakeCoal());
    }
}
