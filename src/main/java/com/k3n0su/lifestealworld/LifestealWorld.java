package com.k3n0su.lifestealworld;

import com.k3n0su.lifestealworld.command.AdminCommand;
import com.k3n0su.lifestealworld.command.HeartsCommand;
import com.k3n0su.lifestealworld.config.Messages;
import com.k3n0su.lifestealworld.config.PluginSettings;
import com.k3n0su.lifestealworld.data.DataManager;
import com.k3n0su.lifestealworld.data.PlayerDataStore;
import com.k3n0su.lifestealworld.heart.HeartService;
import com.k3n0su.lifestealworld.item.HeartItems;
import com.k3n0su.lifestealworld.item.HeartRecipe;
import com.k3n0su.lifestealworld.listener.HeartItemListener;
import com.k3n0su.lifestealworld.listener.PlayerConnectionListener;
import com.k3n0su.lifestealworld.listener.PlayerDeathListener;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class LifestealWorld extends JavaPlugin {

    private Messages messages;
    private DataManager data;
    private HeartService hearts;
    private HeartRecipe recipe;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        PluginSettings settings = loadSettings();

        messages = new Messages(this);
        messages.load();

        data = new DataManager(this, new PlayerDataStore(getDataFolder().toPath().resolve("players.yml")));
        data.load(settings.rules());
        data.saveIfDirty();

        hearts = new HeartService(data, settings);
        HeartItems items = new HeartItems(this, messages);
        recipe = new HeartRecipe(this, items);
        recipe.register();

        PluginManager plugins = getServer().getPluginManager();
        plugins.registerEvents(new PlayerConnectionListener(this, hearts, data), this);
        plugins.registerEvents(new PlayerDeathListener(hearts, items, messages), this);
        plugins.registerEvents(new HeartItemListener(hearts, items, recipe, messages), this);

        register("hearts", new HeartsCommand(hearts, data, items, messages));
        register("lifestealworld", new AdminCommand(hearts, data, items, messages, this::reload));

        for (Player player : getServer().getOnlinePlayers()) {
            hearts.track(player);
            hearts.applyState(player);
        }
        data.startAutosave(settings.autosaveSeconds());
    }

    @Override
    public void onDisable() {
        if (recipe != null) {
            recipe.unregister();
        }
        if (data != null) {
            data.stopAutosave();
            if (hearts != null) {
                for (Player player : getServer().getOnlinePlayers()) {
                    hearts.track(player);
                }
            }
            data.save();
        }
    }

    public void reload() {
        reloadConfig();
        PluginSettings settings = loadSettings();
        messages.load();
        hearts.reload(settings);
        data.startAutosave(settings.autosaveSeconds());
        data.saveAsync();
    }

    private PluginSettings loadSettings() {
        return PluginSettings.from(getConfig(), message -> getLogger().warning(message));
    }

    private void register(String name, TabExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            throw new IllegalStateException("Command " + name + " is missing from plugin.yml");
        }
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }
}
