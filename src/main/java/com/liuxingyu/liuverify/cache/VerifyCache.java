package com.liuxingyu.liuverify.cache;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VerifyCache {

    private final Map<UUID, Integer> playerAnswers;
    private final Map<UUID, String> playerQuestions;

    public VerifyCache() {
        this.playerAnswers = new ConcurrentHashMap<>();
        this.playerQuestions = new ConcurrentHashMap<>();
    }

    public void setPlayerVerifyData(UUID uuid, String question, int answer) {
        playerQuestions.put(uuid, question);
        playerAnswers.put(uuid, answer);
    }

    public Integer getPlayerAnswer(UUID uuid) {
        return playerAnswers.get(uuid);
    }

    public String getPlayerQuestion(UUID uuid) {
        return playerQuestions.get(uuid);
    }

    public boolean hasVerifyData(UUID uuid) {
        return playerAnswers.containsKey(uuid);
    }

    public void removePlayerData(UUID uuid) {
        playerAnswers.remove(uuid);
        playerQuestions.remove(uuid);
    }

    public void clear() {
        playerAnswers.clear();
        playerQuestions.clear();
    }

    public int size() {
        return playerAnswers.size();
    }
}
