package com.darkangel.vaip.listeners;

import com.darkangel.vaip.container.ContainerGuiHolder;
import com.darkangel.vaip.container.HandSource;
import com.darkangel.vaip.container.SlotSource;
import com.darkangel.vaip.container.Source;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;

public class ContainerListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player p = e.getPlayer();
        ItemStack item = p.getInventory().getItemInMainHand();
        if (!isContainerItem(item)) return;

        // По блоку открываем только если игрок крадётся - иначе даём поставить блок как обычно.
        if (e.getAction() == Action.RIGHT_CLICK_BLOCK && !p.isSneaking()) return;

        e.setCancelled(true);
        openContainerGui(p, item, new HandSource(p, EquipmentSlot.HAND));
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent e) {
        if (e.getClick() != ClickType.RIGHT) return;
        ItemStack cursor = e.getCursor();
        if (cursor != null && cursor.getType() != Material.AIR) return;

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || !isContainerItem(clicked)) return;
        if (e.getClickedInventory() == null) return;

        e.setCancelled(true);
        Player p = (Player) e.getWhoClicked();
        openContainerGui(p, clicked, new SlotSource(e.getClickedInventory(), e.getSlot()));
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getInventory().getHolder() instanceof ContainerGuiHolder holder)) return;

        ItemStack newItem = holder.getOriginalItem().clone();
        if (!(newItem.getItemMeta() instanceof BlockStateMeta meta)) return;
        if (!(meta.getBlockState() instanceof Container container)) return;

        container.getInventory().setContents(e.getInventory().getContents());
        container.update(true, false);
        meta.setBlockState(container);
        newItem.setItemMeta(meta);

        holder.getSource().set(newItem);
    }

    private boolean isContainerItem(ItemStack item) {
        if (item == null) return false;
        Material type = item.getType();
        boolean target = Tag.SHULKER_BOXES.isTagged(type)
                || type == Material.BARREL
                || type == Material.CHEST
                || type == Material.TRAPPED_CHEST;
        if (!target) return false;
        return item.getItemMeta() instanceof BlockStateMeta bsm && bsm.getBlockState() instanceof Container;
    }

    private void openContainerGui(Player p, ItemStack item, Source source) {
        BlockStateMeta meta = (BlockStateMeta) item.getItemMeta();
        Container container = (Container) meta.getBlockState();
        int size = container.getInventory().getSize();

        Component title = item.getItemMeta().hasDisplayName()
                ? item.getItemMeta().displayName()
                : Component.text(prettyName(item.getType()));

        ContainerGuiHolder holder = new ContainerGuiHolder(source, item.clone());
        Inventory gui = Bukkit.createInventory(holder, size, title);
        holder.setInventory(gui);
        gui.setContents(container.getInventory().getContents());

        p.openInventory(gui);
    }

    private String prettyName(Material m) {
        String s = m.name().toLowerCase().replace('_', ' ');
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}
