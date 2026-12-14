package com.circuitcore.machine;

import com.circuitcore.CircuitCore;
import com.circuitcore.util.ItemSerializer;
import com.circuitcore.util.LocationKey;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Utility Robot dock.
 *
 * <p>The robot carries one module in its first input slot and works a cube around the dock.
 * Farming harvests and replants crops, woodcutting fells logs, mining extracts ores with a
 * diamond pickaxe and sorting vacuums nearby dropped items into the output row. Upgrades raise
 * the radius and the work speed.</p>
 */
public final class UtilityRobot {

    public static final String ID = "robot_dock";

    public static final String MODULE_FARMING = "robot_module_farming";
    public static final String MODULE_WOODCUTTING = "robot_module_woodcutting";
    public static final String MODULE_MINING = "robot_module_mining";
    public static final String MODULE_SORTING = "robot_module_sorting";

    public static final Set<String> MODULES = Set.of(
            MODULE_FARMING, MODULE_WOODCUTTING, MODULE_MINING, MODULE_SORTING);

    private static final List<Material> CROPS = List.of(
            Material.WHEAT, Material.CARROTS, Material.POTATOES, Material.BEETROOTS,
            Material.NETHER_WART, Material.SWEET_BERRY_BUSH, Material.COCOA);

    private UtilityRobot() {
    }

    /**
     * @return {@code true} for the Utility Robot dock id
     */
    public static boolean supports(@NotNull String machineId) {
        return ID.equals(machineId);
    }

    /**
     * @return {@code true} when the id is one of the four robot modules
     */
    public static boolean isModule(@Nullable String id) {
        return id != null && MODULES.contains(id);
    }

    /**
     * Advances one energy tick and performs work when the interval is reached.
     */
    public static void tick(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                            @NotNull MachineType type) {
        if (type.inputSlots() <= 0 || type.outputSlots() <= 0) {
            return;
        }
        ItemStack module = ItemSerializer.decode(instance.inventory().get(0));
        String moduleId = plugin.itemRegistry().idOf(module);
        if (!isModule(moduleId)) {
            instance.progress(0.0);
            return;
        }

        int interval = Math.max(1, plugin.configManager().robotIntervalTicks());
        double step = Math.max(1, plugin.configManager().tickPeriod())
                * MachineUpgrades.speed(instance) / (double) interval;
        double next = Math.min(1.0, instance.progress() + step);
        instance.progress(next);
        if (next < 1.0) {
            return;
        }

        work(plugin, instance, type, moduleId);
        instance.progress(0.0);
    }

    private static void work(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                             @NotNull MachineType type, @NotNull String moduleId) {
        switch (moduleId) {
            case MODULE_FARMING -> harvestCrops(plugin, instance, type);
            case MODULE_WOODCUTTING -> cutLogs(plugin, instance, type);
            case MODULE_MINING -> mineOres(plugin, instance, type);
            case MODULE_SORTING -> sortItems(plugin, instance, type);
            default -> {
            }
        }
    }

    private static void harvestCrops(CircuitCore plugin, MachineInstance instance,
                                     MachineType type) {
        forEachBlock(plugin, instance, (block, owner) -> {
            if (!CROPS.contains(block.getType())
                    || !(block.getBlockData() instanceof Ageable ageable)
                    || ageable.getAge() < ageable.getMaximumAge()) {
                return false;
            }
            List<ItemStack> drops = new ArrayList<>(block.getDrops());
            if (!passesProtection(plugin, block, owner)) {
                return false;
            }
            Ageable young = (Ageable) ageable.clone();
            young.setAge(0);
            block.setBlockData(young);
            insert(instance, type, drops);
            return true;
        });
    }

    private static void cutLogs(CircuitCore plugin, MachineInstance instance,
                                MachineType type) {
        forEachBlock(plugin, instance, (block, owner) -> {
            if (!Tag.LOGS.isTagged(block.getType())) {
                return false;
            }
            if (!passesProtection(plugin, block, owner)) {
                return false;
            }
            List<ItemStack> drops = new ArrayList<>(block.getDrops());
            block.setType(Material.AIR);
            insert(instance, type, drops);
            return true;
        });
    }

