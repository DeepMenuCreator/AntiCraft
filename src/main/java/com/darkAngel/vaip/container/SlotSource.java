package com.darkangel.vaip.container;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class SlotSource implements Source {

    private final Inventory inventory;
    private final int slot;

    public SlotSource(Inventory inventory, int slot) {
        this.inventory = inventory;
        this.slot = slot;
    }

    @Override
    public ItemStack get() {
        return inventory.getItem(slot);
    }

    @Override
    public void set(ItemStack item) {
        inventory.setItem(slot, item);
    }
}
