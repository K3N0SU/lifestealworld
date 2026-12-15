package com.k3n0su.lifestealworld.data;

import com.k3n0su.lifestealworld.heart.HeartRules;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.UnaryOperator;
import java.util.logging.Level;

public final class DataManager {

    private final Plugin plugin;
    private final PlayerDataStore store;
    private final Map<UUID, PlayerRecord> records = new ConcurrentHashMap<>();
    private final AtomicBoolean dirty = new AtomicBoolean(false);
    private final Object writeLock = new Object();
    private BukkitTask autosaveTask;

    public DataManager(Plugin plugin, PlayerDataStore store) {
        this.plugin = plugin;
        this.store = store;
    }

    public void load(HeartRules rules) {
        records.clear();
        try {
            records.putAll(store.load(rules.starting()));
        } catch (IOException e) {
            Path broken = store.file().resolveSibling(store.file().getFileName() + ".broken-" + System.currentTimeMillis());
            plugin.getLogger().log(Level.SEVERE, "Could not read " + store.file().getFileName()
                    + ", keeping a copy at " + broken.getFileName(), e);
            try {
                Files.copy(store.file(), broken, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException copyError) {
                plugin.getLogger().log(Level.SEVERE, "Could not back up the unreadable players file", copyError);
            }
        }
        normalize(rules);
    }

    public void normalize(HeartRules rules) {
        for (Map.Entry<UUID, PlayerRecord> entry : records.entrySet()) {
            int hearts = entry.getValue().hearts();
            int clamped = rules.clamp(hearts);
            if (clamped != hearts) {
                plugin.getLogger().warning("Hearts for " + entry.getKey() + " were " + hearts + ", clamped to " + clamped);
                update(entry.getKey(), record -> record.withHearts(clamped));
            }
        }
    }

    public Optional<PlayerRecord> get(UUID uuid) {
        return Optional.ofNullable(records.get(uuid));
    }

    public PlayerRecord getOrCreate(UUID uuid, String name, int startingHearts) {
        PlayerRecord existing = records.get(uuid);
        if (existing != null) {
            return existing;
        }
        PlayerRecord created = new PlayerRecord(name, startingHearts, System.currentTimeMillis());
        records.put(uuid, created);
        dirty.set(true);
        return created;
    }

    public PlayerRecord update(UUID uuid, UnaryOperator<PlayerRecord> change) {
        PlayerRecord updated = records.computeIfPresent(uuid, (key, record) -> change.apply(record));
        if (updated != null) {
            dirty.set(true);
        }
        return updated;
    }

    public Optional<UUID> findByName(String name) {
        for (Map.Entry<UUID, PlayerRecord> entry : records.entrySet()) {
            if (entry.getValue().name().equalsIgnoreCase(name)) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }

    public List<String> knownNames() {
        List<String> names = new ArrayList<>();
        for (PlayerRecord record : records.values()) {
            names.add(record.name());
        }
        return names;
    }

    public List<Map.Entry<UUID, PlayerRecord>> top(int limit) {
        return records.entrySet().stream()
                .sorted(Comparator.<Map.Entry<UUID, PlayerRecord>>comparingInt(entry -> entry.getValue().hearts())
                        .reversed()
                        .thenComparing(entry -> entry.getValue().name(), String.CASE_INSENSITIVE_ORDER))
                .limit(limit)
                .map(entry -> Map.entry(entry.getKey(), entry.getValue()))
                .toList();
    }

    public void startAutosave(int intervalSeconds) {
        stopAutosave();
        long ticks = intervalSeconds * 20L;
        autosaveTask = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::saveIfDirty, ticks, ticks);
    }

    public void stopAutosave() {
        if (autosaveTask != null) {
            autosaveTask.cancel();
            autosaveTask = null;
        }
    }

    public void saveAsync() {
        if (!plugin.isEnabled()) {
            saveIfDirty();
            return;
        }
        Bukkit.getScheduler().runTaskAsynchronously(plugin, this::saveIfDirty);
    }

    public void saveIfDirty() {
        if (dirty.get()) {
            save();
        }
    }

    public boolean save() {
        synchronized (writeLock) {
            dirty.set(false);
            Map<UUID, PlayerRecord> snapshot = new HashMap<>(records);
            try {
                store.write(snapshot);
                return true;
            } catch (IOException e) {
                dirty.set(true);
                plugin.getLogger().log(Level.SEVERE, "Could not save player data", e);
                return false;
            }
        }
    }
}
