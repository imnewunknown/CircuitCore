package com.circuitcore.util;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

/**
 * Serializes item stacks to a Base64 string so machine inventories survive restarts.
 *
 * <p>The format is Bukkit's own object stream, which keeps item metadata, enchantments and
 * our persistent data container intact. It is only guaranteed to be readable by the same
 * server version, which matches how the JSON machine files are versioned.</p>
 */
public final class ItemSerializer {

    private ItemSerializer() {
    }

    /**
     * @return encoded stack, or {@code null} for {@code null}/air input
     */
    @SuppressWarnings("deprecation")
    public static @Nullable String encode(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return null;
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (BukkitObjectOutputStream output = new BukkitObjectOutputStream(bytes)) {
                output.writeObject(stack);
            }
            return Base64.getEncoder().encodeToString(bytes.toByteArray());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not serialize item stack", exception);
        }
    }

    /**
     * @return the decoded stack, or {@code null} when the payload is missing/invalid
     */
    @SuppressWarnings("deprecation")
    public static @Nullable ItemStack decode(@Nullable String data) {
        if (data == null || data.isBlank()) {
            return null;
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(data);
            try (BukkitObjectInputStream input =
                         new BukkitObjectInputStream(new ByteArrayInputStream(bytes))) {
                Object value = input.readObject();
                return value instanceof ItemStack stack ? stack : null;
            }
        } catch (IOException | ClassNotFoundException | IllegalArgumentException exception) {
            return null;
        }
    }

    /**
     * @return a best-effort display form, used by debug output
     */
    public static @NotNull String describe(@Nullable String data) {
        ItemStack stack = decode(data);
        return stack == null ? "empty" : stack.getType() + " x" + stack.getAmount();
    }
}