    private static void mineOres(CircuitCore plugin, MachineInstance instance,
                                 MachineType type) {
        ItemStack pickaxe = new ItemStack(Material.DIAMOND_PICKAXE);
        forEachBlock(plugin, instance, (block, owner) -> {
            if (!isOre(block.getType())) {
                return false;
            }
            if (!passesProtection(plugin, block, owner)) {
                return false;
            }
            List<ItemStack> drops = new ArrayList<>(block.getDrops(pickaxe));
            block.setType(Material.AIR);
            insert(instance, type, drops);
            return true;
        });
    }

    private static void sortItems(CircuitCore plugin, MachineInstance instance,
                                  MachineType type) {
        LocationKey key = instance.location();
        World world = Bukkit.getWorld(key.world());
        if (world == null || !world.isChunkLoaded(key.chunkX(), key.chunkZ())) {
            return;
        }
        double radius = radius(plugin, instance);
        int budget = Math.max(1, plugin.configManager().robotBlocksPerCycle());
        double cost = plugin.configManager().robotCost()
                * plugin.configManager().consumptionMultiplier();
        List<ItemStack> stacks = new ArrayList<>();
        for (Entity entity : world.getNearbyEntities(
                new org.bukkit.Location(world, key.x() + 0.5, key.y() + 0.5, key.z() + 0.5),
                radius, radius, radius)) {
            if (entity instanceof Item item && stacks.size() < budget
                    && instance.energy() + 1.0e-9 >= cost) {
                stacks.add(item.getItemStack());
                instance.energy(Math.max(0.0, instance.energy() - cost));
                entity.remove();
            }
        }
        insert(instance, type, stacks);
    }

    private interface BlockAction {
        boolean run(@NotNull Block block, @Nullable Player owner);
    }

    private static void forEachBlock(@NotNull CircuitCore plugin,
                                     @NotNull MachineInstance instance,
                                     @NotNull BlockAction action) {
        LocationKey key = instance.location();
        World world = Bukkit.getWorld(key.world());
        if (world == null || !world.isChunkLoaded(key.chunkX(), key.chunkZ())) {
            return;
        }

        int radius = radius(plugin, instance);
        int budget = Math.max(1, plugin.configManager().robotBlocksPerCycle());
        double cost = plugin.configManager().robotCost()
                * plugin.configManager().consumptionMultiplier();
        Player owner = instance.owner() == null ? null : Bukkit.getPlayer(instance.owner());
        int done = 0;

        for (int y = key.y() - 2; y <= key.y() + 2 && done < budget; y++) {
            for (int x = key.x() - radius; x <= key.x() + radius && done < budget; x++) {
                for (int z = key.z() - radius; z <= key.z() + radius && done < budget; z++) {
                    if (x == key.x() && y == key.y() && z == key.z()) {
                        continue;
                    }
                    if (instance.energy() + 1.0e-9 < cost) {
                        return;
                    }
                    Block block = world.getBlockAt(x, y, z);
                    if (action.run(block, owner)) {
                        instance.energy(Math.max(0.0, instance.energy() - cost));
                        done++;
                    }
                }
            }
        }
    }

    private static boolean passesProtection(@NotNull CircuitCore plugin, @NotNull Block block,
                                            @Nullable Player owner) {
        if (owner == null || !owner.isOnline()) {
            return true;
        }
        BlockBreakEvent event = new BlockBreakEvent(block, owner);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    private static int radius(@NotNull CircuitCore plugin, @NotNull MachineInstance instance) {
        return Math.max(1, plugin.configManager().robotRadius() + instance.upgradeLevel());
    }

    private static boolean isOre(@NotNull Material material) {
        String name = material.name();
        return name.endsWith("_ORE") || material == Material.ANCIENT_DEBRIS
                || material == Material.NETHER_QUARTZ_ORE;
    }

    private static void insert(@NotNull MachineInstance instance, @NotNull MachineType type,
                               @NotNull List<ItemStack> drops) {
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

    /**
     * @return the module display name, or {@code null} when the id is not a module
     */
    public static @Nullable String moduleName(@Nullable String id) {
        if (id == null) {
            return null;
        }
        return switch (id) {
            case MODULE_FARMING -> "Farming";
            case MODULE_WOODCUTTING -> "Woodcutting";
            case MODULE_MINING -> "Mining";
            case MODULE_SORTING -> "Sorting";
            default -> null;
        };
    }
}
