package com.darkangel.vaip.listeners;

import com.darkangel.vaip.VaipPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

public class ActualSpawnListener implements Listener {

    private final VaipPlugin plugin;

    public ActualSpawnListener(VaipPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onSpawnLocation(PlayerSpawnLocationEvent e) {
        if (!plugin.getConfig().getBoolean("actual-spawn.enabled", false)) return;

        String worldName = plugin.getConfig().getString("actual-spawn.world");
        if (worldName == null) return;
        World world = Bukkit.getWorld(worldName);
        if (world == null) return;

        Location loc = new Location(world,
                plugin.getConfig().getDouble("actual-spawn.x"),
                plugin.getConfig().getDouble("actual-spawn.y"),
                plugin.getConfig().getDouble("actual-spawn.z"),
                (float) plugin.getConfig().getDouble("actual-spawn.yaw"),
                (float) plugin.getConfig().getDouble("actual-spawn.pitch"));

        e.setSpawnLocation(loc);
    }
}
