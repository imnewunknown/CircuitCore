package com.circuitcore.device;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Set;

/**
 * Owns the behaviour that is unique to M5 devices.
 *
 * <p>Placeable devices are ordinary {@link MachineType machines} so that the existing
 * placement, persistence and energy-network code keeps working. This service adds two
 * things on top: a per-tick energy draw while a device is running, and the list of
 * portable device items that open the same information panel from the hand.</p>
 */
public final class DeviceService {

    private static final Set<String> PLACEABLE = Set.of(
            "monitor", "tv", "desktop_pc", "server", "router", "console");

    private static final Set<String> PORTABLE = Set.of(
            "laptop", "smartphone", "tablet", "smartwatch");

    private final CircuitCore plugin;

    public DeviceService(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    /**
     * @return {@code true} for device blocks registered as machines
     */
    public boolean isPlaceable(@NotNull String id) {
        return PLACEABLE.contains(id.toLowerCase(Locale.ROOT));
    }

    /**
     * @return {@code true} for devices carried in the inventory
     */
    public boolean isPortable(@NotNull String id) {
        return PORTABLE.contains(id.toLowerCase(Locale.ROOT));
    }

    /**
     * @return {@code true} for any M5 device id
     */
    public boolean isDevice(@NotNull String id) {
        return isPlaceable(id) || isPortable(id);
    }

    /**
     * @return every portable device id, for tab completion and documentation
     */
    public @NotNull Set<String> portableIds() {
        return PORTABLE;
    }

    /**
     * @return {@code true} while the device has CE in its buffer
     */
    public boolean isPowered(@NotNull MachineInstance instance, @NotNull MachineType type) {
        return type.energyPerTick() <= 0.0 || instance.energy() > 0.0;
    }

    /**
     * Draws the idle power of every placed device.
     *
     * <p>Charging happens first in {@code EnergyNetwork#tick}; this method then spends the
     * energy again, so a device that is not connected to a cable network slowly runs dry
     * and shows as offline in the panel.</p>
     *
     * @param tickPeriod game ticks elapsed since the previous run
     */
    public void tick(int tickPeriod) {
        double ticks = Math.max(1, tickPeriod);
        for (MachineInstance instance : plugin.machineManager().all()) {
            MachineType type = plugin.machineManager().type(instance.typeId()).orElse(null);
            if (type == null || !isPlaceable(type.id()) || type.energyPerTick() <= 0.0) {
                continue;
            }
            World world = Bukkit.getWorld(instance.location().world());
            if (world == null || !world.isChunkLoaded(instance.location().chunkX(),
                    instance.location().chunkZ())) {
                continue;
            }
            double draw = type.energyPerTick() * ticks;
            instance.energy(Math.max(0.0, instance.energy() - draw));
        }
    }
}
