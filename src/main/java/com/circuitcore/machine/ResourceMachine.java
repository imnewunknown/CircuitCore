package com.circuitcore.machine;

import com.circuitcore.util.ItemSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Automatic miners and farms.
 *
 * <p>Unlike a {@link MachineProcessor} these machines need no input items: they use their
 * energy buffer to produce a random weighted drop into the output row. Progress is stored
 * in the shared {@code progress} field so panels and holograms show a live percentage.</p>
 */
public final class ResourceMachine {

    private static final Profile QUARRY = new Profile(60, 120.0, List.of(
            new Drop(Material.COBBLESTONE, 30),
            new Drop(Material.GRAVEL, 12),
            new Drop(Material.SAND, 10),
            new Drop(Material.CLAY_BALL, 8),
            new Drop(Material.COAL, 10),
            new Drop(Material.RAW_IRON, 8),
            new Drop(Material.RAW_COPPER, 8),
            new Drop(Material.RAW_GOLD, 4),
            new Drop(Material.REDSTONE, 5),
            new Drop(Material.LAPIS_LAZULI, 3),
            new Drop(Material.QUARTZ, 3),
            new Drop(Material.DIAMOND, 1)
    ));

    private static final Profile FARM = new Profile(40, 60.0, List.of(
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
    ));

    private ResourceMachine() {
    }

    /**
     * @return {@code true} if this machine is driven by {@link #tick} instead of the processor
     */
    public static boolean supports(@NotNull String machineId) {
        return profile(machineId) != null;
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
        return switch (machineId) {
            case "quarry" -> QUARRY;
            case "auto_farm" -> FARM;
            default -> null;
        };
    }

    private record Drop(@NotNull Material material, int weight) {
    }

    private record Profile(int ticks, double energy, @NotNull List<Drop> drops) {
    }
}
