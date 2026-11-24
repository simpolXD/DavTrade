/*
 * Decompiled with CFR 0.152.
 */
package com.abyssaldominion.trade.data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerData {
    private final UUID uuid;
    private final Map<String, Integer> uses = new HashMap<String, Integer>();
    private final Map<String, Long> cooldowns = new HashMap<String, Long>();

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID uuid() {
        return this.uuid;
    }

    public int uses(String tradeId) {
        return this.uses.getOrDefault(tradeId.toLowerCase(), 0);
    }

    public void addUse(String tradeId) {
        this.uses.merge(tradeId.toLowerCase(), 1, Integer::sum);
    }

    public void setUses(String tradeId, int amount) {
        if (amount <= 0) {
            this.uses.remove(tradeId.toLowerCase());
        } else {
            this.uses.put(tradeId.toLowerCase(), amount);
        }
    }

    public long cooldownRemaining(String tradeId) {
        Long until = this.cooldowns.get(tradeId.toLowerCase());
        if (until == null) {
            return 0L;
        }
        long remaining = until - System.currentTimeMillis();
        return Math.max(0L, remaining);
    }

    public void setCooldown(String tradeId, int seconds) {
        if (seconds <= 0) {
            this.cooldowns.remove(tradeId.toLowerCase());
            return;
        }
        this.cooldowns.put(tradeId.toLowerCase(), System.currentTimeMillis() + (long)seconds * 1000L);
    }

    public Map<String, Integer> usesView() {
        return this.uses;
    }

    public Map<String, Long> cooldownsView() {
        return this.cooldowns;
    }
}

