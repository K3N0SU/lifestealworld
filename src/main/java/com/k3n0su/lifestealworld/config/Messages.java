package com.k3n0su.lifestealworld.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class Messages {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacyAmpersand();

    private final JavaPlugin plugin;
    private volatile YamlConfiguration messages = new YamlConfiguration();

    public Messages(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        YamlConfiguration loaded = YamlConfiguration.loadConfiguration(file);
        try (InputStream in = plugin.getResource("messages.yml")) {
            if (in != null) {
                try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    loaded.setDefaults(YamlConfiguration.loadConfiguration(reader));
                }
            }
        } catch (IOException e) {
            plugin.getLogger().warning("Could not read bundled messages.yml: " + e.getMessage());
        }
        messages = loaded;
    }

    public static String format(String template, String... placeholders) {
        String text = template;
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            text = text.replace("{" + placeholders[i] + "}", placeholders[i + 1]);
        }
        return text;
    }

    public String raw(String key, String... placeholders) {
        return format(messages.getString(key, key), placeholders);
    }

    public List<String> lines(String key) {
        YamlConfiguration current = messages;
        if (current.isList(key)) {
            return current.getStringList(key);
        }
        String single = current.getString(key);
        return single == null ? List.of() : List.of(single);
    }

    public Component deserialize(String text) {
        return SERIALIZER.deserialize(text);
    }

    public Component component(String key, String... placeholders) {
        return deserialize(raw(key, placeholders));
    }

    public void send(CommandSender sender, String key, String... placeholders) {
        sender.sendMessage(deserialize(messages.getString("prefix", "") + raw(key, placeholders)));
    }

    public void sendPlain(CommandSender sender, String key, String... placeholders) {
        sender.sendMessage(component(key, placeholders));
    }
}
