package com.circuitcore.core;

import com.circuitcore.CircuitCore;
import com.circuitcore.item.ItemKey;
import com.circuitcore.item.ItemRegistry;
import com.circuitcore.recipe.CraftingMatcher;
import com.circuitcore.recipe.WorkbenchMatch;
import com.circuitcore.recipe.WorkbenchRecipe;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Catalog of Circuit Workbench recipes.
 *
 * <p>These recipes are deliberately <strong>not</strong> registered with the server. They are
 * matched by {@link CraftingMatcher} inside the Circuit Workbench GUI, so CircuitCore items
 * never show up in the vanilla recipe book or on a normal crafting table.</p>
 */
public final class CraftingService {

    private final CircuitCore plugin;
    private final ItemRegistry items;
    private final List<WorkbenchRecipe> recipes = new ArrayList<>();
    private final NamespacedKey vanillaWorkbenchKey;

    public CraftingService(@NotNull CircuitCore plugin, @NotNull ItemRegistry items) {
        this.plugin = plugin;
        this.items = items;
        this.vanillaWorkbenchKey = new NamespacedKey(plugin, "workbench");
    }

    /**
     * Rebuilds the recipe catalog. Called once on enable and after a reload that changes items.
     */
    public void register() {
        recipes.clear();

        // Bootstrap: hand-drawn wire from ingots (four times worse than the Wire Drawer).
        shapeless("copper_wire_manual", result("copper_wire", 1),
                vanilla(Material.COPPER_INGOT, 1), vanilla(Material.COPPER_INGOT, 1));

        // The workbench is also a vanilla crafting-table recipe so new players can bootstrap.
        shaped("workbench", result("workbench", 1), List.of(
                "ICI",
                "CTC",
                "ICI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'C', vanilla(Material.COPPER_INGOT, 1),
                'T', vanilla(Material.CRAFTING_TABLE, 1)));

        registerGear();
        registerTechItems();
        registerResourceRecipes();

        shaped("compressor", result("compressor", 1), List.of(
                "IPI",
                "WRW",
                "IPI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', vanilla(Material.PISTON, 1),
                'W', custom("copper_wire"),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("smelter", result("smelter", 1), List.of(
                "IPI",
                "WFW",
                "IPI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', vanilla(Material.PISTON, 1),
                'W', custom("copper_wire"),
                'F', vanilla(Material.BLAST_FURNACE, 1)));

        shaped("wire_drawer", result("wire_drawer", 1), List.of(
                "IPI",
                "WRW",
                "IPI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', custom("copper_plate"),
                'W', custom("copper_wire"),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("pcb_etcher", result("pcb_etcher", 1), List.of(
                "IPI",
                "WCW",
                "IPI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', custom("copper_plate"),
                'W', custom("copper_wire"),
                'C', vanilla(Material.CAULDRON, 1)));

        shaped("solder_station", result("solder_station", 1), List.of(
                "IPI",
                "WSW",
                "IRI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', custom("copper_plate"),
                'W', custom("copper_wire"),
                'S', vanilla(Material.SMITHING_TABLE, 1),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("printer_3d", result("printer_3d", 1), List.of(
                "IPI",
                "WLW",
                "IPI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', custom("copper_plate"),
                'W', custom("copper_wire"),
                'L', vanilla(Material.LOOM, 1)));

        shaped("assembler", result("assembler", 1), List.of(
                "IPI",
                "AMG",
                "IPI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', vanilla(Material.PISTON, 1),
                'A', custom("advanced_circuit_board"),
                'M', custom("motor"),
                'G', custom("gold_foil")));

        shaped("charger", result("charger", 1), List.of(
                "IPI",
                "WLR",
                "IBI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', custom("copper_plate"),
                'W', custom("copper_wire"),
                'L', custom("li_cell"),
                'R', vanilla(Material.REDSTONE_BLOCK, 1),
                'B', custom("basic_circuit_board")));

        shaped("chemical_extractor", result("chemical_extractor", 1), List.of(
                "IPI",
                "BCB",
                "IPI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', custom("copper_plate"),
                'B', custom("basic_circuit_board"),
                'C', vanilla(Material.BREWING_STAND, 1)));

        shaped("reactor", result("reactor", 1), List.of(
                "UWU",
                "ACA",
                "UWU"), Map.of(
                'U', custom("uranium"),
                'W', custom("tungsten"),
                'A', custom("advanced_circuit_board"),
                'C', custom("chassis")));

        // -----------------------------------------------------------------
        // Energy machines: every one is craftable, so nothing requires /cc give.
        // -----------------------------------------------------------------

        shaped("research_table", result("research_table", 1), List.of(
                "BQB",
                "ICI",
                "IRI"), Map.of(
                'B', vanilla(Material.BOOK, 1),
                'Q', vanilla(Material.QUARTZ, 1),
                'I', vanilla(Material.IRON_INGOT, 1),
                'C', vanilla(Material.COPPER_INGOT, 1),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shapeless("hand_crank", result("hand_crank", 1),
                vanilla(Material.LEVER, 1),
                vanilla(Material.IRON_INGOT, 1),
                custom("copper_wire"));

        shaped("coal_generator", result("coal_generator", 1), List.of(
                "IPI",
                "WFW",
                "IRI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', vanilla(Material.PISTON, 1),
                'W', custom("copper_wire"),
                'F', vanilla(Material.FURNACE, 1),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("solar_mk1", result("solar_mk1", 1), List.of(
                "GGG",
                "PWP",
                "IRI"), Map.of(
                'G', vanilla(Material.GLASS, 1),
                'P', custom("copper_plate"),
                'W', custom("copper_wire"),
                'I', vanilla(Material.IRON_INGOT, 1),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("solar_mk2", result("solar_mk2", 1), List.of(
                "GPG",
                "PSP",
                "IAI"), Map.of(
                'G', vanilla(Material.GLASS, 1),
                'P', custom("copper_plate"),
                'S', custom("solar_mk1"),
                'I', vanilla(Material.IRON_INGOT, 1),
                'A', custom("advanced_circuit_board")));

        shaped("solar_mk3", result("solar_mk3", 1), List.of(
                "GPG",
                "PSP",
                "AMA"), Map.of(
                'G', vanilla(Material.GLASS, 1),
                'P', custom("gold_foil"),
                'S', custom("solar_mk2"),
                'A', custom("advanced_circuit_board"),
                'M', custom("silicon_chunk")));

        shaped("wind_turbine", result("wind_turbine", 1), List.of(
                "IWI",
                "WMW",
                "ABA"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'W', custom("copper_wire"),
                'M', custom("motor"),
                'A', custom("advanced_circuit_board"),
                'B', vanilla(Material.REDSTONE_BLOCK, 1)));

        shapeless("cable_copper", result("cable_copper", 4),
                custom("copper_wire"), custom("copper_wire"),
                vanilla(Material.REDSTONE, 1));
        shapeless("cable_iron", result("cable_iron", 4),
                custom("cable_copper"), custom("cable_copper"),
                custom("cable_copper"), custom("cable_copper"),
                vanilla(Material.IRON_INGOT, 1));
        shapeless("cable_gold", result("cable_gold", 4),
                custom("cable_iron"), custom("cable_iron"),
                custom("cable_iron"), custom("cable_iron"),
                vanilla(Material.GOLD_INGOT, 1));
        shapeless("cable_diamond", result("cable_diamond", 4),
                custom("cable_gold"), custom("cable_gold"),
                custom("cable_gold"), custom("cable_gold"),
                vanilla(Material.DIAMOND, 1));

        shaped("battery_bank", result("battery_bank", 1), List.of(
                "IWI",
                "LCL",
                "IRI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'W', custom("copper_wire"),
                'L', custom("li_cell"),
                'C', custom("basic_circuit_board"),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("battery_bank_large", result("battery_bank_large", 1), List.of(
                "GAG",
                "BBB",
                "GLG"), Map.of(
                'G', custom("gold_foil"),
                'A', custom("advanced_circuit_board"),
                'B', custom("battery_bank"),
                'L', custom("li_cell")));

        plugin.getLogger().info("Registered " + recipes.size()
                + " Circuit Workbench recipe(s).");
    }

    /**
     * Removes the in-memory catalog and the vanilla bootstrap recipe.
     */
    public void unregister() {
        recipes.clear();
        Bukkit.removeRecipe(vanillaWorkbenchKey);
    }

    /**
     * Registers the Circuit Workbench in the vanilla crafting table so players can restart
     * progression even without a workbench item.
     */
    public void registerVanillaRecipes() {
        if (Bukkit.getRecipe(vanillaWorkbenchKey) != null) {
            return;
        }
        ShapedRecipe recipe = new ShapedRecipe(vanillaWorkbenchKey,
                items.create(ItemKey.WORKBENCH, 1));
        recipe.shape("ICI", "CTC", "ICI");
        recipe.setIngredient('I', Material.IRON_INGOT);
        recipe.setIngredient('C', Material.COPPER_INGOT);
        recipe.setIngredient('T', Material.CRAFTING_TABLE);
        Bukkit.addRecipe(recipe);
        plugin.getLogger().info("Registered vanilla Circuit Workbench recipe.");
    }

    /**
     * @return every workbench recipe, in catalog order
     */
    public @NotNull List<WorkbenchRecipe> recipes() {
        return List.copyOf(recipes);
    }

    /**
     * @return the first recipe that produces the given item id, if any
     */
    public @NotNull Optional<WorkbenchRecipe> forResult(@NotNull String itemId) {
        String id = itemId.toLowerCase(java.util.Locale.ROOT);
        for (WorkbenchRecipe recipe : recipes) {
            if (id.equals(items.idOf(recipe.result()))) {
                return Optional.of(recipe);
            }
        }
        return Optional.empty();
    }

    /**
     * Matches a 3x3 grid against the catalog.
     */
    public @NotNull Optional<WorkbenchMatch> findMatch(@NotNull ItemStack[] grid) {
        return CraftingMatcher.find(recipes, grid);
    }

    /**
     * Builds the three gear tiers from tier metals: 9 pieces each, all in the workbench.
     */
    private void registerGear() {
        String[][] tiers = {
                {"copper", "copper_plate"},
                {"titanium", "titanium"},
                {"iridium", "iridium"}
        };
        for (String[] tier : tiers) {
            String prefix = tier[0];
            ItemStack metal = custom(tier[1]);
            ItemStack handle = prefix.equals("iridium")
                    ? custom("tungsten") : vanilla(Material.STICK, 1);
            Map<Character, ItemStack> parts = Map.of('M', metal, 'H', handle);

            shaped(prefix + "_sword", result(prefix + "_sword", 1),
                    List.of("M", "M", "H"), parts);
            shaped(prefix + "_pickaxe", result(prefix + "_pickaxe", 1),
                    List.of("MMM", " H ", " H "), parts);
            shaped(prefix + "_axe", result(prefix + "_axe", 1),
                    List.of("MM ", "MH ", " H "), parts);
            shaped(prefix + "_shovel", result(prefix + "_shovel", 1),
                    List.of(" M ", " H ", " H "), parts);
            shaped(prefix + "_hoe", result(prefix + "_hoe", 1),
                    List.of("MM ", " H ", " H "), parts);
            shaped(prefix + "_helmet", result(prefix + "_helmet", 1),
                    List.of("MMM", "M M"), parts);
            shaped(prefix + "_chestplate", result(prefix + "_chestplate", 1),
                    List.of("M M", "MMM", "MMM"), parts);
            shaped(prefix + "_leggings", result(prefix + "_leggings", 1),
                    List.of("MMM", "M M", "M M"), parts);
            shaped(prefix + "_boots", result(prefix + "_boots", 1),
                    List.of("M M", "M M"), parts);
        }
    }

    /**
     * Technology gear and the two automatic resource machines.
     */
    private void registerTechItems() {
        shaped("python_sword", result("python_sword", 1), List.of(
                " C ",
                " I ",
                " H "), Map.of(
                'C', custom("master_circuit_board"),
                'I', custom("iridium"),
                'H', custom("tungsten")));

        shaped("quarry", result("quarry", 1), List.of(
                "IPI",
                "MDM",
                "ICI"), Map.of(
                'I', vanilla(Material.IRON_BLOCK, 1),
                'P', vanilla(Material.PISTON, 1),
                'M', custom("motor"),
                'D', vanilla(Material.DIAMOND_PICKAXE, 1),
                'C', custom("advanced_circuit_board")));

        shaped("auto_farm", result("auto_farm", 1), List.of(
                "IDI",
                "MWM",
                "ICI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'D', vanilla(Material.DIAMOND_HOE, 1),
                'M', custom("motor"),
                'W', vanilla(Material.WHEAT, 1),
                'C', custom("advanced_circuit_board")));
    }

    /**
     * Renewable vanilla resources: the loop turns cobblestone into gravel, sand, stone,
     * netherrack and finally nether quartz with redstone as the catalyst.
     */
    private void registerResourceRecipes() {
        shapeless("resource_stone", new ItemStack(Material.STONE, 2),
                vanilla(Material.COBBLESTONE, 1), vanilla(Material.COBBLESTONE, 1),
                vanilla(Material.COAL, 1));
        shapeless("resource_gravel", new ItemStack(Material.GRAVEL, 2),
                vanilla(Material.COBBLESTONE, 1), vanilla(Material.COBBLESTONE, 1));
        shapeless("resource_sand", new ItemStack(Material.SAND, 2),
                vanilla(Material.GRAVEL, 1), vanilla(Material.GRAVEL, 1));
        shapeless("resource_netherrack", new ItemStack(Material.NETHERRACK, 2),
                vanilla(Material.COBBLESTONE, 1), vanilla(Material.COBBLESTONE, 1),
                vanilla(Material.REDSTONE, 1));
        shapeless("resource_quartz", new ItemStack(Material.QUARTZ, 2),
                vanilla(Material.NETHERRACK, 1), vanilla(Material.NETHERRACK, 1),
                vanilla(Material.REDSTONE, 1));
    }

    private void shaped(String id, ItemStack result, List<String> shape,
                        Map<Character, ItemStack> ingredients) {
        recipes.add(WorkbenchRecipe.shaped(id, result, shape, new LinkedHashMap<>(ingredients)));
    }

    private void shapeless(String id, ItemStack result, ItemStack... ingredients) {
        recipes.add(WorkbenchRecipe.shapeless(id, result, List.of(ingredients)));
    }

    private @NotNull ItemStack result(String id, int amount) {
        ItemStack stack = items.create(id, amount);
        if (stack == null) {
            throw new IllegalStateException("Crafting result is not a registered item: " + id);
        }
        return stack;
    }

    private @NotNull ItemStack custom(String id) {
        ItemStack stack = items.create(id, 1);
        if (stack == null) {
            throw new IllegalStateException("Crafting ingredient is not a registered item: " + id);
        }
        return stack;
    }

    private static @NotNull ItemStack vanilla(@NotNull Material material, int amount) {
        return new ItemStack(material, amount);
    }
}
