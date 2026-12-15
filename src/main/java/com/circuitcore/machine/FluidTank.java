package com.circuitcore.machine;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;

/**
 * Fluid Tank storage: buckets fill and drain a persisted fluid buffer.
 *
 * <p>The tank holds a single fluid type at a time so water and lava never mix. Bucket
 * interactions move exactly one bucket ({@value #BUCKET_MB} mB) per click and never touch the
 * machine's inventory, which is why a Fluid Tank has no slots or energy buffer.</p>
 */
public final class FluidTank {

    public static final int BUCKET_MB = 1000;

    private static final Map<Material, String> BUCKET_FLUIDS = Map.of(
            Material.WATER_BUCKET, "water",
            Material.LAVA_BUCKET, "lava",
            Material.MILK_BUCKET, "milk",
            Material.POWDER_SNOW_BUCKET, "powder_snow");

    private FluidTank() {
    }

    /**
     * @return {@code true} for the Fluid Tank machine id
     */
    public static boolean supports(@NotNull String machineId) {
        return "fluid_tank".equals(machineId);
    }

    /**
     * @return fluid id carried by a filled vanilla bucket, or {@code null} otherwise
     */
    public static @Nullable String fluidOf(@Nullable Material material) {
        return material == null ? null : BUCKET_FLUIDS.get(material);
    }

    /**
     * @return vanilla bucket item for the fluid, or {@code null} if unknown
     */
    public static @Nullable Material bucketFor(@NotNull String fluid) {
        return BUCKET_FLUIDS.entrySet().stream()
                .filter(entry -> entry.getValue().equals(fluid))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    /**
     * @return human-readable fluid name, e.g. {@code powder snow}
     */
    public static @NotNull String displayName(@NotNull String fluid) {
        return fluid.toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    /**
     * Adds fluid to the tank, enforcing one fluid type and the capacity limit.
     *
     * @return millibuckets actually stored
     */
    public static int insert(@NotNull MachineInstance instance, @NotNull String fluid,
                             int amountMb, int capacityMb) {
        if (fluid.isBlank() || amountMb <= 0) {
            return 0;
        }
        if (!instance.fluidType().isBlank() && !instance.fluidType().equals(fluid)) {
            return 0;
        }
        int room = Math.max(0, capacityMb - instance.fluidAmount());
        int moved = Math.min(room, amountMb);
        if (moved <= 0) {
            return 0;
        }
        instance.fluidType(fluid);
        instance.fluidAmount(instance.fluidAmount() + moved);
        return moved;
    }

    /**
     * Removes fluid from the tank; clears the fluid type when the tank runs empty.
     *
     * @return millibuckets actually removed
     */
    public static int drain(@NotNull MachineInstance instance, int amountMb) {
        int moved = Math.min(instance.fluidAmount(), Math.max(0, amountMb));
        if (moved <= 0) {
            return 0;
        }
        instance.fluidAmount(instance.fluidAmount() - moved);
        if (instance.fluidAmount() == 0) {
            instance.fluidType("");
        }
        return moved;
    }
}
