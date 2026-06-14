package com.liuxingyu.liuverify.listener;

import com.liuxingyu.liuverify.LiuVerify;
import com.liuxingyu.liuverify.manager.VerifyManager;
import fr.xephi.authme.events.LoginEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class AuthMeHookListener implements Listener {

    private final LiuVerify plugin;
    private final VerifyManager verifyManager;

    public AuthMeHookListener(LiuVerify plugin) {
        this.plugin = plugin;
        this.verifyManager = plugin.getVerifyManager();
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onAuthMeLogin(LoginEvent event) {
        Player player = event.getPlayer();

        if (verifyManager.needsVerification(player)) {
            Bukkit.getGlobalRegionScheduler().runDelayed(plugin, task -> {
                verifyManager.startVerification(player);
            }, 20L);
        }
    }
}
