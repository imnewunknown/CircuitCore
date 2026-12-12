package com.circuitcore.item;

import com.circuitcore.core.ConfigManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds CircuitCore items and reads their persistent data.
 *
 * <p>The {@code cc:item} key is the source of truth for item identity; the material of a
 * {@link ItemStack} is only cosmetic.</p>
 */
public final class ItemBuilder {

    private final NamespacedKey itemKey;
    private final NamespacedKey tierKey;
    private final ConfigManager config;

    public ItemBuilder(@NotNull ConfigManager config, @NotNull NamespacedKey itemKey,
                       @NotNull NamespacedKey tierKey) {
        this.config = config;
        this.itemKey = itemKey;
        this.tierKey = tierKey;
    }

    /**
     * Builds a new stack for the given definition.
     *
     * @param key    item definition
     * @param amount stack size, clamped to {@code 1..64}
     * @return a fresh item stack carrying the {@code cc:item} tag
     */
    public @NotNull ItemStack build(@NotNull ItemKey key, int amount) {
        int size = Math.max(1, Math.min(64, amount));
        ItemStack stack = new ItemStack(key.material(), size);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return stack;
        }

        meta.displayName(Component.text(key.display(), tierColor(key.tier()))
                .decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("CircuitCore", NamedTextColor.DARK_GRAY)
                .append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Tier " + key.tier(), NamedTextColor.GRAY))
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("ID: " + key.id(), NamedTextColor.DARK_GRAY)
                .decoration(TextDecoration.ITALIC, false));
        lore.addAll(ItemLore.describe(key, config.generatorMultiplier(),
                config.consumptionMultiplier()));
        meta.lore(lore);

        if (key.customModelData() > 0) {
            meta.setCustomModelData(key.customModelData());
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(itemKey, PersistentDataType.STRING, key.id());
        pdc.set(tierKey, PersistentDataType.INTEGER, key.tier());

        if (GearItems.isGear(key.id())) {
            GearItems.apply(meta, key, itemKey);
        }

        stack.setItemMeta(meta);
        return stack;
    }

    /**
     * @return the CircuitCore item id stored on the stack, or {@code null} for vanilla items
     */
    public @Nullable String readId(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return null;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return null;
        }
        return meta.getPersistentDataContainer().get(itemKey, PersistentDataType.STRING);
    }

    /**
     * @return the tier stored on the stack, or {@code -1} if absent
     */
    public int readTier(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return -1;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return -1;
        }
        Integer tier = meta.getPersistentDataContainer().get(tierKey, PersistentDataType.INTEGER);
        return tier == null ? -1 : tier;
    }

    /**
     * @return the namespaced key used to tag items with their CircuitCore id
     */
    public @NotNull NamespacedKey itemKey() {
        return itemKey;
    }

    /**
     * @return the namespaced key used to store the item tier
     */
    public @NotNull NamespacedKey tierKey() {
        return tierKey;
    }

    private static @NotNull NamedTextColor tierColor(int tier) {
        return switch (tier) {
            case 0 -> NamedTextColor.GRAY;
            case 1 -> NamedTextColor.AQUA;
            case 2 -> NamedTextColor.GREEN;
            case 3 -> NamedTextColor.BLUE;
            case 4 -> NamedTextColor.LIGHT_PURPLE;
            case 5 -> NamedTextColor.GOLD;
            default -> NamedTextColor.RED;
        };
    }
}
