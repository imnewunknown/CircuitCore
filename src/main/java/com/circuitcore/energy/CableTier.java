package com.circuitcore.energy;

import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;

/**
 * Transfer tiers of the four energy cables.
 *
 * <p>The throughput is expressed in CE per game tick, matching the design docs. A network's
 * throughput is the throughput of its <em>weakest</em> cable, so mixing tiers never grants
 * more than the slowest segment can carry.</p>
 */
public enum CableTier {

    COPPER("cable_copper", 128.0),
    IRON("cable_iron", 512.0),
    GOLD("cable_gold", 2048.0),
    DIAMOND("cable_diamond", 8192.0);

    private final String machineId;
    private final double throughputPerTick;

    CableTier(@NotNull String machineId, double throughputPerTick) {
        this.machineId = machineId;
        this.throughputPerTick = throughputPerTick;
    }

    /**
     * @return the machine/item id of this cable
     */
    public @NotNull String machineId() {
        return machineId;
    }

    /**
     * @return maximum CE transferred per game tick
     */
    public double throughputPerTick() {
        return throughputPerTick;
    }

    /**
     * @return {@code true} if the given machine id belongs to a cable
     */
    public static boolean isCable(@NotNull String machineId) {
        return of(machineId).isPresent();
    }

    /**
     * @return the tier for a machine id, or empty when it is not a cable
     */
    public static @NotNull Optional<CableTier> of(@NotNull String machineId) {
        String id = machineId.toLowerCase(Locale.ROOT);
        for (CableTier tier : values()) {
            if (tier.machineId.equals(id)) {
                return Optional.of(tier);
            }
        }
        return Optional.empty();
    }
}
