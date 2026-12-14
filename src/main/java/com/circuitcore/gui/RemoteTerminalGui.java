package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.device.DeviceService;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Remote terminal opened from a CircuitCore device.
 *
 * <p>A device lists every machine inside its range. Clicking an entry opens the real machine
 * panel, so a monitor, laptop or server becomes an actual control room instead of a static
 * information screen.</p>
 */
public final class RemoteTerminalGui implements InventoryHolder {

    private static final int SIZE = 54;
    private static final int[] CONTENT = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };

    private final CircuitCore plugin;
    private final Inventory inventory;
    private final Location center;
    private final int range;
    private final @Nullable MachineInstance excluded;
    private final Map<Integer, MachineInstance> entries = new HashMap<>();
    private int page;
    private int totalMachines;

    private RemoteTerminalGui(@NotNull CircuitCore plugin, @NotNull Location center, int range,
                              @Nullable MachineInstance excluded, @NotNull String title) {
        this.plugin = plugin;
        this.center = center;
        this.range = range;
        this.excluded = excluded;
        this.inventory = Bukkit.createInventory(this, SIZE, Component.text(title,
                NamedTextColor.LIGHT_PURPLE).decoration(TextDecoration.ITALIC, false));
        refresh();
    }

    /**
     * Opens a terminal centered on a block.
     *
     * @param range blocks to scan, or {@code -1} for every world
     */
    public static void open(@NotNull CircuitCore plugin, @NotNull Player player,
                            @NotNull Location center, int range, @Nullable MachineInstance excluded,
                            @NotNull String title) {
        RemoteTerminalGui gui = new RemoteTerminalGui(plugin, center, range, excluded, title);
        player.openInventory(gui.getInventory());
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BIT, 0.6f, 1.5f);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * Handles a click in the terminal.
     */
    public void handleClick(int slot, @NotNull Player player) {
        if (slot == 45) {
            refresh();
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.4f);
            return;
        }
        if (slot == 49) {
            player.closeInventory();
            return;
        }
        if (slot == 48 && page > 0) {
            page--;
            refresh();
            return;
        }
        if (slot == 50 && (page + 1) * CONTENT.length < totalMachines) {
            page++;
            refresh();
            return;
        }

        MachineInstance target = entries.get(slot);
        if (target == null) {
            return;
        }

        player.closeInventory();
        Bukkit.getScheduler().runTask(plugin, () -> openMachine(plugin, player, target));
    }

    private void refresh() {
        entries.clear();
        inventory.clear();

        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < SIZE; slot++) {
            inventory.setItem(slot, filler);
        }

        List<MachineInstance> machines = collect();
        totalMachines = machines.size();
        int pages = Math.max(1, (totalMachines + CONTENT.length - 1) / CONTENT.length);
        page = Math.min(page, pages - 1);

        inventory.setItem(4, named(Material.ENDER_EYE, "Remote Terminal",
                List.of(line(range < 0 ? "Range: global" : "Range: " + range + " blocks",
                                NamedTextColor.AQUA),
                        line("Machines found: " + totalMachines, NamedTextColor.WHITE),
                        line("Click a machine to open its panel.", NamedTextColor.GRAY))));

        int start = page * CONTENT.length;
        for (int index = 0; index < CONTENT.length && start + index < totalMachines; index++) {
            MachineInstance instance = machines.get(start + index);
            int slot = CONTENT[index];
            inventory.setItem(slot, icon(instance));
            entries.put(slot, instance);
        }

        if (machines.isEmpty()) {
            inventory.setItem(22, named(Material.BARRIER, "No machines in range",
                    List.of(line("Move closer or connect a larger device.", NamedTextColor.GRAY))));
        }

        if (page > 0) {
            inventory.setItem(48, named(Material.SPECTRAL_ARROW, "Previous page",
                    List.of(line("Page " + page + " of " + pages, NamedTextColor.GRAY))));
        }
        if (page + 1 < pages) {
            inventory.setItem(50, named(Material.SPECTRAL_ARROW, "Next page",
                    List.of(line("Page " + (page + 2) + " of " + pages, NamedTextColor.GRAY))));
        }

        inventory.setItem(45, named(Material.LIME_DYE, "Refresh",
                List.of(line("Rescan for machines.", NamedTextColor.GRAY))));
        inventory.setItem(49, named(Material.BARRIER, "Close",
                List.of(line("Close the terminal.", NamedTextColor.GRAY))));
    }

    private @NotNull List<MachineInstance> collect() {
        List<MachineInstance> found = new ArrayList<>();
        for (MachineInstance instance : plugin.machineManager().all()) {
            if (excluded != null && instance.id().equals(excluded.id())) {
                continue;
            }
            if (plugin.machineManager().type(instance.typeId()).isEmpty()) {
                continue;
            }
            // Cables are infrastructure, not control targets.
            if (com.circuitcore.energy.CableTier.isCable(instance.typeId())) {
                continue;
            }
            if (range < 0) {
                found.add(instance);
                continue;
            }
            Location location = instance.location().toLocation();
            if (location == null || location.getWorld() == null
                    || center.getWorld() == null
                    || !location.getWorld().equals(center.getWorld())) {
                continue;
            }
            if (location.distanceSquared(center) <= (double) range * range) {
                found.add(instance);
            }
        }

        found.sort(Comparator
                .comparingDouble((MachineInstance instance) -> distance(instance))
                .thenComparing(instance -> instance.typeId()));
        return found;
    }

    private double distance(MachineInstance instance) {
        Location location = instance.location().toLocation();
        if (location == null || location.getWorld() == null || center.getWorld() == null
                || !location.getWorld().equals(center.getWorld())) {
            return Double.MAX_VALUE;
        }
        return location.distanceSquared(center);
    }

    private @NotNull ItemStack icon(@NotNull MachineInstance instance) {
        MachineType type = plugin.machineManager().type(instance.typeId()).orElse(null);
        Material material = type == null ? Material.STONE : type.block();
        String display = type == null ? instance.typeId() : type.display();

        List<Component> lore = new ArrayList<>();
        lore.add(line(instance.location().display(), NamedTextColor.DARK_GRAY));
        if (type != null) {
            lore.add(line("Draws " + money(type.energyPerTick()) + " CE/t",
                    NamedTextColor.YELLOW));
            lore.add(line("Buffer: " + money(instance.energy()) + " / "
                    + money(com.circuitcore.machine.MachineUpgrades.capacity(instance, type))
                    + " CE", NamedTextColor.AQUA));
        }
        if (instance.recipeId() != null) {
            lore.add(line("Job: " + instance.recipeId(), NamedTextColor.WHITE));
        } else {
            lore.add(line("Idle", NamedTextColor.GRAY));
        }
        if (type != null && DeviceService.isPlaceableId(type.id())) {
            lore.add(line("Device", NamedTextColor.LIGHT_PURPLE));
        }
        lore.add(line("Click to open its panel.", NamedTextColor.GREEN));

        return named(material, display, lore);
    }

    private static void openMachine(CircuitCore plugin, Player player, MachineInstance instance) {
        if (!player.isOnline()) {
            return;
        }
        MachineInstance current = plugin.machineManager().at(instance.location()).orElse(null);
        if (current == null) {
            player.sendActionBar(Component.text("That machine no longer exists.",
                    NamedTextColor.RED));
            return;
        }
        MachineType type = plugin.machineManager().type(current.typeId()).orElse(null);
        if (type == null) {
            return;
        }
        if (type.id().equals("workbench")) {
            WorkbenchGui.open(plugin, player, current);
        } else if (plugin.deviceService().isPlaceable(type.id())) {
            DeviceGui.openPlaceable(plugin, player, current, type);
        } else {
            MachineGui.open(plugin, player, current);
        }
    }

    private static String money(double value) {
        return String.format(Locale.ROOT, "%,.0f", value);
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
