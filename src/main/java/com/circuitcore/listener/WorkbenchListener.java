package com.circuitcore.listener;

import com.circuitcore.gui.WorkbenchGui;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * Keeps the Circuit Workbench grid in sync with its machine instance.
 */
public final class WorkbenchListener implements Listener {

    private static final Set<Integer> GRID_SLOTS =
            Set.of(10, 11, 12, 19, 20, 21, 28, 29, 30);

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(@NotNull InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof WorkbenchGui gui)) {
            return;
        }
        if (event.getWhoClicked() instanceof Player player) {
            gui.handleClick(event, player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(@NotNull InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof WorkbenchGui gui)) {
            return;
        }
        int topSize = event.getView().getTopInventory().getSize();
        for (int slot : event.getRawSlots()) {
            if (slot < topSize && !GRID_SLOTS.contains(slot)) {
                event.setCancelled(true);
                return;
            }
        }
        // A drag that only touches grid slots is handled by vanilla; save it afterwards.
        gui.sync();
    }

    @EventHandler
    public void onClose(@NotNull InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof WorkbenchGui gui) {
            gui.save();
        }
    }
}
