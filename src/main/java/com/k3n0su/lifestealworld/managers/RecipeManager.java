package com.k3n0su.lifestealworld.managers;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.NamespacedKey;

public class RecipeManager {
    private final JavaPlugin plugin;
    private final ItemManager itemManager;

    public RecipeManager(JavaPlugin plugin, ItemManager itemManager) {
        this.plugin = plugin;
        this.itemManager = itemManager;
        registerRecipes();
    }

    private void registerRecipes() {
        registerHeartRecipe();
    }

    private void registerHeartRecipe() {
        ItemStack heartItem = itemManager.createHeartItem();
        NamespacedKey key = new NamespacedKey(plugin, "heart_recipe");

        ShapedRecipe recipe = new ShapedRecipe(key, heartItem);
        recipe.shape("OTO", "DGD", "OTO");
        recipe.setIngredient('O', Material.OMINOUS_TRIAL_KEY);
        recipe.setIngredient('T', Material.TOTEM_OF_UNDYING);
        recipe.setIngredient('D', Material.DIAMOND_BLOCK);
        recipe.setIngredient('G', Material.GHAST_TEAR);

        Bukkit.addRecipe(recipe);
        plugin.getLogger().info("Heart recipe registered");
    }
}
