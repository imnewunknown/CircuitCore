package com.circuitcore.recipe;

import org.jetbrains.annotations.NotNull;

/**
 * A workbench recipe that matched a concrete 3x3 grid.
 *
 * @param recipe the matched recipe
 * @param slots  grid indices (0-8) that hold one ingredient each; every craft consumes
 *               exactly one item from each of these slots
 */
public record WorkbenchMatch(@NotNull WorkbenchRecipe recipe, int @NotNull [] slots) {
}
