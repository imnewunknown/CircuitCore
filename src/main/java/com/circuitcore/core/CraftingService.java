package com.circuitcore.core;

import com.circuitcore.CircuitCore;
import com.circuitcore.item.ItemRegistry;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registers the crafting-table recipes that bootstrap the technology tree.
 *
 * <p>Machine recipes intentionally avoid circuit boards so the very first Compressor and
 * Wire Drawer can be built from iron, redstone and hand-drawn wire. The Wire Drawer then
 * makes wire four times cheaper than the manual shapeless recipe.</p>
 */
public final class CraftingService {

    private final CircuitCore plugin;
    private final ItemRegistry items;
    private final List<NamespacedKey> keys = new ArrayList<>();

    public CraftingService(@NotNull CircuitCore plugin, @NotNull ItemRegistry items) {
        this.plugin = plugin;
        this.items = items;
    }

    /**
     * Adds every recipe. Called once on enable.
     */
    public void register() {
        unregister();

        // Bootstrap: hand-drawn wire from ingots (four times worse than the Wire Drawer).
        shapeless("copper_wire_manual", result("copper_wire", 1),
                choice(Material.COPPER_INGOT), choice(Material.COPPER_INGOT));

        shaped("compressor", result("compressor", 1), List.of(
                "IPI",
                "W.W",
                "IPI"), Map.of(
                'I', choice(Material.IRON_INGOT),
                'P', choice(Material.PISTON),
                'W', custom("copper_wire")));

        shaped("smelter", result("smelter", 1), List.of(
                "IWI",
                "WFW",
                "IWI"), Map.of(
                'I', choice(Material.IRON_INGOT),
                'W', custom("copper_wire"),
                'F', choice(Material.BLAST_FURNACE)));

        shaped("wire_drawer", result("wire_drawer", 1), List.of(
                "IWI",
                ".R.",
                "IWI"), Map.of(
                'I', choice(Material.IRON_INGOT),
                'W', custom("copper_wire"),
                'R', choice(Material.REDSTONE)));

        shaped("pcb_etcher", result("pcb_etcher", 1), List.of(
                "IWI",
                "ICI",
                "IWI"), Map.of(
                'I', choice(Material.IRON_INGOT),
                'W', custom("copper_wire"),
                'C', choice(Material.CAULDRON)));

        shaped("solder_station", result("solder_station", 1), List.of(
                "IWI",
                "ISI",
                "IRI"), Map.of(
                'I', choice(Material.IRON_INGOT),
                'W', custom("copper_wire"),
                'S', choice(Material.SMITHING_TABLE),
                'R', choice(Material.REDSTONE)));

        shaped("printer_3d", result("printer_3d", 1), List.of(
                "IPI",
                "ILI",
                "IPI"), Map.of(
                'I', choice(Material.IRON_INGOT),
                'P', choice(Material.PISTON),
                'L', choice(Material.LOOM)));

        shaped("assembler", result("assembler", 1), List.of(
                "IPI",
                "PMA",
                "IPI"), Map.of(
                'I', choice(Material.IRON_INGOT),
                'P', choice(Material.PISTON),
                'M', custom("motor"),
                'A', custom("advanced_circuit_board")));

        shaped("charger", result("charger", 1), List.of(
                "IWI",
                "WLW",
                "IBI"), Map.of(
                'I', choice(Material.IRON_INGOT),
                'W', custom("copper_wire"),
                'L', custom("li_cell"),
                'B', custom("basic_circuit_board")));

        plugin.getLogger().info("Registered " + keys.size() + " crafting recipe(s).");
    }

    /**
     * Removes every recipe registered by this service.
     */
    public void unregister() {
        for (NamespacedKey key : keys) {
            Bukkit.removeRecipe(key);
        }
        keys.clear();
    }

    private void shaped(String id, ItemStack result, List<String> shape,
                        Map<Character, RecipeChoice> ingredients) {
        NamespacedKey key = new NamespacedKey(plugin, id);
        ShapedRecipe recipe = new ShapedRecipe(key, result);
        recipe.shape(shape.toArray(String[]::new));
        for (Map.Entry<Character, RecipeChoice> entry : new LinkedHashMap<>(ingredients).entrySet()) {
            recipe.setIngredient(entry.getKey(), entry.getValue());
        }
        Bukkit.addRecipe(recipe);
        keys.add(key);
    }

    private void shapeless(String id, ItemStack result, RecipeChoice... ingredients) {
        NamespacedKey key = new NamespacedKey(plugin, id);
        ShapelessRecipe recipe = new ShapelessRecipe(key, result);
        for (RecipeChoice ingredient : ingredients) {
            recipe.addIngredient(ingredient);
        }
        Bukkit.addRecipe(recipe);
        keys.add(key);
    }

    private @NotNull ItemStack result(String id, int amount) {
        ItemStack stack = items.create(id, amount);
        if (stack == null) {
            throw new IllegalStateException("Crafting result is not a registered item: " + id);
        }
        return stack;
    }

    private static @NotNull RecipeChoice choice(Material material) {
        return new RecipeChoice.MaterialChoice(material);
    }

    private @NotNull RecipeChoice custom(String id) {
        ItemStack stack = items.create(id, 1);
        if (stack == null) {
            throw new IllegalStateException("Crafting ingredient is not a registered item: " + id);
        }
        return new RecipeChoice.ExactChoice(stack);
    }
}
