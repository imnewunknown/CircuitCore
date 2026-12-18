package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.device.DeviceService;
import com.circuitcore.energy.EnergyNetwork;
import com.circuitcore.item.ItemKey;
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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Information panel shared by placeable and portable M5 devices.
 *
 * <p>Placeable devices open the panel when right-clicked; portable devices open it from
 * the hand. The panel is read-only: {@link com.circuitcore.listener.DeviceGuiListener}
 * cancels every click so items can never be moved into the device view.</p>
 */
public final class DeviceGui implements InventoryHolder {

    private static final int SIZE = 27;
    private static final int DEVICE_SLOT = 4;
    private static final int REFRESH_SLOT = 6;
    private static final int SERVER_SLOT = 10;
    private static final int FACTORY_SLOT = 12;
    private static final int ENERGY_SLOT = 14;
    private static final int LINK_SLOT = 16;
    private static final int REMOTE_SLOT = 20;
    private static final int HELP_SLOT = 22;
    private static final int GUIDE_SLOT = 24;

    private final CircuitCore plugin;
    private final String id;
    private final String display;
    private final int tier;
    private final boolean portable;
    private final @Nullable MachineInstance instance;
    private final @Nullable MachineType type;
    private final Inventory inventory;
    private final Map<Integer, Consumer<Player>> actions = new HashMap<>();

    private DeviceGui(@NotNull CircuitCore plugin, @NotNull String id, @NotNull String display,
                      int tier, boolean portable, @Nullable MachineInstance instance,
                      @Nullable MachineType type) {
        this.plugin = plugin;
        this.id = id;
        this.display = display;
        this.tier = tier;
        this.portable = portable;
        this.instance = instance;
        this.type = type;
        this.inventory = Bukkit.createInventory(this, SIZE, title(display));
        fillBackground();
        installActions();
        refresh();
    }

