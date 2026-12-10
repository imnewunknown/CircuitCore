package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.gui.GuideGui;
import com.circuitcore.item.ItemKey;
import com.circuitcore.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Opens the guide from the guide book and hands the starter kit to new players.
 *
 * <p>Opening an inventory directly inside {@link PlayerInteractEvent} can race with the
 * client's own item-use packet, so the guide is opened on the next tick. Right-clicking the
 * book while it sits in the player's inventory opens the guide as well.</p>
 */
public final class GuideListener implements Listener {

    private static final String GUIDE_BOOK_ID = "guide_book";

    private final CircuitCore plugin;
    private final NamespacedKey receivedKey;
    private final NamespacedKey workbenchKey;

    public GuideListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
        this.receivedKey = new NamespacedKey(plugin, "guide_received");
        this.workbenchKey = new NamespacedKey(plugin, "workbench_received");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(@NotNull InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof GuideGui gui) {
            event.setCancelled(true);
            if (event.getClickedInventory() == event.getView().getTopInventory()
                    && event.getWhoClicked() instanceof Player player) {
                gui.handleClick(event.getRawSlot(), player);
            }
            return;
        }

        // Right-clicking the book in the player's own inventory is a second, reliable way
        // to open the guide when a held-item interaction is swallowed by another plugin.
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
        if (!GUIDE_BOOK_ID.equals(plugin.itemRegistry().idOf(event.getCurrentItem()))) {
            return;
        }

        event.setCancelled(true);
        openNextTick(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(@NotNull InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof GuideGui) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onUse(@NotNull PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        if (event.getHand() == EquipmentSlot.OFF_HAND
                && GUIDE_BOOK_ID.equals(plugin.itemRegistry().idOf(
                        player.getInventory().getItemInMainHand()))) {
            // Both hands hold the guide: the main-hand event already opened it.
            return;
        }
        ItemStack held = heldGuide(player, event.getHand());
        if (held == null) {
            held = event.getItem();
        }
        if (!GUIDE_BOOK_ID.equals(plugin.itemRegistry().idOf(held))) {
            return;
        }

        // Let placed machines and devices handle their own right-clicks.
        Block block = event.getClickedBlock();
        if (block != null && plugin.machineManager().at(block.getLocation()).isPresent()) {
            return;
        }

        event.setCancelled(true);
        openNextTick(player);
    }

    @EventHandler
    public void onJoin(@NotNull PlayerJoinEvent event) {
        Player player = event.getPlayer();
        boolean firstGuide = giveOnce(player, receivedKey, ItemKey.GUIDE_BOOK);
        giveOnce(player, workbenchKey, ItemKey.WORKBENCH);
        if (!firstGuide) {
            return;
        }

        player.sendMessage(Text.message(plugin, "messages.guide-welcome",
                "<gray>New to CircuitCore? <click:run_command:'/cc guide'><aqua><bold>[Open Guide]</bold></aqua></click> "
                        + "<dark_gray>or</dark_gray> <white>/cc guide</white></gray>\n"
                        + "<gray>You also received a <white>Circuit Workbench</white>; place it to craft machines.</gray>"));
    }

    private @Nullable ItemStack heldGuide(@NotNull Player player,
                                          @Nullable EquipmentSlot hand) {
        if (hand != null) {
            ItemStack item = player.getInventory().getItem(hand);
            if (item != null) {
                return item;
            }
        }
        return player.getInventory().getItemInMainHand();
    }

    private void openNextTick(@NotNull Player player) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                GuideGui.open(plugin, player);
            }
        });
    }

    /**
     * Gives one item the first time a player joins.
     *
     * @return {@code true} when the item was given by this call
     */
    private boolean giveOnce(@NotNull Player player, @NotNull NamespacedKey key,
                             @NotNull ItemKey item) {
        if (player.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            return false;
        }
        player.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);

        ItemStack stack = plugin.itemRegistry().create(item, 1);
        if (stack != null) {
            player.getInventory().addItem(stack).values().forEach(leftover ->
                    player.getWorld().dropItemNaturally(player.getLocation(), leftover));
        }
        return true;
    }
}
