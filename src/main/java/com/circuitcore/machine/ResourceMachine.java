package com.circuitcore.machine;

import com.circuitcore.util.ItemSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Automatic finders and resource generators.
 *
 * <p>Unlike a {@link MachineProcessor} these machines need no input items: they use their
 * energy buffer to produce a drop into the output row. Progress is stored in the shared
 * {@code progress} field so panels and holograms show a live percentage.</p>
 *
 * <p>Every resource has a Basic finder that guarantees its own drop and an Advanced finder
 * that cycles faster, produces two items per cycle and also rolls every lower resource.</p>
 */
public final class ResourceMachine {

    private static final Map<String, Profile> PROFILES = profiles();

    private ResourceMachine() {
    }

    /**
     * @return {@code true} if this machine is driven by {@link #tick} instead of the processor
     */
    public static boolean supports(@NotNull String machineId) {
        return PROFILES.containsKey(machineId);
    }

    /**
     * Advances an automatic resource machine by one energy tick.
     */
    public static void tick(@NotNull MachineInstance instance, @NotNull MachineType type,
                            int tickPeriod, double costMultiplier) {
        Profile profile = profile(type.id());
        if (profile == null || type.outputSlots() <= 0) {
            return;
        }

        double step = Math.max(1, tickPeriod) * MachineUpgrades.speed(instance)
                / (double) profile.ticks();
        double next = Math.min(1.0, instance.progress() + step);
        instance.progress(next);
        if (next < 1.0) {
            return;
        }

        double cost = profile.energy() * Math.max(0.0, costMultiplier);
        if (instance.energy() + 1.0e-9 < cost) {
            instance.progress(1.0);
            return;
        }

        int added = addOutput(instance, type, profile);
        if (added <= 0) {
            instance.progress(1.0);
            return;
        }
        if (added < profile.yield()) {
            // Only part of the yield fit: finish the cycle and charge for what was produced
            // instead of charging full cost and dropping the rest.
            double partial = cost * (added / (double) profile.yield());
            instance.energy(Math.max(0.0, instance.energy() - partial));
            instance.progress(0.0);
            return;
        }

        instance.energy(Math.max(0.0, instance.energy() - cost));
        instance.progress(0.0);
    }

    /**
     * @return the energy cost of one finished cycle
     */
    public static double costOf(@NotNull String machineId) {
        Profile profile = profile(machineId);
        return profile == null ? 0.0 : profile.energy();
    }

    /**
     * @return the number of items produced per cycle
     */
    public static int yieldOf(@NotNull String machineId) {
        Profile profile = profile(machineId);
        return profile == null ? 0 : profile.yield();
    }

    /**
     * @return a short status verb such as {@code Mining} or {@code Generating}
     */
    public static @NotNull String verb(@NotNull String machineId) {
        Profile profile = profile(machineId);
        return profile == null ? "Working" : profile.verb();
    }

    /**
     * @return the resources this machine produces, for tooltips
     */
    public static @NotNull String describe(@NotNull String machineId) {
        Profile profile = profile(machineId);
        return profile == null ? "" : profile.label();
    }

    private static int addOutput(MachineInstance instance, MachineType type, Profile profile) {
        int moved = 0;
        for (int i = 0; i < profile.yield(); i++) {
            if (!addOne(instance, type, pick(profile.drops()))) {
                break;
            }
            moved++;
        }
        return moved;
    }

    private static boolean addOne(MachineInstance instance, MachineType type, Material material) {
        ItemStack sample = new ItemStack(material);
        int maxStack = sample.getMaxStackSize();
        int start = type.inputSlots();
        int end = start + type.outputSlots();

        for (int slot = start; slot < end; slot++) {
            ItemStack existing = ItemSerializer.decode(instance.inventory().get(slot));
            if (existing == null || existing.getType().isAir()) {
                instance.inventory().put(slot, ItemSerializer.encode(sample));
                return true;
            }
            if (existing.isSimilar(sample) && existing.getAmount() < maxStack) {
                existing.setAmount(existing.getAmount() + 1);
                instance.inventory().put(slot, ItemSerializer.encode(existing));
                return true;
            }
        }
        return false;
    }

    private static @NotNull Material pick(@NotNull List<Drop> drops) {
        int total = 0;
        for (Drop drop : drops) {
            total += drop.weight();
        }
        int roll = ThreadLocalRandom.current().nextInt(total);
        for (Drop drop : drops) {
            roll -= drop.weight();
            if (roll < 0) {
                return drop.material();
            }
        }
        return drops.get(drops.size() - 1).material();
    }

    private static @Nullable Profile profile(@NotNull String machineId) {
        return PROFILES.get(machineId);
    }

