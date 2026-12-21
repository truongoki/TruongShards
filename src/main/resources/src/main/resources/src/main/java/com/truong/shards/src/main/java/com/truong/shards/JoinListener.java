package com.truong.shards;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class JoinListener implements Listener {
    private final ShardManager manager;

    public JoinListener(ShardManager manager) { this.manager = manager; }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        manager.setName(e.getPlayer().getUniqueId(), e.getPlayer().getName());
    }
}
