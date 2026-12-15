package com.k3n0su.lifestealworld.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PluginSettingsTest {

    static YamlConfiguration bundled(String name) throws IOException {
        try (InputStream in = PluginSettingsTest.class.getClassLoader().getResourceAsStream(name)) {
            assertNotNull(in, name + " is missing");
            return YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
    }

    @Test
    void bundledConfigMatchesDefaults() throws IOException {
        List<String> warnings = new ArrayList<>();
        PluginSettings settings = PluginSettings.from(bundled("config.yml"), warnings::add);
        assertTrue(warnings.isEmpty(), warnings.toString());
        assertEquals(10, settings.rules().starting());
        assertEquals(5, settings.rules().minimum());
        assertEquals(20, settings.rules().maximum());
        assertTrue(settings.naturalDeathCostsHeart());
        assertTrue(settings.dropHeartAtMax());
        assertTrue(settings.craftingEnabled());
        assertEquals(10, settings.craftLimit());
        assertEquals(60, settings.autosaveSeconds());
    }

    @Test
    void emptyConfigFallsBackToDefaults() {
        List<String> warnings = new ArrayList<>();
        PluginSettings settings = PluginSettings.from(new YamlConfiguration(), warnings::add);
        assertTrue(warnings.isEmpty());
        assertEquals(10, settings.rules().starting());
        assertEquals(5, settings.rules().minimum());
        assertEquals(20, settings.rules().maximum());
    }

    @Test
    void invalidValuesAreCorrectedWithWarnings() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("hearts.minimum-hearts", 0);
        config.set("hearts.maximum-hearts", 9999);
        config.set("hearts.starting-hearts", -4);
        config.set("crafting.max-hearts-to-craft", 0);
        config.set("data.autosave-seconds", 1);
        List<String> warnings = new ArrayList<>();
        PluginSettings settings = PluginSettings.from(config, warnings::add);
        assertEquals(1, settings.rules().minimum());
        assertEquals(512, settings.rules().maximum());
        assertEquals(1, settings.rules().starting());
        assertEquals(1, settings.craftLimit());
        assertEquals(PluginSettings.MIN_AUTOSAVE_SECONDS, settings.autosaveSeconds());
        assertEquals(5, warnings.size());
    }

    @Test
    void maximumBelowMinimumIsRaised() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("hearts.minimum-hearts", 8);
        config.set("hearts.maximum-hearts", 6);
        config.set("hearts.starting-hearts", 8);
        PluginSettings settings = PluginSettings.from(config, message -> { });
        assertEquals(8, settings.rules().minimum());
        assertEquals(8, settings.rules().maximum());
        assertEquals(8, settings.rules().starting());
    }
}
