package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.gui.GuideGui;
import com.circuitcore.item.ItemKey;
import com.circuitcore.util.Text;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

/**
 * Opens the guide from the guide book and hands the book to new players.
 *
 * <p>The guide inventory is read-only: every click and drag inside it is cancelled
 * before {@link GuideGui#handleClick(int, Player)} runs the navigation action.</p>
 */
public final class GuideListener implements Listener {

    private static final String GUIDE_BOOK_ID = "guide_book";

    private final CircuitCore plugin;
    private final NamespacedKey receivedKey;

    public GuideListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
        this.receivedKey = new NamespacedKey(plugin, "guide_received");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(@NotNull InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof GuideGui gui)) {
            return;
        }
        event.setCancelled(true);
        if (event.getClickedInventory() == event.getView().getTopInventory()
                && event.getWhoClicked() instanceof Player player) {
            gui.handleClick(event.getRawSlot(), player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(@NotNull InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof GuideGui) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onUse(@NotNull PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block != null && plugin.machineManager().at(block.getLocation()).isPresent()) {
            return;
        }

        if (!GUIDE_BOOK_ID.equals(plugin.itemRegistry().idOf(event.getItem()))) {
            return;
        }

        event.setCancelled(true);
        GuideGui.open(plugin, event.getPlayer());
    }

    @EventHandler
    public void onJoin(@NotNull PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (player.getPersistentDataContainer().has(receivedKey, PersistentDataType.BYTE)) {
            return;
        }
        player.getPersistentDataContainer().set(receivedKey, PersistentDataType.BYTE, (byte) 1);

        ItemStack book = plugin.itemRegistry().create(ItemKey.GUIDE_BOOK, 1);
        if (book != null) {
            player.getInventory().addItem(book).values().forEach(leftover ->
                    player.getWorld().dropItemNaturally(player.getLocation(), leftover));
        }

        player.sendMessage(Text.message(plugin, "messages.guide-welcome",
                "<gray>New to CircuitCore? <click:run_command:'/cc guide'><aqua><bold>[Open Guide]</bold></aqua></click> "
                        + "<dark_gray>or</dark_gray> <white>/cc guide</white></gray>"));
    }
}
