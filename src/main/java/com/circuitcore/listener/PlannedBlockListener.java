package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.cosmetic.PlannedBlock;
import com.circuitcore.item.ItemKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Planned Block behaviour: placing, retexturing and breaking.
 */
public final class PlannedBlockListener implements Listener {

    private final CircuitCore plugin;

    public PlannedBlockListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(@NotNull BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.BARRIER || PlannedBlock.find(block) == null) {
            return;
        }
        event.setDropItems(false);
        PlannedBlock.remove(block);
        block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5),
                plugin.itemRegistry().create(ItemKey.PLANNED_BLOCK, 1));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(@NotNull PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK
                || event.getHand() != EquipmentSlot.HAND
                || event.getClickedBlock() == null) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block.getType() != Material.BARRIER || PlannedBlock.find(block) == null) {
            return;
        }
        event.setCancelled(true);
        retexture(event.getPlayer(), block, event.getItem());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteractEntity(@NotNull PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND
                || !(event.getRightClicked() instanceof BlockDisplay display)) {
            return;
        }
        Block block = display.getLocation().getBlock();
        if (block.getType() != Material.BARRIER || PlannedBlock.find(block) == null) {
            return;
        }
        event.setCancelled(true);
        retexture(event.getPlayer(), block,
                event.getPlayer().getInventory().getItemInMainHand());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(@NotNull EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof BlockDisplay display
                && PlannedBlock.find(display.getLocation().getBlock()) != null) {
            event.setCancelled(true);
        }
    }

    private void retexture(@NotNull Player player, @NotNull Block block, ItemStack held) {
        if (held == null || held.getType().isAir() || !held.getType().isBlock()
                || !held.getType().isOccluding()) {
            player.sendActionBar(Component.text("Hold a full block to change the texture.",
                    NamedTextColor.GRAY));
            return;
        }
        Material material = held.getType();
        BlockData data = material.createBlockData();
        if (!PlannedBlock.texture(block, data)) {
            return;
        }
        if (player.getGameMode() != GameMode.CREATIVE) {
            int left = held.getAmount() - 1;
            if (left <= 0) {
                player.getInventory().setItemInMainHand(null);
            } else {
                ItemStack remaining = held.clone();
                remaining.setAmount(left);
                player.getInventory().setItemInMainHand(remaining);
            }
        }
        player.sendActionBar(Component.text("Texture: "
                + material.name().toLowerCase(java.util.Locale.ROOT).replace('_', ' '),
                NamedTextColor.AQUA));
    }
}
