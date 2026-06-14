package com.liuxingyu.liuverify.listener;

import com.liuxingyu.liuverify.LiuVerify;
import com.liuxingyu.liuverify.cache.VerifyCache;
import com.liuxingyu.liuverify.service.MessageService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {

    private final VerifyCache verifyCache;
    private final MessageService messageService;

    public PlayerQuitListener(LiuVerify plugin) {
        this.verifyCache = plugin.getVerifyCache();
        this.messageService = plugin.getMessageService();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        verifyCache.removePlayerData(player.getUniqueId());
        messageService.clearPlayerData(player);
    }
}
