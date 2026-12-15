package com.k3n0su.lifestealworld.heart;

import com.k3n0su.lifestealworld.config.PluginSettings;
import com.k3n0su.lifestealworld.data.DataManager;
import com.k3n0su.lifestealworld.data.PlayerRecord;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;

public final class HeartService {

    private final DataManager data;
    private volatile PluginSettings settings;

    public HeartService(DataManager data, PluginSettings settings) {
        this.data = data;
        this.settings = settings;
    }

    public PluginSettings settings() {
        return settings;
    }

    public HeartRules rules() {
        return settings.rules();
    }

    public void reload(PluginSettings newSettings) {
        this.settings = newSettings;
        data.normalize(newSettings.rules());
        for (Player player : Bukkit.getOnlinePlayers()) {
            applyState(player);
        }
    }

    public PlayerRecord track(Player player) {
        PlayerRecord record = data.getOrCreate(player.getUniqueId(), player.getName(), rules().starting());
        long now = System.currentTimeMillis();
        PlayerRecord updated = data.update(player.getUniqueId(), current -> current.withName(player.getName()).withLastSeen(now));
        return updated != null ? updated : record;
    }

    public int hearts(UUID uuid) {
        return data.get(uuid).map(PlayerRecord::hearts).map(rules()::clamp).orElse(rules().starting());
    }

    public Optional<PlayerRecord> record(UUID uuid) {
        return data.get(uuid);
    }

    public OptionalInt setHearts(UUID uuid, int hearts) {
        int target = rules().clamp(hearts);
        PlayerRecord updated = data.update(uuid, record -> record.withHearts(target));
        if (updated == null) {
            return OptionalInt.empty();
        }
        applyIfOnline(uuid);
        return OptionalInt.of(updated.hearts());
    }

    public OptionalInt addHearts(UUID uuid, int delta) {
        HeartRules rules = rules();
        PlayerRecord updated = data.update(uuid, record -> record.withHearts(rules.add(rules.clamp(record.hearts()), delta)));
        if (updated == null) {
            return OptionalInt.empty();
        }
        applyIfOnline(uuid);
        return OptionalInt.of(updated.hearts());
    }

    public boolean withdraw(UUID uuid, int amount) {
        HeartRules rules = rules();
        boolean[] taken = {false};
        data.update(uuid, record -> {
            int current = rules.clamp(record.hearts());
            if (!rules.canWithdraw(current, amount)) {
                return record;
            }
            taken[0] = true;
            return record.withHearts(current - amount);
        });
        if (taken[0]) {
            applyIfOnline(uuid);
        }
        return taken[0];
    }

    public boolean redeemOne(UUID uuid) {
        HeartRules rules = rules();
        boolean[] gained = {false};
        data.update(uuid, record -> {
            int current = rules.clamp(record.hearts());
            if (!rules.canRedeem(current)) {
                return record;
            }
            gained[0] = true;
            return record.withHearts(current + 1);
        });
        if (gained[0]) {
            applyIfOnline(uuid);
        }
        return gained[0];
    }

    public DeathOutcome handleDeath(Player victim, Player killer) {
        PluginSettings current = settings;
        HeartRules rules = current.rules();
        track(victim);
        OptionalInt killerHearts = OptionalInt.empty();
        if (killer != null) {
            track(killer);
            killerHearts = OptionalInt.of(hearts(killer.getUniqueId()));
        }
        boolean costsHeart = killer != null || current.naturalDeathCostsHeart();
        DeathOutcome outcome = rules.resolveDeath(hearts(victim.getUniqueId()), killerHearts, costsHeart,
                current.dropHeartAtMax());
        if (outcome.victimLostHeart()) {
            data.update(victim.getUniqueId(), record -> record.withHearts(outcome.victimHearts()));
            applyState(victim);
        }
        if (killer != null && outcome.killerGainedHeart()) {
            data.update(killer.getUniqueId(), record -> record.withHearts(outcome.killerHearts()));
            applyState(killer);
        }
        return outcome;
    }

    public void applyState(Player player) {
        AttributeInstance attribute = player.getAttribute(Attribute.MAX_HEALTH);
        if (attribute == null) {
            return;
        }
        double maxHealth = rules().maxHealth(hearts(player.getUniqueId()));
        if (attribute.getBaseValue() != maxHealth) {
            attribute.setBaseValue(maxHealth);
        }
        double effectiveMax = attribute.getValue();
        if (!player.isDead() && player.getHealth() > effectiveMax) {
            player.setHealth(effectiveMax);
        }
    }

    public void applyAfterRespawn(Player player) {
        if (!player.isOnline() || player.isDead()) {
            return;
        }
        applyState(player);
        AttributeInstance attribute = player.getAttribute(Attribute.MAX_HEALTH);
        if (attribute != null) {
            player.setHealth(attribute.getValue());
        }
    }

    private void applyIfOnline(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null && player.isOnline()) {
            applyState(player);
        }
    }
}
