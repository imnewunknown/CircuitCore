package com.circuitcore.listener;

import com.circuitcore.gui.DeviceGui;
import com.circuitcore.gui.RemoteTerminalGui;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Keeps device panels and remote terminals read-only and routes their buttons.
 */
public final class DeviceGuiListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(@NotNull InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof DeviceGui gui) {
            event.setCancelled(true);
            if (event.getClickedInventory() == event.getView().getTopInventory()
                    && event.getWhoClicked() instanceof Player player) {
                gui.handleClick(event.getRawSlot(), player);
            }
            return;
        }

        if (event.getView().getTopInventory().getHolder() instanceof RemoteTerminalGui gui) {
            event.setCancelled(true);
            if (event.getClickedInventory() == event.getView().getTopInventory()
                    && event.getWhoClicked() instanceof Player player) {
                gui.handleClick(event.getRawSlot(), player);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(@NotNull InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof DeviceGui
                || event.getView().getTopInventory().getHolder() instanceof RemoteTerminalGui) {
            event.setCancelled(true);
        }
    }
}
