package com.doublehands;

import cn.nukkit.plugin.PluginBase;
import com.doublehands.command.DoubleHandsCommand;
import com.doublehands.command.ReloadCommand;
import com.doublehands.command.SwapCommand;
import com.doublehands.config.PluginConfig;
import com.doublehands.data.PlayerDataManager;
import com.doublehands.listener.OffhandSwapListener;
import com.doublehands.listener.PlayerQuitListener;
import com.doublehands.manager.CooldownManager;

public class DoubleHandsPlugin extends PluginBase {

    private static DoubleHandsPlugin instance;
    private PluginConfig pluginConfig;
    private PlayerDataManager playerDataManager;
    private CooldownManager cooldownManager;

    @Override
    public void onLoad() {
        instance = this;
        getLogger().info("DoubleHands onLoad...");
    }

    @Override
    public void onEnable() {
        getLogger().info("DoubleHands onEnable...");

        // Initialize config
        this.pluginConfig = new PluginConfig(this);
        this.pluginConfig.load();
        getLogger().info("Config loaded. Blacklist size: " + pluginConfig.getBlacklist().size());

        // Initialize managers
        this.playerDataManager = new PlayerDataManager(this);
        this.cooldownManager = new CooldownManager();

        // Load player data
        this.playerDataManager.loadAll();
        getLogger().info("Player data loaded.");

        // Register commands
        getServer().getCommandMap().register(this.getName(), new DoubleHandsCommand(this));
        getServer().getCommandMap().register(this.getName(), new SwapCommand(this));
        getServer().getCommandMap().register(this.getName(), new ReloadCommand(this));
        getLogger().info("Commands registered.");

        // Register event listeners
        getServer().getPluginManager().registerEvents(new OffhandSwapListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        getLogger().info("Event listeners registered.");

        getLogger().info("DoubleHands plugin enabled successfully!");
    }

    @Override
    public void onDisable() {
        // Save player data
        if (this.playerDataManager != null) {
            this.playerDataManager.saveAll();
        }
        getLogger().info("DoubleHands plugin disabled!");
    }

    public static DoubleHandsPlugin getInstance() {
        return instance;
    }

    public PluginConfig getPluginConfig() {
        return pluginConfig;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }
}
