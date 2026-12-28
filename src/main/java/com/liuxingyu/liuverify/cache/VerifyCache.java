package com.liuxingyu.liuverify.cache;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VerifyCache {

    public record Challenge(String question, int answer) {}

    private final Map<UUID, Challenge> challenges = new ConcurrentHashMap<>();

    public Challenge current(UUID uuid) {
        return challenges.get(uuid);
    }

    public void setPlayerVerifyData(UUID uuid, String question, int answer) {
        challenges.put(uuid, new Challenge(question, answer));
    }

    public Integer getPlayerAnswer(UUID uuid) {
        Challenge challenge = current(uuid);
        return challenge == null ? null : challenge.answer();
    }

    public String getPlayerQuestion(UUID uuid) {
        Challenge challenge = current(uuid);
        return challenge == null ? null : challenge.question();
    }

    public boolean hasVerifyData(UUID uuid) {
        return challenges.containsKey(uuid);
    }

    public void removePlayerData(UUID uuid) {
        challenges.remove(uuid);
    }

    public void clear() {
        challenges.clear();
    }

    public int size() {
        return challenges.size();
    }
}
