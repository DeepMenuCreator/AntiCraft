package com.darkangel.vaip.commands;

import com.darkangel.vaip.VaipPlugin;
import com.darkangel.vaip.util.OfflineQueue;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VaipCommand implements CommandExecutor {

    private static final long CONFIRM_WINDOW_MS = 15000;

    private final VaipPlugin plugin;
    private final OfflineQueue queue;
    private final Map<UUID, Long> pendingConfirm = new HashMap<>();

    public VaipCommand(VaipPlugin plugin, OfflineQueue queue) {
        this.plugin = plugin;
        this.queue = queue;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("vaip.admin")) {
            sender.sendMessage("§cУ вас нет прав на использование этой команды.");
            return true;
        }

        UUID id = senderId(sender);

        if (args.length == 0 || !args[0].equalsIgnoreCase("confirm")) {
            pendingConfirm.put(id, System.currentTimeMillis());
            sender.sendMessage("§c§lВНИМАНИЕ! §cБудут очищены инвентари, эндер-сундуки и баланс §lВСЕХ§c игроков (включая офлайн), все будут телепортированы на спавн.");
            sender.sendMessage("§eВведите §f/vaip confirm §eв течение 15 секунд, чтобы подтвердить.");
            return true;
        }

        Long ts = pendingConfirm.get(id);
        if (ts == null || System.currentTimeMillis() - ts > CONFIRM_WINDOW_MS) {
            sender.sendMessage("§cПодтверждение истекло. Введите §f/vaip§c ещё раз.");
            return true;
        }
        pendingConfirm.remove(id);

        executeWipe(sender);
        return true;
    }

    private UUID senderId(CommandSender sender) {
        return sender instanceof Player p ? p.getUniqueId() : new UUID(0, 0);
    }

    private void executeWipe(CommandSender sender) {
        Economy economy = getEconomy();
        Object pointsApi = getPlayerPointsApi();

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.getInventory().clear();
            online.getEnderChest().clear();
            online.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
            resetBalance(online, economy, pointsApi);
        }

        int offlineQueued = 0;
        for (OfflinePlayer op : Bukkit.getOfflinePlayers()) {
            if (op.isOnline()) continue;
            queue.queueReset(op.getUniqueId());
            queue.queueTeleport(op.getUniqueId());
            resetBalance(op, economy, pointsApi);
            offlineQueued++;
        }
        queue.save();

        sender.sendMessage("§aГотово! Инвентари, эндер-сундуки и баланс очищены у всех игроков, все телепортированы на спавн.");
        sender.sendMessage("§7Офлайн-игроков поставлено в очередь на применение при заходе: " + offlineQueued);
        Bukkit.broadcastMessage("§c[Сервер] §fВыполнен полный сброс данных всех игроков.");
    }

    private void resetBalance(OfflinePlayer op, Economy economy, Object pointsApi) {
        if (economy != null) {
            double bal = economy.getBalance(op);
            if (bal > 0) economy.withdrawPlayer(op, bal);
            else if (bal < 0) economy.depositPlayer(op, -bal);
        }
        if (pointsApi != null) {
            resetPlayerPointsBalance(pointsApi, op.getUniqueId());
        }
    }

    private Economy getEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) return null;
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        return rsp == null ? null : rsp.getProvider();
    }

    /**
     * PlayerPoints подключается через reflection, без compile-time зависимости,
     * чтобы сборка не падала из-за проблем со сторонними maven-репозиториями (jitpack и т.п.).
     */
    private Object getPlayerPointsApi() {
        try {
            Plugin pp = Bukkit.getPluginManager().getPlugin("PlayerPoints");
            if (pp == null) return null;

            Class<?> ppClass = Class.forName("org.black_ixx.playerpoints.PlayerPoints");
            Method getInstance = ppClass.getMethod("getInstance");
            Object instance = getInstance.invoke(null);

            Method getApi = ppClass.getMethod("getAPI");
            return getApi.invoke(instance);
        } catch (Throwable t) {
            plugin.getLogger().warning("Не удалось подключиться к PlayerPoints: " + t.getMessage());
            return null;
        }
    }

    private void resetPlayerPointsBalance(Object api, UUID uuid) {
        try {
            Class<?> apiClass = api.getClass();
            Method look = apiClass.getMethod("look", UUID.class);
            int points = (int) look.invoke(api, uuid);
            if (points > 0) {
                Method take = apiClass.getMethod("take", UUID.class, int.class);
                take.invoke(api, uuid, points);
            }
        } catch (Throwable t) {
            plugin.getLogger().warning("Не удалось сбросить баланс PlayerPoints для " + uuid + ": " + t.getMessage());
        }
    }
}
