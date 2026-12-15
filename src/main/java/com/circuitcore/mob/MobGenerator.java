package com.circuitcore.mob;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import com.circuitcore.machine.MachineUpgrades;
import com.circuitcore.util.ItemSerializer;
import com.circuitcore.util.LocationKey;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Mob Generator: burns a DNA use to spawn the encoded mob, then kills it and stores the drops.
 *
 * <p>The spawned entity carries a marker so {@link DnaListener} can route its drops into the
 * machine instead of the world.</p>
 */
public final class MobGenerator {

    public static final String ID = "mob_generator";

    /**
     * Marker holding {@code world|x|y|z} of the owning machine.
     */
    public static final NamespacedKey MARKER =
            Objects.requireNonNull(NamespacedKey.fromString("circuitcore:mobgen"));

    private MobGenerator() {
    }

    /**
     * @return {@code true} for the Mob Generator machine id
     */
    public static boolean supports(@NotNull String machineId) {
        return ID.equals(machineId);
    }

    /**
     * @return the marker string stored on a spawned entity
     */
    public static @NotNull String marker(@NotNull LocationKey key) {
        return key.world() + "|" + key.x() + "|" + key.y() + "|" + key.z();
    }

    /**
     * @return the machine location encoded in a marker, or {@code null}
     */
    public static @Nullable LocationKey parseMarker(@NotNull String marker) {
        String[] parts = marker.split("\\|");
        if (parts.length != 4) {
            return null;
        }
        try {
            return new LocationKey(parts[0], Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * Advances one energy tick and spawns a mob when the cycle completes.
     */
    public static void tick(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                            @NotNull MachineType type) {
        if (type.inputSlots() <= 0 || type.outputSlots() <= 0) {
            return;
        }

        ItemStack sample = ItemSerializer.decode(instance.inventory().get(0));
        EntityType mob = MobDna.mob(sample);
        if (mob == null || !MobDna.isHarvestable(mob)
                || (MobDna.isBoss(mob) && !plugin.configManager().mobGeneratorAllowBosses())) {
            instance.progress(0.0);
            return;
        }

        int interval = Math.max(1, plugin.configManager().mobGeneratorIntervalTicks());
        double step = Math.max(1, plugin.configManager().tickPeriod())
                * MachineUpgrades.speed(instance) / (double) interval;
        double next = Math.min(1.0, instance.progress() + step);
        instance.progress(next);
        if (next < 1.0) {
            return;
        }

        double cost = plugin.configManager().mobGeneratorCost()
                * plugin.configManager().consumptionMultiplier();
        if (instance.energy() + 1.0e-9 < cost) {
            instance.progress(1.0);
            return;
        }

        LocationKey key = instance.location();
        World world = Bukkit.getWorld(key.world());
        if (world == null || !world.isChunkLoaded(key.chunkX(), key.chunkZ())) {
            return;
        }
        Location spawn = new Location(world, key.x() + 0.5, key.y() + 1.0, key.z() + 0.5);
        if (!world.getBlockAt(spawn).isPassable()) {
            instance.progress(1.0);
            return;
        }

        Entity entity = world.spawnEntity(spawn, mob);
        entity.getPersistentDataContainer().set(MARKER, PersistentDataType.STRING,
                marker(key));
        if (entity instanceof org.bukkit.entity.LivingEntity living) {
            living.setHealth(0.0);
        } else {
            entity.remove();
            return;
        }

        if (!MobDna.consume(sample) || sample.getAmount() <= 0) {
            instance.inventory().remove(0);
        } else {
            instance.inventory().put(0, ItemSerializer.encode(sample));
        }
        instance.energy(Math.max(0.0, instance.energy() - cost));
        instance.progress(0.0);
    }

    /**
     * Stores the collected drops in the output row, dropping anything that does not fit.
     */
    public static void store(@NotNull MachineInstance instance, @NotNull MachineType type,
                             @NotNull java.util.List<ItemStack> drops) {
        int start = type.inputSlots();
        int end = start + type.outputSlots();
        for (ItemStack drop : drops) {
            ItemStack remaining = drop.clone();
            for (int slot = start; slot < end && remaining.getAmount() > 0; slot++) {
                ItemStack existing = ItemSerializer.decode(instance.inventory().get(slot));
                if (existing == null) {
                    instance.inventory().put(slot, ItemSerializer.encode(remaining.clone()));
                    remaining.setAmount(0);
                } else if (existing.isSimilar(remaining)) {
                    int room = existing.getMaxStackSize() - existing.getAmount();
                    int moved = Math.min(room, remaining.getAmount());
                    if (moved > 0) {
                        existing.setAmount(existing.getAmount() + moved);
                        instance.inventory().put(slot, ItemSerializer.encode(existing));
                        remaining.setAmount(remaining.getAmount() - moved);
                    }
                }
            }
            if (remaining.getAmount() > 0) {
                World world = Bukkit.getWorld(instance.location().world());
                if (world != null) {
                    world.dropItemNaturally(instance.location().toLocation(), remaining);
                }
            }
        }
    }
}
