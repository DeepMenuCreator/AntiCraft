package com.darkangel.vaip;

import com.darkangel.vaip.commands.ActualSpawnCommand;
import com.darkangel.vaip.commands.VaipCommand;
import com.darkangel.vaip.listeners.ActualSpawnListener;
import com.darkangel.vaip.listeners.ContainerListener;
import com.darkangel.vaip.listeners.CraftBlockListener;
import com.darkangel.vaip.listeners.OfflineQueueListener;
import com.darkangel.vaip.util.OfflineQueue;
import org.bukkit.plugin.java.JavaPlugin;

public final class VaipPlugin extends JavaPlugin {

    private OfflineQueue offlineQueue;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        offlineQueue = new OfflineQueue(this);
        offlineQueue.load();

        getServer().getPluginManager().registerEvents(new ContainerListener(), this);
        getServer().getPluginManager().registerEvents(new CraftBlockListener(this), this);
        getServer().getPluginManager().registerEvents(new ActualSpawnListener(this), this);
        getServer().getPluginManager().registerEvents(new OfflineQueueListener(offlineQueue), this);

        getCommand("vaip").setExecutor(new VaipCommand(this, offlineQueue));
        ActualSpawnCommand spawnCmd = new ActualSpawnCommand(this);
        getCommand("setactualspawn").setExecutor(spawnCmd);
        getCommand("offactualspawn").setExecutor(spawnCmd);

        getLogger().info("VaipCore включён.");
    }

    @Override
    public void onDisable() {
        if (offlineQueue != null) offlineQueue.save();
    }
}
