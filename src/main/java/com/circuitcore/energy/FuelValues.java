package com.circuitcore.energy;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.OptionalDouble;

/**
 * CE values of the vanilla fuels accepted by CircuitCore generators.
 *
 * <p>Values come from the design docs: one coal burns for 1600 CE, a coal block for ten
 * times as much.</p>
 */
public final class FuelValues {

    private FuelValues() {
    }

    /**
     * @return energy produced by one unit of {@code material}, or empty when it is not fuel
     */
    public static @NotNull OptionalDouble of(@NotNull Material material) {
        return switch (material) {
            case COAL -> OptionalDouble.of(1600.0);
            case CHARCOAL -> OptionalDouble.of(1600.0);
            case COAL_BLOCK -> OptionalDouble.of(16_000.0);
            default -> OptionalDouble.empty();
        };
    }

    /**
     * @return {@code true} when the material can be burned by a generator
     */
    public static boolean isFuel(@NotNull Material material) {
        return of(material).isPresent();
    }
}
