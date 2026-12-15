package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.backpack.BackpackData;
import com.circuitcore.util.ItemSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 27-slot portable storage panel bound to one Industrial Backpack stack.
 *
 * <p>The panel loads from the item's persistent data and writes every change back to the same
 * inventory slot. Clicks behave like a chest; {@link com.circuitcore.listener.BackpackListener}
 * keeps the visible slots and the item data in sync.</p>
 */
public final class BackpackGui implements InventoryHolder {

    private final CircuitCore plugin;
    private final Player player;
    private final int backpackSlot;
    private final Inventory inventory;

    private BackpackGui(@NotNull CircuitCore plugin, @NotNull Player player, int backpackSlot) {
        this.plugin = plugin;
        this.player = player;
        this.backpackSlot = backpackSlot;
        this.inventory = Bukkit.createInventory(this, BackpackData.SIZE,
                Component.text("Industrial Backpack", NamedTextColor.GOLD)
                        .decoration(TextDecoration.ITALIC, false));
        render();
    }

    /**
     * Opens the panel for the backpack in the given player-inventory slot.
     */
    public static void open(@NotNull CircuitCore plugin, @NotNull Player player, int slot) {
        if (slot < 0 || slot >= player.getInventory().getSize()) {
            return;
        }
        ItemStack stack = player.getInventory().getItem(slot);
        if (!BackpackData.ITEM_ID.equals(plugin.itemRegistry().idOf(stack))) {
            return;
        }
        player.openInventory(new BackpackGui(plugin, player, slot).inventory);
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_LEATHER, 0.7f, 1.2f);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * @return the player who opened this backpack
     */
    public @NotNull Player player() {
        return player;
    }

    /**
     * @return the player-inventory slot holding the backpack item
     */
    public int backpackSlot() {
        return backpackSlot;
    }

    /**
     * Writes the visible slots back into the backpack item.
     */
    public void sync() {
        ItemStack stack = player.getInventory().getItem(backpackSlot);
        if (!BackpackData.ITEM_ID.equals(plugin.itemRegistry().idOf(stack))) {
            return;
        }
        Map<Integer, String> slots = new LinkedHashMap<>();
        for (int slot = 0; slot < BackpackData.SIZE; slot++) {
            String encoded = ItemSerializer.encode(inventory.getItem(slot));
            if (encoded != null) {
                slots.put(slot, encoded);
            }
        }
        BackpackData.write(plugin, stack, slots);
        player.getInventory().setItem(backpackSlot, stack);
    }

    private void render() {
        ItemStack stack = player.getInventory().getItem(backpackSlot);
        Map<Integer, String> slots = BackpackData.read(plugin, stack);
        for (int slot = 0; slot < BackpackData.SIZE; slot++) {
            inventory.setItem(slot, ItemSerializer.decode(slots.get(slot)));
        }
    }
}
