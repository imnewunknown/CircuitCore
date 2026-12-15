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
    private double fuel;
    private String recipeId;
    private long lastCrankMillis;
    private int upgradeLevel;
    private int ioMode;
    private String channel = "";
    private boolean enabled = true;
    private boolean locked;
    private String fluidType = "";
    private int fluidAmount;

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
     * @return CE left in the currently burning fuel item; generators refill this from
     *         their fuel slot when it reaches zero
     */
    public double fuel() {
        return fuel;
    }

    public void fuel(double fuel) {
        this.fuel = Math.max(0.0, fuel);
    }

    /**
     * @return id of the recipe currently being processed, or {@code null} when idle
     */
    public @Nullable String recipeId() {
        return recipeId;
    }

    public void recipeId(@Nullable String recipeId) {
        this.recipeId = recipeId;
    }

    /**
     * @return wall-clock time of the last hand-crank interaction, used for the click cooldown
     */
    public long lastCrankMillis() {
        return lastCrankMillis;
    }

    public void lastCrankMillis(long lastCrankMillis) {
        this.lastCrankMillis = lastCrankMillis;
    }

    /**
     * @return applied Machine Upgrade levels, {@code 0} when unupgraded
     */
    public int upgradeLevel() {
        return upgradeLevel;
    }

    public void upgradeLevel(int upgradeLevel) {
        this.upgradeLevel = Math.max(0, Math.min(MachineUpgrades.MAX_LEVEL, upgradeLevel));
    }

    /**
     * @return auto I/O mode, see {@link MachineIo}
     */
    public int ioMode() {
        return ioMode;
    }

    public void ioMode(int ioMode) {
        this.ioMode = Math.max(0, Math.min(3, ioMode));
    }

    /**
     * @return signal channel name, {@code ""} when the block is not linked
     */
    public @NotNull String channel() {
        return channel;
    }

    public void channel(@NotNull String channel) {
        this.channel = channel.trim();
    }

    /**
     * @return {@code false} when a Machine Controller paused this machine
     */
    public boolean enabled() {
        return enabled;
    }

    public void enabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * @return {@code true} when only the owner may use this machine
     */
    public boolean locked() {
        return locked;
    }

    public void locked(boolean locked) {
        this.locked = locked;
    }

    /**
     * @return stored fluid id such as {@code water}, {@code ""} when empty
     */
    public @NotNull String fluidType() {
        return fluidType;
    }

    public void fluidType(@NotNull String fluidType) {
        this.fluidType = fluidType.trim();
    }

    /**
     * @return stored fluid in millibuckets ({@code 1000} = one bucket)
     */
    public int fluidAmount() {
        return fluidAmount;
    }

    public void fluidAmount(int fluidAmount) {
        this.fluidAmount = Math.max(0, fluidAmount);
    }

    /**
     * @return mutable slot → serialized item map, used by machine inventories and GUIs
     */
    public @NotNull Map<Integer, String> inventory() {
        return inventory;
    }
}
