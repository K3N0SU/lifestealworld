package com.k3n0su.lifestealworld.item;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.Plugin;

public final class HeartRecipe {

    private final NamespacedKey key;
    private final HeartItems items;

    public HeartRecipe(Plugin plugin, HeartItems items) {
        this.key = new NamespacedKey(plugin, "heart_recipe");
        this.items = items;
    }

    public NamespacedKey key() {
        return key;
    }

    public boolean matches(Recipe recipe) {
        return recipe instanceof ShapedRecipe shaped && shaped.getKey().equals(key);
    }

    public void register() {
        Bukkit.removeRecipe(key, false);
        ShapedRecipe recipe = new ShapedRecipe(key, items.create(1));
        recipe.shape("OTO", "DGD", "OTO");
        recipe.setIngredient('O', Material.OMINOUS_TRIAL_KEY);
        recipe.setIngredient('T', Material.TOTEM_OF_UNDYING);
        recipe.setIngredient('D', Material.DIAMOND_BLOCK);
        recipe.setIngredient('G', Material.GHAST_TEAR);
        Bukkit.addRecipe(recipe, true);
    }

    public void unregister() {
        Bukkit.removeRecipe(key, true);
    }
}
