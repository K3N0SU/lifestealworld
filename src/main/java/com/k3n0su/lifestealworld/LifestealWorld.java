package com.k3n0su.lifestealworld;

import com.k3n0su.lifestealworld.managers.*;
import com.k3n0su.lifestealworld.commands.CommandManager;
import com.k3n0su.lifestealworld.listeners.*;
import org.bukkit.plugin.java.JavaPlugin;

public class LifestealWorld extends JavaPlugin {
    private DataManager dataManager;
    private HeartManager heartManager;
    private ItemManager itemManager;
    private RecipeManager recipeManager;
    private CommandManager commandManager;

    @Override
    public void onEnable() {
        getLogger().info("=== Lifesteal World Initializing ===");

        saveDefaultConfig();

        dataManager = new DataManager(this);
        dataManager.validateData();
        dataManager.startAutosave(getConfig().getLong("data.autosave-seconds", 60));

        heartManager = new HeartManager(dataManager);
        itemManager = new ItemManager(this);
        recipeManager = new RecipeManager(this, itemManager);
        commandManager = new CommandManager(this, heartManager, itemManager, dataManager);

        registerListeners();

        getLogger().info("=== Lifesteal World Enabled ===");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.stopAutosave();
            dataManager.save();
        }
        getLogger().info("=== Lifesteal World Disabled ===");
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(heartManager, dataManager), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(heartManager, itemManager, this), this);
        getServer().getPluginManager().registerEvents(new PlayerRespawnListener(heartManager), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(dataManager), this);
        getServer().getPluginManager().registerEvents(new CraftingListener(heartManager, itemManager, this), this);
        getServer().getPluginManager().registerEvents(new InteractListener(heartManager, itemManager, this), this);
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public HeartManager getHeartManager() {
        return heartManager;
    }

    public ItemManager getItemManager() {
        return itemManager;
    }
}
