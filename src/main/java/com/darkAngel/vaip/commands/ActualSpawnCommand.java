package com.darkangel.vaip.commands;

import com.darkangel.vaip.VaipPlugin;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ActualSpawnCommand implements CommandExecutor {

    private final VaipPlugin plugin;

    public ActualSpawnCommand(VaipPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("vaip.spawn")) {
            sender.sendMessage("§cУ вас нет прав на использование этой команды.");
            return true;
        }
        if (!(sender instanceof Player p)) {
            sender.sendMessage("§cЭту команду можно использовать только находясь в игре.");
            return true;
        }

        if (label.equalsIgnoreCase("setactualspawn")) {
            Location loc = p.getLocation();
            plugin.getConfig().set("actual-spawn.enabled", true);
            plugin.getConfig().set("actual-spawn.world", loc.getWorld().getName());
            plugin.getConfig().set("actual-spawn.x", loc.getX());
            plugin.getConfig().set("actual-spawn.y", loc.getY());
            plugin.getConfig().set("actual-spawn.z", loc.getZ());
            plugin.getConfig().set("actual-spawn.yaw", loc.getYaw());
            plugin.getConfig().set("actual-spawn.pitch", loc.getPitch());
            plugin.saveConfig();
            sender.sendMessage("§aТочка входа установлена на текущей позиции.");
        } else {
            plugin.getConfig().set("actual-spawn.enabled", false);
            plugin.saveConfig();
            sender.sendMessage("§eАвтоматическая телепортация на актуальный спавн отключена.");
        }
        return true;
    }
}
