package com.circuitcore.machine;

import com.circuitcore.CircuitCore;
import com.circuitcore.device.DeviceService;
import com.circuitcore.energy.GeneratorLogic;
import com.circuitcore.util.LocationKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.TextDisplay.TextAlignment;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * SlimeFun-style floating labels above placed machines and devices.
 *
 * <p>Each label is a non-persistent {@link TextDisplay} showing the machine name, its CE
 * buffer and a short status. Labels are rebuilt from the live machine registry, so they
 * never drift away from the actual state and disappear automatically when the machine is
 * broken or its chunk unloads.</p>
 */
public final class HologramService {

    private final CircuitCore plugin;
    private final Map<LocationKey, TextDisplay> labels = new HashMap<>();
    private int elapsed;

    public HologramService(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    /**
     * Called once per global tick. Refreshes labels when the configured interval elapsed.
     *
     * @param gameTicks ticks elapsed since the previous run
     */
    public void tick(int gameTicks) {
        if (!plugin.configManager().hologramsEnabled()) {
            clear();
            return;
        }

        elapsed += Math.max(1, gameTicks);
        if (elapsed < plugin.configManager().hologramIntervalTicks()) {
            return;
        }
        elapsed = 0;
        refresh();
    }

    /**
     * Applies a config change. Disabling holograms removes every label immediately.
     */
    public void reload() {
        // Labels are cheap to rebuild; clearing them applies height, scale and range changes.
        clear();
        if (plugin.configManager().hologramsEnabled()) {
            elapsed = plugin.configManager().hologramIntervalTicks();
        }
    }

    /**
     * Removes the label attached to one machine, e.g. after the block was broken.
     */
    public void remove(@NotNull LocationKey key) {
        TextDisplay display = labels.remove(key);
        if (display != null && display.isValid()) {
            display.remove();
        }
    }

    /**
     * Removes every label. Called on disable and while holograms are turned off.
     */
    public void clear() {
        for (TextDisplay display : labels.values()) {
            if (display.isValid()) {
                display.remove();
            }
        }
        labels.clear();
    }

    private void refresh() {
        Set<LocationKey> seen = new HashSet<>();

        for (MachineInstance instance : plugin.machineManager().all()) {
            MachineType type = plugin.machineManager().type(instance.typeId()).orElse(null);
            if (type == null || type.maxEnergy() <= 0.0) {
                continue;
            }

            LocationKey key = instance.location();
            World world = Bukkit.getWorld(key.world());
            if (world == null || !world.isChunkLoaded(key.chunkX(), key.chunkZ())) {
                continue;
            }

            seen.add(key);
            update(instance, type, world, key);
        }

        Iterator<Map.Entry<LocationKey, TextDisplay>> iterator = labels.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<LocationKey, TextDisplay> entry = iterator.next();
            if (seen.contains(entry.getKey())) {
                continue;
            }
            TextDisplay display = entry.getValue();
            iterator.remove();
            if (display.isValid()) {
                display.remove();
            }
        }
    }

    private void update(@NotNull MachineInstance instance, @NotNull MachineType type,
                        @NotNull World world, @NotNull LocationKey key) {
        TextDisplay display = labels.get(key);
        if (display == null || !display.isValid() || display.getWorld() != world) {
            if (display != null && display.isValid()) {
                display.remove();
            }
            display = spawn(world, key);
            if (display == null) {
                return;
            }
            labels.put(key, display);
        }
        display.text(text(instance, type));
    }

    private @Nullable TextDisplay spawn(@NotNull World world, @NotNull LocationKey key) {
        Location location = new Location(world, key.x() + 0.5,
                key.y() + plugin.configManager().hologramHeight(), key.z() + 0.5);
        try {
            return world.spawn(location, TextDisplay.class, entity -> {
                entity.setPersistent(false);
                entity.setInvulnerable(true);
                entity.setGravity(false);
                entity.setBillboard(Display.Billboard.CENTER);
                entity.setAlignment(TextAlignment.CENTER);
                entity.setShadowed(true);
                entity.setSeeThrough(false);
                entity.setDefaultBackground(false);
                entity.setBackgroundColor(Color.fromARGB(110, 0, 0, 0));
                entity.setViewRange((float) plugin.configManager().hologramViewRange());
                entity.setLineWidth(220);
                float scale = (float) plugin.configManager().hologramScale();
                entity.setTransformation(new Transformation(
                        new Vector3f(), new AxisAngle4f(),
                        new Vector3f(scale, scale, scale), new AxisAngle4f()));
            });
        } catch (RuntimeException exception) {
            if (plugin.configManager().debug()) {
                plugin.getLogger().warning("Could not create hologram at " + key.display()
                        + ": " + exception.getMessage());
            }
            return null;
        }
    }

