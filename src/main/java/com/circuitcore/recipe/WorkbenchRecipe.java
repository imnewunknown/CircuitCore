package com.circuitcore.recipe;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One CircuitCore workbench recipe.
 *
 * <p>Unlike a vanilla {@code ShapedRecipe}, these recipes are never registered with the
 * server. They are matched by {@link CraftingMatcher} inside the Circuit Workbench GUI,
 * which keeps custom items out of the vanilla recipe book and the vanilla crafting table.</p>
 *
 * <p>Ingredient stacks are compared with {@link ItemStack#isSimilar(ItemStack)}, so custom
 * items match their full persistent data, while vanilla materials match by type.</p>
 */
public record WorkbenchRecipe(
        @NotNull String id,
        @NotNull ItemStack result,
        boolean shapeless,
        @NotNull List<String> shape,
        @NotNull Map<Character, ItemStack> ingredients,
        @NotNull List<ItemStack> shapelessIngredients
) {

    public WorkbenchRecipe {
        result = result.clone();

        List<String> shapeCopy = List.copyOf(shape);
        Map<Character, ItemStack> ingredientCopy = new LinkedHashMap<>();
        for (Map.Entry<Character, ItemStack> entry : ingredients.entrySet()) {
            ingredientCopy.put(entry.getKey(), entry.getValue().clone());
        }
        List<ItemStack> shapelessCopy = shapelessIngredients.stream()
                .map(ItemStack::clone)
                .toList();

        shape = shapeCopy;
        ingredients = Map.copyOf(ingredientCopy);
        shapelessIngredients = List.copyOf(shapelessCopy);
    }

    /**
     * Creates a shaped recipe, for example {@code ["IPI", "W.W", "IPI"]}.
     */
    public static @NotNull WorkbenchRecipe shaped(@NotNull String id, @NotNull ItemStack result,
                                                  @NotNull List<String> shape,
                                                  @NotNull Map<Character, ItemStack> ingredients) {
        return new WorkbenchRecipe(id, result, false, shape, ingredients, List.of());
    }

    /**
     * Creates a shapeless recipe. The order of the ingredients does not matter.
     */
    public static @NotNull WorkbenchRecipe shapeless(@NotNull String id, @NotNull ItemStack result,
                                                     @NotNull List<ItemStack> ingredients) {
        return new WorkbenchRecipe(id, result, true, List.of(), Map.of(), ingredients);
    }

}
