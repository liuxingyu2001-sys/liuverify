package com.liuxingyu.liuverify.service;

import com.liuxingyu.liuverify.LiuVerify;
import com.liuxingyu.liuverify.manager.ConfigManager;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MessageService {

    private final LiuVerify plugin;
    private final ConfigManager configManager;
    private final Map<UUID, BossBar> playerBossBars;
    private final Map<UUID, ScheduledTask> reminderTasks;

    public MessageService(LiuVerify plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.playerBossBars = new ConcurrentHashMap<>();
        this.reminderTasks = new ConcurrentHashMap<>();
    }

    public void sendVerifyMessage(Player player, String question) {
        sendTitle(player, question);
        sendActionBar(player, question);
        sendBossBar(player, question);
        sendChatMessage(player, question);
        startReminder(player, question);
    }

    private void sendTitle(Player player, String question) {
        String title = configManager.replacePlaceholders(configManager.getMessageTitle(), question);
        String subtitle = configManager.replacePlaceholders(configManager.getMessageSubtitle(), question);
        player.sendTitle(title, subtitle, 10, 70, 20);
    }

    private void sendActionBar(Player player, String question) {
        String message = configManager.replacePlaceholders(configManager.getMessageActionBar(), question);
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(message));
    }

    private void sendBossBar(Player player, String question) {
        removeBossBar(player);

        String message = configManager.replacePlaceholders(configManager.getMessageBossBar(), question);
        BossBar bossBar = Bukkit.createBossBar(message, BarColor.YELLOW, BarStyle.SOLID);
        bossBar.addPlayer(player);
        bossBar.setProgress(1.0);
        playerBossBars.put(player.getUniqueId(), bossBar);
    }

    private void sendChatMessage(Player player, String question) {
        String message = configManager.replacePlaceholders(configManager.getMessageChat(), question);
        player.sendMessage(message);
    }

    private void startReminder(Player player, String question) {
        stopReminder(player);

        long interval = Math.max(1L, configManager.getReminderInterval() * 20L);
        ScheduledTask task = player.getScheduler().runAtFixedRate(plugin, scheduledTask -> {
            if (player.isOnline() && plugin.getVerifyCache().hasVerifyData(player.getUniqueId())) {
                sendTitle(player, question);
                sendActionBar(player, question);
            }
        }, null, interval, interval);

        if (task != null) reminderTasks.put(player.getUniqueId(), task);
    }

    public void stopReminder(Player player) {
        ScheduledTask task = reminderTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }

    public void removeBossBar(Player player) {
        BossBar bossBar = playerBossBars.remove(player.getUniqueId());
        if (bossBar != null) {
            bossBar.removePlayer(player);
        }
    }

    public void clearPlayerData(Player player) {
        stopReminder(player);
        removeBossBar(player);
    }

    public void shutdown() {
        reminderTasks.values().forEach(ScheduledTask::cancel);
        reminderTasks.clear();
        playerBossBars.values().forEach(BossBar::removeAll);
        playerBossBars.clear();
    }

    public void sendCorrectMessage(Player player) {
        player.sendMessage(configManager.getMessageCorrect());
    }

    public void sendWrongMessage(Player player) {
        player.sendMessage(configManager.getMessageWrong());
    }

    public void sendAlreadyVerifiedMessage(Player player) {
        player.sendMessage(configManager.getMessageAlreadyVerified());
    }
}
