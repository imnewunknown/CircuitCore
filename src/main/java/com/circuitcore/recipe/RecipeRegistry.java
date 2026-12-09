package com.circuitcore.recipe;

import com.circuitcore.item.ItemKey;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Every machine processing recipe of the PCB production chain.
 *
 * <p>The catalog is static so it can be validated in unit tests without a running server.
 * Recipes are indexed by the machine type that runs them.</p>
 */
public final class RecipeRegistry {

    private static final List<ProcessingRecipe> RECIPES = List.of(
            // Compressor: raw metals and PCB lamination.
            recipe("copper_plate", "compressor",
                    List.of(Ingredient.vanilla(Material.COPPER_INGOT, 1)),
                    ItemKey.COPPER_PLATE, 1, 10.0, 40),
            recipe("gold_foil", "compressor",
                    List.of(Ingredient.vanilla(Material.GOLD_INGOT, 1)),
                    ItemKey.GOLD_FOIL, 2, 20.0, 60),
            recipe("copper_clad_board", "compressor",
                    List.of(Ingredient.of(ItemKey.BLANK_PCB, 1),
                            Ingredient.of(ItemKey.COPPER_PLATE, 2)),
                    ItemKey.COPPER_CLAD_BOARD, 1, 40.0, 100),

            // Wire Drawer: plates into wire.
            recipe("copper_wire", "wire_drawer",
                    List.of(Ingredient.of(ItemKey.COPPER_PLATE, 1)),
                    ItemKey.COPPER_WIRE, 4, 5.0, 20),

            // Smelter: refined raw materials.
            recipe("silicon_from_sand", "smelter",
                    List.of(Ingredient.vanilla(Material.SAND, 2),
                            Ingredient.vanilla(Material.COAL, 1)),
                    ItemKey.SILICON_CHUNK, 1, 15.0, 60),
            recipe("silicon_from_quartz", "smelter",
                    List.of(Ingredient.vanilla(Material.QUARTZ, 1),
                            Ingredient.vanilla(Material.COAL, 1)),
                    ItemKey.SILICON_CHUNK, 1, 15.0, 60),
            recipe("plastic_pellet", "smelter",
                    List.of(Ingredient.vanilla(Material.COAL, 2)),
                    ItemKey.PLASTIC_PELLET, 1, 10.0, 40),
            recipe("lithium_crystal", "smelter",
                    List.of(Ingredient.vanilla(Material.AMETHYST_SHARD, 1),
                            Ingredient.vanilla(Material.REDSTONE, 1)),
                    ItemKey.LITHIUM_CRYSTAL, 1, 30.0, 60),

            // 3D Printer: fiberglass and bare boards.
            recipe("fiberglass_sheet", "printer_3d",
                    List.of(Ingredient.vanilla(Material.SAND, 2),
                            Ingredient.of(ItemKey.PLASTIC_PELLET, 1)),
                    ItemKey.FIBERGLASS_SHEET, 1, 25.0, 80),
            recipe("blank_pcb", "printer_3d",
                    List.of(Ingredient.of(ItemKey.FIBERGLASS_SHEET, 2),
                            Ingredient.of(ItemKey.PLASTIC_PELLET, 1)),
                    ItemKey.BLANK_PCB, 1, 40.0, 100),

            // Solder Station: etchant and the basic circuit board.
            recipe("etchant", "solder_station",
                    List.of(Ingredient.waterBottle(1),
                            Ingredient.vanilla(Material.REDSTONE, 1)),
                    ItemKey.ETCHANT, 1, 5.0, 40),
            recipe("basic_circuit_board", "solder_station",
                    List.of(Ingredient.of(ItemKey.ETCHED_BOARD, 1),
                            Ingredient.of(ItemKey.COPPER_WIRE, 4),
                            Ingredient.vanilla(Material.REDSTONE, 1)),
                    ItemKey.BASIC_CIRCUIT_BOARD, 1, 30.0, 80),

            // PCB Etcher: the actual etch step.
            recipe("etched_board", "pcb_etcher",
                    List.of(Ingredient.of(ItemKey.COPPER_CLAD_BOARD, 1),
                            Ingredient.of(ItemKey.ETCHANT, 1)),
                    ItemKey.ETCHED_BOARD, 1, 50.0, 100)
    );

    private final Map<String, ProcessingRecipe> byId = new LinkedHashMap<>();
    private final Map<String, List<ProcessingRecipe>> byMachine = new LinkedHashMap<>();

    public RecipeRegistry() {
        for (ProcessingRecipe recipe : RECIPES) {
            ProcessingRecipe previous = byId.putIfAbsent(recipe.id(), recipe);
            if (previous != null) {
                throw new IllegalStateException("Duplicate recipe id: " + recipe.id());
            }
            byMachine.computeIfAbsent(recipe.machine(), key -> new ArrayList<>()).add(recipe);
        }
    }

    /**
     * @return every recipe, in catalog order
     */
    public @NotNull List<ProcessingRecipe> all() {
        return RECIPES;
    }

    /**
     * @return recipes that the given machine type can run, possibly empty
     */
    public @NotNull List<ProcessingRecipe> forMachine(@NotNull String machineId) {
        return List.copyOf(byMachine.getOrDefault(machineId.toLowerCase(Locale.ROOT), List.of()));
    }

    /**
     * @return the recipe registered under {@code id}, if any
     */
    public @NotNull Optional<ProcessingRecipe> byId(@NotNull String id) {
        return Optional.ofNullable(byId.get(id.toLowerCase(Locale.ROOT)));
    }

    private static @NotNull ProcessingRecipe recipe(String id, String machine,
                                                    List<Ingredient> inputs, ItemKey output,
                                                    int outputAmount, double energy, int ticks) {
        return new ProcessingRecipe(id, machine, inputs, output, outputAmount, energy, ticks);
    }
}
