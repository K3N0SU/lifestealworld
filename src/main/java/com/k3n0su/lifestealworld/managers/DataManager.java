package com.k3n0su.lifestealworld.managers;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DataManager {
    private final JavaPlugin plugin;
    private final File dataFile;
    private YamlConfiguration data;
    private BukkitTask autosaveTask;
    private boolean isDirty = false;

    public DataManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "players.yml");
        loadData();
    }

    private void loadData() {
        if (!dataFile.exists()) {
            dataFile.getParentFile().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create players.yml: " + e.getMessage());
            }
        }
        this.data = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void startAutosave(long intervalSeconds) {
        autosaveTask = Bukkit.getScheduler().runTaskTimerAsynchronously(
                plugin,
                this::saveIfDirty,
                intervalSeconds * 20,
                intervalSeconds * 20
        );
    }

    public void stopAutosave() {
        if (autosaveTask != null) {
            autosaveTask.cancel();
        }
    }

    public int getHearts(UUID playerUuid) {
        String path = "players." + playerUuid + ".hearts";
        if (!data.contains(path)) {
            return 10;
        }
        return Math.max(5, Math.min(20, data.getInt(path)));
    }

    public void setHearts(UUID playerUuid, int hearts) {
        int clamped = Math.max(5, Math.min(20, hearts));
        String path = "players." + playerUuid + ".hearts";
        data.set(path, clamped);
        isDirty = true;
    }

    public void addHearts(UUID playerUuid, int amount) {
        int current = getHearts(playerUuid);
        setHearts(playerUuid, current + amount);
    }

    public void removeHearts(UUID playerUuid, int amount) {
        int current = getHearts(playerUuid);
        setHearts(playerUuid, current - amount);
    }

    public String getPlayerName(UUID playerUuid) {
        String path = "players." + playerUuid + ".name";
        return data.getString(path, "Unknown");
    }

    public void setPlayerName(UUID playerUuid, String name) {
        String path = "players." + playerUuid + ".name";
        data.set(path, name);
        isDirty = true;
    }

    public long getLastJoin(UUID playerUuid) {
        String path = "players." + playerUuid + ".last-join";
        return data.getLong(path, System.currentTimeMillis());
    }

    public void setLastJoin(UUID playerUuid) {
        String path = "players." + playerUuid + ".last-join";
        data.set(path, System.currentTimeMillis());
        isDirty = true;
    }

    public List<Map.Entry<UUID, Integer>> getTopPlayers(int limit) {
        List<Map.Entry<UUID, Integer>> top = new ArrayList<>();

        if (data.contains("players")) {
            for (String uuidStr : data.getConfigurationSection("players").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidStr);
                    int hearts = getHearts(uuid);
                    top.add(new AbstractMap.SimpleEntry<>(uuid, hearts));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        top.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return top.stream().limit(limit).toList();
    }

    public void saveIfDirty() {
        if (isDirty) {
            save();
        }
    }

    public void save() {
        try {
            data.save(dataFile);
            isDirty = false;
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save players.yml: " + e.getMessage());
        }
    }

    public void validateData() {
        if (!data.contains("players")) {
            plugin.getLogger().info("No existing player data found");
            return;
        }

        for (String uuidStr : data.getConfigurationSection("players").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                int hearts = getHearts(uuid);
                if (hearts < 5 || hearts > 20) {
                    plugin.getLogger().warning("Invalid heart count for " + uuid + ": " + hearts + ", resetting to 10");
                    setHearts(uuid, 10);
                }
            } catch (IllegalArgumentException ignored) {
            }
        }

        if (isDirty) {
            save();
        }
    }
}
