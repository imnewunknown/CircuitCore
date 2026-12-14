package com.circuitcore.machine;

import com.circuitcore.item.ItemRegistry;
import com.circuitcore.util.ItemSerializer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Inventory logic for the Smart Storage machine.
 *
 * <p>Slots {@code 0-7} are optional filters, slot {@code 8} is the sort button and slots
 * {@code 9-53} hold items. Cargo only inserts items that pass the filters; players can always
 * move anything in the panel.</p>
 */
public final class SmartStorage {

    public static final String ID = "smart_storage";
    public static final int SIZE = 54;
    public static final int FILTER_SLOTS = 8;
    public static final int SORT_SLOT = 8;
    public static final int STORAGE_START = 9;
    public static final int STORAGE_END = 54;

    private SmartStorage() {
    }

    /**
     * @return {@code true} for the Smart Storage machine id
     */
    public static boolean isSmartStorage(@NotNull String machineId) {
        return ID.equals(machineId);
    }

    /**
     * @return {@code true} when a filter is set and this item is not part of it
     */
    public static boolean accepts(@NotNull MachineInstance instance, @NotNull ItemStack stack) {
        boolean hasFilter = false;
        for (int slot = 0; slot < FILTER_SLOTS; slot++) {
            ItemStack filter = ItemSerializer.decode(instance.inventory().get(slot));
            if (filter == null || filter.getType().isAir()) {
                continue;
            }
            hasFilter = true;
            if (filter.isSimilar(stack)) {
                return true;
            }
        }
        return !hasFilter;
    }

    /**
     * Inserts a stack into the storage rows, merging before using empty slots.
     *
     * @return the part that did not fit, or {@code null} when everything fit
     */
    public static @Nullable ItemStack insert(@NotNull MachineInstance instance,
                                             @NotNull ItemStack stack) {
        ItemStack remaining = stack.clone();

        for (int slot = STORAGE_START; slot < STORAGE_END && remaining.getAmount() > 0; slot++) {
            ItemStack existing = ItemSerializer.decode(instance.inventory().get(slot));
            if (existing == null || !existing.isSimilar(remaining)) {
                continue;
            }
            int room = existing.getMaxStackSize() - existing.getAmount();
            if (room <= 0) {
                continue;
            }
            int moved = Math.min(room, remaining.getAmount());
            existing.setAmount(existing.getAmount() + moved);
            instance.inventory().put(slot, ItemSerializer.encode(existing));
            remaining.setAmount(remaining.getAmount() - moved);
        }

        for (int slot = STORAGE_START; slot < STORAGE_END && remaining.getAmount() > 0; slot++) {
            ItemStack existing = ItemSerializer.decode(instance.inventory().get(slot));
            if (existing != null && !existing.getType().isAir()) {
                continue;
            }
            instance.inventory().put(slot, ItemSerializer.encode(remaining));
            remaining.setAmount(0);
        }

        return remaining.getAmount() <= 0 ? null : remaining;
    }

    /**
     * Merges identical stacks and sorts the storage rows by item id.
     */
    public static void sort(@NotNull MachineInstance instance, @NotNull ItemRegistry items) {
        Map<String, ItemStack> merged = new LinkedHashMap<>();
        for (int slot = STORAGE_START; slot < STORAGE_END; slot++) {
            ItemStack stack = ItemSerializer.decode(instance.inventory().get(slot));
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            String id = items.idOf(stack);
            String group = id == null ? stack.getType().name() : id;
            ItemStack existing = merged.get(group);
            if (existing == null) {
                merged.put(group, stack.clone());
            } else if (existing.isSimilar(stack)) {
                int max = existing.getMaxStackSize();
                int moved = Math.min(stack.getAmount(), max - existing.getAmount());
                existing.setAmount(existing.getAmount() + moved);
                if (stack.getAmount() > moved) {
                    stack.setAmount(stack.getAmount() - moved);
                    merged.put(group + "#" + slot, stack);
                }
            } else {
                merged.put(group + "#" + slot, stack);
            }
        }

        List<Map.Entry<String, ItemStack>> entries = new ArrayList<>(merged.entrySet());
        entries.sort(Comparator.comparing(Map.Entry::getKey));

        for (int slot = STORAGE_START; slot < STORAGE_END; slot++) {
            instance.inventory().remove(slot);
        }
        int slot = STORAGE_START;
        for (Map.Entry<String, ItemStack> entry : entries) {
            if (slot >= STORAGE_END) {
                break;
            }
            instance.inventory().put(slot++, ItemSerializer.encode(entry.getValue()));
        }
    }
}
