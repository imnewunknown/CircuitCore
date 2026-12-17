package com.circuitcore.listener;

import com.circuitcore.gui.MachineGui;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Applies machine panel clicks by hand.
 *
 * <p>Cancelling the event and moving the affected stack explicitly keeps the panel and the
 * machine state in sync, so processing can never duplicate or delete an item. Output slots
 * are take-only, everything else in the panel is decorative.</p>
 */
public final class GuiListener implements Listener {

    @EventHandler
    public void onClick(@NotNull InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof MachineGui gui)) {
            return;
        }

        // Shift clicks, hotbar swaps and drops would bypass the manual transaction below.
        if (event.isShiftClick() || isUnsupported(event.getClick())) {
            event.setCancelled(true);
            return;
        }

        if (event.getClickedInventory() != top) {
            return;
        }

        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (gui.isUpgradeSlot(slot)) {
            gui.handleUpgradeClick(event);
            return;
        }
        if (gui.isIoSlot(slot)) {
            if (event.getWhoClicked() instanceof org.bukkit.entity.Player player) {
                gui.handleIoClick(player);
            }
            return;
        }
        boolean input = gui.isInputSlot(slot);
        boolean output = gui.isOutputSlot(slot);
        if (!input && !output) {
            return;
        }

        ItemStack current = copy(top.getItem(slot));
        if (MachineGui.isEmptyPlaceholder(current)) {
            current = null;
        }
        ItemStack cursor = copy(event.getCursor());
        boolean right = event.getClick() == ClickType.RIGHT;

        if (cursor == null) {
            // Pick up from the panel.
            if (current == null) {
                return;
            }
            int take = right ? (current.getAmount() + 1) / 2 : current.getAmount();
            ItemStack moved = current.clone();
            moved.setAmount(take);
            int left = current.getAmount() - take;
            top.setItem(slot, left <= 0 ? null : withAmount(current, left));
            event.getView().setCursor(moved);
        } else if (input) {
            // Deposit into an input slot.
            if (current == null) {
                int place = Math.min(right ? 1 : cursor.getAmount(), cursor.getMaxStackSize());
                top.setItem(slot, withAmount(cursor, place));
                setCursor(event, cursor, cursor.getAmount() - place);
            } else if (current.isSimilar(cursor)) {
                int add = Math.min(right ? 1 : cursor.getAmount(),
                        current.getMaxStackSize() - current.getAmount());
                if (add <= 0) {
                    return;
                }
                top.setItem(slot, withAmount(current, current.getAmount() + add));
                setCursor(event, cursor, cursor.getAmount() - add);
            } else {
                return;
            }
        } else {
            // Output slots only give items back, and only stacks the cursor can hold.
            if (current == null || !current.isSimilar(cursor)) {
                return;
            }
            int add = Math.min(right ? 1 : current.getAmount(),
                    cursor.getMaxStackSize() - cursor.getAmount());
            if (add <= 0) {
                return;
            }
            int left = current.getAmount() - add;
            top.setItem(slot, left <= 0 ? null : withAmount(current, left));
            event.getView().setCursor(withAmount(cursor, cursor.getAmount() + add));
            gui.syncSlot(slot);
            return;
        }

        gui.syncSlot(slot);
    }

    @EventHandler
    public void onDrag(@NotNull InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MachineGui)) {
            return;
        }
        int size = event.getView().getTopInventory().getSize();
        for (int slot : event.getRawSlots()) {
            if (slot < size) {
                event.setCancelled(true);
                return;
            }
        }
    }

    private static boolean isUnsupported(ClickType click) {
        return click != ClickType.LEFT && click != ClickType.RIGHT;
    }

    private static void setCursor(InventoryClickEvent event, ItemStack cursor, int amount) {
        event.getView().setCursor(amount <= 0 ? null : withAmount(cursor, amount));
    }

    private static @Nullable ItemStack copy(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return null;
        }
        return stack.clone();
    }

    private static @NotNull ItemStack withAmount(ItemStack stack, int amount) {
        ItemStack copy = stack.clone();
        copy.setAmount(amount);
        return copy;
    }
}
