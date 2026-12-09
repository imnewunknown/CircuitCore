package com.circuitcore.recipe;

import com.circuitcore.item.ItemKey;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * One machine processing recipe: inputs in, one custom item out.
 *
 * @param id           stable id, also stored on the machine while the job runs
 * @param machine      machine type id that can run this recipe
 * @param inputs       required ingredients, each satisfying a whole input slot
 * @param output       produced CircuitCore item
 * @param outputAmount produced amount
 * @param energy       total CE cost of one craft
 * @param ticks        duration in game ticks ({@code 20} = one second)
 */
public record ProcessingRecipe(
        @NotNull String id,
        @NotNull String machine,
        @NotNull List<Ingredient> inputs,
        @NotNull ItemKey output,
        int outputAmount,
        double energy,
        int ticks
) {

    public ProcessingRecipe {
        if (inputs.isEmpty()) {
            throw new IllegalArgumentException("Recipe " + id + " has no inputs");
        }
        if (outputAmount <= 0) {
            throw new IllegalArgumentException("Recipe " + id + " has a non-positive output");
        }
        if (energy < 0.0) {
            throw new IllegalArgumentException("Recipe " + id + " has negative energy");
        }
        if (ticks <= 0) {
            throw new IllegalArgumentException("Recipe " + id + " has a non-positive duration");
        }
        inputs = List.copyOf(inputs);
    }

    /**
     * @return duration in seconds, for display
     */
    public double seconds() {
        return ticks / 20.0;
    }
}
