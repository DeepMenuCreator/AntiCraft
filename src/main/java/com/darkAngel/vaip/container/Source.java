package com.darkangel.vaip.container;

import org.bukkit.inventory.ItemStack;

public interface Source {
    ItemStack get();
    void set(ItemStack item);
}
