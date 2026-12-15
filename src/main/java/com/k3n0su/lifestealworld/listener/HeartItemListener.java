package com.k3n0su.lifestealworld.listener;

import com.k3n0su.lifestealworld.config.Messages;
import com.k3n0su.lifestealworld.config.PluginSettings;
import com.k3n0su.lifestealworld.heart.HeartService;
import com.k3n0su.lifestealworld.item.HeartItems;
import com.k3n0su.lifestealworld.item.HeartRecipe;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.Recipe;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class HeartItemListener implements Listener {

    public static final String REDEEM_PERMISSION = "lifestealworld.redeem";
    public static final String CRAFT_PERMISSION = "lifestealworld.craft";

    private final HeartService hearts;
    private final HeartItems items;
    private final HeartRecipe recipe;
    private final Messages messages;
    private final Map<UUID, Integer> lastRedeemTick = new HashMap<>();

    public HeartItemListener(HeartService hearts, HeartItems items, HeartRecipe recipe, Messages messages) {
        this.hearts = hearts;
        this.items = items;
        this.recipe = recipe;
        this.messages = messages;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        PlayerInventory inventory = player.getInventory();
        ItemStack held = inventory.getItemInMainHand();
        if (!items.isHeart(held)) {
            return;
        }
        event.setCancelled(true);

        int tick = Bukkit.getCurrentTick();
        Integer last = lastRedeemTick.put(player.getUniqueId(), tick);
        if (last != null && last == tick) {
            return;
        }
        if (!player.hasPermission(REDEEM_PERMISSION)) {
            messages.send(player, "hearts.no-permission");
            return;
        }
        hearts.track(player);
        if (!hearts.redeemOne(player.getUniqueId())) {
            messages.send(player, "heart-item.max-hearts", "max", String.valueOf(hearts.rules().maximum()));
            return;
        }
        if (held.getAmount() <= 1) {
            inventory.setItemInMainHand(null);
        } else {
            held.setAmount(held.getAmount() - 1);
            inventory.setItemInMainHand(held);
        }
        messages.send(player, "heart-item.consumed", "hearts", String.valueOf(hearts.hearts(player.getUniqueId())));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastRedeemTick.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        Recipe current = event.getRecipe();
        if (current != null && recipe.matches(current)) {
            if (event.getViewers().isEmpty() || !mayCraft(event.getViewers().getFirst())) {
                event.getInventory().setResult(null);
            }
            return;
        }
        if (containsHeart(event.getInventory().getMatrix())) {
            event.getInventory().setResult(null);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (recipe.matches(event.getRecipe())) {
            if (!mayCraft(event.getWhoClicked())) {
                event.setCancelled(true);
                if (event.getWhoClicked() instanceof Player player) {
                    messages.send(player, "crafting.not-allowed",
                            "limit", String.valueOf(hearts.settings().craftLimit()));
                }
            }
            return;
        }
        if (containsHeart(event.getInventory().getMatrix())) {
            event.setCancelled(true);
        }
    }

    private boolean containsHeart(ItemStack[] matrix) {
        for (ItemStack ingredient : matrix) {
            if (items.isHeart(ingredient)) {
                return true;
            }
        }
        return false;
    }

    private boolean mayCraft(HumanEntity crafter) {
        PluginSettings settings = hearts.settings();
        if (!settings.craftingEnabled() || !crafter.hasPermission(CRAFT_PERMISSION)) {
            return false;
        }
        return hearts.hearts(crafter.getUniqueId()) < settings.craftLimit();
    }
}
