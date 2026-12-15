package com.k3n0su.lifestealworld.config;

import com.k3n0su.lifestealworld.heart.HeartRules;
import org.bukkit.configuration.ConfigurationSection;

import java.util.function.Consumer;

public record PluginSettings(HeartRules rules, boolean naturalDeathCostsHeart, boolean dropHeartAtMax,
                             boolean craftingEnabled, int craftLimit, int autosaveSeconds) {

    public static final int MIN_AUTOSAVE_SECONDS = 10;

    public static PluginSettings from(ConfigurationSection config, Consumer<String> warn) {
        int minimum = config.getInt("hearts.minimum-hearts", 5);
        if (minimum < 1) {
            warn.accept("hearts.minimum-hearts must be at least 1, using 1");
            minimum = 1;
        }
        if (minimum > HeartRules.ABSOLUTE_MAXIMUM) {
            warn.accept("hearts.minimum-hearts is above " + HeartRules.ABSOLUTE_MAXIMUM + ", using " + HeartRules.ABSOLUTE_MAXIMUM);
            minimum = HeartRules.ABSOLUTE_MAXIMUM;
        }

        int maximum = config.getInt("hearts.maximum-hearts", 20);
        if (maximum > HeartRules.ABSOLUTE_MAXIMUM) {
            warn.accept("hearts.maximum-hearts is above " + HeartRules.ABSOLUTE_MAXIMUM + ", using " + HeartRules.ABSOLUTE_MAXIMUM);
            maximum = HeartRules.ABSOLUTE_MAXIMUM;
        }
        if (maximum < minimum) {
            warn.accept("hearts.maximum-hearts is below hearts.minimum-hearts, using " + minimum);
            maximum = minimum;
        }

        int starting = config.getInt("hearts.starting-hearts", 10);
        if (starting < minimum || starting > maximum) {
            int clamped = Math.max(minimum, Math.min(maximum, starting));
            warn.accept("hearts.starting-hearts is outside the minimum/maximum range, using " + clamped);
            starting = clamped;
        }

        int craftLimit = config.getInt("crafting.max-hearts-to-craft", 10);
        if (craftLimit < 1) {
            warn.accept("crafting.max-hearts-to-craft must be at least 1, using 1");
            craftLimit = 1;
        }

        int autosave = config.getInt("data.autosave-seconds", 60);
        if (autosave < MIN_AUTOSAVE_SECONDS) {
            warn.accept("data.autosave-seconds must be at least " + MIN_AUTOSAVE_SECONDS + ", using " + MIN_AUTOSAVE_SECONDS);
            autosave = MIN_AUTOSAVE_SECONDS;
        }

        return new PluginSettings(
                new HeartRules(starting, minimum, maximum),
                config.getBoolean("death.natural-death-costs-heart", true),
                config.getBoolean("death.drop-heart-at-max", true),
                config.getBoolean("crafting.enabled", true),
                craftLimit,
                autosave
        );
    }
}
