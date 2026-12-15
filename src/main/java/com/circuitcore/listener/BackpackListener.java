package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.backpack.BackpackData;
import com.circuitcore.gui.BackpackGui;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Keeps the Industrial Backpack panel in sync with the item's persistent data.
 *
 * <p>The backpack item itself cannot be moved or stored while its panel is open, so the
 * recorded inventory slot always points at the same stack. Visible contents are copied back
 * after every click, drag and on close.</p>
 */
public final class BackpackListener implements Listener {

    private final CircuitCore plugin;

    public BackpackListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(@NotNull InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof BackpackGui)) {
            return;
        }
        if (isUnsupported(event.getClick())
                || isBackpack(event.getCurrentItem())
                || isBackpack(event.getCursor())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onSync(@NotNull InventoryClickEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (event.getView().getTopInventory().getHolder() instanceof BackpackGui gui) {
            gui.sync();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(@NotNull InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof BackpackGui
                && isBackpack(event.getOldCursor())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDragSync(@NotNull InventoryDragEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (event.getView().getTopInventory().getHolder() instanceof BackpackGui gui) {
            gui.sync();
        }
    }

    @EventHandler
    public void onClose(@NotNull InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof BackpackGui gui) {
            gui.sync();
        }
    }

    private boolean isBackpack(@Nullable ItemStack stack) {
        return BackpackData.ITEM_ID.equals(plugin.itemRegistry().idOf(stack));
    }

    private static boolean isUnsupported(ClickType click) {
        return click != ClickType.LEFT && click != ClickType.RIGHT;
    }
}
