package com.k3n0su.lifestealworld.listeners;

import com.k3n0su.lifestealworld.managers.DataManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {
    private final DataManager dataManager;

    public PlayerQuitListener(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        dataManager.save();
    }
}
