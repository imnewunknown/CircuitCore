package com.circuitcore.recipe;

import com.circuitcore.item.ItemKey;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * One required input of a {@link ProcessingRecipe}.
 *
 * <p>An ingredient is either a CircuitCore item (matched through its {@code cc:item} tag) or
 * a vanilla material. Water bottles are special-cased so a random potion does not satisfy an
 * etchant recipe.</p>
 */
public final class Ingredient {

    private final @Nullable ItemKey item;
    private final @Nullable Material material;
    private final @Nullable PotionType potion;
    private final int amount;

    private Ingredient(@Nullable ItemKey item, @Nullable Material material,
                       @Nullable PotionType potion, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Ingredient amount must be positive");
        }
        if ((item == null) == (material == null)) {
            throw new IllegalArgumentException("Ingredient needs exactly one of item or material");
        }
        this.item = item;
        this.material = material;
        this.potion = potion;
        this.amount = amount;
    }

    /**
     * Creates an ingredient that must be the given CircuitCore item.
     */
    public static @NotNull Ingredient of(@NotNull ItemKey item, int amount) {
        return new Ingredient(Objects.requireNonNull(item, "item"), null, null, amount);
    }

    /**
     * Creates an ingredient that must be a plain vanilla material.
     */
    public static @NotNull Ingredient vanilla(@NotNull Material material, int amount) {
        return new Ingredient(null, Objects.requireNonNull(material, "material"), null, amount);
    }

    /**
     * Creates an ingredient that must be a water bottle, not any other potion.
     */
    public static @NotNull Ingredient waterBottle(int amount) {
        return new Ingredient(null, Material.POTION, PotionType.WATER, amount);
    }

    public @Nullable ItemKey item() {
        return item;
    }

    public @Nullable Material material() {
        return material;
    }

    public int amount() {
        return amount;
    }

    /**
     * @param stack    the stack to test, may be empty
     * @param customId the {@code cc:item} id of the stack, or {@code null} for vanilla items
     * @return {@code true} when the stack can satisfy this ingredient
     */
    public boolean matches(@Nullable ItemStack stack, @Nullable String customId) {
        if (stack == null || stack.getType().isAir()) {
            return false;
        }
        if (item != null) {
            return customId != null && customId.equals(item.id());
        }
        if (customId != null) {
            return false;
        }
        if (stack.getType() != material) {
            return false;
        }
        if (potion == null) {
            return true;
        }
        if (!(stack.getItemMeta() instanceof PotionMeta meta)) {
            return false;
        }
        return meta.getBasePotionType() == potion;
    }

    @Override
    public String toString() {
        String target = item != null ? item.id() : material + (potion == null ? "" : "(" + potion + ")");
        return amount + "x " + target;
    }
}
