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
        if (!(sender instanceof Player player)) {
            return true;
        }

        try {
            String uuid = player.getUniqueId().toString();
            PlayerData data = plugin.getPlayerDataManager().get(uuid);

            FormWindowCustom form = new FormWindowCustom("DoubleHands 设置");
            form.addElement(new ElementToggle("启用副手功能（总开关）", data.swapEnabled));
            form.addElement(new ElementToggle("双击潜行键时触发", data.swapEnabled && data.doubleSneakTrigger));

            form.addHandler(FormResponseHandler.withoutPlayer(ignored -> {
                if (form.wasClosed()) {
                    return;
                }

                boolean masterSwitch = form.getResponse().getToggleResponse(0);
                boolean sneakTrigger = form.getResponse().getToggleResponse(1);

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
            return true;
        } catch (Exception e) {
            plugin.getLogger().error("DoubleHandsCommand error", e);
            return true;
        }
    }
}
