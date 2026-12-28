package com.liuxingyu.liuverify.manager;

import com.liuxingyu.liuverify.LiuVerify;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DataManagerTest {
    @TempDir Path dir;

    private DataManager open() {
        LiuVerify plugin = mock(LiuVerify.class);
        when(plugin.getDataFolder()).thenReturn(dir.toFile());
        when(plugin.getLogger()).thenReturn(mock(Logger.class));
        DataManager data = new DataManager(plugin);
        data.load();
        return data;
    }

    @Test
    void concurrentGrantsSurviveReloadAndClose() {
        Set<UUID> ids = IntStream.range(0, 500).mapToObj(i -> UUID.randomUUID()).collect(Collectors.toSet());
        UUID last = UUID.randomUUID();
        try (DataManager data = open()) {
            ids.parallelStream().forEach(data::setVerified);
            data.load();
            assertEquals(ids, data.getVerifiedPlayers());
            data.setVerified(last);
        }
        try (DataManager data = open()) {
            assertTrue(data.isVerified(last));
            assertEquals(501, data.getVerifiedCount());
            assertTrue(data.clearAndSave());
            assertEquals(0, data.getVerifiedCount());
        }
    }

    @Test
    void noChangePreservesFileAndAdminRevocationIsImmediate() throws Exception {
        UUID id = UUID.randomUUID();
        Path file = dir.resolve("verified.yml");
        String original = "# keep\nverified-players: [" + id + "]\n";
        Files.writeString(file, original);
        try (DataManager data = open()) {
            data.setVerified(id);
            data.removeVerified(UUID.randomUUID());
            data.save();
            assertEquals(original, Files.readString(file));
            assertTrue(data.removeAndSave(id));
            assertTrue(YamlConfiguration.loadConfiguration(file.toFile()).getStringList("verified-players").isEmpty());
        }
    }

    @Test
    void failedWriteDoesNotDiscardMemoryOnReload() throws Exception {
        Path file = dir.resolve("verified.yml");
        UUID id = UUID.randomUUID();
        try (DataManager data = open()) {
            Files.delete(file);
            Files.createDirectory(file);
            Files.writeString(file.resolve("marker"), "keep");
            data.setVerified(id);
            assertThrows(IllegalStateException.class, data::load);
            assertTrue(data.isVerified(id));
            Files.delete(file.resolve("marker"));
            Files.delete(file);
        }
        try (DataManager data = open()) {
            assertTrue(data.isVerified(id));
        }
    }
}
