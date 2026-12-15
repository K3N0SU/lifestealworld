package com.k3n0su.lifestealworld.item;

import com.k3n0su.lifestealworld.config.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public final class HeartItems {

    public static final Material MATERIAL = Material.NETHER_STAR;
    public static final float CUSTOM_MODEL_DATA = 1.0f;

    private final NamespacedKey key;
    private final Messages messages;

    public HeartItems(Plugin plugin, Messages messages) {
        this.key = new NamespacedKey(plugin, "heart_item");
        this.messages = messages;
    }

    public ItemStack create(int amount) {
        ItemStack item = new ItemStack(MATERIAL, Math.max(1, Math.min(amount, MATERIAL.getMaxStackSize())));
        item.editMeta(meta -> {
            meta.displayName(plain(messages.component("item.name")));
            List<Component> lore = new ArrayList<>();
            for (String line : messages.lines("item.lore")) {
                lore.add(plain(messages.deserialize(line)));
            }
            meta.lore(lore);
            CustomModelDataComponent modelData = meta.getCustomModelDataComponent();
            modelData.setFloats(List.of(CUSTOM_MODEL_DATA));
            meta.setCustomModelDataComponent(modelData);
            meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        });
        return item;
    }

    public List<ItemStack> createStacks(int amount) {
        List<ItemStack> stacks = new ArrayList<>();
        int remaining = amount;
        int stackSize = MATERIAL.getMaxStackSize();
        while (remaining > 0) {
            int size = Math.min(stackSize, remaining);
            stacks.add(create(size));
            remaining -= size;
        }
        return stacks;
    }

    public boolean isHeart(ItemStack item) {
        if (item == null || item.getType() != MATERIAL || item.isEmpty()) {
            return false;
        }
        return item.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    private static Component plain(Component component) {
        return component.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }
}
