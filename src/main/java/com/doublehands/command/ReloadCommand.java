package com.doublehands.command;

import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import com.doublehands.DoubleHandsPlugin;

public class ReloadCommand extends Command {

    private final DoubleHandsPlugin plugin;

    public ReloadCommand(DoubleHandsPlugin plugin) {
        super("rehand", "重载 DoubleHands 配置文件", "/rehand");
        this.plugin = plugin;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!sender.hasPermission("doublehands.admin")) {
            return true;
        }

        try {
            plugin.getPluginConfig().reload();
            sender.sendMessage("§a[DoubleHands] 配置文件已重载！");
        } catch (Exception e) {
            sender.sendMessage("§c[DoubleHands] 重载失败：" + e.getMessage());
            plugin.getLogger().error("ReloadCommand error", e);
        }
        return true;
    }
}
