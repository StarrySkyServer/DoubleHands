package com.doublehands.command;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.item.Item;
import com.doublehands.DoubleHandsPlugin;
import com.doublehands.data.PlayerDataManager.PlayerData;

public class SwapCommand extends Command {

    private final DoubleHandsPlugin plugin;

    public SwapCommand(DoubleHandsPlugin plugin) {
        super("swap", "交换主副手物品", "/swap");
        this.plugin = plugin;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            return true;
        }

        try {
            // 检查总开关
            String uuid = player.getUniqueId().toString();
            PlayerData data = plugin.getPlayerDataManager().get(uuid);
            if (!data.swapEnabled) {
                return true;
            }

            performSwap(player);
            return true;
        } catch (Exception e) {
            plugin.getLogger().error("SwapCommand error", e);
            return true;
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
}
