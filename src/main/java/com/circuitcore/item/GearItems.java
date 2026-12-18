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
import java.util.Map;
import java.util.Set;

/**
 * Attribute and durability tuning for the metal gear sets and the developer-themed tools.
 *
 * <p>The base vanilla material supplies the mining level; this class adds the extra
 * damage, toughness and durability that make each tier worth building.</p>
 */
public final class GearItems {

    private static final Set<String> TIERS = Set.of("copper", "titanium", "iridium");

    // 1.21.3 renamed the attribute constants (dropping GENERIC_); resolve them at runtime
    // so the same jar works on 1.21 through 26.4.
    private static final Attribute ATTACK_DAMAGE =
            attribute("ATTACK_DAMAGE", "GENERIC_ATTACK_DAMAGE");
    private static final Attribute ARMOR_TOUGHNESS =
            attribute("ARMOR_TOUGHNESS", "GENERIC_ARMOR_TOUGHNESS");
    private static final Attribute KNOCKBACK_RESISTANCE =
            attribute("KNOCKBACK_RESISTANCE", "GENERIC_KNOCKBACK_RESISTANCE");
    private static final Attribute MAX_HEALTH =
            attribute("MAX_HEALTH", "GENERIC_MAX_HEALTH");
    private static final Attribute ATTACK_SPEED =
            attribute("ATTACK_SPEED", "GENERIC_ATTACK_SPEED");

    private static final Set<String> TOOLS = Set.of("sword", "pickaxe", "axe", "shovel", "hoe");

    private static final Set<String> ARMOUR =
            Set.of("helmet", "chestplate", "leggings", "boots");

    private static final Map<String, TechSpec> TECH = Map.of(
            "python_sword", new TechSpec(6.0, 0.5, 5200),
            "java_blade", new TechSpec(5.5, 0.7, 4800),
            "csharp_saber", new TechSpec(5.0, 1.0, 4600),
            "cpp_cleaver", new TechSpec(5.5, 0.3, 5000),
            "assembly_axe", new TechSpec(3.5, 0.2, 3200),
            "rust_pickaxe", new TechSpec(4.0, 0.4, 3600),
            "javascript_shovel", new TechSpec(2.5, 0.3, 3000),
            "kotlin_hoe", new TechSpec(3.0, 0.5, 2800)
    );

    private static final Map<String, TechArmour> TECH_ARMOUR = Map.of(
            "cyber_helmet", new TechArmour(4.5, 0.10, 0.0, 3800, EquipmentSlotGroup.HEAD),
            "cyber_chestplate", new TechArmour(4.5, 0.10, 4.0, 4800, EquipmentSlotGroup.CHEST),
            "cyber_leggings", new TechArmour(4.5, 0.10, 0.0, 4500, EquipmentSlotGroup.LEGS),
            "cyber_boots", new TechArmour(4.5, 0.10, 0.0, 3900, EquipmentSlotGroup.FEET),
            "servo_helmet", new TechArmour(2.5, 0.05, 0.0, 2300, EquipmentSlotGroup.HEAD),
            "servo_chestplate", new TechArmour(2.5, 0.05, 2.0, 3000, EquipmentSlotGroup.CHEST),
            "servo_leggings", new TechArmour(2.5, 0.05, 0.0, 2800, EquipmentSlotGroup.LEGS),
            "servo_boots", new TechArmour(2.5, 0.05, 0.0, 2400, EquipmentSlotGroup.FEET)
    );

    private GearItems() {
    }

