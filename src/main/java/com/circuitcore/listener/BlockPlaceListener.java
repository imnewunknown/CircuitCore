package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineManager;
import com.circuitcore.machine.MachineType;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Creates a machine instance when a CircuitCore machine item is placed.
 */
public final class BlockPlaceListener implements Listener {

    private final CircuitCore plugin;

    public BlockPlaceListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        String id = plugin.itemRegistry().idOf(item);
        if (id == null) {
            return;
        }

        if (com.circuitcore.cosmetic.PlannedBlock.isPlanned(id)) {
            com.circuitcore.cosmetic.PlannedBlock.place(event.getBlockPlaced());
            return;
        }

        MachineManager machines = plugin.machineManager();
        MachineType type = machines.type(id).orElse(null);
        if (type == null) {
            // Custom items use vanilla blocks as placeholder materials; never let them be
            // placed as plain blocks and lose their CircuitCore identity.
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlockPlaced();
        if (block.getType() != type.block()) {
            // Cable items created before the head update used plain copper; upgrade in place.
            if (com.circuitcore.energy.CableTier.isCable(id) && isPlainCopper(block.getType())) {
                com.circuitcore.item.Heads.ensureBlock(block, id);
            }
            if (block.getType() != type.block()) {
                event.setCancelled(true);
                plugin.getLogger().warning("Player " + event.getPlayer().getName()
                        + " placed machine item '" + id + "' as " + block.getType()
                        + " (expected " + type.block() + ").");
                return;
            }
        }

        machines.place(block.getLocation(), type, event.getPlayer().getUniqueId());
        plugin.energyManager().invalidate();
        if (plugin.configManager().debug()) {
            plugin.getLogger().info("Placed machine " + type.id() + " at "
                    + block.getLocation().getBlockX() + "," + block.getLocation().getBlockY()
                    + "," + block.getLocation().getBlockZ());
        }
    }

    private static boolean isPlainCopper(@NotNull Material material) {
        return material == Material.COPPER_BLOCK
                || material == Material.EXPOSED_COPPER
                || material == Material.WEATHERED_COPPER
                || material == Material.OXIDIZED_COPPER;
    }
}
