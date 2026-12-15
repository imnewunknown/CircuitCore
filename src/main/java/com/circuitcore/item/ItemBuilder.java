package com.circuitcore.item;

import com.circuitcore.core.ConfigManager;
import com.destroystokyo.paper.profile.PlayerProfile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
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

        meta.displayName(Component.text(key.display(), displayColor(key))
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

        PlayerProfile profile = Heads.profileFor(key.id());
        if (profile != null && meta instanceof SkullMeta skull) {
            skull.setPlayerProfile(profile);
        }
        if (key.id().endsWith("_finder_advanced")) {
            meta.setEnchantmentGlintOverride(true);
        }
        if (key.id().equals(com.circuitcore.backpack.BackpackData.ITEM_ID)) {
            meta.setMaxStackSize(1);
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

    private static @NotNull NamedTextColor displayColor(@NotNull ItemKey key) {
        String id = key.id();
        if (id.startsWith("cable_") || id.contains("_finder_")) {
            return switch (id) {
                case "cable_copper", "copper_finder_basic", "copper_finder_advanced" ->
                        NamedTextColor.GOLD;
                case "cable_iron", "iron_finder_basic", "iron_finder_advanced" ->
                        NamedTextColor.WHITE;
                case "cable_gold", "gold_finder_basic", "gold_finder_advanced" ->
                        NamedTextColor.YELLOW;
                case "cable_diamond", "diamond_finder_basic", "diamond_finder_advanced" ->
                        NamedTextColor.AQUA;
                case "emerald_finder_basic", "emerald_finder_advanced" ->
                        NamedTextColor.GREEN;
                case "lapis_finder_basic", "lapis_finder_advanced" ->
                        NamedTextColor.BLUE;
                case "redstone_finder_basic", "redstone_finder_advanced" ->
                        NamedTextColor.RED;
                case "coal_finder_basic", "coal_finder_advanced" ->
                        NamedTextColor.DARK_GRAY;
                case "quartz_finder_basic", "quartz_finder_advanced" ->
                        NamedTextColor.LIGHT_PURPLE;
                default -> NamedTextColor.GRAY;
            };
        }
        return tierColor(key.tier());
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
