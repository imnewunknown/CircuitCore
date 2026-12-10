package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.recipe.CraftingMatcher;
import com.circuitcore.recipe.WorkbenchMatch;
import com.circuitcore.util.ItemSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The 3x3 Circuit Workbench GUI.
 *
 * <p>Recipes are matched from {@link com.circuitcore.core.CraftingService} instead of being
 * registered as vanilla crafting-table recipes. The nine grid slots are persisted in the
 * workbench machine instance, so closing the GUI, breaking the block or restarting the
 * server never duplicates or deletes ingredients.</p>
 *
 * <p>The grid slots are managed by vanilla inventory logic: players can place, split and
 * shift-click ingredients exactly like in a crafting table. Every non-grid slot is locked.
 * After each click the grid is copied into the machine instance on the next tick and the
 * result preview is refreshed.</p>
 */
public final class WorkbenchGui implements InventoryHolder {

    private static final int SIZE = 27;
    private static final int RESULT_SLOT = 24;
    private static final int HELP_SLOT = 22;
    private static final int[] GRID_SLOTS = {10, 11, 12, 19, 20, 21, 28, 29, 30};

    private final CircuitCore plugin;
    private final MachineInstance instance;
    private final Inventory inventory;

    private WorkbenchGui(@NotNull CircuitCore plugin, @NotNull MachineInstance instance) {
        this.plugin = plugin;
        this.instance = instance;
        this.inventory = Bukkit.createInventory(this, SIZE, title());
        fillBackground();
        for (int index = 0; index < GRID_SLOTS.length; index++) {
            inventory.setItem(GRID_SLOTS[index], ItemSerializer.decode(instance.inventory().get(index)));
        }
        refreshResult();
    }

    /**
     * Opens the workbench for a player.
     */
    public static void open(@NotNull CircuitCore plugin, @NotNull Player player,
                            @NotNull MachineInstance instance) {
        WorkbenchGui gui = new WorkbenchGui(plugin, instance);
        player.openInventory(gui.getInventory());
        player.playSound(player.getLocation(), Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 0.6f, 1.3f);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * @return the placed workbench shown by this GUI
     */
    public @NotNull MachineInstance instance() {
        return instance;
    }

    /**
     * Persists the current grid into the machine instance.
     */
    public void save() {
        for (int index = 0; index < GRID_SLOTS.length; index++) {
            String encoded = ItemSerializer.encode(inventory.getItem(GRID_SLOTS[index]));
            if (encoded == null) {
                instance.inventory().remove(index);
            } else {
                instance.inventory().put(index, encoded);
            }
        }
    }

    /**
     * @return the nine grid stacks, in row-major order
     */
    private @NotNull ItemStack[] grid() {
        ItemStack[] grid = new ItemStack[GRID_SLOTS.length];
        for (int index = 0; index < GRID_SLOTS.length; index++) {
            grid[index] = inventory.getItem(GRID_SLOTS[index]);
        }
        return grid;
    }

    /**
     * Handles a click in the workbench or the player's own inventory.
     */
    public void handleClick(@NotNull InventoryClickEvent event, @NotNull Player player) {
        Inventory top = event.getView().getTopInventory();
        if (event.getClickedInventory() == top) {
            int slot = event.getRawSlot();
            if (slot == RESULT_SLOT) {
                event.setCancelled(true);
                craft(player, event);
                return;
            }
            if (gridIndex(slot) < 0) {
                // Background, help and any other locked slot.
                event.setCancelled(true);
                return;
            }
            // Vanilla handles grid clicks; copy the grid back on the next tick.
            scheduleSync();
            return;
        }

        if (event.getClickedInventory() == null) {
            return;
        }

        if (event.getClick() == ClickType.DOUBLE_CLICK
                || event.getClick() == ClickType.CREATIVE) {
            event.setCancelled(true);
            return;
        }

        // Shift-clicks from the player inventory may only fill the grid. Left to vanilla,
        // they would also target the result preview and the locked filler slots; the
        // preview is overwritten on the next refresh, which would delete the moved stack.
        if (event.isShiftClick()) {
            event.setCancelled(true);
            deposit(event);
            return;
        }

        scheduleSync();
    }

    /**
     * Moves the shift-clicked stack from the player inventory into free grid slots.
     */
    private void deposit(@NotNull InventoryClickEvent event) {
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }

        ItemStack remaining = clicked.clone();
        for (int index = 0; index < GRID_SLOTS.length && remaining.getAmount() > 0; index++) {
            ItemStack existing = inventory.getItem(GRID_SLOTS[index]);
            if (existing == null || existing.getType().isAir()) {
                int place = Math.min(remaining.getAmount(), remaining.getMaxStackSize());
                ItemStack placed = remaining.clone();
                placed.setAmount(place);
                inventory.setItem(GRID_SLOTS[index], placed);
                remaining.setAmount(remaining.getAmount() - place);
            } else if (existing.isSimilar(remaining)) {
                int room = existing.getMaxStackSize() - existing.getAmount();
                if (room <= 0) {
                    continue;
                }
                int place = Math.min(remaining.getAmount(), room);
                ItemStack merged = existing.clone();
                merged.setAmount(existing.getAmount() + place);
                inventory.setItem(GRID_SLOTS[index], merged);
                remaining.setAmount(remaining.getAmount() - place);
            }
        }

        if (remaining.getAmount() == clicked.getAmount()) {
            return;
        }

        Inventory source = event.getClickedInventory();
        if (source != null) {
            source.setItem(event.getSlot(), remaining.getAmount() <= 0 ? null : remaining);
        }
        save();
        refreshResult();
    }

