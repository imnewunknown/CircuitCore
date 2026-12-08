package com.circuitcore.energy;

import com.circuitcore.api.energy.EnergyStorage;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Pure transfer math shared by {@link EnergyNetwork} and unit tests.
 *
 * <p>Keeping the algorithm free of Bukkit types makes the energy rules easy to verify.</p>
 */
public final class EnergyTransfer {

    private EnergyTransfer() {
    }

    /**
     * Moves energy from sources to sinks, respecting the transfer budget.
     *
     * <p>Unaccepted energy is pushed back into the sources so no CE is lost when a sink
     * fills up mid-transfer.</p>
     *
     * @param sources machines that hold storable energy
     * @param sinks   machines that should receive it, in priority order
     * @param budget  maximum CE to move this run
     * @return the amount actually moved
     */
    public static double move(@NotNull List<? extends EnergyStorage> sources,
                              @NotNull List<? extends EnergyStorage> sinks,
                              double budget) {
        if (sources.isEmpty() || sinks.isEmpty() || budget <= 0.0) {
            return 0.0;
        }

        double available = 0.0;
        for (EnergyStorage source : sources) {
            available += source.stored();
        }
        double capacity = 0.0;
        for (EnergyStorage sink : sinks) {
            capacity += sink.free();
        }

        double target = Math.min(budget, Math.min(available, capacity));
        if (target <= 0.0) {
            return 0.0;
        }

        double taken = 0.0;
        for (EnergyStorage source : sources) {
            taken += source.extract(target - taken, false);
            if (taken >= target) {
                break;
            }
        }

        double left = taken;
        for (EnergyStorage sink : sinks) {
            if (left <= 0.0) {
                break;
            }
            left -= sink.insert(left, false);
        }

        for (EnergyStorage source : sources) {
            if (left <= 0.0) {
                break;
            }
            left -= source.insert(left, false);
        }
        return taken - Math.max(0.0, left);
    }
}
