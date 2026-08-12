package com.doublehands.manager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 冷却管理器 - 现在主要由原版引擎处理冷却
 * 保留用于可能的未来扩展
 */
public class CooldownManager {

    private final Map<UUID, Long> swapCooldowns = new HashMap<>();
    private static final long SWAP_COOLDOWN_MS = 500;

    public boolean canSwap(UUID playerId) {
        Long lastSwap = swapCooldowns.get(playerId);
        if (lastSwap == null) return true;

        long elapsed = System.currentTimeMillis() - lastSwap;
        if (elapsed >= SWAP_COOLDOWN_MS) {
            swapCooldowns.remove(playerId);
            return true;
        }
        return false;
    }

    public void setSwapCooldown(UUID playerId) {
        swapCooldowns.put(playerId, System.currentTimeMillis());
    }

    public void removePlayer(UUID playerId) {
        swapCooldowns.remove(playerId);
    }
}
