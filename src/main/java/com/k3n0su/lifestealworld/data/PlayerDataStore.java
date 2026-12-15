package com.k3n0su.lifestealworld.data;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public final class PlayerDataStore {

    private final Path file;

    public PlayerDataStore(Path file) {
        this.file = file;
    }

    public Path file() {
        return file;
    }

    public Map<UUID, PlayerRecord> load(int defaultHearts) throws IOException {
        Map<UUID, PlayerRecord> result = new HashMap<>();
        if (!Files.exists(file)) {
            return result;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.loadFromString(Files.readString(file, StandardCharsets.UTF_8));
        } catch (InvalidConfigurationException e) {
            throw new IOException("players file is not valid YAML: " + e.getMessage(), e);
        }
        ConfigurationSection players = yaml.getConfigurationSection("players");
        if (players == null) {
            return result;
        }
        for (String key : players.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                continue;
            }
            ConfigurationSection section = players.getConfigurationSection(key);
            if (section == null) {
                continue;
            }
            result.put(uuid, new PlayerRecord(
                    section.getString("name", "Unknown"),
                    section.getInt("hearts", defaultHearts),
                    section.getLong("last-seen", 0L)
            ));
        }
        return result;
    }

    public static String serialize(Map<UUID, PlayerRecord> records) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.createSection("players");
        for (Map.Entry<UUID, PlayerRecord> entry : new TreeMap<>(records).entrySet()) {
            String base = "players." + entry.getKey() + ".";
            PlayerRecord record = entry.getValue();
            yaml.set(base + "name", record.name());
            yaml.set(base + "hearts", record.hearts());
            yaml.set(base + "last-seen", record.lastSeen());
        }
        return yaml.saveToString();
    }

    public void write(Map<UUID, PlayerRecord> records) throws IOException {
        String content = serialize(records);
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(temp, content, StandardCharsets.UTF_8);
        try {
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
