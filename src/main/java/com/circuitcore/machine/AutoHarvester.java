package com.circuitcore.machine;

import com.circuitcore.CircuitCore;
import com.circuitcore.util.ItemSerializer;
import com.circuitcore.util.LocationKey;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Automatic crop harvester.
 *
 * <p>Every configured interval the machine scans a small cube around itself, harvests mature
 * crops, replants them and stores the drops in its output row. Each harvested block costs CE.
 * If the owner is online, a {@link BlockBreakEvent} is fired first so protection plugins can
 * veto the block.</p>
 */
public final class AutoHarvester {

    public static final String ID = "auto_harvester";

    private static final List<Material> CROPS = List.of(
            Material.WHEAT, Material.CARROTS, Material.POTATOES, Material.BEETROOTS,
            Material.NETHER_WART, Material.SWEET_BERRY_BUSH, Material.COCOA);

    private AutoHarvester() {
    }

    /**
     * @return {@code true} for the Auto Harvester machine id
     */
    public static boolean supports(@NotNull String machineId) {
        return ID.equals(machineId);
    }

    /**
     * Advances one energy tick and runs a harvest cycle when the interval is reached.
     */
    public static void tick(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                            @NotNull MachineType type) {
        if (type.outputSlots() <= 0) {
            return;
        }

        int interval = Math.max(1, plugin.configManager().harvesterIntervalTicks());
        double step = Math.max(1, plugin.configManager().tickPeriod())
                * MachineUpgrades.speed(instance) / (double) interval;
        double next = Math.min(1.0, instance.progress() + step);
        instance.progress(next);
        if (next < 1.0) {
            return;
        }

        harvest(plugin, instance, type);
        instance.progress(0.0);
    }

    private static void harvest(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                                @NotNull MachineType type) {
        LocationKey key = instance.location();
        World world = Bukkit.getWorld(key.world());
        if (world == null || !world.isChunkLoaded(key.chunkX(), key.chunkZ())) {
            return;
        }

        int radius = Math.max(1, plugin.configManager().harvesterRadius());
        int budget = Math.max(1, plugin.configManager().harvesterBlocksPerCycle());
        double cost = plugin.configManager().harvesterCost()
                * plugin.configManager().consumptionMultiplier();
        Player owner = instance.owner() == null ? null : Bukkit.getPlayer(instance.owner());

        int harvested = 0;
        for (int y = key.y() - 2; y <= key.y() + 2 && harvested < budget; y++) {
            for (int x = key.x() - radius; x <= key.x() + radius && harvested < budget; x++) {
                for (int z = key.z() - radius; z <= key.z() + radius && harvested < budget; z++) {
                    if (x == key.x() && y == key.y() && z == key.z()) {
                        continue;
                    }
                    Block block = world.getBlockAt(x, y, z);
                    if (!isMature(block)) {
                        continue;
                    }
                    if (instance.energy() + 1.0e-9 < cost) {
                        return;
                    }
                    if (owner != null && owner.isOnline()) {
                        BlockBreakEvent event = new BlockBreakEvent(block, owner);
                        Bukkit.getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            continue;
                        }
                    }

                    List<ItemStack> drops = new ArrayList<>(block.getDrops());
                    replant(block);
                    instance.energy(Math.max(0.0, instance.energy() - cost));
                    insert(instance, type, drops, world);
                    harvested++;
                }
            }
        }
    }

    private static boolean isMature(@NotNull Block block) {
        if (!CROPS.contains(block.getType())) {
            return false;
        }
        return block.getBlockData() instanceof Ageable ageable
                && ageable.getAge() >= ageable.getMaximumAge();
    }

    private static void replant(@NotNull Block block) {
        if (block.getBlockData() instanceof Ageable ageable) {
            Ageable young = (Ageable) ageable.clone();
            young.setAge(0);
            block.setBlockData(young);
        } else {
            block.setType(Material.AIR);
        }
    }

    private static void insert(@NotNull MachineInstance instance, @NotNull MachineType type,
                               @NotNull List<ItemStack> drops, @NotNull World world) {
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
                world.dropItemNaturally(instance.location().toLocation(), remaining);
            }
        }
    }
}
