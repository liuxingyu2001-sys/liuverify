package com.liuxingyu.liuverify.manager;

import com.liuxingyu.liuverify.LiuVerify;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public class DataManager implements AutoCloseable {
    private final LiuVerify plugin;
    private final Path file;
    private final Set<UUID> verifiedPlayers = new HashSet<>();
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "LiuVerify-Save");
        thread.setDaemon(true);
        return thread;
    });

    // Always acquire io before this when both locks are needed.
    private final Object io = new Object();
    private YamlConfiguration config;
    private boolean dirty;
    private boolean scheduled;
    private boolean closed;

    public DataManager(LiuVerify plugin) {
        this.plugin = plugin;
        file = plugin.getDataFolder().toPath().resolve("verified.yml");
    }

    public void load() {
        synchronized (io) {
            synchronized (this) {
                if (closed || !flush()) throw new IllegalStateException("Cannot reload pending verification data");
                try {
                    Files.createDirectories(file.getParent());
                    if (Files.notExists(file)) Files.createFile(file);
                    YamlConfiguration loaded = new YamlConfiguration();
                    loaded.load(file.toFile());
                    Set<UUID> entries = new HashSet<>();
                    for (String raw : loaded.getStringList("verified-players")) {
                        try {
                            entries.add(UUID.fromString(raw));
                        } catch (IllegalArgumentException invalid) {
                            plugin.getLogger().warning("Invalid UUID in verified.yml: " + raw);
                        }
                    }
                    config = loaded;
                    verifiedPlayers.clear();
                    verifiedPlayers.addAll(entries);
                    plugin.getLogger().info("Loaded " + entries.size() + " verified players.");
                } catch (IOException | InvalidConfigurationException ex) {
                    throw new IllegalStateException("Could not read verified.yml", ex);
                }
            }
        }
    }

    private synchronized void schedule(long delayMillis) {
        if (scheduled || closed) return;
        scheduled = true;
        worker.schedule(() -> {
            synchronized (this) {
                scheduled = false;
                if (closed) return;
            }
            save();
        }, delayMillis, TimeUnit.MILLISECONDS);
    }

    public void save() {
        synchronized (io) {
            if (!closed) flush();
        }
    }

    /** Only called under io. Changes after the snapshot mark the next batch dirty. */
    private boolean flush() {
        Set<UUID> snapshot;
        synchronized (this) {
            if (!dirty) return true;
            snapshot = Set.copyOf(verifiedPlayers);
            dirty = false;
        }
        try {
            config.set("verified-players", snapshot.stream().map(UUID::toString).toList());
            Path temp = Files.createTempFile(file.getParent(), "verified-", ".tmp");
            try {
                config.save(temp.toFile());
                try {
                    Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException unsupported) {
                    Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temp);
            }
            return true;
        } catch (IOException | RuntimeException failure) {
            synchronized (this) {
                dirty = true;
                schedule(5000);
            }
            plugin.getLogger().log(Level.SEVERE, "Could not save verified.yml", failure);
            return false;
        }
    }

    public synchronized boolean isVerified(UUID uuid) {
        return verifiedPlayers.contains(uuid);
    }

    public synchronized void setVerified(UUID uuid) {
        if (!closed && verifiedPlayers.add(uuid)) {
            dirty = true;
            schedule(100);
        }
    }

    // Do not delay administrator revocations behind the normal grant batch.
    public void removeVerified(UUID uuid) {
        removeAndSave(uuid);
    }

    public boolean removeAndSave(UUID uuid) {
        synchronized (io) {
            synchronized (this) {
                if (closed) return false;
                dirty |= verifiedPlayers.remove(uuid);
            }
            return flush();
        }
    }

    public synchronized int getVerifiedCount() {
        return verifiedPlayers.size();
    }

    public void clearAll() {
        clearAndSave();
    }

    public boolean clearAndSave() {
        synchronized (io) {
            synchronized (this) {
                if (closed) return false;
                dirty |= !verifiedPlayers.isEmpty();
                verifiedPlayers.clear();
            }
            return flush();
        }
    }

    public boolean contains(UUID uuid) {
        return isVerified(uuid);
    }

    public synchronized Set<UUID> getVerifiedPlayers() {
        return new HashSet<>(verifiedPlayers);
    }

    @Override
    public void close() {
        synchronized (io) {
            synchronized (this) {
                closed = true;
                worker.shutdownNow();
            }
            flush();
        }
    }
}
