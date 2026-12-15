package com.circuitcore.machine;

import com.circuitcore.CircuitCore;
import com.circuitcore.util.ItemSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Vanilla-material machines: the Industrial Crusher doubles raw ore into ingots and the
 * Electric Furnace smelts ores, blocks, food and logs much faster than a vanilla furnace.
 *
 * <p>Both machines share the same simple cycle: one accepted item is consumed from an input
 * slot, progress is driven by CE and upgrade speed, and the result is written into the
 * output row. They only accept plain vanilla items, never CircuitCore custom items.</p>
 */
public final class VanillaProcessor {

    public static final String CRUSHER = "crusher";
    public static final String ELECTRIC_FURNACE = "electric_furnace";

    private static final Map<Material, Yield> CRUSHING = crushingTable();
    private static final Map<Material, Yield> SMELTING = smeltingTable();

    private VanillaProcessor() {
    }

    /**
     * @return {@code true} for the Crusher or Electric Furnace machine id
     */
    public static boolean supports(@NotNull String machineId) {
        return CRUSHER.equals(machineId) || ELECTRIC_FURNACE.equals(machineId);
    }

    /**
     * @return {@code true} when this machine accepts the given plain vanilla material
     */
    public static boolean accepts(@NotNull String machineId, @Nullable String customId,
                                  @NotNull Material material) {
        if (customId != null) {
            return false;
        }
        return tableFor(machineId).containsKey(material);
    }

    /**
     * Advances one conversion cycle for the machine.
     */
    public static void tick(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                            @NotNull MachineType type) {
        if (!supports(type.id()) || type.inputSlots() <= 0 || type.outputSlots() <= 0) {
            return;
        }
        Map<Material, Yield> table = tableFor(type.id());

        ItemStack[] slots = new ItemStack[type.inputSlots() + type.outputSlots()];
        for (int slot = 0; slot < slots.length; slot++) {
            slots[slot] = ItemSerializer.decode(instance.inventory().get(slot));
        }
        boolean changed = false;

        Yield active = null;
        Material activeMaterial = null;
        if (instance.recipeId() != null) {
            try {
                activeMaterial = Material.valueOf(instance.recipeId());
                active = table.get(activeMaterial);
            } catch (IllegalArgumentException ignored) {
                active = null;
            }
            if (active == null) {
                instance.progress(0.0);
                instance.recipeId(null);
            }
        }

        if (active == null) {
            if (instance.progress() != 0.0) {
                instance.progress(0.0);
                changed = true;
            }
            for (int slot = 0; slot < type.inputSlots(); slot++) {
                ItemStack stack = slots[slot];
                if (stack == null || stack.getType().isAir()) {
                    continue;
                }
                String customId = plugin.itemRegistry().idOf(stack);
                if (customId != null) {
                    continue;
                }
                Yield yield = table.get(stack.getType());
                if (yield == null) {
                    continue;
                }
                if (!canAdd(slots, type, yield.output, yield.amount())) {
                    return;
                }
                active = yield;
                activeMaterial = stack.getType();
                stack.setAmount(stack.getAmount() - 1);
                if (stack.getAmount() <= 0) {
                    slots[slot] = null;
                }
                instance.recipeId(activeMaterial.name());
                instance.progress(0.0);
                changed = true;
                break;
            }
            if (active == null) {
                if (changed) {
                    write(instance, type, slots);
                }
                return;
            }
        }

        double baseEnergy = CRUSHER.equals(type.id())
                ? plugin.configManager().crusherEnergy()
                : plugin.configManager().furnaceEnergy();
        int baseTicks = CRUSHER.equals(type.id())
                ? plugin.configManager().crusherTicks()
                : plugin.configManager().furnaceTicks();
        double step = Math.max(1, plugin.configManager().tickPeriod())
                * MachineUpgrades.speed(instance) / (double) Math.max(1, baseTicks);
        double next = Math.min(1.0, instance.progress() + step);
        double cost = (next - instance.progress()) * baseEnergy
                * Math.max(0.0, plugin.configManager().consumptionMultiplier());
        if (cost > instance.energy() + 1.0e-9) {
            if (changed) {
                write(instance, type, slots);
            }
            return;
        }

        instance.energy(Math.max(0.0, instance.energy() - cost));
        instance.progress(next);

        if (next >= 1.0) {
            if (!canAdd(slots, type, active.output, active.amount())) {
                instance.progress(1.0);
                if (changed) {
                    write(instance, type, slots);
                }
                return;
            }
            addOutput(slots, type, active.output, active.amount());
            instance.progress(0.0);
            instance.recipeId(null);
            changed = true;
        }

        if (changed) {
            write(instance, type, slots);
        }
    }

    /**
     * @return total number of pure vanilla conversions offered by both machines
     */
    public static int recipeCount() {
        return CRUSHING.size() + SMELTING.size();
    }

    private static Map<Material, Yield> tableFor(@NotNull String machineId) {
        return ELECTRIC_FURNACE.equals(machineId) ? SMELTING : CRUSHING;
    }

    private static boolean canAdd(ItemStack[] slots, MachineType type, Material material,
                                  int amount) {
        ItemStack sample = new ItemStack(material);
        int max = sample.getMaxStackSize();
        int room = 0;
        int start = type.inputSlots();
        int end = start + type.outputSlots();
        for (int slot = start; slot < end; slot++) {
            ItemStack existing = slots[slot];
            if (existing == null || existing.getType().isAir()) {
                room += max;
            } else if (existing.isSimilar(sample)) {
                room += max - existing.getAmount();
            }
            if (room >= amount) {
                return true;
            }
        }
        return false;
    }

