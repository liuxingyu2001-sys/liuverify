package com.liuxingyu.liuverify.manager;

import com.liuxingyu.liuverify.LiuVerify;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {

    private final LiuVerify plugin;
    private FileConfiguration config;

    private int minNumber;
    private int maxNumber;
    private int reminderInterval;
    private boolean alwaysVerify;

    private String messageTitle;
    private String messageSubtitle;
    private String messageActionBar;
    private String messageBossBar;
    private String messageChat;
    private String messageCorrect;
    private String messageWrong;
    private String messageAlreadyVerified;

    public ConfigManager(LiuVerify plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        config = plugin.getConfig();

        loadSettings();
        loadMessages();
    }

    private void loadSettings() {
        minNumber = config.getInt("settings.min-number", 0);
        maxNumber = config.getInt("settings.max-number", 10);
        reminderInterval = config.getInt("settings.reminder-interval", 5);
        alwaysVerify = config.getBoolean("settings.always-verify", false);
    }

    private void loadMessages() {
        messageTitle = colorize(config.getString("messages.title", "&6&l验证"));
        messageSubtitle = colorize(config.getString("messages.subtitle", "&e请输入答案: &a{question}"));
        messageActionBar = colorize(config.getString("messages.actionbar", "&e验证: {question}"));
        messageBossBar = colorize(config.getString("messages.bossbar", "&e请输入答案: {question}"));
        messageChat = colorize(config.getString("messages.chat", "&a[验证] &e请输入答案: &c{question}"));
        messageCorrect = colorize(config.getString("messages.correct", "&a[验证] &a验证成功! 祝你游戏愉快!"));
        messageWrong = colorize(config.getString("messages.wrong", "&c[验证] &c答案错误，请重试!"));
        messageAlreadyVerified = colorize(config.getString("messages.already-verified", "&a[验证] &e你已经通过验证!"));
    }

    private String colorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public String replacePlaceholders(String message, String question) {
        return message.replace("{question}", question);
    }

    public int getMinNumber() {
        return minNumber;
    }

    public int getMaxNumber() {
        return maxNumber;
    }

    public int getReminderInterval() {
        return reminderInterval;
    }

    public boolean isAlwaysVerify() {
        return alwaysVerify;
    }

    public String getMessageTitle() {
        return messageTitle;
    }

    public String getMessageSubtitle() {
        return messageSubtitle;
    }

    public String getMessageActionBar() {
        return messageActionBar;
    }

    public String getMessageBossBar() {
        return messageBossBar;
    }

    public String getMessageChat() {
        return messageChat;
    }

    public String getMessageCorrect() {
        return messageCorrect;
    }

    public String getMessageWrong() {
        return messageWrong;
    }

    public String getMessageAlreadyVerified() {
        return messageAlreadyVerified;
    }
}
