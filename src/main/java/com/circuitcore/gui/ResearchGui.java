package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.item.ItemKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Research Table panel.
 *
 * <p>The item in the player's main hand is the research key. Clicking the action button
 * unlocks its guide entry permanently for that player, then opens the freshly unlocked
 * page. Nothing is moved or consumed, so the panel is safe to close at any moment.</p>
 */
public final class ResearchGui implements InventoryHolder {

    private static final int SIZE = 27;
    private static final int PREVIEW_SLOT = 11;
    private static final int ACTION_SLOT = 13;
    private static final int PROGRESS_SLOT = 15;
    private static final int HELP_SLOT = 22;
    private static final int CLOSE_SLOT = 26;

    private final CircuitCore plugin;
    private final Player player;
    private final @Nullable ItemStack held;
    private final @Nullable String id;
    private final Inventory inventory;

    private ResearchGui(@NotNull CircuitCore plugin, @NotNull Player player) {
        this.plugin = plugin;
        this.player = player;
        ItemStack hand = player.getInventory().getItemInMainHand();
        this.held = hand.getType().isAir() ? null : hand.clone();
        this.id = held == null ? null : plugin.itemRegistry().idOf(held);
        this.inventory = Bukkit.createInventory(this, SIZE, title());
        render();
    }

    /**
     * Opens the table and reads the item in the player's main hand.
     */
    public static void open(@NotNull CircuitCore plugin, @NotNull Player player) {
        player.openInventory(new ResearchGui(plugin, player).inventory);
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.6f, 1.2f);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * Handles one click; only the action and close buttons do anything.
     */
    public void handleClick(int slot) {
        if (slot == CLOSE_SLOT) {
            player.closeInventory();
            return;
        }
        if (slot != ACTION_SLOT || id == null) {
            return;
        }

        boolean locked = plugin.research().isLocked(player, id);
        if (locked) {
            plugin.research().research(player, id);
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.5f, 1.4f);
            ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
            player.sendMessage(Component.text("Researched ", NamedTextColor.GREEN)
                    .append(Component.text(key == null ? id : key.display(),
                            NamedTextColor.WHITE))
                    .append(Component.text(" — its guide page is now open.",
                            NamedTextColor.GREEN)));
        } else {
            player.sendActionBar(Component.text("Already available in the guide.",
                    NamedTextColor.GRAY));
        }

        player.closeInventory();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            if (plugin.machineManager().type(id).isPresent()) {
                GuideGui.openMachine(plugin, player, id);
            } else {
                GuideGui.openItem(plugin, player, id);
            }
        });
    }

    private void render() {
        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < SIZE; slot++) {
            inventory.setItem(slot, filler);
        }

        inventory.setItem(4, named(Material.ENCHANTING_TABLE, "Research Table",
                List.of(line("Hold an item and research it here.", NamedTextColor.GRAY),
                        line("Research is permanent and per player.", NamedTextColor.DARK_GRAY))));

        ItemStack preview;
        boolean locked = id != null && plugin.research().isLocked(player, id);
        if (held == null) {
            preview = named(Material.BARRIER, "No item in hand",
                    List.of(line("Hold a CircuitCore item in your main hand.",
                            NamedTextColor.GRAY)));
        } else if (id == null) {
            preview = held.clone();
            appendLore(preview, List.of(line("This item has no guide entry.",
                    NamedTextColor.RED)));
        } else {
            preview = held.clone();
            ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
            List<Component> lore = new ArrayList<>();
            lore.add(line(key == null ? id : key.display(), NamedTextColor.WHITE));
            lore.add(locked
                    ? line("Locked in the guide.", NamedTextColor.RED)
                    : line("Already available in the guide.", NamedTextColor.GREEN));
            lore.add(line("Tier " + (key == null ? "?" : key.tier()),
                    NamedTextColor.AQUA));
            appendLore(preview, lore);
        }
        inventory.setItem(PREVIEW_SLOT, preview);

        if (id == null) {
            inventory.setItem(ACTION_SLOT, named(Material.BARRIER, "Nothing to research",
                    List.of(line("Hold a CircuitCore item first.", NamedTextColor.GRAY))));
        } else if (locked) {
            inventory.setItem(ACTION_SLOT, named(Material.ENCHANTED_BOOK, "Research this item",
                    List.of(line("Unlocks its guide page for you.", NamedTextColor.GRAY),
                            line("The item is not consumed.", NamedTextColor.DARK_GRAY),
                            line("Click to research.", NamedTextColor.GREEN))));
        } else {
            inventory.setItem(ACTION_SLOT, named(Material.BOOK, "Open guide page",
                    List.of(line("This entry is already readable.", NamedTextColor.GRAY),
                            line("Click to open it.", NamedTextColor.GREEN))));
        }

        int unlocked = plugin.research().unlockedCount(player);
        int total = plugin.research().lockableCount();
        inventory.setItem(PROGRESS_SLOT, named(Material.KNOWLEDGE_BOOK, "Research progress",
                List.of(line(unlocked + " / " + total + " entries researched",
                                NamedTextColor.WHITE),
                        line("Entries at tier "
                                        + plugin.configManager().guideResearchMinTier()
                                        + " or above start locked.",
                                NamedTextColor.GRAY))));

        inventory.setItem(HELP_SLOT, named(Material.PAPER, "How it works",
                List.of(line("Right-click a Research Table with any", NamedTextColor.GRAY),
                        line("CircuitCore item in your main hand.", NamedTextColor.GRAY),
                        line("Research once per item; the guide", NamedTextColor.GRAY),
                        line("stays unlocked for your player.", NamedTextColor.GRAY))));

        inventory.setItem(CLOSE_SLOT, named(Material.BARRIER, "Close",
                List.of(line("Close the table.", NamedTextColor.GRAY))));
    }

    private static @NotNull Component title() {
        return Component.text("Research Table", NamedTextColor.LIGHT_PURPLE)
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

    private static void appendLore(@NotNull ItemStack stack, @NotNull List<Component> extra) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return;
        }
        List<Component> lore = new ArrayList<>();
        if (meta.lore() != null) {
            lore.addAll(meta.lore());
        }
        lore.addAll(extra);
        meta.lore(lore);
        stack.setItemMeta(meta);
    }

    private static @NotNull Component line(@NotNull String text, @NotNull NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
