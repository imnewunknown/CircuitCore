package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.SmartStorage;
import com.circuitcore.util.ItemSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Smart Storage panel: eight filter slots, a sort button and 45 storage slots.
 *
 * <p>The panel uses normal inventory clicks; {@link com.circuitcore.listener.StorageListener}
 * copies the visible contents back into the machine after every change and on close, so
 * nothing is duplicated and the storage survives restarts.</p>
 */
public final class StorageGui implements InventoryHolder {

    private static final int SORT_SLOT = SmartStorage.SORT_SLOT;

    private final CircuitCore plugin;
    private final MachineInstance instance;
    private final Inventory inventory;

    private StorageGui(@NotNull CircuitCore plugin, @NotNull MachineInstance instance) {
        this.plugin = plugin;
        this.instance = instance;
        this.inventory = Bukkit.createInventory(this, SmartStorage.SIZE,
                Component.text("Smart Storage", NamedTextColor.GOLD)
                        .decoration(TextDecoration.ITALIC, false));
        render();
    }

    /**
     * Opens the storage panel for a player.
     */
    public static void open(@NotNull CircuitCore plugin, @NotNull Player player,
                            @NotNull MachineInstance instance) {
        player.openInventory(new StorageGui(plugin, instance).inventory);
        player.playSound(player.getLocation(), Sound.BLOCK_BARREL_OPEN, 0.5f, 1.2f);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * @return the machine shown by this panel
     */
    public @NotNull MachineInstance instance() {
        return instance;
    }

    /**
     * Writes the visible slots back into the machine.
     */
    public void sync() {
        for (int slot = 0; slot < SmartStorage.SIZE; slot++) {
            if (slot == SORT_SLOT) {
                continue;
            }
            String encoded = ItemSerializer.encode(inventory.getItem(slot));
            if (encoded == null) {
                instance.inventory().remove(slot);
            } else {
                instance.inventory().put(slot, encoded);
            }
        }
    }

    /**
     * Merges and sorts the storage rows, then refreshes the panel.
     */
    public void sort(@NotNull Player player) {
        sync();
        SmartStorage.sort(instance, plugin.itemRegistry());
        render();
        player.playSound(player.getLocation(), Sound.BLOCK_LEVER_CLICK, 0.4f, 1.2f);
        player.sendActionBar(Component.text("Storage sorted.", NamedTextColor.GREEN));
    }

    /**
     * Draws filters, storage and the sort button from the machine state.
     */
    public void render() {
        for (int slot = 0; slot < SmartStorage.SIZE; slot++) {
            if (slot == SORT_SLOT) {
                continue;
            }
            ItemStack stack = ItemSerializer.decode(instance.inventory().get(slot));
            inventory.setItem(slot, stack);
        }
        inventory.setItem(SORT_SLOT, sortIcon());
    }

    private ItemStack sortIcon() {
        return named(Material.HOPPER, "Sort storage", List.of(
                line("Merges identical stacks and sorts by item.", NamedTextColor.GRAY),
                line("Click to sort now.", NamedTextColor.GREEN)));
    }

    private static ItemStack named(Material material, String name, List<Component> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(name, NamedTextColor.WHITE)
                    .decoration(TextDecoration.ITALIC, false));
            if (!lore.isEmpty()) {
                meta.lore(lore);
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private static Component line(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
