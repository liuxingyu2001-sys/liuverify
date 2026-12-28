package com.liuxingyu.liuverify.listener;

import com.liuxingyu.liuverify.LiuVerify;
import com.liuxingyu.liuverify.cache.VerifyCache;
import com.liuxingyu.liuverify.manager.VerifyManager;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static org.mockito.Mockito.*;

class PlayerChatListenerTest {
    private final UUID id = UUID.randomUUID();
    private final Player player = mock(Player.class);
    private final VerifyManager manager = mock(VerifyManager.class);
    private final VerifyCache cache = new VerifyCache();
    private final List<Consumer<ScheduledTask>> queue = new ArrayList<>();
    private final AsyncPlayerChatEvent chat = mock(AsyncPlayerChatEvent.class);
    private PlayerChatListener listener;

    @BeforeEach
    void setup() {
        var plugin = mock(LiuVerify.class);
        var scheduler = mock(EntityScheduler.class);
        when(player.getScheduler()).thenReturn(scheduler);
        when(player.isOnline()).thenReturn(true);
        when(player.getUniqueId()).thenReturn(id);
        when(chat.getPlayer()).thenReturn(player);
        when(chat.getMessage()).thenReturn("2");
        when(plugin.getVerifyCache()).thenReturn(cache);
        when(plugin.getVerifyManager()).thenReturn(manager);
        when(scheduler.run(eq(plugin), any(), isNull())).thenAnswer(invocation -> {
            queue.add(invocation.getArgument(1));
            return null;
        });
        cache.setPlayerVerifyData(id, "1+1", 2);
        listener = new PlayerChatListener(plugin);
    }

    @Test
    void cannotAnswerReissuedQuestion() {
        listener.onPlayerChat(chat);
        verify(chat).setCancelled(true);
        cache.removePlayerData(id);
        cache.setPlayerVerifyData(id, "1+1", 2);
        queue.getFirst().accept(null);
        verifyNoInteractions(manager);
    }

    @Test
    void offlinePlayerIsIgnored() {
        listener.onPlayerChat(chat);
        when(player.isOnline()).thenReturn(false);
        queue.getFirst().accept(null);
        verifyNoInteractions(manager);
    }

    @Test
    void repeatedSubmissionOnlySucceedsOnce() {
        when(manager.checkAnswer(player, "2")).thenReturn(true);
        doAnswer(invocation -> {
            cache.removePlayerData(id);
            return null;
        }).when(manager).onVerifySuccess(player);
        listener.onPlayerChat(chat);
        listener.onPlayerChat(chat);
        queue.forEach(task -> task.accept(null));
        verify(manager).onVerifySuccess(player);
        verify(manager, never()).onVerifyFail(player);
    }
}
