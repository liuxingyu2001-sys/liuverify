package com.liuxingyu.liuverify.listener;

import com.liuxingyu.liuverify.LiuVerify;
import com.liuxingyu.liuverify.manager.VerifyManager;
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

        var challenge = plugin.getVerifyCache().current(player.getUniqueId());
        if (challenge == null) {
            return;
        }

        event.setCancelled(true);

        String message = event.getMessage();

        player.getScheduler().run(plugin, task -> {
            // 即使新题目内容相同，排队中的聊天也只能回答当时那一轮。
            if (!player.isOnline() || plugin.getVerifyCache().current(player.getUniqueId()) != challenge) return;
            if (verifyManager.checkAnswer(player, message)) {
                verifyManager.onVerifySuccess(player);
            } else {
                verifyManager.onVerifyFail(player);
            }
        }, null);
    }
}
