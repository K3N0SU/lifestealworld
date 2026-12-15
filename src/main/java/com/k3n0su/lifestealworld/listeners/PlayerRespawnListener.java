package com.k3n0su.lifestealworld.listeners;

import com.k3n0su.lifestealworld.managers.HeartManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerRespawnListener implements Listener {
    private final HeartManager heartManager;

    public PlayerRespawnListener(HeartManager heartManager) {
        this.heartManager = heartManager;
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        var player = event.getPlayer();
        var uuid = player.getUniqueId();

        heartManager.applyHeartAttributeIfOnline(uuid);
    }
}
