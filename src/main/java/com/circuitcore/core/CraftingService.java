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
     * Technology gear, per-resource finders, cargo and the tiered resource generators.
     */
    private void registerTechItems() {
        ItemStack master = custom("master_circuit_board");
        ItemStack advanced = custom("advanced_circuit_board");
        ItemStack basic = custom("basic_circuit_board");
        ItemStack iridium = custom("iridium");
        ItemStack titanium = custom("titanium");
        ItemStack copperPlate = custom("copper_plate");
        ItemStack tungsten = custom("tungsten");
        ItemStack stick = vanilla(Material.STICK, 1);

        // Developer-themed weapons and tools.
        techSword("python_sword", master, iridium, tungsten);
        techSword("java_blade", master, titanium, tungsten);
        techSword("csharp_saber", advanced, titanium, stick);
        techAxe("cpp_cleaver", master, iridium, tungsten);
        techAxe("assembly_axe", advanced, titanium, stick);
        shaped("rust_pickaxe", result("rust_pickaxe", 1), List.of("BMM", " H ", " H "),
                Map.of('B', advanced, 'M', titanium, 'H', stick));
        shaped("javascript_shovel", result("javascript_shovel", 1), List.of(" B ", " M ", " H "),
                Map.of('B', advanced, 'M', titanium, 'H', stick));
        shaped("kotlin_hoe", result("kotlin_hoe", 1), List.of("BM ", " H ", " H "),
                Map.of('B', basic, 'M', copperPlate, 'H', stick));

        // Developer-themed armour sets.
        techArmourSet("cyber", master, iridium, true);
        techArmourSet("servo", advanced, titanium, false);

        // Machine Upgrade: applied to a placed machine with a right-click or the machine panel.
        shaped("machine_upgrade", result("machine_upgrade", 1), List.of(
                "ABA",
                "CMC",
                "ABA"), Map.of(
                'A', copperPlate,
                'B', advanced,
                'C', vanilla(Material.REDSTONE_BLOCK, 1),
                'M', custom("motor")));

        // One Basic and one Advanced finder per resource.
        finderBasic("stone_finder_basic", Material.STONE, Material.IRON_PICKAXE, basic);
        finderBasic("coal_finder_basic", Material.COAL_BLOCK, Material.IRON_PICKAXE, basic);
        finderBasic("copper_finder_basic", Material.RAW_COPPER_BLOCK, Material.IRON_PICKAXE, basic);
        finderBasic("iron_finder_basic", Material.IRON_BLOCK, Material.IRON_PICKAXE, basic);
        finderBasic("quartz_finder_basic", Material.QUARTZ_BLOCK, Material.DIAMOND_PICKAXE, advanced);
        finderBasic("redstone_finder_basic", Material.REDSTONE_BLOCK, Material.DIAMOND_PICKAXE, advanced);
        finderBasic("lapis_finder_basic", Material.LAPIS_BLOCK, Material.DIAMOND_PICKAXE, advanced);
        finderBasic("gold_finder_basic", Material.RAW_GOLD_BLOCK, Material.DIAMOND_PICKAXE, advanced);
        finderBasic("diamond_finder_basic", Material.DIAMOND_BLOCK, Material.DIAMOND_PICKAXE, advanced);
        finderBasic("emerald_finder_basic", Material.EMERALD_BLOCK, Material.DIAMOND_PICKAXE, advanced);

        finderAdvanced("stone_finder_advanced", Material.STONE, basic);
        finderAdvanced("coal_finder_advanced", Material.COAL_BLOCK, basic);
        finderAdvanced("copper_finder_advanced", Material.RAW_COPPER_BLOCK, advanced);
        finderAdvanced("iron_finder_advanced", Material.IRON_BLOCK, advanced);
        finderAdvanced("quartz_finder_advanced", Material.QUARTZ_BLOCK, advanced);
        finderAdvanced("redstone_finder_advanced", Material.REDSTONE_BLOCK, advanced);
        finderAdvanced("lapis_finder_advanced", Material.LAPIS_BLOCK, advanced);
        finderAdvanced("gold_finder_advanced", Material.RAW_GOLD_BLOCK, advanced);
        finderAdvanced("diamond_finder_advanced", Material.DIAMOND_BLOCK, master);
        finderAdvanced("emerald_finder_advanced", Material.EMERALD_BLOCK, master);

        // Cargo Hub collects finished output from every machine on its cable network.
        shaped("cargo_hub", result("cargo_hub", 1), List.of(
                "ICI",
                "MHM",
                "ICI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'C', advanced,
                'M', custom("motor"),
                'H', vanilla(Material.HOPPER, 1)));

        // Smart Storage: filtered warehouse that cargo hubs can fill directly.
        shaped("smart_storage", result("smart_storage", 1), List.of(
                "ICI",
                "MBM",
                "ICI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'C', advanced,
                'M', custom("motor"),
                'B', vanilla(Material.BARREL, 1)));

        // Portable energy chain: battery, monitor, charger and wireless links.
        shaped("portable_battery", result("portable_battery", 1), List.of(
                " A ",
                "LBL",
                " A "), Map.of(
                'A', advanced,
                'L', custom("lithium_crystal"),
                'B', custom("battery_pack")));

        shaped("energy_monitor", result("energy_monitor", 1), List.of(
                " A ",
                "GRG",
                " C "), Map.of(
                'A', advanced,
                'G', vanilla(Material.GLASS_PANE, 1),
                'R', vanilla(Material.REDSTONE, 1),
                'C', copperPlate));

        shaped("portable_charger", result("portable_charger", 1), List.of(
                " A ",
                "CMC",
                " L "), Map.of(
                'A', advanced,
                'C', custom("copper_wire"),
                'M', custom("motor"),
                'L', custom("lithium_crystal")));

        shaped("auto_harvester", result("auto_harvester", 1), List.of(
                "IMI",
                "CHC",
                "IMI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'M', custom("motor"),
                'C', advanced,
                'H', vanilla(Material.HOPPER, 1)));

        shaped("crusher", result("crusher", 1), List.of(
                "IPI",
                "MCM",
                "IRI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'P', vanilla(Material.PISTON, 1),
                'M', custom("motor"),
                'C', advanced,
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("electric_furnace", result("electric_furnace", 1), List.of(
                "ICI",
                "MFM",
                "IRI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'C', custom("copper_wire"),
                'M', custom("motor"),
                'F', vanilla(Material.BLAST_FURNACE, 1),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("waste_recycler", result("waste_recycler", 1), List.of(
                " A ",
                "MHM",
                " R "), Map.of(
                'A', advanced,
                'M', custom("copper_wire"),
                'H', vanilla(Material.HOPPER, 1),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("fluid_tank", result("fluid_tank", 1), List.of(
                "IGI",
                "GBG",
                "IGI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'G', vanilla(Material.GLASS, 1),
                'B', vanilla(Material.BUCKET, 1)));

        shaped("resource_scanner", result("resource_scanner", 1), List.of(
                "SCS",
                "CAC",
                " R "), Map.of(
                'S', custom("motion_sensor"),
                'C', custom("copper_wire"),
                'A', advanced,
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("machine_controller", result("machine_controller", 1), List.of(
                "ICI",
                "CAC",
                "IRI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'C', custom("copper_wire"),
                'A', advanced,
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("security_card", result("security_card", 1), List.of(
                " A ",
                "CKC",
                " A "), Map.of(
                'A', advanced,
                'C', custom("copper_wire"),
                'K', vanilla(Material.TRIPWIRE_HOOK, 1)));

        shaped("industrial_backpack", result("industrial_backpack", 1), List.of(
                "LAL",
                "CBC",
                "LLL"), Map.of(
                'L', vanilla(Material.LEATHER, 1),
                'A', advanced,
                'C', custom("copper_wire"),
                'B', vanilla(Material.CHEST, 1)));

        shapeless("planned_block", result("planned_block", 1),
                vanilla(Material.GLASS, 4), vanilla(Material.IRON_INGOT, 1),
                vanilla(Material.REDSTONE, 4));

        shapeless("flying_carpet", result("flying_carpet", 1),
                vanilla(Material.WHITE_WOOL, 4), vanilla(Material.PHANTOM_MEMBRANE, 1),
                advanced);

        shaped("mob_generator", result("mob_generator", 1), List.of(
                " A ",
                "CMC",
                " R "), Map.of(
                'A', master,
                'C', custom("copper_wire"),
                'M', custom("motor"),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("crypto_miner", result("crypto_miner", 1), List.of(
                " A ",
                "CMC",
                " R "), Map.of(
                'A', master,
                'C', custom("gold_foil"),
                'M', custom("motor"),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("coin_converter", result("coin_converter", 1), List.of(
                " A ",
                "CHC",
                " R "), Map.of(
                'A', advanced,
                'C', custom("copper_wire"),
                'H', vanilla(Material.HOPPER, 1),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("signal_sender", result("signal_sender", 1), List.of(
                " A ",
                "CMC",
                " R "), Map.of(
                'A', advanced,
                'C', custom("copper_wire"),
                'M', custom("motor"),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shaped("signal_receiver", result("signal_receiver", 1), List.of(
                " A ",
                "CEC",
                " R "), Map.of(
                'A', advanced,
                'C', custom("copper_wire"),
                'E', vanilla(Material.ENDER_PEARL, 1),
                'R', vanilla(Material.REDSTONE_BLOCK, 1)));

        shapeless("signal_panel", result("signal_panel", 1),
                advanced, custom("gold_foil"), vanilla(Material.PAPER, 1));

        shaped("robot_dock", result("robot_dock", 1), List.of(
                "MCM",
                "ABA",
                "MCM"), Map.of(
                'M', custom("motor"),
                'C', custom("copper_wire"),
                'A', advanced,
                'B', custom("chassis")));

        shapeless("robot_module_farming", result("robot_module_farming", 1),
                custom("motor"), advanced, vanilla(Material.IRON_HOE, 1),
                vanilla(Material.WHEAT_SEEDS, 4));
        shapeless("robot_module_woodcutting", result("robot_module_woodcutting", 1),
                custom("motor"), advanced, vanilla(Material.IRON_AXE, 1),
                vanilla(Material.OAK_LOG, 4));
        shapeless("robot_module_mining", result("robot_module_mining", 1),
                custom("motor"), advanced, vanilla(Material.IRON_PICKAXE, 1),
                vanilla(Material.REDSTONE_BLOCK, 1));
        shapeless("robot_module_sorting", result("robot_module_sorting", 1),
                custom("motor"), advanced, vanilla(Material.HOPPER, 1),
                vanilla(Material.CHEST, 2));

        shaped("wireless_transmitter", result("wireless_transmitter", 1), List.of(
                " A ",
                "CWC",
                " M "), Map.of(
                'A', advanced,
                'C', custom("copper_wire"),
                'W', custom("wifi_module"),
                'M', master));

        shaped("wireless_receiver", result("wireless_receiver", 1), List.of(
                " A ",
                "CEC",
                " L "), Map.of(
                'A', advanced,
                'C', custom("copper_wire"),
                'E', vanilla(Material.ENDER_PEARL, 1),
                'L', custom("lithium_crystal")));

        // All three generator tiers produce every resource; higher tiers are faster and rarer.
        generator("resource_generator_mk1", vanilla(Material.IRON_INGOT, 1), basic);
        generator("resource_generator_mk2", vanilla(Material.GOLD_INGOT, 1), advanced);
        generator("resource_generator_mk3", iridium, master);
    }

    private void techSword(String id, ItemStack board, ItemStack metal, ItemStack handle) {
        shaped(id, result(id, 1), List.of(" B ", " M ", " H "), Map.of(
                'B', board, 'M', metal, 'H', handle));
    }

    private void techAxe(String id, ItemStack board, ItemStack metal, ItemStack handle) {
        shaped(id, result(id, 1), List.of("BM ", "MH ", " H "), Map.of(
                'B', board, 'M', metal, 'H', handle));
    }

    private void techArmourSet(String prefix, ItemStack board, ItemStack metal, boolean netherite) {
        Material base = netherite ? Material.NETHERITE_INGOT : Material.DIAMOND;
        shaped(prefix + "_helmet", result(prefix + "_helmet", 1),
                List.of("MMM", "M M", " B "), Map.of('M', metal, 'B', board));
        shaped(prefix + "_chestplate", result(prefix + "_chestplate", 1),
                List.of("M M", "MBM", "MMM"), Map.of('M', metal, 'B', board));
        shaped(prefix + "_leggings", result(prefix + "_leggings", 1),
                List.of("MMM", "M M", "M M"), Map.of('M', metal));
        shaped(prefix + "_boots", result(prefix + "_boots", 1),
                List.of("   ", "M M", "B B"), Map.of('M', vanilla(base, 1), 'B', board));
    }

    private void finderBasic(String id, Material frame, Material pickaxe, ItemStack board) {
        shaped(id, result(id, 1), List.of(
                "IFI",
                "MPM",
                "ICI"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'F', vanilla(frame, 1),
                'M', custom("motor"),
                'P', vanilla(pickaxe, 1),
                'C', board));
    }

    private void finderAdvanced(String id, Material frame, ItemStack board) {
        shaped(id, result(id, 1), List.of(
                "IFI",
                "MPM",
                "RCR"), Map.of(
                'I', vanilla(Material.IRON_INGOT, 1),
                'F', vanilla(frame, 1),
                'M', custom("motor"),
                'P', vanilla(Material.NETHERITE_PICKAXE, 1),
                'R', vanilla(Material.REDSTONE_BLOCK, 1),
                'C', board));
    }

    private void generator(String id, ItemStack metal, ItemStack board) {
        shaped(id, result(id, 1), List.of(
                "IMI",
                "RCR",
                "IMI"), Map.of(
                'I', metal,
                'M', custom("motor"),
                'R', vanilla(Material.REDSTONE_BLOCK, 1),
                'C', board));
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
        shapeless("scrap_iron_nugget", new ItemStack(Material.IRON_NUGGET, 1),
                custom("scrap"), custom("scrap"), custom("scrap"),
                custom("scrap"), custom("scrap"), custom("scrap"),
                custom("scrap"), custom("scrap"), custom("scrap"));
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
