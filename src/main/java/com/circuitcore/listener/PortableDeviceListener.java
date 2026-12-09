package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.gui.DeviceGui;
import com.circuitcore.item.ItemKey;
import com.circuitcore.util.LocationKey;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Opens the device panel when a portable device is right-clicked.
 *
 * <p>Clicks on placed machines are left to
 * {@link MachineInteractListener} so holding a laptop does not open two panels at once.</p>
 */
public final class PortableDeviceListener implements Listener {

    private final CircuitCore plugin;

    public PortableDeviceListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(@NotNull PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block != null && plugin.machineManager().isMachine(LocationKey.of(block.getLocation()))) {
            return;
        }

        ItemStack item = event.getItem();
        String id = plugin.itemRegistry().idOf(item);
        if (id == null || !plugin.deviceService().isPortable(id)) {
            return;
        }
        ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
        if (key == null) {
            return;
        }

        event.setCancelled(true);
        DeviceGui.openPortable(plugin, event.getPlayer(), key);
    }
}
