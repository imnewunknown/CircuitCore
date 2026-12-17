package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.item.ItemKey;
import com.circuitcore.machine.MachineType;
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
import java.util.Comparator;
import java.util.List;

/**
 * The Research Table panel.
 *
 * <p>The top three rows preview the selected entry, show progress and expose the
 * research action. The bottom three rows are a paginated picker of every researchable
 * entry, so a player can choose what to research directly in the table instead of
 * needing the item in hand. The item in hand, when it has a guide entry, is selected
 * automatically on open. Nothing in the player's inventory is moved or consumed.</p>
 */
public final class ResearchGui implements InventoryHolder {

    private static final int SIZE = 54;
    private static final int LIST_START = 27;
    private static final int PAGE_SIZE = 27;
    private static final int PREV_SLOT = 0;
    private static final int INFO_SLOT = 4;
    private static final int NEXT_SLOT = 8;
    private static final int PREVIEW_SLOT = 11;
    private static final int ACTION_SLOT = 13;
    private static final int PROGRESS_SLOT = 15;
    private static final int HELP_SLOT = 22;
    private static final int CLOSE_SLOT = 26;

    private final CircuitCore plugin;
    private final Player player;
    private final List<String> entries;
    private final Inventory inventory;
    private @Nullable String selectedId;
    private int page;

    private ResearchGui(@NotNull CircuitCore plugin, @NotNull Player player) {
        this.plugin = plugin;
        this.player = player;
        this.entries = new ArrayList<>(plugin.research().researchableIds());
        this.entries.sort(Comparator.comparing(
                id -> !plugin.research().isLocked(player, id)));
        ItemStack hand = player.getInventory().getItemInMainHand();
        String handId = hand.getType().isAir() ? null : plugin.itemRegistry().idOf(hand);
        this.selectedId = handId != null ? handId
                : (entries.isEmpty() ? null : entries.get(0));
        if (selectedId != null) {
            int index = entries.indexOf(selectedId);
            if (index >= 0) {
                this.page = index / PAGE_SIZE;
            }
        }
        this.inventory = Bukkit.createInventory(this, SIZE, title());
        render();
    }

