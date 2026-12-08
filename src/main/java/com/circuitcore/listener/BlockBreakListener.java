package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineManager;
import com.circuitcore.util.LocationKey;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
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

        event.setDropItems(false);
        machines.remove(key);
        plugin.energyManager().invalidate();

        ItemStack drop = machines.itemFor(instance);
        if (drop != null) {
            Location center = event.getBlock().getLocation().add(0.5, 0.5, 0.5);
            event.getBlock().getWorld().dropItemNaturally(center, drop);
        }

        if (plugin.configManager().debug()) {
            plugin.getLogger().info("Broke machine " + instance.typeId() + " at " + key.display());
        }
    }
}
