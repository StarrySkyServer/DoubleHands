package com.doublehands.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerToggleSneakEvent;
import cn.nukkit.item.Item;
import com.doublehands.DoubleHandsPlugin;
import com.doublehands.data.PlayerDataManager.PlayerData;
import com.doublehands.manager.CooldownManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class OffhandSwapListener implements Listener {

    private final DoubleHandsPlugin plugin;
    private final Map<UUID, Long> sneakTimes = new HashMap<>();
    private final CooldownManager cooldownManager;

    private static final long DOUBLE_SNEAK_WINDOW_MS = 400;

    public OffhandSwapListener(DoubleHandsPlugin plugin) {
        this.plugin = plugin;
        this.cooldownManager = plugin.getCooldownManager();
    }

    @EventHandler
    public void onPlayerSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) {
            return; // Only trigger on sneak start
        }

        Player player = event.getPlayer();
        String uuid = player.getUniqueId().toString();
        PlayerData data = plugin.getPlayerDataManager().get(uuid);

        // Check if swap is enabled and double sneak trigger is enabled
        if (!data.swapEnabled || !data.doubleSneakTrigger) {
            return;
        }

        UUID playerId = player.getUniqueId();

        // Check swap cooldown
        if (!cooldownManager.canSwap(playerId)) {
            return;
        }

        long now = System.currentTimeMillis();

        // Check double sneak
        Long lastSneak = sneakTimes.get(playerId);
        if (lastSneak != null && now - lastSneak < DOUBLE_SNEAK_WINDOW_MS) {
            // Double sneak detected! Perform swap
            performSwap(player);
            cooldownManager.setSwapCooldown(playerId);
            sneakTimes.remove(playerId);
        } else {
            // First sneak, record time
            sneakTimes.put(playerId, now);
        }
    }

    private void performSwap(Player player) {
        Item mainHand = player.getInventory().getItemInHand();
        Item offHand = player.getOffhandInventory().getItem(0);

        // Check if both items are null/air
        if ((mainHand.isNull() || mainHand.getId() == 0) &&
            (offHand.isNull() || offHand.getId() == 0)) {
            return;
        }

        // Check if main hand item is blacklisted
        if (!mainHand.isNull() && mainHand.getId() != 0) {
            if (plugin.getPluginConfig().isBlacklisted(mainHand.getId())) {
                return;
            }
        }

        // Check if offhand item is blacklisted
        if (!offHand.isNull() && offHand.getId() != 0) {
            if (plugin.getPluginConfig().isBlacklisted(offHand.getId())) {
                return;
            }
        }

        // Swap items (no sound)
        player.getInventory().setItemInHand(offHand);
        player.getOffhandInventory().setItem(0, mainHand);
    }

    public void cleanupPlayer(UUID playerId) {
        sneakTimes.remove(playerId);
    }
}
