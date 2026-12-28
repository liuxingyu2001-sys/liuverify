package com.liuxingyu.liuverify;

import com.liuxingyu.liuverify.listener.AuthMeHookListener;
import com.liuxingyu.liuverify.listener.PlayerChatListener;
import com.liuxingyu.liuverify.listener.PlayerQuitListener;
import com.liuxingyu.liuverify.manager.ConfigManager;
import com.liuxingyu.liuverify.manager.DataManager;
import com.liuxingyu.liuverify.manager.VerifyManager;
import com.liuxingyu.liuverify.service.MessageService;
import com.liuxingyu.liuverify.cache.VerifyCache;
import org.bukkit.plugin.java.JavaPlugin;

public class LiuVerify extends JavaPlugin {

    private static LiuVerify instance;
    private ConfigManager configManager;
    private DataManager dataManager;
    private VerifyCache verifyCache;
    private VerifyManager verifyManager;
    private MessageService messageService;

    @Override
    public void onEnable() {
        instance = this;

        if (!hookAuthMe()) {
            getLogger().severe("AuthMe not found! Disabling plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        initManagers();
        registerListeners();
        registerCommands();

        getLogger().info("LiuVerify has been enabled successfully!");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.close();
        }
        if (verifyCache != null) {
            verifyCache.clear();
        }
        if (messageService != null) {
            messageService.shutdown();
        }
        getLogger().info("LiuVerify has been disabled!");
    }

    private boolean hookAuthMe() {
        return getServer().getPluginManager().getPlugin("AuthMe") != null;
    }

    private void initManagers() {
        this.configManager = new ConfigManager(this);
        this.dataManager = new DataManager(this);
        this.verifyCache = new VerifyCache();

        configManager.load();
        dataManager.load();

        this.messageService = new MessageService(this);
        this.verifyManager = new VerifyManager(this);
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new AuthMeHookListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerChatListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
    }

    private void registerCommands() {
        getCommand("liuverify").setExecutor(new LiuVerifyCommand(this));
    }

    public void reload() {
        configManager.load();
        dataManager.load();
        verifyManager.reload();
        getLogger().info("Configuration reloaded!");
    }

    public static LiuVerify getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public VerifyCache getVerifyCache() {
        return verifyCache;
    }

    public VerifyManager getVerifyManager() {
        return verifyManager;
    }

    public MessageService getMessageService() {
        return messageService;
    }
}
