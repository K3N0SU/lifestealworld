package com.k3n0su.lifestealworld.listener;

import com.k3n0su.lifestealworld.config.Messages;
import com.k3n0su.lifestealworld.heart.DeathOutcome;
import com.k3n0su.lifestealworld.heart.HeartService;
import com.k3n0su.lifestealworld.item.HeartItems;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class PlayerDeathListener implements Listener {

    private final HeartService hearts;
    private final HeartItems items;
    private final Messages messages;

    public PlayerDeathListener(HeartService hearts, HeartItems items, Messages messages) {
        this.hearts = hearts;
        this.items = items;
        this.messages = messages;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer != null && killer.getUniqueId().equals(victim.getUniqueId())) {
            killer = null;
        }

        DeathOutcome outcome = hearts.handleDeath(victim, killer);

        if (outcome.victimLostHeart()) {
            messages.send(victim, "death.victim-lost-heart", "hearts", String.valueOf(outcome.victimHearts()));
        } else if (killer != null || hearts.settings().naturalDeathCostsHeart()) {
            messages.send(victim, "death.victim-at-min", "min", String.valueOf(hearts.rules().minimum()));
        }

        if (killer == null || !outcome.victimLostHeart()) {
            return;
        }
        if (outcome.killerGainedHeart()) {
            messages.send(killer, "death.killer-gained-heart", "hearts", String.valueOf(outcome.killerHearts()),
                    "victim", victim.getName());
        } else if (outcome.dropHeartItem()) {
            killer.getWorld().dropItemNaturally(killer.getLocation(), items.create(1));
            messages.send(killer, "death.killer-at-max", "victim", victim.getName());
        } else {
            messages.send(killer, "death.killer-at-max-no-drop", "victim", victim.getName());
        }
    }
}
