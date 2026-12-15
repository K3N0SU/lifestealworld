package com.k3n0su.lifestealworld.listeners;

import com.k3n0su.lifestealworld.managers.HeartManager;
import com.k3n0su.lifestealworld.managers.ItemManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class InteractListener implements Listener {
    private final HeartManager heartManager;
    private final ItemManager itemManager;
    private final JavaPlugin plugin;
    private YamlConfiguration messages;

    public InteractListener(HeartManager heartManager, ItemManager itemManager, JavaPlugin plugin) {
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
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (!event.getAction().isRightClick()) {
            return;
        }

        ItemStack item = event.getItem();
        if (item == null) {
            return;
        }

        if (!itemManager.isHeartItem(item)) {
            return;
        }

        event.setCancelled(true);

        Player player = event.getPlayer();
        int currentHearts = heartManager.getHearts(player);

        if (currentHearts >= heartManager.getMaximumHearts()) {
            player.sendMessage(createMessage("heart-item.max-hearts"));
            return;
        }

        heartManager.addHearts(player, 1);
        int newHearts = heartManager.getHearts(player);

        item.setAmount(item.getAmount() - 1);

        player.sendMessage(createMessage("heart-item.consumed")
                .replace("{hearts}", String.valueOf(newHearts)));
    }

    private String createMessage(String key) {
        String msg = messages.getString(key, "");
        String prefix = messages.getString("prefix", "&c[Lifesteal] &r");
        return (prefix + msg).replace("&", "§");
    }
}
