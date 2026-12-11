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
 * placement, persistence and energy-network code keeps working. This service adds a
 * per-tick energy draw and turns every device into a remote terminal with its own range.</p>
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
        return isPlaceableId(id);
    }

    /**
     * @return {@code true} for devices carried in the inventory
     */
    public boolean isPortable(@NotNull String id) {
        return isPortableId(id);
    }

    /**
     * @return {@code true} for any M5 device id
     */
    public boolean isDevice(@NotNull String id) {
        return isPlaceableId(id) || isPortableId(id);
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
     * @param tickPeriod game ticks elapsed since the previous run
     */
    public void tick(int tickPeriod) {
        double ticks = Math.max(1, tickPeriod);
        for (MachineInstance instance : plugin.machineManager().all()) {
            MachineType type = plugin.machineManager().type(instance.typeId()).orElse(null);
            if (type == null || !isPlaceableId(type.id()) || type.energyPerTick() <= 0.0) {
                continue;
            }
            World world = Bukkit.getWorld(instance.location().world());
            if (world == null || !world.isChunkLoaded(instance.location().chunkX(),
                    instance.location().chunkZ())) {
                continue;
            }
            double draw = type.energyPerTick() * ticks
                    * plugin.configManager().consumptionMultiplier();
            instance.energy(Math.max(0.0, instance.energy() - draw));
        }
    }

    /**
     * @return {@code true} for placeable device ids
     */
    public static boolean isPlaceableId(@NotNull String id) {
        return PLACEABLE.contains(id.toLowerCase(Locale.ROOT));
    }

    /**
     * @return {@code true} for portable device ids
     */
    public static boolean isPortableId(@NotNull String id) {
        return PORTABLE.contains(id.toLowerCase(Locale.ROOT));
    }

    /**
     * @return remote-terminal range in blocks, or {@code -1} for a global device
     */
    public static int rangeOf(@NotNull String id) {
        return switch (id.toLowerCase(Locale.ROOT)) {
            case "smartwatch" -> 16;
            case "monitor" -> 24;
            case "tv" -> 32;
            case "smartphone" -> 32;
            case "desktop_pc" -> 48;
            case "tablet" -> 48;
            case "router" -> 64;
            case "laptop" -> 64;
            case "server", "console" -> -1;
            default -> 0;
        };
    }

    /**
     * @return a one-line description used by tooltips and the guide
     */
    public static @NotNull String functionOf(@NotNull String id) {
        return switch (id.toLowerCase(Locale.ROOT)) {
            case "monitor" -> "Remote terminal for nearby machines.";
            case "tv" -> "Wall display and mid-range terminal.";
            case "desktop_pc" -> "Factory control terminal.";
            case "server" -> "Global remote terminal for every machine.";
            case "router" -> "Long-range network terminal.";
            case "console" -> "Global factory console.";
            case "laptop" -> "Portable remote terminal.";
            case "smartphone" -> "Pocket remote terminal.";
            case "tablet" -> "Portable factory terminal.";
            case "smartwatch" -> "Portable status terminal.";
            default -> "CircuitCore device.";
        };
    }
}
