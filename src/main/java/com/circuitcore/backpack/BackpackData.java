package com.circuitcore.backpack;

import com.circuitcore.CircuitCore;
import com.google.gson.Gson;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reads and writes Industrial Backpack contents inside the item's persistent data.
 *
 * <p>Slots are stored as a JSON map of slot index to serialized stack, so contents travel
 * with the item across restarts, drops and shulker boxes.</p>
 */
public final class BackpackData {

    public static final String ITEM_ID = "industrial_backpack";
    public static final int SIZE = 27;

    private static final Gson GSON = new Gson();

    private BackpackData() {
    }

    /**
     * @return the persistent data key holding the backpack contents
     */
    public static @NotNull NamespacedKey key(@NotNull CircuitCore plugin) {
        return new NamespacedKey(plugin, "backpack");
    }

    /**
     * @return the backpack's slots copied from the stack, never {@code null}
     */
    public static @NotNull Map<Integer, String> read(@NotNull CircuitCore plugin,
                                                     @Nullable ItemStack stack) {
        Map<Integer, String> slots = new LinkedHashMap<>();
        ItemMeta meta = metaOf(stack);
        if (meta == null) {
            return slots;
        }
        String raw = meta.getPersistentDataContainer().get(key(plugin), PersistentDataType.STRING);
        if (raw == null || raw.isBlank()) {
            return slots;
        }
        try {
            Payload payload = GSON.fromJson(raw, Payload.class);
            if (payload == null || payload.slots == null) {
                return slots;
            }
            for (Map.Entry<String, String> entry : payload.slots.entrySet()) {
                try {
                    int slot = Integer.parseInt(entry.getKey());
                    if (slot >= 0 && slot < SIZE && entry.getValue() != null) {
                        slots.put(slot, entry.getValue());
                    }
                } catch (NumberFormatException ignored) {
                    // ignore malformed slot entries
                }
            }
        } catch (RuntimeException ignored) {
            // corrupted payload reads as an empty backpack instead of crashing
        }
        return slots;
    }

    /**
     * Writes slots into the stack's persistent data.
     */
    public static void write(@NotNull CircuitCore plugin, @NotNull ItemStack stack,
                             @NotNull Map<Integer, String> slots) {
        ItemMeta meta = metaOf(stack);
        if (meta == null) {
            return;
        }
        Payload payload = new Payload();
        for (Map.Entry<Integer, String> entry : slots.entrySet()) {
            int slot = entry.getKey();
            if (slot >= 0 && slot < SIZE && entry.getValue() != null) {
                payload.slots.put(Integer.toString(slot), entry.getValue());
            }
        }
        meta.getPersistentDataContainer().set(key(plugin), PersistentDataType.STRING,
                GSON.toJson(payload));
        stack.setItemMeta(meta);
    }

    private static @Nullable ItemMeta metaOf(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return null;
        }
        return stack.getItemMeta();
    }

    /**
     * JSON payload shape; a mutable field keeps Gson happy.
     */
    private static final class Payload {
        Map<String, String> slots = new LinkedHashMap<>();
    }
}
