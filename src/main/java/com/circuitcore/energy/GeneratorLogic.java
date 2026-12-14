package com.circuitcore.energy;

import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import com.circuitcore.machine.MachineUpgrades;
import com.circuitcore.util.ItemSerializer;
import com.circuitcore.util.LocationKey;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Per-tick production rules for the built-in generators.
 *
 * <p>Production is written into the generator's own buffer; {@link EnergyNetwork} then moves
 * that energy to batteries and consumers through the cable network.</p>
 */
public final class GeneratorLogic {

    private GeneratorLogic() {
    }

    /**
     * Applies one energy tick to a machine when it is a generator.
     *
     * @param instance placed machine state
     * @param type     machine definition
     * @param ticks    ticks elapsed since the previous energy tick (usually 10)
     */
    public static void produce(@NotNull MachineInstance instance, @NotNull MachineType type,
                               @NotNull LocationKey location, int ticks) {
        produce(instance, type, location, ticks, 1.0);
    }

    /**
     * Applies one energy tick to a machine when it is a generator.
     *
     * @param multiplier server-wide output multiplier from {@code config.yml}
     */
    public static void produce(@NotNull MachineInstance instance, @NotNull MachineType type,
                               @NotNull LocationKey location, int ticks, double multiplier) {
        double factor = Math.max(0.0, multiplier);
        String id = type.id();
        if (id.equals("coal_generator") || id.equals("reactor")) {
            produceCoal(instance, type, ticks, factor);
        } else if (id.startsWith("solar_mk")) {
            produceSolar(instance, type, location, ticks, factor);
        } else if (id.equals("wind_turbine")) {
            produceWind(instance, type, location, ticks, factor);
        }
    }

    /**
     * @return {@code true} when the machine type is a generator (including the hand crank)
     */
    public static boolean isGenerator(@NotNull MachineType type) {
        String id = type.id();
        return id.equals("coal_generator")
                || id.startsWith("solar_mk")
                || id.equals("wind_turbine")
                || id.equals("hand_crank")
                || id.equals("reactor");
    }

    /**
     * @return {@code true} when the machine type only stores energy (battery banks)
     */
    public static boolean isBattery(@NotNull MachineType type) {
        return type.id().startsWith("battery_bank");
    }

    private static void produceCoal(MachineInstance instance, MachineType type, int ticks,
                                    double multiplier) {
        double free = MachineUpgrades.capacity(instance, type) - instance.energy();
        if (free <= 0.0) {
            return;
        }

        if (instance.fuel() <= 0.0 && !consumeFuel(instance)) {
            return;
        }

        double produced = Math.min(type.energyPerTick() * ticks * multiplier,
                Math.min(instance.fuel(), free));
        if (produced <= 0.0) {
            return;
        }
        instance.energy(instance.energy() + produced);
        instance.fuel(instance.fuel() - produced);
    }

    /**
     * Pulls one fuel item from slot {@code 0} into the burn buffer.
     *
     * @return {@code true} if fuel was loaded
     */
    private static boolean consumeFuel(MachineInstance instance) {
        ItemStack stack = ItemSerializer.decode(instance.inventory().get(0));
        if (stack == null) {
            return false;
        }
        double value = FuelValues.of(stack.getType()).orElse(0.0);
        if (value <= 0.0) {
            return false;
        }

        int left = stack.getAmount() - 1;
        if (left <= 0) {
            instance.inventory().remove(0);
        } else {
            stack.setAmount(left);
            instance.inventory().put(0, ItemSerializer.encode(stack));
        }
        instance.fuel(value);
        return true;
    }

    private static void produceSolar(MachineInstance instance, MachineType type,
                                     LocationKey location, int ticks, double multiplier) {
        var placed = location.toLocation();
        World world = placed == null ? null : placed.getWorld();
        if (world == null) {
            return;
        }

        double factor = 0.0;
        if (world.isDayTime() && hasOpenSky(world, location)) {
            factor = world.hasStorm() ? 0.5 : 1.0;
        }
        addEnergy(instance, type, type.energyPerTick() * ticks * factor * multiplier);
    }

    private static void produceWind(MachineInstance instance, MachineType type,
                                    LocationKey location, int ticks, double multiplier) {
        var placed = location.toLocation();
        World world = placed == null ? null : placed.getWorld();
        if (world == null || !hasOpenSky(world, location)) {
            return;
        }

        double base = type.energyPerTick() * ticks * multiplier;
        if (world.hasStorm()) {
            base *= 2.0;
        }
        addEnergy(instance, type, base);
    }

    private static void addEnergy(MachineInstance instance, MachineType type, double amount) {
        if (amount <= 0.0) {
            return;
        }
        double free = MachineUpgrades.capacity(instance, type) - instance.energy();
        instance.energy(instance.energy() + Math.min(amount, free));
    }

    /**
     * @return {@code true} when the block above the machine is air, so solar/wind can see the sky
     */
    public static boolean hasOpenSky(@NotNull World world, @NotNull LocationKey location) {
        Block above = world.getBlockAt(location.x(), location.y() + 1, location.z());
        return above.getType() == Material.AIR
                || above.getType() == Material.CAVE_AIR
                || above.getType() == Material.VOID_AIR;
    }
}
