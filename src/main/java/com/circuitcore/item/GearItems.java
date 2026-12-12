package com.circuitcore.item;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Attribute and durability tuning for the copper, titanium and iridium gear sets.
 *
 * <p>The base vanilla material supplies the mining level; this class adds the extra
 * damage, toughness and durability that make each tier worth building.</p>
 */
public final class GearItems {

    private static final Set<String> TIERS = Set.of("copper", "titanium", "iridium");

    private static final Set<String> TOOLS = Set.of("sword", "pickaxe", "axe", "shovel", "hoe");

    private static final Set<String> ARMOUR =
            Set.of("helmet", "chestplate", "leggings", "boots");

    private GearItems() {
    }

    /**
     * @return {@code true} for an id such as {@code titanium_pickaxe}
     */
    public static boolean isGear(@NotNull String id) {
        if (id.equals("python_sword")) {
            return true;
        }
        Parts parts = parts(id);
        return parts != null && (TOOLS.contains(parts.piece()) || ARMOUR.contains(parts.piece()));
    }

    /**
     * Adds the tier modifiers and a readable lore summary to the item meta.
     */
    public static void apply(@NotNull ItemMeta meta, @NotNull ItemKey key,
                             @NotNull NamespacedKey itemKey) {
        if (key.id().equals("python_sword")) {
            applyPythonSword(meta, key, itemKey);
            return;
        }
        Parts parts = parts(key.id());
        if (parts == null) {
            return;
        }

        boolean armour = ARMOUR.contains(parts.piece());
        boolean tool = TOOLS.contains(parts.piece());
        if (!armour && !tool) {
            return;
        }

        int tier = key.tier();
        double damage = switch (tier) {
            case 2 -> 1.0;
            case 3 -> 2.5;
            default -> 4.0;
        };
        double toughness = switch (tier) {
            case 2 -> 0.5;
            case 3 -> 2.0;
            default -> 4.0;
        };
        double knockback = switch (tier) {
            case 2 -> 0.0;
            case 3 -> 0.05;
            default -> 0.1;
        };
        double health = switch (tier) {
            case 2 -> 0.0;
            case 3 -> 2.0;
            default -> 4.0;
        };
        int durability = switch (tier) {
            case 2 -> armour ? 700 : 800;
            case 3 -> armour ? 2600 : 2900;
            default -> armour ? 4200 : 4600;
        };

        String namespace = itemKey.getNamespace();
        if (tool) {
            double bonus = switch (parts.piece()) {
                case "sword" -> damage;
                case "pickaxe", "axe" -> damage * 0.75;
                default -> damage * 0.5;
            };
            add(meta, namespace, key.id(), "attack", Attribute.ATTACK_DAMAGE, bonus,
                    EquipmentSlotGroup.MAINHAND);
        }

        if (armour) {
            EquipmentSlotGroup slot = switch (parts.piece()) {
                case "helmet" -> EquipmentSlotGroup.HEAD;
                case "chestplate" -> EquipmentSlotGroup.CHEST;
                case "leggings" -> EquipmentSlotGroup.LEGS;
                default -> EquipmentSlotGroup.FEET;
            };
            add(meta, namespace, key.id(), "toughness", Attribute.ARMOR_TOUGHNESS, toughness, slot);
            if (knockback > 0.0) {
                add(meta, namespace, key.id(), "knockback",
                        Attribute.KNOCKBACK_RESISTANCE, knockback, slot);
            }
            if (health > 0.0 && parts.piece().equals("chestplate")) {
                add(meta, namespace, key.id(), "health", Attribute.MAX_HEALTH, health, slot);
            }
        }

        if (meta instanceof Damageable damageable) {
            damageable.setMaxDamage(durability);
        }

        List<Component> lore = meta.lore() == null
                ? new ArrayList<>() : new ArrayList<>(meta.lore());
        lore.add(Component.text(armour
                        ? "Armour toughness +" + decimal(toughness)
                        : "Attack damage +" + decimal(toolDamage(parts.piece(), damage)),
                        NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Durability: " + durability, NamedTextColor.DARK_GRAY)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
    }

    private static double toolDamage(String piece, double damage) {
        return switch (piece) {
            case "sword" -> damage;
            case "pickaxe", "axe" -> damage * 0.75;
            default -> damage * 0.5;
        };
    }

    private static void applyPythonSword(ItemMeta meta, ItemKey key, NamespacedKey itemKey) {
        String namespace = itemKey.getNamespace();
        add(meta, namespace, key.id(), "attack", Attribute.ATTACK_DAMAGE, 6.0,
                EquipmentSlotGroup.MAINHAND);
        add(meta, namespace, key.id(), "speed", Attribute.ATTACK_SPEED, 0.5,
                EquipmentSlotGroup.MAINHAND);

        if (meta instanceof Damageable damageable) {
            damageable.setMaxDamage(5200);
        }

        List<Component> lore = meta.lore() == null
                ? new ArrayList<>() : new ArrayList<>(meta.lore());
        lore.add(Component.text("Attack damage +6.00", NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Attack speed +0.50", NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Durability: 5200", NamedTextColor.DARK_GRAY)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
    }

    private static void add(ItemMeta meta, String namespace, String id, String suffix,
                            Attribute attribute, double amount, EquipmentSlotGroup slot) {
        meta.addAttributeModifier(attribute, new AttributeModifier(
                new NamespacedKey(namespace, id + "_" + suffix), amount,
                AttributeModifier.Operation.ADD_NUMBER, slot));
    }

    private static String decimal(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static @Nullable Parts parts(@NotNull String id) {
        int split = id.indexOf('_');
        if (split <= 0 || split == id.length() - 1) {
            return null;
        }
        String tier = id.substring(0, split);
        if (!TIERS.contains(tier)) {
            return null;
        }
        return new Parts(tier, id.substring(split + 1));
    }

    private record Parts(@NotNull String tier, @NotNull String piece) {
    }
}
