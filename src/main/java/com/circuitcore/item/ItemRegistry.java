package com.circuitcore.item;

import com.circuitcore.CircuitCore;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Runtime catalog of every CircuitCore item.
 *
 * <p>Item stacks must only be produced through {@link #create(ItemKey, int)} so that the
 * persistent data container is always present.</p>
 */
public final class ItemRegistry {

    private final ItemBuilder builder;
    private final Map<String, ItemKey> byId = new LinkedHashMap<>();

    public ItemRegistry(@NotNull CircuitCore plugin) {
        this.builder = new ItemBuilder(plugin.configManager(),
                new NamespacedKey(plugin, "item"), new NamespacedKey(plugin, "tier"));
        for (ItemKey key : ItemKey.CATALOG) {
            ItemKey previous = byId.putIfAbsent(key.id(), key);
            if (previous != null) {
                throw new IllegalStateException("Duplicate item id: " + key.id());
            }
        }
    }

    /**
     * Creates a stack for a known definition.
     */
    public @NotNull ItemStack create(@NotNull ItemKey key, int amount) {
        return builder.build(key, amount);
    }

    /**
     * Looks up an item id and creates a stack.
     *
     * @return the stack, or {@code null} if the id is unknown
     */
    public @Nullable ItemStack create(@NotNull String id, int amount) {
        return byId(id).map(key -> builder.build(key, amount)).orElse(null);
    }

    /**
     * @return the definition registered under {@code id}, if any
     */
    public @NotNull Optional<ItemKey> byId(@NotNull String id) {
        return Optional.ofNullable(byId.get(id.toLowerCase(Locale.ROOT)));
    }

    /**
     * @return the CircuitCore id of the given stack, or {@code null} for vanilla items
     */
    public @Nullable String idOf(@Nullable ItemStack stack) {
        return builder.readId(stack);
    }

    /**
     * @return every registered definition, unmodifiable
     */
    public @NotNull Collection<ItemKey> all() {
        return Collections.unmodifiableCollection(byId.values());
    }

    /**
     * @return all registered ids in registration order
     */
    public @NotNull List<String> ids() {
        return List.copyOf(byId.keySet());
    }

    /**
     * @return number of registered items
     */
    public int size() {
        return byId.size();
    }

    /**
     * @return the low-level builder, exposed for listeners that need raw PDC keys
     */
    public @NotNull ItemBuilder builder() {
        return builder;
    }
}
