package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.gui.MachineGui;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineManager;
import com.circuitcore.util.ItemSerializer;
import com.circuitcore.util.LocationKey;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Removes the machine instance when its block is broken and drops the machine item.
 */
public final class BlockBreakListener implements Listener {

    private final CircuitCore plugin;

    public BlockBreakListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        MachineManager machines = plugin.machineManager();
        LocationKey key = LocationKey.of(event.getBlock().getLocation());
        MachineInstance instance = machines.at(key).orElse(null);
        if (instance == null) {
            return;
        }
        if (!com.circuitcore.machine.MachineSecurity.canAccess(event.getPlayer(), instance)) {
            event.setCancelled(true);
            event.getPlayer().sendActionBar(net.kyori.adventure.text.Component.text(
                    "This machine is locked by its owner.",
                    net.kyori.adventure.text.format.NamedTextColor.RED));
            return;
        }

        event.setDropItems(false);
        machines.remove(key);
        plugin.holograms().remove(key);
        plugin.energyManager().invalidate();
        closePanels(instance);

        Location center = event.getBlock().getLocation().add(0.5, 0.5, 0.5);
        for (String encoded : instance.inventory().values()) {
            ItemStack stored = ItemSerializer.decode(encoded);
            if (stored != null) {
                event.getBlock().getWorld().dropItemNaturally(center, stored);
            }
        }

        ItemStack drop = machines.itemFor(instance);
        if (drop != null) {
            event.getBlock().getWorld().dropItemNaturally(center, drop);
        }

        if (plugin.configManager().debug()) {
            plugin.getLogger().info("Broke machine " + instance.typeId() + " at " + key.display());
        }
    }

    private static void closePanels(MachineInstance instance) {
        for (Player player : org.bukkit.Bukkit.getOnlinePlayers()) {
            Inventory top = player.getOpenInventory().getTopInventory();
            if (top.getHolder() instanceof MachineGui gui && gui.instance() == instance) {
                player.closeInventory();
            } else if (top.getHolder() instanceof com.circuitcore.gui.WorkbenchGui gui
                    && gui.instance() == instance) {
                player.closeInventory();
            } else if (top.getHolder() instanceof com.circuitcore.gui.DeviceGui gui
                    && gui.instance() == instance) {
                player.closeInventory();
            } else if (top.getHolder() instanceof com.circuitcore.gui.StorageGui gui
                    && gui.instance() == instance) {
                player.closeInventory();
            }
        }
    }
}
