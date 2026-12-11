package com.circuitcore.recipe;

import com.circuitcore.item.Element;
import com.circuitcore.item.ItemKey;
import com.circuitcore.machine.MachineType;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the static recipe catalog for mistakes that would break the PCB chain.
 */
class RecipeRegistryTest {

    private final RecipeRegistry registry = new RecipeRegistry();

    @Test
    void recipeIdsAreUnique() {
        Set<String> ids = new HashSet<>();
        for (ProcessingRecipe recipe : registry.all()) {
            assertTrue(ids.add(recipe.id()), "Duplicate recipe id: " + recipe.id());
        }
    }

    @Test
    void everyRecipeTargetsARegisteredMachineWithFreeSlots() {
        Map<String, MachineType> types = MachineType.CATALOG.stream()
                .collect(Collectors.toMap(MachineType::id, Function.identity()));

        for (ProcessingRecipe recipe : registry.all()) {
            MachineType type = types.get(recipe.machine());
            assertTrue(type != null, "Unknown machine for recipe " + recipe.id());
            assertTrue(type.inputSlots() >= recipe.inputs().size(),
                    "Not enough input slots for " + recipe.id());
            assertTrue(type.outputSlots() >= 1,
                    "No output slot for " + recipe.id());
        }
    }

    @Test
    void everyOutputIsARealItem() {
        Set<ItemKey> catalog = new HashSet<>(ItemKey.CATALOG);
        for (ProcessingRecipe recipe : registry.all()) {
            assertTrue(catalog.contains(recipe.output()),
                    "Unknown output item for recipe " + recipe.id());
        }
    }

    @Test
    void coversTheWholeBasicBoardChain() {
        Set<ItemKey> outputs = registry.all().stream()
                .map(ProcessingRecipe::output)
                .collect(Collectors.toSet());

        assertTrue(outputs.contains(ItemKey.COPPER_PLATE));
        assertTrue(outputs.contains(ItemKey.COPPER_WIRE));
        assertTrue(outputs.contains(ItemKey.PLASTIC_PELLET));
        assertTrue(outputs.contains(ItemKey.FIBERGLASS_SHEET));
        assertTrue(outputs.contains(ItemKey.BLANK_PCB));
        assertTrue(outputs.contains(ItemKey.COPPER_CLAD_BOARD));
        assertTrue(outputs.contains(ItemKey.ETCHANT));
        assertTrue(outputs.contains(ItemKey.ETCHED_BOARD));
        assertTrue(outputs.contains(ItemKey.BASIC_CIRCUIT_BOARD));
    }

    @Test
    void everyCustomIngredientIsARealItem() {
        Set<ItemKey> catalog = new HashSet<>(ItemKey.CATALOG);
        for (ProcessingRecipe recipe : registry.all()) {
            for (Ingredient ingredient : recipe.inputs()) {
                if (ingredient.item() != null) {
                    assertTrue(catalog.contains(ingredient.item()),
                            "Unknown ingredient " + ingredient.item().id()
                                    + " for recipe " + recipe.id());
                }
            }
        }
    }

    @Test
    void coversTheComponentAndDeviceChain() {
        Set<ItemKey> outputs = registry.all().stream()
                .map(ProcessingRecipe::output)
                .collect(Collectors.toSet());

        assertTrue(outputs.contains(ItemKey.ADVANCED_CIRCUIT_BOARD));
        assertTrue(outputs.contains(ItemKey.MASTER_CIRCUIT_BOARD));
        assertTrue(outputs.contains(ItemKey.IC_CHIP));
        assertTrue(outputs.contains(ItemKey.CPU_MK3));
        assertTrue(outputs.contains(ItemKey.GPU_MK2));
        assertTrue(outputs.contains(ItemKey.RAM_64GB));
        assertTrue(outputs.contains(ItemKey.SSD_4TB));
        assertTrue(outputs.contains(ItemKey.MOTHERBOARD));
        assertTrue(outputs.contains(ItemKey.SERVER_MOTHERBOARD));
        assertTrue(outputs.contains(ItemKey.PSU_750W));
        assertTrue(outputs.contains(ItemKey.BATTERY_PACK));
        assertTrue(outputs.contains(ItemKey.DESKTOP_PC));
        assertTrue(outputs.contains(ItemKey.LAPTOP));
        assertTrue(outputs.contains(ItemKey.SMARTPHONE));
        assertTrue(outputs.contains(ItemKey.SERVER));
        assertTrue(outputs.contains(ItemKey.CONSOLE));
        assertTrue(outputs.contains(ItemKey.AI_CORE));

        assertFalse(registry.forMachine("assembler").isEmpty());
    }

    @Test
    void machinesWithoutRecipesReturnEmpty() {
        assertTrue(registry.forMachine("coal_generator").isEmpty());
        assertTrue(registry.forMachine("cable_copper").isEmpty());
        assertFalse(registry.forMachine("compressor").isEmpty());
    }

    @Test
    void durationsAndEnergyArePositive() {
        for (ProcessingRecipe recipe : registry.all()) {
            assertTrue(recipe.ticks() > 0, recipe.id());
            assertTrue(recipe.energy() >= 0.0, recipe.id());
            assertEquals(recipe.ticks() / 20.0, recipe.seconds(), 0.0001, recipe.id());
        }
    }

    @Test
    void chemistryChainProducesEveryElement() {
        Set<ItemKey> outputs = registry.forMachine("chemical_extractor").stream()
                .map(ProcessingRecipe::output)
                .collect(Collectors.toSet());

        for (Element element : Element.all()) {
            assertTrue(outputs.contains(element.key()),
                    "missing chemical recipe for " + element.id());
        }
    }

    @Test
    void chemistryChainStartsWithAirAndEndsInHighTierParts() {
        Set<ItemKey> compressorOutputs = registry.forMachine("compressor").stream()
                .map(ProcessingRecipe::output)
                .collect(Collectors.toSet());
        assertTrue(compressorOutputs.contains(ItemKey.AIR_CANISTER),
                "the compressor must make air canisters for the gas recipes");

        assertTrue(requires("cpu_mk3", "iridium"), "CPU Mk III must require iridium");
        assertTrue(requires("ai_core", "tungsten"), "AI Core must require tungsten");
        assertTrue(requires("ai_core", "iridium"), "AI Core must require iridium");
    }

    private boolean requires(String recipeId, String itemId) {
        ProcessingRecipe recipe = registry.byId(recipeId).orElse(null);
        if (recipe == null) {
            return false;
        }
        return recipe.inputs().stream()
                .anyMatch(ingredient -> ingredient.item() != null
                        && ingredient.item().id().equals(itemId));
    }
}
