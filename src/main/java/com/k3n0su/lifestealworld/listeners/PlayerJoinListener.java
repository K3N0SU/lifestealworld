package com.k3n0su.lifestealworld.listeners;

import com.k3n0su.lifestealworld.managers.HeartManager;
import com.k3n0su.lifestealworld.managers.DataManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {
    private final HeartManager heartManager;
    private final DataManager dataManager;

    public PlayerJoinListener(HeartManager heartManager, DataManager dataManager) {
        this.heartManager = heartManager;
        this.dataManager = dataManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var uuid = player.getUniqueId();

        dataManager.setPlayerName(uuid, player.getName());
        dataManager.setLastJoin(uuid);

        int hearts = dataManager.getHearts(uuid);
        heartManager.applyHeartAttribute(uuid, hearts);
    }
}