    /**
     * @return {@code true} for an id such as {@code titanium_pickaxe}
     */
    public static boolean isGear(@NotNull String id) {
        if (TECH.containsKey(id) || TECH_ARMOUR.containsKey(id)) {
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
        TechSpec tech = TECH.get(key.id());
        if (tech != null) {
            applyTech(meta, key, itemKey, tech);
            return;
        }
        TechArmour techArmour = TECH_ARMOUR.get(key.id());
        if (techArmour != null) {
            applyTechArmour(meta, key, itemKey, techArmour);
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
            add(meta, namespace, key.id(), "attack", ATTACK_DAMAGE, bonus,
                    EquipmentSlotGroup.MAINHAND);
        }

        if (armour) {
            EquipmentSlotGroup slot = switch (parts.piece()) {
                case "helmet" -> EquipmentSlotGroup.HEAD;
                case "chestplate" -> EquipmentSlotGroup.CHEST;
                case "leggings" -> EquipmentSlotGroup.LEGS;
                default -> EquipmentSlotGroup.FEET;
            };
            add(meta, namespace, key.id(), "toughness", ARMOR_TOUGHNESS, toughness, slot);
            if (knockback > 0.0) {
                add(meta, namespace, key.id(), "knockback",
                        KNOCKBACK_RESISTANCE, knockback, slot);
            }
            if (health > 0.0 && parts.piece().equals("chestplate")) {
                add(meta, namespace, key.id(), "health", MAX_HEALTH, health, slot);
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

    private static void applyTech(ItemMeta meta, ItemKey key, NamespacedKey itemKey,
                                  TechSpec tech) {
        String namespace = itemKey.getNamespace();
        add(meta, namespace, key.id(), "attack", ATTACK_DAMAGE, tech.damage(),
                EquipmentSlotGroup.MAINHAND);
        add(meta, namespace, key.id(), "speed", ATTACK_SPEED, tech.speed(),
                EquipmentSlotGroup.MAINHAND);

        if (meta instanceof Damageable damageable) {
            damageable.setMaxDamage(tech.durability());
        }

        List<Component> lore = meta.lore() == null
                ? new ArrayList<>() : new ArrayList<>(meta.lore());
        lore.add(Component.text("Attack damage +" + decimal(tech.damage()), NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Attack speed +" + decimal(tech.speed()), NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Durability: " + tech.durability(), NamedTextColor.DARK_GRAY)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
    }

    private static void applyTechArmour(ItemMeta meta, ItemKey key, NamespacedKey itemKey,
                                        TechArmour armour) {
        String namespace = itemKey.getNamespace();
        add(meta, namespace, key.id(), "toughness", ARMOR_TOUGHNESS,
                armour.toughness(), armour.slot());
        if (armour.knockback() > 0.0) {
            add(meta, namespace, key.id(), "knockback",
                    KNOCKBACK_RESISTANCE, armour.knockback(), armour.slot());
        }
        if (armour.health() > 0.0) {
            add(meta, namespace, key.id(), "health", MAX_HEALTH,
                    armour.health(), armour.slot());
        }

        if (meta instanceof Damageable damageable) {
            damageable.setMaxDamage(armour.durability());
        }

        List<Component> lore = meta.lore() == null
                ? new ArrayList<>() : new ArrayList<>(meta.lore());
        lore.add(Component.text("Armour toughness +" + decimal(armour.toughness()),
                        NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false));
        if (armour.health() > 0.0) {
            lore.add(Component.text("Max health +" + decimal(armour.health()),
                            NamedTextColor.AQUA)
                    .decoration(TextDecoration.ITALIC, false));
        }
        lore.add(Component.text("Durability: " + armour.durability(), NamedTextColor.DARK_GRAY)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
    }

    private static void add(ItemMeta meta, String namespace, String id, String suffix,
                            Attribute attribute, double amount, EquipmentSlotGroup slot) {
        meta.addAttributeModifier(attribute, new AttributeModifier(
                new NamespacedKey(namespace, id + "_" + suffix), amount,
                AttributeModifier.Operation.ADD_NUMBER, slot));
    }

    private static Attribute attribute(String modern, String legacy) {
        for (String name : new String[]{modern, legacy}) {
            try {
                return (Attribute) Attribute.class.getField(name).get(null);
            } catch (ReflectiveOperationException ignored) {
                // Try the legacy name on 1.21.0-1.21.2.
            }
        }
        throw new IllegalStateException("Unsupported Attribute API: " + modern);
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

    private record TechSpec(double damage, double speed, int durability) {
    }

    private record TechArmour(double toughness, double knockback, double health,
                              int durability, @NotNull EquipmentSlotGroup slot) {
    }
}
