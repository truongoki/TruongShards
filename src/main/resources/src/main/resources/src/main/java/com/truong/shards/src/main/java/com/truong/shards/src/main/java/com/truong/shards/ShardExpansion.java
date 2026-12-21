package com.truong.shards;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

/** %truongshard_shard% */
public final class ShardExpansion extends PlaceholderExpansion {

    private final TruongShards plugin;
    private final ShardManager manager;

    public ShardExpansion(TruongShards plugin, ShardManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override public @NotNull String getIdentifier() { return "truongshard"; }
    @Override public @NotNull String getAuthor() { return "Truongnho_em"; }
    @Override public @NotNull String getVersion() { return plugin.getPluginMeta().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return "0";
        if (params.equalsIgnoreCase("shard")) {
            return String.valueOf(manager.get(player.getUniqueId()));
        }
        return null;
    }
}
