package com.circuitcore.device;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Owns the behaviour that is unique to M5 devices.
 *
 * <p>Placeable devices are ordinary {@link MachineType machines} so that the existing
 * placement, persistence and energy-network code keeps working. This service adds a
 * per-tick energy draw, turns every device into a remote terminal with its own range and
 * projects a small support field that makes devices worth powering in survival and
 * skyblock worlds.</p>
 */
public final class DeviceService {

    private static final Set<String> PLACEABLE = Set.of(
            "monitor", "tv", "desktop_pc", "server", "router", "console");

    private static final Set<String> PORTABLE = Set.of(
            "laptop", "smartphone", "tablet", "smartwatch", "portable_charger");

    /**
     * Support fields: devices grant one potion effect to players inside their range.
     */
    private static final Map<String, Aura> AURAS = Map.of(
            "monitor", new Aura(PotionEffectType.NIGHT_VISION, 0, 24),
            "tv", new Aura(PotionEffectType.NIGHT_VISION, 0, 32),
            "desktop_pc", new Aura(PotionEffectType.HASTE, 0, 48),
            "server", new Aura(PotionEffectType.REGENERATION, 0, -1),
            "router", new Aura(PotionEffectType.SPEED, 0, 64),
            "console", new Aura(PotionEffectType.HASTE, 1, -1),
            "laptop", new Aura(PotionEffectType.HASTE, 0, 64),
            "smartphone", new Aura(PotionEffectType.NIGHT_VISION, 0, 32),
            "tablet", new Aura(PotionEffectType.HASTE, 0, 48),
            "smartwatch", new Aura(PotionEffectType.SPEED, 0, 16)
    );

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
     * Draws the idle power of every placed device and refreshes its support field.
     *
     * @param tickPeriod game ticks elapsed since the previous run
     */
    public void tick(int tickPeriod) {
        double ticks = Math.max(1, tickPeriod);
        int duration = effectDuration(tickPeriod);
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
            if (instance.energy() > 0.0) {
                applyAura(type.id(), instance.location().toLocation(), world, duration);
            }
        }
        applyPortableAuras(duration);
    }

    /**
     * Applies a powered device's support effect to every player inside its range.
     */
    private void applyAura(@NotNull String id, Location center, @NotNull World world,
                           int duration) {
        Aura aura = AURAS.get(id.toLowerCase(Locale.ROOT));
        if (aura == null || center == null || center.getWorld() == null) {
            return;
        }
        double radius = aura.radius() < 0 ? 256.0 : aura.radius();
        for (Player player : world.getNearbyPlayers(center, radius)) {
            player.addPotionEffect(new PotionEffect(aura.effect(), duration,
                    aura.amplifier(), true, false, true));
        }
    }

    /**
     * Held portable devices project their own support field, so a laptop or tablet keeps
     * working while the player travels.
     */
    private void applyPortableAuras(int duration) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            ItemStack main = player.getInventory().getItemInMainHand();
            String id = plugin.itemRegistry().idOf(main);
            if (id == null || !isPortableId(id)) {
                id = plugin.itemRegistry().idOf(player.getInventory().getItemInOffHand());
            }
            if (id == null || !isPortableId(id)) {
                continue;
            }
            Aura aura = AURAS.get(id.toLowerCase(Locale.ROOT));
            if (aura != null) {
                player.addPotionEffect(new PotionEffect(aura.effect(), duration,
                        aura.amplifier(), true, false, true));
            }
        }
    }

    private static int effectDuration(int tickPeriod) {
        return Math.max(60, Math.max(1, tickPeriod) * 2 + 40);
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
            case "portable_charger" -> 0;
            case "server", "console" -> -1;
            default -> 0;
        };
    }

    /**
     * @return a one-line description used by tooltips and the guide
     */
    public static @NotNull String functionOf(@NotNull String id) {
        return switch (id.toLowerCase(Locale.ROOT)) {
            case "monitor" -> "Remote terminal + Night Vision field.";
            case "tv" -> "Wall display + wide Night Vision field.";
            case "desktop_pc" -> "Factory terminal + Haste field.";
            case "server" -> "Global terminal + Regeneration field.";
            case "router" -> "Long-range terminal + Speed field.";
            case "console" -> "Global console + Haste II field.";
            case "laptop" -> "Portable terminal + Haste while held.";
            case "smartphone" -> "Pocket terminal + Night Vision while held.";
            case "tablet" -> "Portable terminal + Haste while held.";
            case "smartwatch" -> "Status terminal + Speed while held.";
            case "portable_charger" -> "Right-click a powered machine to charge Portable Batteries.";
            default -> "CircuitCore device.";
        };
    }

    private record Aura(@NotNull PotionEffectType effect, int amplifier, int radius) {
    }
}
