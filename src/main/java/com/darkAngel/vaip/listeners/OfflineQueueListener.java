package com.darkangel.vaip.listeners;

import com.darkangel.vaip.util.OfflineQueue;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class OfflineQueueListener implements Listener {

    private final OfflineQueue queue;

    public OfflineQueueListener(OfflineQueue queue) {
        this.queue = queue;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        if (queue.hasReset(p.getUniqueId())) {
            p.getInventory().clear();
            p.getEnderChest().clear();
            queue.clearReset(p.getUniqueId());
        }
        if (queue.hasTeleport(p.getUniqueId())) {
            Location spawn = Bukkit.getWorlds().get(0).getSpawnLocation();
            p.teleport(spawn);
            queue.clearTeleport(p.getUniqueId());
        }
        queue.save();
    }
}
