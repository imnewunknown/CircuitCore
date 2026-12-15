package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.gui.DeviceGui;
import com.circuitcore.item.ItemKey;
import com.circuitcore.util.LocationKey;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Opens the device panel when a portable device is right-clicked.
 *
 * <p>Clicks on placed machines are left to
 * {@link MachineInteractListener} so holding a laptop does not open two panels at once.
 * The panel is opened on the next tick because some device items (the laptop uses a
 * writable book) trigger a vanilla item action in the same tick.</p>
 */
public final class PortableDeviceListener implements Listener {

    private final CircuitCore plugin;

    public PortableDeviceListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInteract(@NotNull PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack held = heldItem(player, event.getHand());
        if (held == null) {
            held = event.getItem();
        }
        String id = plugin.itemRegistry().idOf(held);
        if (id == null) {
            return;
        }
        if (com.circuitcore.backpack.BackpackData.ITEM_ID.equals(id)) {
            openBackpackFromHand(event, player);
            return;
        }
        if (!plugin.deviceService().isPortable(id)) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block != null) {
            if (plugin.machineManager().isMachine(LocationKey.of(block.getLocation()))) {
                return;
            }
            // Do not hijack a chest, furnace or other inventory block.
            if (!player.isSneaking() && block.getState() instanceof InventoryHolder) {
                return;
            }
        }

        ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
        if (key == null) {
            return;
        }

        event.setCancelled(true);
        openNextTick(player, key);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(@NotNull InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof Player)
                || !(event.getWhoClicked() instanceof Player player)
                || event.getClickedInventory() != player.getInventory()
                || event.getClick() != ClickType.RIGHT) {
            return;
        }
        ItemStack cursor = event.getCursor();
        if (cursor != null && !cursor.getType().isAir()) {
            return;
        }

        String id = plugin.itemRegistry().idOf(event.getCurrentItem());
        if (id == null) {
            return;
        }
        if (com.circuitcore.backpack.BackpackData.ITEM_ID.equals(id)) {
            event.setCancelled(true);
            int slot = event.getSlot();
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (player.isOnline()) {
                    com.circuitcore.gui.BackpackGui.open(plugin, player, slot);
                }
            });
            return;
        }
        if (!plugin.deviceService().isPortable(id)) {
            return;
        }
        ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
        if (key == null) {
            return;
        }

        event.setCancelled(true);
        openNextTick(player, key);
    }

    private void openBackpackFromHand(@NotNull PlayerInteractEvent event,
                                      @NotNull Player player) {
        Block block = event.getClickedBlock();
        if (block != null) {
            if (plugin.machineManager().isMachine(LocationKey.of(block.getLocation()))) {
                return;
            }
            if (!player.isSneaking() && block.getState() instanceof InventoryHolder) {
                return;
            }
        }
        event.setCancelled(true);
        int slot = event.getHand() == EquipmentSlot.OFF_HAND
                ? 40 : player.getInventory().getHeldItemSlot();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                com.circuitcore.gui.BackpackGui.open(plugin, player, slot);
            }
        });
    }

    private void openNextTick(@NotNull Player player, @NotNull ItemKey key) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                DeviceGui.openPortable(plugin, player, key);
            }
        });
    }

    private static @Nullable ItemStack heldItem(@NotNull Player player,
                                                @Nullable EquipmentSlot hand) {
        if (hand != null) {
            ItemStack item = player.getInventory().getItem(hand);
            if (item != null) {
                return item;
            }
        }
        return player.getInventory().getItemInMainHand();
    }
}