    private @NotNull Component text(@NotNull MachineInstance instance, @NotNull MachineType type) {
        double capacity = Math.max(1.0, type.maxEnergy());
        Component name = Component.text(type.display(), statusColor(instance, type))
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false);
        Component energy = Component.text(String.format(Locale.ROOT, "%,.0f / %,.0f CE",
                        instance.energy(), capacity), NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false);
        Component status = Component.text(status(instance, type), NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false);
        return Component.text()
                .append(name)
                .append(Component.newline())
                .append(energy)
                .append(Component.newline())
                .append(status)
                .build();
    }

    private @NotNull NamedTextColor statusColor(@NotNull MachineInstance instance,
                                                @NotNull MachineType type) {
        if (GeneratorLogic.isGenerator(type)) {
            return instance.energy() > 0.0 ? NamedTextColor.GOLD : NamedTextColor.RED;
        }
        if (GeneratorLogic.isBattery(type)) {
            return instance.energy() >= type.maxEnergy() - 0.5
                    ? NamedTextColor.GREEN : NamedTextColor.YELLOW;
        }
        return instance.energy() > 0.0 ? NamedTextColor.GREEN : NamedTextColor.RED;
    }

    private @NotNull String status(@NotNull MachineInstance instance, @NotNull MachineType type) {
        String id = type.id();

        if (GeneratorLogic.isBattery(type)) {
            return instance.energy() >= type.maxEnergy() - 0.5 ? "Charged" : "Storing";
        }

        if (GeneratorLogic.isGenerator(type)) {
            if (id.equals("hand_crank")) {
                return "Right-click to crank";
            }
            if (id.startsWith("solar_mk")) {
                World world = worldOf(instance);
                if (world == null) {
                    return "Unknown world";
                }
                if (!world.isDayTime()) {
                    return "Night - no output";
                }
                if (!GeneratorLogic.hasOpenSky(world, instance.location())) {
                    return "Blocked sky";
                }
                return "Generating +" + rate(type) + " CE/t";
            }
            if (id.equals("wind_turbine")) {
                World world = worldOf(instance);
                if (world == null || !GeneratorLogic.hasOpenSky(world, instance.location())) {
                    return "Blocked sky";
                }
                return "Generating +" + rate(type) + " CE/t";
            }
            return instance.fuel() > 0.0
                    ? "Burning +" + rate(type) + " CE/t" : "No fuel";
        }

        if (DeviceService.isPlaceableId(id)) {
            return plugin.deviceService().isPowered(instance, type) ? "Online" : "Offline";
        }

        if (ResourceMachine.supports(id)) {
            if (instance.energy() <= 0.0) {
                return "No power";
            }
            return ResourceMachine.verb(id) + " "
                    + Math.round(instance.progress() * 100.0) + "%";
        }

        if (com.circuitcore.cargo.CargoService.isCargo(id)) {
            return instance.energy() > 0.0 ? "Collecting" : "No power";
        }

        if (!plugin.machineManager().recipes().forMachine(id).isEmpty()) {
            if (instance.recipeId() != null) {
                return "Working " + Math.round(instance.progress() * 100.0) + "%";
            }
            return instance.energy() <= 0.0 ? "No power" : "Idle";
        }

        return instance.energy() > 0.0 ? "Ready" : "No power";
    }

    private @Nullable World worldOf(@NotNull MachineInstance instance) {
        Location location = instance.location().toLocation();
        return location == null ? null : location.getWorld();
    }

    private @NotNull String rate(@NotNull MachineType type) {
        double value = type.energyPerTick() * plugin.configManager().generatorMultiplier();
        return String.format(Locale.ROOT, "%,.1f", value);
    }
}
