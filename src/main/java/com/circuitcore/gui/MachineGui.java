package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.energy.GeneratorLogic;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import com.circuitcore.util.ItemSerializer;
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
import java.util.Locale;

/**
 * Read-only inventory panel showing a machine's energy, fuel and progress.
 *
 * <p>Fuel is inserted by shift-right-clicking the machine with coal in hand; the panel only
 * displays state so players cannot accidentally lose items while it refreshes.</p>
 */
public final class MachineGui implements InventoryHolder {

    private static final int SIZE = 27;
    private static final int ENERGY_SLOT = 4;
    private static final int FUEL_SLOT = 13;
    private static final int INFO_SLOT = 22;

    private final CircuitCore plugin;
    private final MachineInstance instance;
    private final MachineType type;
    private final Inventory inventory;

    private MachineGui(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                       @NotNull MachineType type) {
        this.plugin = plugin;
        this.instance = instance;
        this.type = type;
        this.inventory = Bukkit.createInventory(this, SIZE, title(type));
        fillBackground();
        refresh();
    }

    /**
     * Opens the panel for a player.
     */
    public static void open(@NotNull CircuitCore plugin, @NotNull Player player,
                            @NotNull MachineInstance instance) {
        MachineType type = plugin.machineManager().type(instance.typeId()).orElse(null);
        if (type == null) {
            return;
        }
        MachineGui gui = new MachineGui(plugin, instance, type);
        player.openInventory(gui.getInventory());
        player.playSound(player.getLocation(), Sound.BLOCK_IRON_DOOR_OPEN, 0.4f, 1.4f);
    }

    /**
     * Refreshes every open machine panel. Called once per energy tick.
     */
    public static void refreshOpen(@NotNull CircuitCore plugin) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Inventory top = player.getOpenInventory().getTopInventory();
            if (top.getHolder() instanceof MachineGui gui) {
                gui.refresh();
            }
        }
    }

    /**
     * Updates the dynamic slots from the live machine state.
     */
    public void refresh() {
        inventory.setItem(ENERGY_SLOT, energyIcon());
        inventory.setItem(FUEL_SLOT, fuelIcon());
        inventory.setItem(INFO_SLOT, infoIcon());
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * @return the machine shown by this panel
     */
    public @NotNull MachineInstance instance() {
        return instance;
    }

    private void fillBackground() {
        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < SIZE; slot++) {
            inventory.setItem(slot, filler);
        }
    }

    private ItemStack energyIcon() {
        double stored = instance.energy();
        double capacity = Math.max(1.0, type.maxEnergy());
        double ratio = Math.min(1.0, stored / capacity);

        Material material = switch ((int) Math.floor(ratio * 5)) {
            case 0 -> Material.RED_STAINED_GLASS_PANE;
            case 1 -> Material.ORANGE_STAINED_GLASS_PANE;
            case 2 -> Material.YELLOW_STAINED_GLASS_PANE;
            case 3 -> Material.LIME_STAINED_GLASS_PANE;
            default -> Material.LIGHT_BLUE_STAINED_GLASS_PANE;
        };

        List<Component> lore = new ArrayList<>();
        lore.add(line(String.format(Locale.ROOT, "%,.0f / %,.0f CE", stored, capacity),
                NamedTextColor.WHITE));
        lore.add(line(bar(ratio), NamedTextColor.GREEN));
        lore.add(line(status(), NamedTextColor.GRAY));
        return named(material, "Energy", lore);
    }

    private ItemStack fuelIcon() {
        String encoded = instance.inventory().get(0);
        ItemStack fuel = ItemSerializer.decode(encoded);
        double burn = instance.fuel();

        if (fuel == null) {
            List<Component> lore = new ArrayList<>();
            lore.add(line("No fuel", NamedTextColor.GRAY));
            if (type.id().equals("coal_generator")) {
                lore.add(line("Shift-right-click with coal to insert.", NamedTextColor.DARK_GRAY));
            }
            return named(Material.GRAY_DYE, "Fuel", lore);
        }

        List<Component> lore = new ArrayList<>();
        lore.add(line("Amount: " + fuel.getAmount(), NamedTextColor.WHITE));
        if (burn > 0.0) {
            lore.add(line(String.format(Locale.ROOT, "Burn buffer: %,.0f CE", burn),
                    NamedTextColor.GOLD));
        }
        return named(fuel.getType(), "Fuel", lore);
    }

    private ItemStack infoIcon() {
        List<Component> lore = new ArrayList<>();
        lore.add(line("Tier " + type.tier(), NamedTextColor.AQUA));
        lore.add(line("ID: " + type.id(), NamedTextColor.DARK_GRAY));
        lore.add(line(String.format(Locale.ROOT, "Progress: %.0f%%", instance.progress() * 100.0),
                NamedTextColor.GRAY));
        String network = plugin.energyManager().networkAt(instance.location())
                .map(found -> found.cables().size() + " cable(s)")
                .orElse("not connected");
        lore.add(line("Network: " + network, NamedTextColor.DARK_GRAY));
        return named(Material.PAPER, type.display(), lore);
    }

    private String status() {
        String id = type.id();
        if (id.equals("coal_generator")) {
            if (instance.fuel() > 0.0) {
                return "Burning";
            }
            return instance.inventory().get(0) == null ? "No fuel" : "Ready";
        }
        if (id.equals("hand_crank")) {
            return "Right-click to crank";
        }
        if (id.startsWith("solar_mk")) {
            var location = instance.location().toLocation();
            if (location == null || location.getWorld() == null) {
                return "Unknown world";
            }
            return location.getWorld().isDayTime() ? "Daylight" : "Night";
        }
        if (GeneratorLogic.isBattery(type)) {
            return instance.energy() >= type.maxEnergy() ? "Charged" : "Storing";
        }
        return GeneratorLogic.isGenerator(type) ? "Generating" : "Idle";
    }

    private static String bar(double ratio) {
        int filled = (int) Math.round(ratio * 10.0);
        return "|".repeat(filled) + "-".repeat(10 - filled);
    }

    private static @NotNull Component title(@NotNull MachineType type) {
        return Component.text(type.display(), NamedTextColor.AQUA)
                .append(Component.text(" — Energy", NamedTextColor.DARK_GRAY))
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
