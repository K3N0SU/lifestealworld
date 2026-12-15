package com.k3n0su.lifestealworld.managers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.NamespacedKey;

public class ItemManager {
    private final JavaPlugin plugin;
    private final NamespacedKey heartKey;
    private final NamespacedKey craftedHeartKey;
    private static final int CUSTOM_MODEL_DATA = 1;

    public ItemManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.heartKey = new NamespacedKey(plugin, "heart_item");
        this.craftedHeartKey = new NamespacedKey(plugin, "crafted_heart");
    }

    public ItemStack createHeartItem() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.displayName(Component.text("Heart", NamedTextColor.RED));
            meta.setCustomModelData(CUSTOM_MODEL_DATA);

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(heartKey, PersistentDataType.BYTE, (byte) 1);

            item.setItemMeta(meta);
        }

        return item;
    }

    public ItemStack createCraftedHeartItem() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.displayName(Component.text("Crafted Heart", NamedTextColor.GOLD));
            meta.setCustomModelData(CUSTOM_MODEL_DATA);

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(craftedHeartKey, PersistentDataType.BYTE, (byte) 1);

            item.setItemMeta(meta);
        }

        return item;
    }

    public boolean isHeartItem(ItemStack item) {
        if (item == null || item.getType() != Material.NETHER_STAR) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        return pdc.has(heartKey, PersistentDataType.BYTE);
    }

    public boolean isCraftedHeartItem(ItemStack item) {
        if (item == null || item.getType() != Material.NETHER_STAR) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        return pdc.has(craftedHeartKey, PersistentDataType.BYTE);
    }

    public boolean isCustomHeartItem(ItemStack item) {
        return isHeartItem(item) || isCraftedHeartItem(item);
    }
}
