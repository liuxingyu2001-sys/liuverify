package com.liuxingyu.liuverify.listener;

import com.liuxingyu.liuverify.LiuVerify;
import com.liuxingyu.liuverify.manager.VerifyManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class PlayerChatListener implements Listener {

    private final LiuVerify plugin;
    private final VerifyManager verifyManager;

    public PlayerChatListener(LiuVerify plugin) {
        this.plugin = plugin;
        this.verifyManager = plugin.getVerifyManager();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        if (!verifyManager.isInVerification(player)) {
            return;
        }

        event.setCancelled(true);

        String message = event.getMessage();

        if (verifyManager.checkAnswer(player, message)) {
            Bukkit.getGlobalRegionScheduler().run(plugin, task -> {
                verifyManager.onVerifySuccess(player);
            });
        } else {
            verifyManager.onVerifyFail(player);
        }
    }
}
