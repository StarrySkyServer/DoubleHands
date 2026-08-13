package com.doublehands.config;

import cn.nukkit.plugin.Plugin;
import cn.nukkit.utils.Config;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PluginConfig {

    private final File configFile;
    private Config config;
    private List<Integer> blacklist;

    // 默认黑名单（数字ID）
    // 弓: 261, 弩: 471, 三叉戟: 455, 望远镜: 772
    private static final List<Integer> DEFAULT_BLACKLIST = Arrays.asList(
            261,  // minecraft:bow
            471,  // minecraft:crossbow
            455,  // minecraft:trident
            772   // minecraft:spyglass
    );

    public PluginConfig(Plugin plugin) {
        plugin.getDataFolder().mkdirs();
        this.configFile = new File(plugin.getDataFolder(), "config.yml");
    }

    public void load() {
        if (!configFile.exists()) {
            // 创建默认配置
            config = new Config(configFile, Config.YAML);
            config.set("blacklist", DEFAULT_BLACKLIST);
            config.save();
        } else {
            config = new Config(configFile, Config.YAML);
        }

        blacklist = loadBlacklist();
    }

    public void reload() {
        config = new Config(configFile, Config.YAML);
        blacklist = loadBlacklist();
    }

    private List<Integer> loadBlacklist() {
        List<String> stringList = config.getStringList("blacklist");
        if (stringList.isEmpty()) {
            return new ArrayList<>(DEFAULT_BLACKLIST);
        }

        List<Integer> result = new ArrayList<>();
        for (String s : stringList) {
            try {
                result.add(Integer.parseInt(s));
            } catch (NumberFormatException e) {
                // 忽略无效的数字
            }
        }
        return result.isEmpty() ? new ArrayList<>(DEFAULT_BLACKLIST) : result;
    }

    public boolean isBlacklisted(int itemId) {
        return blacklist.contains(itemId);
    }

    public List<Integer> getBlacklist() {
        return blacklist;
    }
}
