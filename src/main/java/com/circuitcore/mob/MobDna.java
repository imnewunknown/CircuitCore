package com.circuitcore.mob;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * DNA samples: items that encode one mob type and a limited number of uses.
 *
 * <p>The mob type and remaining uses live in the item's persistent data container, so samples
 * survive chests and restarts. Every Mob Generator spawn burns one use.</p>
 */
public final class MobDna {

    public static final String ID = "dna_sample";

    private static final NamespacedKey MOB =
            Objects.requireNonNull(NamespacedKey.fromString("circuitcore:dna_mob"));
    private static final NamespacedKey USES =
            Objects.requireNonNull(NamespacedKey.fromString("circuitcore:dna_uses"));

    private MobDna() {
    }

    /**
     * @return {@code true} for boss-tier mobs that stay excluded unless enabled
     */
    public static boolean isBoss(@NotNull EntityType type) {
        return type == EntityType.ENDER_DRAGON || type == EntityType.WITHER
                || type == EntityType.WARDEN || type == EntityType.ELDER_GUARDIAN;
    }

    /**
     * @return {@code true} for mobs that can be encoded in a sample
     */
    public static boolean isHarvestable(@NotNull EntityType type) {
        Class<?> entityClass = type.getEntityClass();
        return type.isSpawnable() && entityClass != null
                && org.bukkit.entity.LivingEntity.class.isAssignableFrom(entityClass);
    }

    /**
     * Encodes a mob type and the configured number of uses into the stack.
     */
    public static void write(@NotNull ItemStack stack, @NotNull EntityType type, int uses) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return;
        }
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(MOB, PersistentDataType.STRING, type.name());
        pdc.set(USES, PersistentDataType.INTEGER, Math.max(1, uses));
        stack.setItemMeta(meta);
        refreshLore(stack, type, uses);
    }

    /**
     * @return the encoded mob type, or {@code null} for plain samples
     */
    public static @Nullable EntityType mob(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return null;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return null;
        }
        String name = meta.getPersistentDataContainer().get(MOB, PersistentDataType.STRING);
        if (name == null) {
            return null;
        }
        try {
            return EntityType.valueOf(name);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    /**
     * @return remaining uses, {@code 0} when the tag is missing
     */
    public static int uses(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return 0;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return 0;
        }
        Integer stored = meta.getPersistentDataContainer().get(USES, PersistentDataType.INTEGER);
        return stored == null ? 0 : Math.max(0, stored);
    }

    /**
     * Burns one use of the sample.
     *
     * <p>When the last use is spent the stack is cleared (amount set to {@code 0}), so the
     * caller only has to persist the result.</p>
     *
     * @return {@code true} when a spawn may happen
     */
    public static boolean consume(@NotNull ItemStack stack) {
        int left = uses(stack);
        if (left <= 0) {
            return false;
        }
        EntityType type = mob(stack);
        if (left - 1 <= 0) {
            stack.setAmount(0);
            return true;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(USES, PersistentDataType.INTEGER, left - 1);
            stack.setItemMeta(meta);
            if (type != null) {
                refreshLore(stack, type, left - 1);
            }
        }
        return true;
    }

    /**
     * @return a readable mob name, e.g. {@code Zombie} or {@code Cave Spider}
     */
    public static @NotNull String displayName(@NotNull EntityType type) {
        String[] parts = type.name().toLowerCase(Locale.ROOT).split("_");
        StringBuilder name = new StringBuilder();
        for (String part : parts) {
            if (name.length() > 0) {
                name.append(' ');
            }
            name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return name.toString();
    }

    private static void refreshLore(@NotNull ItemStack stack, @NotNull EntityType type, int uses) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return;
        }
        List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
        lore.removeIf(line -> line.toString().contains("Mob:") || line.toString().contains("Uses left:"));
        lore.add(Component.text("Mob: " + displayName(type), NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Uses left: " + uses, NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
        stack.setItemMeta(meta);
    }
}
