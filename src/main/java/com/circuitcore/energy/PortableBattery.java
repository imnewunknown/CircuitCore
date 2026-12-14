package com.circuitcore.energy;

import com.circuitcore.core.ConfigManager;
import com.circuitcore.item.ItemRegistry;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Charge stored inside the Portable Battery item.
 *
 * <p>The charge lives in the item's persistent data container, so it survives inventory moves,
 * chests and restarts without adding a new persisted machine field.</p>
 */
public final class PortableBattery {

    public static final String ID = "portable_battery";

    private static final NamespacedKey CHARGE =
            Objects.requireNonNull(NamespacedKey.fromString("circuitcore:charge"));

    private PortableBattery() {
    }

    /**
     * @return {@code true} when the stack is a Portable Battery
     */
    public static boolean isBattery(@NotNull ItemRegistry items, @Nullable ItemStack stack) {
        return ID.equals(items.idOf(stack));
    }

    /**
     * @return stored CE, {@code 0} when the tag is missing
     */
    public static double charge(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return 0.0;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return 0.0;
        }
        Double stored = meta.getPersistentDataContainer().get(CHARGE, PersistentDataType.DOUBLE);
        return stored == null ? 0.0 : Math.max(0.0, stored);
    }

    /**
     * Writes the charge back into the item and refreshes its lore.
     */
    public static void charge(@NotNull ItemStack stack, double charge) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return;
        }
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(CHARGE, PersistentDataType.DOUBLE, Math.max(0.0, charge));
        stack.setItemMeta(meta);
    }

    /**
     * @return the configured storage limit of one battery
     */
    public static double capacity(@NotNull ConfigManager config) {
        return Math.max(1.0, config.portableBatteryCapacity());
    }
}
