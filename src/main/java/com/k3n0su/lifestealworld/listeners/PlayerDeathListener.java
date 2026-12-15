package com.k3n0su.lifestealworld.listeners;

import com.k3n0su.lifestealworld.managers.HeartManager;
import com.k3n0su.lifestealworld.managers.ItemManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class PlayerDeathListener implements Listener {
    private final HeartManager heartManager;
    private final ItemManager itemManager;
    private final JavaPlugin plugin;
    private YamlConfiguration messages;

    public PlayerDeathListener(HeartManager heartManager, ItemManager itemManager, JavaPlugin plugin) {
        this.heartManager = heartManager;
        this.itemManager = itemManager;
        this.plugin = plugin;
        loadMessages();
    }

    private void loadMessages() {
        File messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        messages = YamlConfiguration.loadConfiguration(messagesFile);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        if (killer == null) {
            handleVictimHeartLoss(victim);
            return;
        }

        handleVictimHeartLoss(victim);
        handleKillerHeartGain(killer);
    }

    private void handleVictimHeartLoss(Player victim) {
        var uuid = victim.getUniqueId();
        int currentHearts = heartManager.getHearts(uuid);

        if (currentHearts <= heartManager.getMinimumHearts()) {
            victim.sendMessage(createMessage("death.victim-at-min"));
            return;
        }

        heartManager.removeHearts(uuid, 1);
        int newHearts = heartManager.getHearts(uuid);
        victim.sendMessage(createMessage("death.victim-lost-heart")
                .replace("{hearts}", String.valueOf(newHearts)));
    }

    private void handleKillerHeartGain(Player killer) {
        var uuid = killer.getUniqueId();
        int currentHearts = heartManager.getHearts(uuid);

        if (currentHearts >= heartManager.getMaximumHearts()) {
            killer.sendMessage(createMessage("death.killer-at-max"));
            killer.getWorld().dropItem(killer.getLocation(), itemManager.createHeartItem());
            return;
        }

        heartManager.addHearts(uuid, 1);
        int newHearts = heartManager.getHearts(uuid);
        killer.sendMessage(createMessage("death.killer-gained-heart")
                .replace("{hearts}", String.valueOf(newHearts)));
    }

    private String createMessage(String key) {
        String msg = messages.getString(key, "");
        String prefix = messages.getString("prefix", "&c[Lifesteal] &r");
        return (prefix + msg).replace("&", "§");
    }
}