    private static Map<String, Profile> profiles() {
        Map<String, Profile> map = new LinkedHashMap<>();

        // Basic finders: one guaranteed drop of their own resource.
        map.put("stone_finder_basic", basic(40, 25, "cobblestone", Material.COBBLESTONE));
        map.put("coal_finder_basic", basic(50, 45, "coal", Material.COAL));
        map.put("copper_finder_basic", basic(60, 65, "copper", Material.RAW_COPPER));
        map.put("iron_finder_basic", basic(80, 85, "iron", Material.RAW_IRON));
        map.put("quartz_finder_basic", basic(70, 80, "quartz", Material.QUARTZ));
        map.put("redstone_finder_basic", basic(90, 100, "redstone", Material.REDSTONE));
        map.put("lapis_finder_basic", basic(110, 120, "lapis", Material.LAPIS_LAZULI));
        map.put("gold_finder_basic", basic(120, 140, "gold", Material.RAW_GOLD));
        map.put("diamond_finder_basic", basic(200, 300, "diamond", Material.DIAMOND));
        map.put("emerald_finder_basic", basic(220, 320, "emerald", Material.EMERALD));

        // Advanced finders: faster, two items per cycle and lower resources too.
        map.put("stone_finder_advanced", advanced(32, 40, "cobblestone",
                drop(Material.COBBLESTONE, 1)));
        map.put("coal_finder_advanced", advanced(40, 70, "coal and cobblestone",
                drop(Material.COAL, 70), drop(Material.COBBLESTONE, 30)));
        map.put("copper_finder_advanced", advanced(50, 110, "copper and lower ores",
                drop(Material.RAW_COPPER, 55), drop(Material.COAL, 25),
                drop(Material.COBBLESTONE, 20)));
        map.put("iron_finder_advanced", advanced(65, 150, "iron and lower ores",
                drop(Material.RAW_IRON, 50), drop(Material.RAW_COPPER, 20),
                drop(Material.COAL, 15), drop(Material.COBBLESTONE, 15)));
        map.put("quartz_finder_advanced", advanced(60, 140, "quartz and lower ores",
                drop(Material.QUARTZ, 45), drop(Material.RAW_IRON, 18),
                drop(Material.RAW_COPPER, 14), drop(Material.COAL, 13),
                drop(Material.COBBLESTONE, 10)));
        map.put("redstone_finder_advanced", advanced(75, 175, "redstone and lower ores",
                drop(Material.REDSTONE, 40), drop(Material.QUARTZ, 18),
                drop(Material.RAW_IRON, 14), drop(Material.RAW_COPPER, 12),
                drop(Material.COAL, 9), drop(Material.COBBLESTONE, 7)));
        map.put("lapis_finder_advanced", advanced(90, 210, "lapis and lower ores",
                drop(Material.LAPIS_LAZULI, 38), drop(Material.REDSTONE, 18),
                drop(Material.QUARTZ, 15), drop(Material.RAW_IRON, 10),
                drop(Material.RAW_COPPER, 8), drop(Material.COAL, 6),
                drop(Material.COBBLESTONE, 5)));
        map.put("gold_finder_advanced", advanced(100, 245, "gold and lower ores",
                drop(Material.RAW_GOLD, 36), drop(Material.LAPIS_LAZULI, 16),
                drop(Material.REDSTONE, 14), drop(Material.QUARTZ, 12),
                drop(Material.RAW_IRON, 9), drop(Material.RAW_COPPER, 6),
                drop(Material.COAL, 4), drop(Material.COBBLESTONE, 3)));
        map.put("diamond_finder_advanced", advanced(170, 520, "diamond and lower ores",
                drop(Material.DIAMOND, 32), drop(Material.RAW_GOLD, 15),
                drop(Material.LAPIS_LAZULI, 13), drop(Material.REDSTONE, 12),
                drop(Material.QUARTZ, 10), drop(Material.RAW_IRON, 8),
                drop(Material.RAW_COPPER, 6), drop(Material.COAL, 2),
                drop(Material.COBBLESTONE, 2)));
        map.put("emerald_finder_advanced", advanced(190, 560, "emerald and lower ores",
                drop(Material.EMERALD, 30), drop(Material.DIAMOND, 15),
                drop(Material.RAW_GOLD, 13), drop(Material.LAPIS_LAZULI, 12),
                drop(Material.REDSTONE, 11), drop(Material.QUARTZ, 8),
                drop(Material.RAW_IRON, 5), drop(Material.RAW_COPPER, 3),
                drop(Material.COAL, 2), drop(Material.COBBLESTONE, 1)));

        map.put("resource_generator_mk1", new Profile(100, 100.0, "Generating",
                "every resource", 1, generatorDrops(28, 18, 14, 14, 8, 7, 4, 4, 2, 1)));
        map.put("resource_generator_mk2", new Profile(80, 150.0, "Generating",
                "every resource", 1, generatorDrops(18, 14, 12, 12, 10, 10, 8, 8, 5, 3)));
        map.put("resource_generator_mk3", new Profile(60, 220.0, "Generating",
                "every resource", 2, generatorDrops(10, 8, 8, 8, 10, 12, 12, 12, 10, 10)));

        return Map.copyOf(map);
    }

    private static Profile basic(int ticks, double energy, String label, Material drop) {
        return new Profile(ticks, energy, "Searching", label, 1, List.of(drop(drop, 1)));
    }

    private static Profile advanced(int ticks, double energy, String label, Drop... drops) {
        return new Profile(ticks, energy, "Searching", label, 2, List.of(drops));
    }

    private static Drop drop(Material material, int weight) {
        return new Drop(material, weight);
    }

    private static List<Drop> generatorDrops(int cobble, int coal, int copper, int iron,
                                             int quartz, int redstone, int lapis, int gold,
                                             int diamond, int emerald) {
        return List.of(
                drop(Material.COBBLESTONE, cobble),
                drop(Material.COAL, coal),
                drop(Material.RAW_COPPER, copper),
                drop(Material.RAW_IRON, iron),
                drop(Material.QUARTZ, quartz),
                drop(Material.REDSTONE, redstone),
                drop(Material.LAPIS_LAZULI, lapis),
                drop(Material.RAW_GOLD, gold),
                drop(Material.DIAMOND, diamond),
                drop(Material.EMERALD, emerald)
        );
    }

    private record Drop(@NotNull Material material, int weight) {
    }

    private record Profile(int ticks, double energy, @NotNull String verb,
                           @NotNull String label, int yield, @NotNull List<Drop> drops) {
    }
}
