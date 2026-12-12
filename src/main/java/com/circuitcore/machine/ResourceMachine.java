package com.circuitcore.machine;

import com.circuitcore.util.ItemSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Automatic miners, generators and farms.
 *
 * <p>Unlike a {@link MachineProcessor} these machines need no input items: they use their
 * energy buffer to produce a drop into the output row. Progress is stored in the shared
 * {@code progress} field so panels and holograms show a live percentage.</p>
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

        double step = Math.max(1, tickPeriod) / (double) profile.ticks();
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

        if (!addOutput(instance, type, profile)) {
            instance.progress(1.0);
            return;
        }

        instance.energy(Math.max(0.0, instance.energy() - cost));
        instance.progress(0.0);
    }

    /**
     * @return the energy cost of one finished drop
     */
    public static double costOf(@NotNull String machineId) {
        Profile profile = profile(machineId);
        return profile == null ? 0.0 : profile.energy();
    }

    /**
     * @return a short status verb such as {@code Mining} or {@code Generating}
     */
    public static @NotNull String verb(@NotNull String machineId) {
        Profile profile = profile(machineId);
        return profile == null ? "Working" : profile.verb();
    }

    /**
     * @return the resource a quarry produces, or {@code all resources} for a generator
     */
    public static @NotNull String describe(@NotNull String machineId) {
        Profile profile = profile(machineId);
        if (profile == null) {
            return "";
        }
        return profile.drops().size() == 1
                ? pretty(profile.drops().get(0).material())
                : "every resource";
    }

    private static boolean addOutput(MachineInstance instance, MachineType type, Profile profile) {
        Material material = pick(profile.drops());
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

        map.put("stone_quarry", simple(40, 25, "Mining", Material.COBBLESTONE));
        map.put("coal_quarry", simple(50, 45, "Mining", Material.COAL));
        map.put("copper_quarry", simple(60, 65, "Mining", Material.RAW_COPPER));
        map.put("iron_quarry", simple(80, 85, "Mining", Material.RAW_IRON));
        map.put("quartz_quarry", simple(70, 80, "Mining", Material.QUARTZ));
        map.put("redstone_quarry", simple(90, 100, "Mining", Material.REDSTONE));
        map.put("lapis_quarry", simple(110, 120, "Mining", Material.LAPIS_LAZULI));
        map.put("gold_quarry", simple(120, 140, "Mining", Material.RAW_GOLD));
        map.put("diamond_quarry", simple(200, 300, "Mining", Material.DIAMOND));
        map.put("emerald_quarry", simple(220, 320, "Mining", Material.EMERALD));

        map.put("auto_farm", new Profile(40, 60.0, "Harvesting", List.of(
                new Drop(Material.WHEAT, 30),
                new Drop(Material.CARROT, 14),
                new Drop(Material.POTATO, 14),
                new Drop(Material.BEETROOT, 10),
                new Drop(Material.SUGAR_CANE, 10),
                new Drop(Material.PUMPKIN, 6),
                new Drop(Material.MELON_SLICE, 6),
                new Drop(Material.COCOA_BEANS, 4),
                new Drop(Material.SWEET_BERRIES, 3),
                new Drop(Material.BAMBOO, 3)
        )));

        map.put("resource_generator_mk1", new Profile(100, 100.0, "Generating", generatorDrops(
                28, 18, 14, 14, 8, 7, 4, 4, 2, 1)));
        map.put("resource_generator_mk2", new Profile(80, 150.0, "Generating", generatorDrops(
                18, 14, 12, 12, 10, 10, 8, 8, 5, 3)));
        map.put("resource_generator_mk3", new Profile(60, 220.0, "Generating", generatorDrops(
                10, 8, 8, 8, 10, 12, 12, 12, 10, 10)));

        return Map.copyOf(map);
    }

    private static Profile simple(int ticks, double energy, String verb, Material drop) {
        return new Profile(ticks, energy, verb, List.of(new Drop(drop, 1)));
    }

    private static List<Drop> generatorDrops(int cobble, int coal, int copper, int iron,
                                             int quartz, int redstone, int lapis, int gold,
                                             int diamond, int emerald) {
        return List.of(
                new Drop(Material.COBBLESTONE, cobble),
                new Drop(Material.COAL, coal),
                new Drop(Material.RAW_COPPER, copper),
                new Drop(Material.RAW_IRON, iron),
                new Drop(Material.QUARTZ, quartz),
                new Drop(Material.REDSTONE, redstone),
                new Drop(Material.LAPIS_LAZULI, lapis),
                new Drop(Material.RAW_GOLD, gold),
                new Drop(Material.DIAMOND, diamond),
                new Drop(Material.EMERALD, emerald)
        );
    }

    private static @NotNull String pretty(@NotNull Material material) {
        String[] words = material.name().toLowerCase(Locale.ROOT).split("_");
        StringBuilder text = new StringBuilder();
        for (String word : words) {
            if (text.length() > 0) {
                text.append(' ');
            }
            text.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return text.toString();
    }

    private record Drop(@NotNull Material material, int weight) {
    }

    private record Profile(int ticks, double energy, @NotNull String verb,
                           @NotNull List<Drop> drops) {
    }
}
