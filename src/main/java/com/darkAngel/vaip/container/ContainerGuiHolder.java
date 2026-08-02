package com.darkangel.vaip.container;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class ContainerGuiHolder implements InventoryHolder {

    private final Source source;
    private final ItemStack originalItem;
    private Inventory inventory;

    public ContainerGuiHolder(Source source, ItemStack originalItem) {
        this.source = source;
        this.originalItem = originalItem;
    }

    public Source getSource() { return source; }
    public ItemStack getOriginalItem() { return originalItem; }

    public void setInventory(Inventory inventory) { this.inventory = inventory; }

    @Override
    public Inventory getInventory() { return inventory; }
}
