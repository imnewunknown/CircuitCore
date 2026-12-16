package com.circuitcore.machine;

import com.circuitcore.CircuitCore;
import com.circuitcore.item.ItemRegistry;
import com.circuitcore.recipe.RecipeRegistry;
import com.circuitcore.util.LocationKey;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Owns every placed machine: the type registry, the live instances and their lifecycle.
 */
public final class MachineManager {

    private final CircuitCore plugin;
    private final ItemRegistry items;
    private final RecipeRegistry recipes;
    private final MachineProcessor processor;
    private final Map<String, MachineType> types = new LinkedHashMap<>();
    private final Map<LocationKey, MachineInstance> machines = new LinkedHashMap<>();

    public MachineManager(@NotNull CircuitCore plugin, @NotNull ItemRegistry items) {
        this.plugin = plugin;
        this.items = items;
        this.recipes = new RecipeRegistry();
        this.processor = new MachineProcessor(items, recipes);
        for (MachineType type : MachineType.CATALOG) {
            MachineType previous = types.putIfAbsent(type.id(), type);
            if (previous != null) {
                throw new IllegalStateException("Duplicate machine id: " + type.id());
            }
        }
    }

    /**
     * @return the definition registered under {@code id}, if any
     */
    public @NotNull Optional<MachineType> type(@NotNull String id) {
        return Optional.ofNullable(types.get(id.toLowerCase(Locale.ROOT)));
    }

    /**
     * @return every machine definition, unmodifiable
     */
    public @NotNull Collection<MachineType> types() {
        return List.copyOf(types.values());
    }

    /**
     * @return the processing recipe catalog
     */
    public @NotNull RecipeRegistry recipes() {
        return recipes;
    }

    /**
     * @return the machine at the given block, if any
     */
    public @NotNull Optional<MachineInstance> at(@NotNull LocationKey location) {
        return Optional.ofNullable(machines.get(location));
    }

    /**
     * @return the machine at the given block, if any
     */
    public @NotNull Optional<MachineInstance> at(@NotNull Location location) {
        return at(LocationKey.of(location));
    }

    /**
     * @return {@code true} if a machine instance is registered at this block
     */
    public boolean isMachine(@NotNull LocationKey location) {
        return machines.containsKey(location);
    }

    /**
     * Registers a new machine, replacing any state that existed at the same block.
     */
    public @NotNull MachineInstance place(@NotNull Location location, @NotNull MachineType type,
                                          @Nullable UUID owner) {
        LocationKey key = LocationKey.of(location);
        machines.remove(key);
        MachineInstance instance = new MachineInstance(UUID.randomUUID(), type.id(), key, owner);
        machines.put(key, instance);
        return instance;
    }

    /**
     * Removes the machine at the given block.
     *
     * @return the removed instance, or {@code null} if there was none
     */
    public @Nullable MachineInstance remove(@NotNull LocationKey location) {
        return machines.remove(location);
    }

    /**
     * @return a snapshot of every placed machine
     */
    public @NotNull List<MachineInstance> all() {
        return List.copyOf(machines.values());
    }

    /**
     * @return number of placed machines
     */
    public int count() {
        return machines.size();
    }

    /**
     * Adds an instance loaded from disk, clamping its energy to the type's buffer.
     *
     * @return {@code false} if the type is unknown and the instance was rejected
     */
    public boolean addLoaded(@NotNull MachineInstance instance) {
        MachineType type = type(instance.typeId()).orElse(null);
        if (type == null) {
            return false;
        }
        instance.energy(clamp(instance.energy(), 0.0, MachineUpgrades.capacity(instance, type)));
        instance.progress(clamp(instance.progress(), 0.0, 1.0));
        machines.put(instance.location(), instance);
        return true;
    }

    /**
     * Called every energy tick.
     *
     * <p>Until the energy network lands (M3) this validates that the block behind each
     * instance still exists, so removed/replaced blocks do not leave ghost machines.</p>
     */
    public void tickAll() {
        int ghosts = 0;
        for (Map.Entry<LocationKey, MachineInstance> entry : List.copyOf(machines.entrySet())) {
            LocationKey key = entry.getKey();
            MachineInstance instance = entry.getValue();

            World world = Bukkit.getWorld(key.world());
            if (world == null) {
                continue;
            }
            if (!world.isChunkLoaded(key.chunkX(), key.chunkZ())) {
                continue;
            }

            MachineType type = type(instance.typeId()).orElse(null);
            org.bukkit.block.Block block = world.getBlockAt(key.x(), key.y(), key.z());
            Material actual = block.getType();
            // Older versions placed cables as plain copper, which oxidised and ghosted.
            if (type != null && type.block() == Material.PLAYER_HEAD) {
                boolean legacyCable = com.circuitcore.energy.CableTier.isCable(type.id())
                        && isCopperFamily(actual);
                if (legacyCable || actual == Material.PLAYER_HEAD) {
                    com.circuitcore.item.Heads.ensureBlock(block, type.id());
                    actual = block.getType();
                }
            }
            if (type == null || actual != type.block()) {
                machines.remove(key);
                plugin.holograms().remove(key);
                ghosts++;
                continue;
            }

            if (!instance.enabled()) {
                continue;
            }

            MachineIo.pull(plugin, instance, type);
            if (com.circuitcore.mob.MobGenerator.supports(type.id())) {
                com.circuitcore.mob.MobGenerator.tick(plugin, instance, type);
            } else if (com.circuitcore.crypto.CryptoMiner.supports(type.id())) {
                com.circuitcore.crypto.CryptoMiner.tick(plugin, instance, type);
            } else if (com.circuitcore.crypto.CoinConverter.supports(type.id())) {
                com.circuitcore.crypto.CoinConverter.tick(plugin, instance, type);
            } else if (VanillaProcessor.supports(type.id())) {
                VanillaProcessor.tick(plugin, instance, type);
            } else if (SignalLink.supports(type.id())) {
                SignalLink.tick(plugin, instance, type);
            } else if (UtilityRobot.supports(type.id())) {
                UtilityRobot.tick(plugin, instance, type);
            } else if (AutoHarvester.supports(type.id())) {
                AutoHarvester.tick(plugin, instance, type);
            } else if (ResourceMachine.supports(type.id())) {
                ResourceMachine.tick(instance, type, plugin.configManager().tickPeriod(),
                        plugin.configManager().consumptionMultiplier());
            } else if (com.circuitcore.energy.GeneratorLogic.isGenerator(type)) {
                com.circuitcore.energy.GeneratorLogic.produce(instance, type, key,
                        plugin.configManager().tickPeriod(),
                        plugin.configManager().generatorMultiplier());
            } else {
                processor.tick(instance, type, plugin.configManager().tickPeriod(),
                        plugin.configManager().consumptionMultiplier());
            }
            MachineIo.push(plugin, instance, type);
        }
        if (ghosts > 0) {
            plugin.getLogger().info("Removed " + ghosts + " machine(s) whose block no longer exists.");
        }
    }

    /**
     * @return the item stack representing a machine, or {@code null} if the item is missing
     */
    public @Nullable ItemStack itemFor(@NotNull MachineInstance instance) {
        return items.create(instance.typeId(), 1);
    }

    private static boolean isCopperFamily(@NotNull Material material) {
        return material == Material.COPPER_BLOCK
                || material == Material.EXPOSED_COPPER
                || material == Material.WEATHERED_COPPER
                || material == Material.OXIDIZED_COPPER;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