    private void scheduleSync() {
        Bukkit.getScheduler().runTask(plugin, () -> {
            save();
            refreshResult();
        });
    }

    /**
     * Saves the grid and refreshes the result preview on the next tick.
     */
    public void sync() {
        scheduleSync();
    }

    private void fillBackground() {
        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < SIZE; slot++) {
            inventory.setItem(slot, filler);
        }
        inventory.setItem(HELP_SLOT, named(Material.PAPER, "Circuit Workbench",
                List.of(line("Place ingredients in the 3x3 grid.", NamedTextColor.GRAY),
                        line("Click the result to craft one.", NamedTextColor.GRAY),
                        line("Shift-click the result to craft all.", NamedTextColor.GRAY),
                        line("Recipes are shown in /cc guide.", NamedTextColor.DARK_GRAY))));
    }

    private void refreshResult() {
        Optional<WorkbenchMatch> match = plugin.craftingService().findMatch(grid());
        if (match.isEmpty()) {
            inventory.setItem(RESULT_SLOT, named(Material.BARRIER, "No recipe",
                    List.of(line("Arrange ingredients in the 3x3 grid.", NamedTextColor.GRAY),
                            line("Place the same shape anywhere in the grid.",
                                    NamedTextColor.DARK_GRAY))));
            return;
        }

        ItemStack result = match.get().recipe().result().clone();
        result.setAmount(Math.max(1, result.getAmount()));
        ItemMeta meta = result.getItemMeta();
        if (meta != null) {
            List<Component> lore = new ArrayList<>();
            if (meta.lore() != null) {
                lore.addAll(meta.lore());
            }
            lore.add(line("Click to craft one.", NamedTextColor.GREEN));
            lore.add(line("Shift-click to craft as many as possible.", NamedTextColor.DARK_GRAY));
            meta.lore(lore);
            result.setItemMeta(meta);
        }
        inventory.setItem(RESULT_SLOT, result);
    }

    private void craft(@NotNull Player player, @NotNull InventoryClickEvent event) {
        ItemStack[] grid = grid();
        Optional<WorkbenchMatch> maybe = plugin.craftingService().findMatch(grid);
        if (maybe.isEmpty()) {
            return;
        }
        WorkbenchMatch match = maybe.get();
        ItemStack base = match.recipe().result().clone();
        int perCraft = Math.max(1, base.getAmount());
        int maxByStack = Math.max(1, base.getMaxStackSize() / perCraft);

        int crafts = event.isShiftClick()
                ? Math.min(CraftingMatcher.maxCrafts(match, grid), maxByStack)
                : 1;
        if (crafts <= 0) {
            return;
        }

        ItemStack result = base.clone();
        result.setAmount(perCraft * crafts);

        ItemStack cursor = player.getItemOnCursor();
        if (!event.isShiftClick()) {
            if (cursor != null && !cursor.getType().isAir()
                    && (!cursor.isSimilar(result)
                    || cursor.getAmount() + result.getAmount() > cursor.getMaxStackSize())) {
                return;
            }
        }

        CraftingMatcher.consume(match, grid, crafts);
        for (int index = 0; index < GRID_SLOTS.length; index++) {
            inventory.setItem(GRID_SLOTS[index], grid[index]);
        }
        save();

        if (event.isShiftClick()) {
            player.getInventory().addItem(result).values().forEach(leftover ->
                    player.getWorld().dropItemNaturally(player.getLocation(), leftover));
        } else {
            ItemStack target = result;
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) {
                    return;
                }
                ItemStack current = player.getItemOnCursor();
                if (current == null || current.getType().isAir()) {
                    player.setItemOnCursor(target);
                } else if (current.isSimilar(target)) {
                    ItemStack merged = current.clone();
                    merged.setAmount(current.getAmount() + target.getAmount());
                    player.setItemOnCursor(merged);
                } else {
                    player.getInventory().addItem(target).values().forEach(leftover ->
                            player.getWorld().dropItemNaturally(player.getLocation(), leftover));
                }
            });
        }

        refreshResult();
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.35f, 1.6f);
    }

    private static int gridIndex(int slot) {
        for (int index = 0; index < GRID_SLOTS.length; index++) {
            if (GRID_SLOTS[index] == slot) {
                return index;
            }
        }
        return -1;
    }

    private static @NotNull Component title() {
        return Component.text("Circuit Workbench", NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false);
    }

    private static @NotNull ItemStack named(@NotNull Material material, @NotNull String name,
                                            @NotNull List<Component> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(name, NamedTextColor.WHITE)
                    .decoration(TextDecoration.ITALIC, false));
            if (!lore.isEmpty()) {
                meta.lore(lore);
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private static @NotNull Component line(@NotNull String text, @NotNull NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
