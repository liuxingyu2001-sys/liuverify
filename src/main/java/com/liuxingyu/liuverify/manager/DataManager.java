package com.liuxingyu.liuverify.manager;

import com.liuxingyu.liuverify.LiuVerify;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DataManager {

    private final LiuVerify plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;
    private final Set<UUID> verifiedPlayers;

    public DataManager(LiuVerify plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "verified.yml");
        this.verifiedPlayers = new HashSet<>();
    }

    public void load() {
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create verified.yml: " + e.getMessage());
            }
        }

        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        verifiedPlayers.clear();

        for (String uuidString : dataConfig.getStringList("verified-players")) {
            try {
                UUID uuid = UUID.fromString(uuidString);
                verifiedPlayers.add(uuid);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID in verified.yml: " + uuidString);
            }
        }

        plugin.getLogger().info("Loaded " + verifiedPlayers.size() + " verified players.");
    }

    public void save() {
        if (dataConfig == null) {
            return;
        }

        java.util.List<String> uuidList = new java.util.ArrayList<>();
        for (UUID uuid : verifiedPlayers) {
            uuidList.add(uuid.toString());
        }
        dataConfig.set("verified-players", uuidList);

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save verified.yml: " + e.getMessage());
        }
    }

    public boolean isVerified(UUID uuid) {
        return verifiedPlayers.contains(uuid);
    }

    public void setVerified(UUID uuid) {
        verifiedPlayers.add(uuid);
        save();
    }

    public void removeVerified(UUID uuid) {
        verifiedPlayers.remove(uuid);
        save();
    }

    public int getVerifiedCount() {
        return verifiedPlayers.size();
    }

    public void clearAll() {
        verifiedPlayers.clear();
        save();
    }

    public boolean contains(UUID uuid) {
        return verifiedPlayers.contains(uuid);
    }

    public Set<UUID> getVerifiedPlayers() {
        return new HashSet<>(verifiedPlayers);
    }
}
