package com.circuitcore.energy;

import com.circuitcore.api.energy.EnergyStorage;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import com.circuitcore.machine.MachineUpgrades;
import org.jetbrains.annotations.NotNull;

/**
 * Adapts the persisted {@code energy} field of a {@link MachineInstance} to the
 * {@link EnergyStorage} contract.
 */
public final class MachineEnergy implements EnergyStorage {

    private final MachineInstance instance;
    private final MachineType type;

    public MachineEnergy(@NotNull MachineInstance instance, @NotNull MachineType type) {
        this.instance = instance;
        this.type = type;
    }

    /**
     * @return the machine state behind this storage
     */
    public @NotNull MachineInstance instance() {
        return instance;
    }

    /**
     * @return the machine definition behind this storage
     */
    public @NotNull MachineType type() {
        return type;
    }

    @Override
    public double stored() {
        return instance.energy();
    }

    @Override
    public double capacity() {
        return MachineUpgrades.capacity(instance, type);
    }

    @Override
    public double insert(double ce, boolean simulate) {
        if (ce <= 0.0 || capacity() <= 0.0) {
            return 0.0;
        }
        double accepted = Math.min(ce, free());
        if (!simulate && accepted > 0.0) {
            instance.energy(instance.energy() + accepted);
        }
        return accepted;
    }

    @Override
    public double extract(double ce, boolean simulate) {
        if (ce <= 0.0) {
            return 0.0;
        }
        double taken = Math.min(ce, stored());
        if (!simulate && taken > 0.0) {
            instance.energy(instance.energy() - taken);
        }
        return taken;
    }
}
