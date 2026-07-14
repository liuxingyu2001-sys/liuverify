package com.liuxingyu.liuverify.manager;

import com.liuxingyu.liuverify.LiuVerify;
import com.liuxingyu.liuverify.cache.VerifyCache;
import com.liuxingyu.liuverify.service.MessageService;
import com.liuxingyu.liuverify.util.MathGenerator;
import org.bukkit.entity.Player;

public class VerifyManager {

    private final LiuVerify plugin;
    private final ConfigManager configManager;
    private final DataManager dataManager;
    private final VerifyCache verifyCache;
    private final MessageService messageService;
    private MathGenerator mathGenerator;

    public VerifyManager(LiuVerify plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.dataManager = plugin.getDataManager();
        this.verifyCache = plugin.getVerifyCache();
        this.messageService = plugin.getMessageService();
        initMathGenerator();
    }

    private void initMathGenerator() {
        this.mathGenerator = new MathGenerator(
            configManager.getMinNumber(),
            configManager.getMaxNumber()
        );
    }

    public boolean needsVerification(Player player) {
        if (player.hasPermission("liuverify.bypass")) {
            return false;
        }
        if (configManager.isAlwaysVerify()) {
            return true;
        }
        return !dataManager.isVerified(player.getUniqueId());
    }

    public void startVerification(Player player) {
        MathGenerator.MathQuestion question = mathGenerator.generate();
        verifyCache.setPlayerVerifyData(player.getUniqueId(), question.getQuestion(), question.getAnswer());
        messageService.sendVerifyMessage(player, question.getQuestion());
    }

    public boolean checkAnswer(Player player, String input) {
        Integer correctAnswer = verifyCache.getPlayerAnswer(player.getUniqueId());
        if (correctAnswer == null) {
            return false;
        }

        try {
            int playerAnswer = Integer.parseInt(input.trim());
            return playerAnswer == correctAnswer;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public void onVerifySuccess(Player player) {
        dataManager.setVerified(player.getUniqueId());
        verifyCache.removePlayerData(player.getUniqueId());
        messageService.clearPlayerData(player);
        messageService.sendCorrectMessage(player);
    }

    public void onVerifyFail(Player player) {
        messageService.sendWrongMessage(player);
    }

    public boolean isInVerification(Player player) {
        return verifyCache.hasVerifyData(player.getUniqueId());
    }

    public void reload() {
        initMathGenerator();
    }
}
