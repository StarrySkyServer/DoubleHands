package com.doublehands.command;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.form.element.ElementToggle;
import cn.nukkit.form.handler.FormResponseHandler;
import cn.nukkit.form.window.FormWindowCustom;
import cn.nukkit.scheduler.AsyncTask;
import com.doublehands.DoubleHandsPlugin;
import com.doublehands.data.PlayerDataManager.PlayerData;

public class DoubleHandsCommand extends Command {

    private final DoubleHandsPlugin plugin;

    public DoubleHandsCommand(DoubleHandsPlugin plugin) {
        super("doublehands", "打开 DoubleHands 设置表单", "/doublehands");
        this.plugin = plugin;
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        plugin.getLogger().debug("DoubleHandsCommand executed by " + sender.getName());

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§c此命令只能由玩家使用。");
            return true;
        }

        try {
            String uuid = player.getUniqueId().toString();
            PlayerData data = plugin.getPlayerDataManager().get(uuid);

            plugin.getLogger().debug("Player " + player.getName() + " data: swapEnabled=" + data.swapEnabled + ", doubleSneakTrigger=" + data.doubleSneakTrigger);

            FormWindowCustom form = new FormWindowCustom("DoubleHands 设置");
            form.addElement(new ElementToggle("启用副手功能（总开关）", data.swapEnabled));
            form.addElement(new ElementToggle("双击潜行键时触发", data.swapEnabled && data.doubleSneakTrigger));

            form.addHandler(FormResponseHandler.withoutPlayer(ignored -> {
                if (form.wasClosed()) {
                    plugin.getLogger().debug("Player " + player.getName() + " closed form");
                    return;
                }

                boolean masterSwitch = form.getResponse().getToggleResponse(0);
                boolean sneakTrigger = form.getResponse().getToggleResponse(1);

                plugin.getLogger().debug("Player " + player.getName() + " set: masterSwitch=" + masterSwitch + ", sneakTrigger=" + sneakTrigger);

                PlayerData newData = new PlayerData();
                newData.swapEnabled = masterSwitch;
                newData.doubleSneakTrigger = masterSwitch && sneakTrigger;
                plugin.getPlayerDataManager().set(uuid, newData);

                plugin.getServer().getScheduler().scheduleAsyncTask(plugin,
                        new AsyncTask() {
                            @Override
                            public void onRun() {
                                plugin.getPlayerDataManager().saveAll();
                            }
                        });
                player.sendMessage("§a设置已保存！");
            }));

            player.showFormWindow(form);
            plugin.getLogger().debug("Form shown to " + player.getName());
            return true;
        } catch (Exception e) {
            plugin.getLogger().error("DoubleHandsCommand error", e);
            sender.sendMessage("§c错误：" + e.getMessage());
            return true;
        }
    }
}
