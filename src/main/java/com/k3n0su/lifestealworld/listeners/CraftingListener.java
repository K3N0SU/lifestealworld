package com.k3n0su.lifestealworld.listeners;

import com.k3n0su.lifestealworld.managers.HeartManager;
import com.k3n0su.lifestealworld.managers.ItemManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class CraftingListener implements Listener {
    private final HeartManager heartManager;
    private final ItemManager itemManager;
    private final JavaPlugin plugin;
    private YamlConfiguration messages;

    public CraftingListener(HeartManager heartManager, ItemManager itemManager, JavaPlugin plugin) {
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
    public void onPrepareItemCraft(PrepareItemCraftEvent event) {
        if (event.getViewers().isEmpty()) {
            return;
        }

        ItemStack result = event.getRecipe().getResult();
        if (!itemManager.isHeartItem(result)) {
            return;
        }

        Player player = (Player) event.getViewers().get(0);
        int playerHearts = heartManager.getHearts(player);

        if (playerHearts >= 10) {
            event.getInventory().setResult(itemManager.createCraftedHeartItem());
        }
    }

    private String createMessage(String key) {
        String msg = messages.getString(key, "");
        String prefix = messages.getString("prefix", "&c[Lifesteal] &r");
        return (prefix + msg).replace("&", "§");
    }
}
