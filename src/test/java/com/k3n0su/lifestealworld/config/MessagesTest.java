package com.k3n0su.lifestealworld.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessagesTest {

    @Test
    void formatReplacesPlaceholders() {
        assertEquals("Alex has 12/20", Messages.format("{player} has {hearts}/{max}",
                "player", "Alex", "hearts", "12", "max", "20"));
        assertEquals("{unknown}", Messages.format("{unknown}", "player", "Alex"));
        assertEquals("a", Messages.format("a", "dangling"));
    }

    @Test
    void bundledMessagesContainEveryKey() throws IOException {
        YamlConfiguration messages = PluginSettingsTest.bundled("messages.yml");
        List<String> keys = List.of(
                "prefix", "general.players-only", "general.invalid-number", "general.usage",
                "hearts.current", "hearts.no-permission", "hearts.player-not-found",
                "heart-item.max-hearts", "heart-item.consumed", "item.name", "item.lore",
                "crafting.not-allowed", "death.victim-lost-heart", "death.victim-at-min",
                "death.killer-gained-heart", "death.killer-at-max", "death.killer-at-max-no-drop",
                "withdraw.invalid-amount", "withdraw.not-enough-hearts", "withdraw.would-go-below-minimum",
                "withdraw.success", "withdraw.inventory-full", "commands.help", "commands.admin-help",
                "leaderboard.title", "leaderboard.entry", "leaderboard.no-data",
                "admin.hearts-set", "admin.hearts-added", "admin.hearts-removed", "admin.hearts-given",
                "admin.plugin-reloaded", "admin.online", "admin.never", "admin.player-info");
        for (String key : keys) {
            assertTrue(messages.contains(key), "missing message " + key);
        }
    }

    @Test
    void bundledPluginDescriptionParses() throws IOException {
        YamlConfiguration plugin = PluginSettingsTest.bundled("plugin.yml");
        assertEquals("LifestealWorld", plugin.getString("name"));
        assertEquals("com.k3n0su.lifestealworld.LifestealWorld", plugin.getString("main"));
        for (String command : List.of("hearts", "lifestealworld")) {
            assertTrue(plugin.contains("commands." + command + ".permission"), command);
            assertTrue(plugin.contains("commands." + command + ".usage"), command);
        }
        for (String permission : List.of("hearts", "withdraw", "redeem", "craft", "admin")) {
            assertTrue(plugin.contains("permissions.lifestealworld." + permission + ".default"), permission);
        }
    }
}
