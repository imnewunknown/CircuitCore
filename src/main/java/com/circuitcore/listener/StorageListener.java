package com.circuitcore.listener;

import com.circuitcore.gui.StorageGui;
import com.circuitcore.machine.SmartStorage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

/**
 * Keeps the Smart Storage panel in sync with the machine state.
 *
 * <p>Clicks behave like a normal chest, except the sort button and shift clicks. The visible
 * slots are copied back after every change and on close, so no item can be duplicated or
 * lost.</p>
 */
public final class StorageListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onSort(@org.jetbrains.annotations.NotNull InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof StorageGui gui)) {
            return;
        }
        if (event.getRawSlot() == SmartStorage.SORT_SLOT) {
            event.setCancelled(true);
            if (event.getWhoClicked() instanceof Player player) {
                gui.sort(player);
            }
            return;
        }
        // Shift and exotic clicks would move items through the sort button or bypass sync.
        if (event.isShiftClick() || isUnsupported(event.getClick())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onSync(@org.jetbrains.annotations.NotNull InventoryClickEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (event.getView().getTopInventory().getHolder() instanceof StorageGui gui) {
            gui.sync();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDrag(@org.jetbrains.annotations.NotNull InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof StorageGui gui)) {
            return;
        }
        if (event.getRawSlots().contains(SmartStorage.SORT_SLOT)) {
            event.setCancelled(true);
            return;
        }
        if (event.isCancelled()) {
            return;
        }
        gui.sync();
    }

    @EventHandler
    public void onClose(@org.jetbrains.annotations.NotNull InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof StorageGui gui) {
            gui.sync();
        }
    }

    private static boolean isUnsupported(ClickType click) {
        return click != ClickType.LEFT && click != ClickType.RIGHT;
    }
}
