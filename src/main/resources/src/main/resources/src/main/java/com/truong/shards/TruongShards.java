package com.truong.shards;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class TruongShards extends JavaPlugin {

    private static TruongShards instance;
    private ShardManager manager;
    private String color;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        this.color = getConfig().getString("color", "#7B1FA2");

        manager = new ShardManager(this);
        manager.load();

        ShardCommand cmd = new ShardCommand(this, manager);
        for (String name : new String[]{"shard", "topshards", "top"}) {
            PluginCommand pc = getCommand(name);
            if (pc != null) {
                pc.setExecutor(cmd);
                pc.setTabCompleter(cmd);
            }
        }

        Bukkit.getPluginManager().registerEvents(new JoinListener(manager), this);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new ShardExpansion(this, manager).register();
            getLogger().info("Da dang ky placeholder %truongshard_shard%");
        }

        long period = Math.max(30, getConfig().getInt("autosave-seconds", 300)) * 20L;
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, manager::save, period, period);
    }

    @Override
    public void onDisable() {
        if (manager != null) manager.save();
    }

    public static TruongShards get() { return instance; }

    /** Mau tim dam dang hex, vi du #7B1FA2 */
    public String color() { return color; }
}
