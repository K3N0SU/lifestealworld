package com.k3n0su.lifestealworld.managers;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.attribute.Attribute;

import java.util.UUID;

public class HeartManager {
    private final DataManager dataManager;
    private static final int MINIMUM_HEARTS = 5;
    private static final int MAXIMUM_HEARTS = 20;
    private static final double HEALTH_PER_HEART = 2.0;

    public HeartManager(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public int getHearts(UUID playerUuid) {
        return dataManager.getHearts(playerUuid);
    }

    public int getHearts(Player player) {
        return getHearts(player.getUniqueId());
    }

    public void setHearts(UUID playerUuid, int hearts) {
        int clamped = Math.max(MINIMUM_HEARTS, Math.min(MAXIMUM_HEARTS, hearts));
        dataManager.setHearts(playerUuid, clamped);
        applyHeartAttribute(playerUuid, clamped);
    }

    public void setHearts(Player player, int hearts) {
        setHearts(player.getUniqueId(), hearts);
    }

    public void addHearts(UUID playerUuid, int amount) {
        int current = getHearts(playerUuid);
        setHearts(playerUuid, current + amount);
    }

    public void addHearts(Player player, int amount) {
        addHearts(player.getUniqueId(), amount);
    }

    public void removeHearts(UUID playerUuid, int amount) {
        int current = getHearts(playerUuid);
        setHearts(playerUuid, current - amount);
    }

    public void removeHearts(Player player, int amount) {
        removeHearts(player.getUniqueId(), amount);
    }

    public boolean canGainHearts(UUID playerUuid) {
        return getHearts(playerUuid) < MAXIMUM_HEARTS;
    }

    public boolean canLoseHearts(UUID playerUuid) {
        return getHearts(playerUuid) > MINIMUM_HEARTS;
    }

    public void applyHeartAttribute(UUID playerUuid, int hearts) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player != null && player.isOnline()) {
            double maxHealth = hearts * HEALTH_PER_HEART;
            player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(maxHealth);
            if (player.getHealth() > maxHealth) {
                player.setHealth(maxHealth);
            }
        }
    }

    public void applyHeartAttributeIfOnline(UUID playerUuid) {
        int hearts = getHearts(playerUuid);
        applyHeartAttribute(playerUuid, hearts);
    }

    public int getMaximumHearts() {
        return MAXIMUM_HEARTS;
    }

    public int getMinimumHearts() {
        return MINIMUM_HEARTS;
    }
}