    private static void addOutput(ItemStack[] slots, MachineType type, Material material,
                                  int amount) {
        ItemStack sample = new ItemStack(material);
        int max = sample.getMaxStackSize();
        int remaining = amount;
        int start = type.inputSlots();
        int end = start + type.outputSlots();
        for (int slot = start; slot < end && remaining > 0; slot++) {
            ItemStack existing = slots[slot];
            if (existing == null || existing.getType().isAir()) {
                int add = Math.min(remaining, max);
                ItemStack stack = sample.clone();
                stack.setAmount(add);
                slots[slot] = stack;
                remaining -= add;
            } else if (existing.isSimilar(sample)) {
                int add = Math.min(remaining, max - existing.getAmount());
                if (add > 0) {
                    existing.setAmount(existing.getAmount() + add);
                    remaining -= add;
                }
            }
        }
    }

    private static void write(MachineInstance instance, MachineType type, ItemStack[] slots) {
        int count = type.inputSlots() + type.outputSlots();
        for (int slot = 0; slot < count; slot++) {
            String encoded = ItemSerializer.encode(slots[slot]);
            if (encoded == null) {
                instance.inventory().remove(slot);
            } else {
                instance.inventory().put(slot, encoded);
            }
        }
    }

    private static Map<Material, Yield> crushingTable() {
        Map<Material, Yield> map = new EnumMap<>(Material.class);
        map.put(Material.RAW_IRON, new Yield(Material.IRON_INGOT, 2));
        map.put(Material.RAW_GOLD, new Yield(Material.GOLD_INGOT, 2));
        map.put(Material.RAW_COPPER, new Yield(Material.COPPER_INGOT, 2));
        return Map.copyOf(map);
    }

    private static Map<Material, Yield> smeltingTable() {
        Map<Material, Yield> map = new EnumMap<>(Material.class);
        smelt(map, Material.RAW_IRON, Material.IRON_INGOT);
        smelt(map, Material.IRON_ORE, Material.IRON_INGOT);
        smelt(map, Material.DEEPSLATE_IRON_ORE, Material.IRON_INGOT);
        smelt(map, Material.RAW_GOLD, Material.GOLD_INGOT);
        smelt(map, Material.GOLD_ORE, Material.GOLD_INGOT);
        smelt(map, Material.DEEPSLATE_GOLD_ORE, Material.GOLD_INGOT);
        smelt(map, Material.NETHER_GOLD_ORE, Material.GOLD_INGOT);
        smelt(map, Material.RAW_COPPER, Material.COPPER_INGOT);
        smelt(map, Material.COPPER_ORE, Material.COPPER_INGOT);
        smelt(map, Material.DEEPSLATE_COPPER_ORE, Material.COPPER_INGOT);
        smelt(map, Material.COAL_ORE, Material.COAL);
        smelt(map, Material.DEEPSLATE_COAL_ORE, Material.COAL);
        smelt(map, Material.DIAMOND_ORE, Material.DIAMOND);
        smelt(map, Material.DEEPSLATE_DIAMOND_ORE, Material.DIAMOND);
        smelt(map, Material.EMERALD_ORE, Material.EMERALD);
        smelt(map, Material.DEEPSLATE_EMERALD_ORE, Material.EMERALD);
        smelt(map, Material.LAPIS_ORE, Material.LAPIS_LAZULI);
        smelt(map, Material.DEEPSLATE_LAPIS_ORE, Material.LAPIS_LAZULI);
        smelt(map, Material.REDSTONE_ORE, Material.REDSTONE);
        smelt(map, Material.DEEPSLATE_REDSTONE_ORE, Material.REDSTONE);
        smelt(map, Material.NETHER_QUARTZ_ORE, Material.QUARTZ);
        smelt(map, Material.ANCIENT_DEBRIS, Material.NETHERITE_SCRAP);
        smelt(map, Material.SAND, Material.GLASS);
        smelt(map, Material.RED_SAND, Material.GLASS);
        smelt(map, Material.COBBLESTONE, Material.STONE);
        smelt(map, Material.STONE, Material.SMOOTH_STONE);
        smelt(map, Material.NETHERRACK, Material.NETHER_BRICK);
        smelt(map, Material.CLAY_BALL, Material.BRICK);
        smelt(map, Material.BEEF, Material.COOKED_BEEF);
        smelt(map, Material.PORKCHOP, Material.COOKED_PORKCHOP);
        smelt(map, Material.CHICKEN, Material.COOKED_CHICKEN);
        smelt(map, Material.MUTTON, Material.COOKED_MUTTON);
        smelt(map, Material.RABBIT, Material.COOKED_RABBIT);
        smelt(map, Material.COD, Material.COOKED_COD);
        smelt(map, Material.SALMON, Material.COOKED_SALMON);
        smelt(map, Material.POTATO, Material.BAKED_POTATO);
        smelt(map, Material.KELP, Material.DRIED_KELP);
        for (Material material : Material.values()) {
            if (isLog(material)) {
                map.put(material, new Yield(Material.CHARCOAL, 1));
            }
        }
        return Map.copyOf(map);
    }

    private static void smelt(Map<Material, Yield> map, Material input, Material output) {
        map.put(input, new Yield(output, 1));
    }

    private static boolean isLog(@NotNull Material material) {
        String name = material.name();
        return name.endsWith("_LOG") || name.endsWith("_WOOD")
                || name.endsWith("_STEM") || name.endsWith("_HYPHAE");
    }

    private record Yield(@NotNull Material output, int amount) {
    }
}
