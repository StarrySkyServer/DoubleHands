package com.doublehands.manager;

import com.doublehands.DoubleHandsPlugin;

/**
 * OffhandManager - 现在主要依赖原版引擎处理所有逻辑
 * 手动实现已移除，改用临时交换物品的方式让原版引擎处理
 */
public class OffhandManager {

    private final DoubleHandsPlugin plugin;

    public OffhandManager(DoubleHandsPlugin plugin) {
        this.plugin = plugin;
    }
}
