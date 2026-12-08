package com.circuitcore.machine;

import com.circuitcore.util.LocationKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Mutable state of one placed machine.
 *
 * <p>Instances are kept in memory while the server runs and written to
 * {@code plugins/CircuitCore/machines/<world>.json} periodically.</p>
 */
public final class MachineInstance {

    private final UUID id;
    private final String typeId;
    private final LocationKey location;
    private final UUID owner;
    private final Map<Integer, String> inventory = new LinkedHashMap<>();
    private double energy;
    private double progress;

    public MachineInstance(@NotNull UUID id, @NotNull String typeId, @NotNull LocationKey location,
                           @Nullable UUID owner) {
        this.id = Objects.requireNonNull(id, "id");
        this.typeId = Objects.requireNonNull(typeId, "typeId");
        this.location = Objects.requireNonNull(location, "location");
        this.owner = owner;
    }

    public @NotNull UUID id() {
        return id;
    }

    public @NotNull String typeId() {
        return typeId;
    }

    public @NotNull LocationKey location() {
        return location;
    }

    /**
     * @return the player who placed this machine, or {@code null} when placed by an admin
     */
    public @Nullable UUID owner() {
        return owner;
    }

    public double energy() {
        return energy;
    }

    public void energy(double energy) {
        this.energy = energy;
    }

    public double progress() {
        return progress;
    }

    public void progress(double progress) {
        this.progress = progress;
    }

    /**
     * @return mutable slot → serialized item map, used by GUIs in later milestones
     */
    public @NotNull Map<Integer, String> inventory() {
        return inventory;
    }
}
