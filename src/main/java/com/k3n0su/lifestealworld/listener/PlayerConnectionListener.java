package com.k3n0su.lifestealworld.listener;

import com.k3n0su.lifestealworld.data.DataManager;
import com.k3n0su.lifestealworld.heart.HeartService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;

public final class PlayerConnectionListener implements Listener {

    private final Plugin plugin;
    private final HeartService hearts;
    private final DataManager data;

    public PlayerConnectionListener(Plugin plugin, HeartService hearts, DataManager data) {
        this.plugin = plugin;
        this.hearts = hearts;
        this.data = data;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        hearts.track(event.getPlayer());
        hearts.applyState(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        player.getScheduler().run(plugin, task -> hearts.applyAfterRespawn(player), null);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        hearts.track(event.getPlayer());
        data.saveAsync();
    }
}
