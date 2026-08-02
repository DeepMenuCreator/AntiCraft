package com.darkangel.vaip.container;

import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class HandSource implements Source {

    private final Player player;
    private final EquipmentSlot slot;

    public HandSource(Player player, EquipmentSlot slot) {
        this.player = player;
        this.slot = slot;
    }

    @Override
    public ItemStack get() {
        return slot == EquipmentSlot.OFF_HAND
                ? player.getInventory().getItemInOffHand()
                : player.getInventory().getItemInMainHand();
    }

    @Override
    public void set(ItemStack item) {
        if (slot == EquipmentSlot.OFF_HAND) player.getInventory().setItemInOffHand(item);
        else player.getInventory().setItemInMainHand(item);
    }
}
