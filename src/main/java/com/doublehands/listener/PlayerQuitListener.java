package com.doublehands.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerQuitEvent;
import com.doublehands.DoubleHandsPlugin;

public class PlayerQuitListener implements Listener {

    private final DoubleHandsPlugin plugin;

    public PlayerQuitListener(DoubleHandsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // Clean up cooldowns for the player
        plugin.getCooldownManager().removePlayer(event.getPlayer().getUniqueId());
    }
}