    /**
     * Opens the panel for a placed device.
     */
    public static void openPlaceable(@NotNull CircuitCore plugin, @NotNull Player player,
                                     @NotNull MachineInstance instance,
                                     @NotNull MachineType type) {
        DeviceGui gui = new DeviceGui(plugin, type.id(), type.display(), type.tier(),
                false, instance, type);
        player.openInventory(gui.getInventory());
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 1.6f);
    }

    /**
     * Opens the panel for a portable device held by the player.
     */
    public static void openPortable(@NotNull CircuitCore plugin, @NotNull Player player,
                                    @NotNull ItemKey key) {
        DeviceGui gui = new DeviceGui(plugin, key.id(), key.display(), key.tier(),
                true, null, null);
        player.openInventory(gui.getInventory());
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.7f, 1.4f);
    }

    /**
     * Refreshes every open device panel. Called once per tick.
     */
    public static void refreshOpen(@NotNull CircuitCore plugin) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Inventory top = player.getOpenInventory().getTopInventory();
            if (top.getHolder() instanceof DeviceGui gui) {
                gui.refresh();
            }
        }
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * @return the device id shown by this panel
     */
    public @NotNull String deviceId() {
        return id;
    }

    /**
     * @return the placed device shown by this panel, or {@code null} for a portable device
     */
    public @Nullable MachineInstance instance() {
        return instance;
    }

    /**
     * Updates every information icon from the live server and machine state.
     */
    public void refresh() {
        inventory.setItem(REFRESH_SLOT, refreshIcon());
        inventory.setItem(DEVICE_SLOT, deviceIcon());
        inventory.setItem(SERVER_SLOT, serverIcon());
        inventory.setItem(FACTORY_SLOT, factoryIcon());
        inventory.setItem(ENERGY_SLOT, energyIcon());
        inventory.setItem(LINK_SLOT, linkIcon());
        inventory.setItem(REMOTE_SLOT, remoteIcon());
        inventory.setItem(HELP_SLOT, helpIcon());
        inventory.setItem(GUIDE_SLOT, guideIcon());
    }

    /**
     * Runs the action attached to a clicked panel slot.
     */
    public void handleClick(int slot, @NotNull Player player) {
        Consumer<Player> action = actions.get(slot);
        if (action != null) {
            action.accept(player);
        }
    }

    private void installActions() {
        actions.put(REFRESH_SLOT, player -> refresh());
        actions.put(REMOTE_SLOT, this::openRemote);
        actions.put(GUIDE_SLOT, player -> GuideGui.open(plugin, player));
    }

    private void openRemote(@NotNull Player player) {
        if (instance != null && type != null
                && !plugin.deviceService().isPowered(instance, type)) {
            player.sendActionBar(Component.text("Device offline - connect a powered cable.",
                    NamedTextColor.RED));
            return;
        }

        Location center = instance == null ? player.getLocation() : instance.location().toLocation();
        if (center == null || center.getWorld() == null) {
            return;
        }

        int range = DeviceService.rangeOf(id);
        String title = display + " Terminal";
        player.closeInventory();
        Bukkit.getScheduler().runTask(plugin, () -> RemoteTerminalGui.open(
                plugin, player, center, range, instance, title));
    }

    private void fillBackground() {
        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < SIZE; slot++) {
            inventory.setItem(slot, filler);
        }
    }

    private ItemStack deviceIcon() {
        List<Component> lore = new ArrayList<>();
        lore.add(line("Tier " + tier, NamedTextColor.AQUA));
        lore.add(line(portable ? "Portable device" : "Placed device", NamedTextColor.GRAY));

        if (instance != null && type != null) {
            double stored = instance.energy();
            double capacity = Math.max(1.0,
                    com.circuitcore.machine.MachineUpgrades.capacity(instance, type));
            boolean powered = plugin.deviceService().isPowered(instance, type);
            lore.add(line(powered ? "Status: Online" : "Status: Offline",
                    powered ? NamedTextColor.GREEN : NamedTextColor.RED));
            lore.add(line(String.format(Locale.ROOT, "Buffer: %,.0f / %,.0f CE", stored, capacity),
                    NamedTextColor.WHITE));
            lore.add(line(String.format(Locale.ROOT, "Draw: %,.0f CE/t", type.energyPerTick()),
                    NamedTextColor.DARK_GRAY));
            if (!powered) {
                lore.add(line("Connect a powered cable network.", NamedTextColor.DARK_RED));
            }
        } else {
            lore.add(line("Status: Ready", NamedTextColor.GREEN));
            lore.add(line(DeviceService.functionOf(id), NamedTextColor.GRAY));
            lore.add(line("Range: " + rangeLabel(DeviceService.rangeOf(id)),
                    NamedTextColor.DARK_GRAY));
        }
        return named(icon(), display, lore);
    }

    private ItemStack remoteIcon() {
        boolean online = instance == null || type == null
                || plugin.deviceService().isPowered(instance, type);
        List<Component> lore = new ArrayList<>();
        lore.add(line("Range: " + rangeLabel(DeviceService.rangeOf(id)),
                NamedTextColor.AQUA));
        if (online) {
            lore.add(line("Click to list machines in range.", NamedTextColor.GRAY));
        } else {
            lore.add(line("Offline: connect a powered cable.", NamedTextColor.RED));
        }
        return named(online ? Material.ENDER_EYE : Material.ENDER_PEARL,
                "Remote Access", lore);
    }

    private ItemStack refreshIcon() {
        return named(Material.LIME_DYE, "Refresh",
                List.of(line("Update every panel value.", NamedTextColor.GRAY)));
    }

    private ItemStack guideIcon() {
        return named(Material.BOOK, "Open Guide",
                List.of(line("Open the CircuitCore guide.", NamedTextColor.GRAY)));
    }

    private static String rangeLabel(int blocks) {
        return blocks < 0 ? "global" : blocks + " blocks";
    }

    private ItemStack serverIcon() {
        List<Component> lore = new ArrayList<>();
        lore.add(line(String.format(Locale.ROOT, "TPS: %.2f", Bukkit.getTPS()[0]),
                NamedTextColor.WHITE));
        lore.add(line("Online: " + Bukkit.getOnlinePlayers().size(), NamedTextColor.GRAY));
        lore.add(line("Worlds: " + Bukkit.getWorlds().size(), NamedTextColor.GRAY));
        return named(Material.COMPASS, "Server", lore);
    }

    private ItemStack factoryIcon() {
        int machines = plugin.machineManager().count();
        int active = 0;
        for (MachineInstance machine : plugin.machineManager().all()) {
            if (machine.recipeId() != null) {
                active++;
            }
        }

        List<Component> lore = new ArrayList<>();
        lore.add(line("Placed machines: " + machines, NamedTextColor.WHITE));
        lore.add(line("Active jobs: " + active, NamedTextColor.GRAY));

        List<MachineInstance> all = plugin.machineManager().all();
        int shown = 0;
        for (MachineInstance machine : all) {
            if (shown >= 6) {
                lore.add(line("… and " + (machines - shown) + " more", NamedTextColor.DARK_GRAY));
                break;
            }
            String label = machine.typeId() + " @ " + machine.location().display();
            if (machine.recipeId() != null) {
                label += " (" + machine.recipeId() + ")";
            }
            lore.add(line(label, NamedTextColor.DARK_GRAY));
            shown++;
        }
        return named(Material.CRAFTING_TABLE, "Factory", lore);
    }

    private ItemStack energyIcon() {
        List<EnergyNetwork> networks = plugin.energyManager().networks();
        double stored = 0.0;
        double capacity = 0.0;
        int cables = 0;
        for (EnergyNetwork network : networks) {
            stored += network.totalStored();
            capacity += network.totalCapacity();
            cables += network.cables().size();
        }

        List<Component> lore = new ArrayList<>();
        lore.add(line("Networks: " + networks.size(), NamedTextColor.WHITE));
        lore.add(line(String.format(Locale.ROOT, "Stored: %,.0f / %,.0f CE", stored, capacity),
                NamedTextColor.AQUA));
        lore.add(line("Cables: " + cables, NamedTextColor.GRAY));
        return named(Material.REDSTONE, "Energy", lore);
    }

    private ItemStack linkIcon() {
        List<Component> lore = new ArrayList<>();
        if (portable) {
            lore.add(line("Wireless device", NamedTextColor.LIGHT_PURPLE));
            lore.add(line("Opens from the inventory.", NamedTextColor.GRAY));
        } else if (instance != null) {
            var network = plugin.energyManager().networkAt(instance.location());
            if (network.isPresent()) {
                lore.add(line("Connected", NamedTextColor.GREEN));
                lore.add(line(network.get().cables().size() + " cable(s), "
                        + String.format(Locale.ROOT, "%,.0f CE/t",
                        network.get().throughputPerTick()), NamedTextColor.GRAY));
                lore.add(line("Members: " + network.get().members().size(),
                        NamedTextColor.DARK_GRAY));
            } else {
                lore.add(line("Not connected", NamedTextColor.RED));
                lore.add(line("Place a cable next to this block.", NamedTextColor.DARK_GRAY));
            }
        }
        return named(chainMaterial(), "Link", lore);
    }

    /**
     * 26.x renamed {@code Material.CHAIN} to {@code Material.IRON_CHAIN}. Resolve the
     * icon at runtime so one jar supports both old and new Paper versions.
     */
    private static Material chainMaterial() {
        for (String name : new String[]{"IRON_CHAIN", "CHAIN"}) {
            try {
                return (Material) Material.class.getField(name).get(null);
            } catch (ReflectiveOperationException ignored) {
                // Try the other naming scheme.
            }
        }
        return Material.TRIPWIRE_HOOK;
    }

    private ItemStack helpIcon() {
        List<Component> lore = new ArrayList<>();
        lore.add(line("Remote Access opens machine panels.", NamedTextColor.GRAY));
        lore.add(line("Items cannot be stored here.", NamedTextColor.DARK_GRAY));
        if (!portable) {
            lore.add(line("Right-click the block to reopen.", NamedTextColor.DARK_GRAY));
        } else {
            lore.add(line("Right-click the item to reopen.", NamedTextColor.DARK_GRAY));
        }
        return named(Material.PAPER, "Device Panel", lore);
    }

    private Material icon() {
        return switch (id) {
            case "monitor" -> Material.OBSERVER;
            case "tv" -> Material.BLACK_CONCRETE;
            case "desktop_pc" -> Material.CHISELED_QUARTZ_BLOCK;
            case "laptop" -> Material.WRITABLE_BOOK;
            case "smartphone" -> Material.RECOVERY_COMPASS;
            case "tablet" -> Material.MAP;
            case "smartwatch" -> Material.CLOCK;
            case "portable_charger" -> Material.LIGHTNING_ROD;
            case "server" -> Material.IRON_BLOCK;
            case "router" -> Material.SCULK_SENSOR;
            case "console" -> Material.NOTE_BLOCK;
            default -> Material.PAPER;
        };
    }

    private static @NotNull Component title(@NotNull String display) {
        return Component.text(display, NamedTextColor.LIGHT_PURPLE)
                .append(Component.text(" — Device", NamedTextColor.DARK_GRAY))
                .decoration(TextDecoration.ITALIC, false);
    }

    private static ItemStack named(Material material, String name, List<Component> lore) {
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

    private static Component line(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