    /**
     * Opens the table, preselecting the item in the player's main hand when it has a
     * guide entry.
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
     * Handles one click: page navigation, entry selection, the research action and close.
     */
    public void handleClick(int slot) {
        if (slot == CLOSE_SLOT) {
            player.closeInventory();
            return;
        }
        if (slot == PREV_SLOT) {
            if (page > 0) {
                page--;
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.4f, 1.2f);
                render();
            }
            return;
        }
        if (slot == NEXT_SLOT) {
            if (page + 1 < pages()) {
                page++;
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.4f, 1.2f);
                render();
            }
            return;
        }
        if (slot >= LIST_START && slot < LIST_START + PAGE_SIZE) {
            int index = page * PAGE_SIZE + (slot - LIST_START);
            if (index < entries.size()) {
                selectedId = entries.get(index);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.4f, 1.5f);
                render();
            }
            return;
        }
        if (slot != ACTION_SLOT || selectedId == null) {
            return;
        }

        String id = selectedId;
        String display = display(id);
        boolean locked = plugin.research().isLocked(player, id);
        if (locked) {
            plugin.research().research(player, id);
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.5f, 1.4f);
            player.sendMessage(Component.text("Researched ", NamedTextColor.GREEN)
                    .append(Component.text(display, NamedTextColor.WHITE))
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

    private int pages() {
        return Math.max(1, (entries.size() + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    private void render() {
        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < SIZE; slot++) {
            inventory.setItem(slot, filler);
        }
        if (page >= pages()) {
            page = pages() - 1;
        }

        inventory.setItem(INFO_SLOT, named(Material.ENCHANTING_TABLE, "Research Table",
                List.of(line("Pick an entry below and research it here.", NamedTextColor.GRAY),
                        line("Research is permanent and per player.",
                                NamedTextColor.DARK_GRAY))));

        renderPreview();
        renderAction();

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
                List.of(line("Click an entry in the list to select it.", NamedTextColor.GRAY),
                        line("Click Research to unlock its guide page.", NamedTextColor.GRAY),
                        line("Research once per entry; it stays unlocked", NamedTextColor.GRAY),
                        line("for your player and costs nothing.", NamedTextColor.GRAY))));

        if (page > 0) {
            inventory.setItem(PREV_SLOT, named(Material.SPECTRAL_ARROW, "Previous page",
                    List.of(line("Page " + page + " of " + pages(), NamedTextColor.GRAY),
                            line("Click to go back.", NamedTextColor.GREEN))));
        }
        if (page + 1 < pages()) {
            inventory.setItem(NEXT_SLOT, named(Material.SPECTRAL_ARROW, "Next page",
                    List.of(line("Page " + (page + 2) + " of " + pages(), NamedTextColor.GRAY),
                            line("Click for more entries.", NamedTextColor.GREEN))));
        }

        if (entries.isEmpty()) {
            inventory.setItem(LIST_START + 4, named(Material.BARRIER, "No research entries",
                    List.of(line("Research gating is disabled or no", NamedTextColor.GRAY),
                            line("entries are locked at this tier.", NamedTextColor.GRAY))));
        } else {
            int start = page * PAGE_SIZE;
            for (int offset = 0; offset < PAGE_SIZE && start + offset < entries.size(); offset++) {
                String id = entries.get(start + offset);
                inventory.setItem(LIST_START + offset, entryIcon(id));
            }
        }

        inventory.setItem(CLOSE_SLOT, named(Material.BARRIER, "Close",
                List.of(line("Close the table.", NamedTextColor.GRAY))));
    }

    private void renderPreview() {
        if (selectedId == null) {
            inventory.setItem(PREVIEW_SLOT, named(Material.BARRIER, "Select an item",
                    List.of(line("Choose an entry from the list below.",
                            NamedTextColor.GRAY))));
            return;
        }
        String display = display(selectedId);
        if (plugin.research().isLocked(player, selectedId)) {
            inventory.setItem(PREVIEW_SLOT, named(Material.BARRIER, display + " (locked)",
                    List.of(line("Locked in the guide.", NamedTextColor.RED),
                            line("Tier " + tier(selectedId), NamedTextColor.AQUA),
                            line("Research it here to open its guide page.",
                                    NamedTextColor.GRAY))));
            return;
        }
        ItemStack preview = icon(selectedId).clone();
        appendLore(preview, List.of(
                line(display, NamedTextColor.WHITE),
                line("Already available in the guide.", NamedTextColor.GREEN),
                line("Tier " + tier(selectedId), NamedTextColor.AQUA)));
        inventory.setItem(PREVIEW_SLOT, preview);
    }

    private void renderAction() {
        if (selectedId == null) {
            inventory.setItem(ACTION_SLOT, named(Material.BARRIER, "Nothing to research",
                    List.of(line("Pick an entry from the list first.",
                            NamedTextColor.GRAY))));
            return;
        }
        String display = display(selectedId);
        if (plugin.research().isLocked(player, selectedId)) {
            inventory.setItem(ACTION_SLOT, named(Material.ENCHANTED_BOOK, "Research this item",
                    List.of(line(display, NamedTextColor.WHITE),
                            line("Unlocks its guide page for you.", NamedTextColor.GRAY),
                            line("The item is not consumed.", NamedTextColor.DARK_GRAY),
                            line("Click to research.", NamedTextColor.GREEN))));
        } else {
            inventory.setItem(ACTION_SLOT, named(Material.BOOK, "Open guide page",
                    List.of(line(display, NamedTextColor.WHITE),
                            line("Already available in the guide.",
                                    NamedTextColor.GREEN),
                            line("Click to open it.", NamedTextColor.GREEN))));
        }
    }

    private @NotNull ItemStack entryIcon(@NotNull String id) {
        String display = display(id);
        boolean locked = plugin.research().isLocked(player, id);
        boolean selected = id.equals(selectedId);
        if (locked) {
            return named(Material.BARRIER, display + " (locked)",
                    List.of(line(selected ? "Selected." : "Click to select.",
                                    selected ? NamedTextColor.GREEN : NamedTextColor.GRAY),
                            line("Tier " + tier(id), NamedTextColor.AQUA),
                            line("Research it here to unlock its guide page.",
                                    NamedTextColor.GRAY)));
        }
        ItemStack icon = icon(id).clone();
        appendLore(icon, List.of(
                line(selected ? "Selected." : "Click to select.",
                        selected ? NamedTextColor.GREEN : NamedTextColor.GRAY),
                line("Researched - available in the guide.", NamedTextColor.GREEN),
                line("Tier " + tier(id), NamedTextColor.AQUA)));
        return icon;
    }

    private @NotNull ItemStack icon(@NotNull String id) {
        ItemStack custom = plugin.itemRegistry().create(id, 1);
        if (custom != null) {
            return custom;
        }
        MachineType type = plugin.machineManager().type(id).orElse(null);
        return new ItemStack(type == null ? Material.PAPER : type.block());
    }

    private @NotNull String display(@NotNull String id) {
        ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
        if (key != null) {
            return key.display();
        }
        MachineType type = plugin.machineManager().type(id).orElse(null);
        return type == null ? id : type.display();
    }

    private int tier(@NotNull String id) {
        ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
        if (key != null) {
            return key.tier();
        }
        MachineType type = plugin.machineManager().type(id).orElse(null);
        return type == null ? 0 : type.tier();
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
