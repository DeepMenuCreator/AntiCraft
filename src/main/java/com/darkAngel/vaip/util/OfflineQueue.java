package com.darkangel.vaip.util;

import com.darkangel.vaip.VaipPlugin;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class OfflineQueue {

    private final VaipPlugin plugin;
    private final File file;
    private final Set<UUID> resetQueue = new HashSet<>();
    private final Set<UUID> teleportQueue = new HashSet<>();

    public OfflineQueue(VaipPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "offline-queue.yml");
    }

    public void load() {
        if (!file.exists()) return;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        for (String s : cfg.getStringList("reset")) resetQueue.add(UUID.fromString(s));
        for (String s : cfg.getStringList("teleport")) teleportQueue.add(UUID.fromString(s));
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        List<String> reset = new ArrayList<>();
        for (UUID u : resetQueue) reset.add(u.toString());
        List<String> tp = new ArrayList<>();
        for (UUID u : teleportQueue) tp.add(u.toString());
        cfg.set("reset", reset);
        cfg.set("teleport", tp);
        try {
            cfg.save(file);
        } catch (IOException ex) {
            plugin.getLogger().warning("Не удалось сохранить offline-queue.yml: " + ex.getMessage());
        }
    }

    public void queueReset(UUID uuid) { resetQueue.add(uuid); }
    public void queueTeleport(UUID uuid) { teleportQueue.add(uuid); }
    public boolean hasReset(UUID uuid) { return resetQueue.contains(uuid); }
    public boolean hasTeleport(UUID uuid) { return teleportQueue.contains(uuid); }
    public void clearReset(UUID uuid) { resetQueue.remove(uuid); }
    public void clearTeleport(UUID uuid) { teleportQueue.remove(uuid); }
}
