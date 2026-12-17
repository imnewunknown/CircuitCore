package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.cargo.CargoService;
import com.circuitcore.energy.GeneratorLogic;
import com.circuitcore.item.ItemKey;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineIo;
import com.circuitcore.machine.MachineType;
import com.circuitcore.machine.MachineUpgrades;
import com.circuitcore.machine.ResourceMachine;
import com.circuitcore.machine.VanillaProcessor;
import com.circuitcore.recipe.ProcessingRecipe;
import com.circuitcore.util.ItemSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Machine panel with the energy bar, input/output slots and job progress.
 *
 * <p>Inputs start in the first row and may spill into the second when a machine has more than
 * nine of them (the Assembler has twelve). Outputs follow the inputs, starting at
 * {@code max(9, inputSlots)}. The panel never writes slot contents itself: every click is
 * handled by {@link com.circuitcore.listener.GuiListener}, which keeps the machine state and
 * the open inventory in sync without duplicating items.</p>
 */
public final class MachineGui implements InventoryHolder {

    private static final int SIZE = 27;
    private static final int OUTPUT_ROW = 9;
    private static final int ENERGY_SLOT = 18;
    private static final int IO_SLOT = 20;
    private static final int PROGRESS_SLOT = 22;
    private static final int UPGRADE_SLOT = 24;
    private static final int INFO_SLOT = 26;
    private static final int MAX_ROW = 9;
    /** The Assembler is the widest machine; its twelfth input fills the fourth output-row slot. */
    private static final int MAX_INPUTS = 12;
    private static final NamespacedKey EMPTY_SLOT =
            java.util.Objects.requireNonNull(NamespacedKey.fromString("circuitcore:empty_slot"));

    private final CircuitCore plugin;
    private final MachineInstance instance;
    private final MachineType type;
    private final Inventory inventory;
    private final int inputCount;
    private final int outputCount;
    private final int outputStart;

    private MachineGui(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                       @NotNull MachineType type) {
        this.plugin = plugin;
        this.instance = instance;
        this.type = type;
        this.inputCount = Math.min(type.inputSlots(), MAX_INPUTS);
        this.outputCount = Math.min(type.outputSlots(), MAX_ROW);
        this.outputStart = Math.max(OUTPUT_ROW, inputCount);
        this.inventory = Bukkit.createInventory(this, SIZE, title(type));
        fillBackground();
        refreshSlots();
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
     * @return every player currently looking at this machine's panel
     */
    public @NotNull List<Player> viewers() {
        List<Player> viewers = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getOpenInventory().getTopInventory().getHolder() == this) {
                viewers.add(player);
            }
        }
        return viewers;
    }

    /**
     * Updates the slots from the live machine state.
     */
    public void refresh() {
        refreshSlots();
        inventory.setItem(ENERGY_SLOT, energyIcon());
        inventory.setItem(IO_SLOT, ioIcon());
        inventory.setItem(PROGRESS_SLOT, progressIcon());
        inventory.setItem(UPGRADE_SLOT, upgradeIcon());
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

    /**
     * @return the machine definition shown by this panel
     */
    public @NotNull MachineType type() {
        return type;
    }

    /**
     * @return {@code true} when the panel slot accepts player items
     */
    public boolean isInputSlot(int guiSlot) {
        return guiSlot >= 0 && guiSlot < inputCount;
    }

    /**
     * @return {@code true} when the panel slot is machine output
     */
    public boolean isOutputSlot(int guiSlot) {
        return guiSlot >= outputStart && guiSlot < outputStart + outputCount;
    }

    /**
     * @return {@code true} when the panel slot shows and applies machine upgrades
     */
    public boolean isUpgradeSlot(int guiSlot) {
        return guiSlot == UPGRADE_SLOT;
    }

    /**
     * @return {@code true} when the panel slot cycles the auto I/O mode
     */
    public boolean isIoSlot(int guiSlot) {
        return guiSlot == IO_SLOT && supportsIo();
    }

    /**
     * Cycles the auto I/O mode of this machine.
     */
    public void handleIoClick(@NotNull Player player) {
        if (!supportsIo()) {
            player.sendActionBar(Component.text("This machine has no item slots.",
                    NamedTextColor.GRAY));
            return;
        }
        instance.ioMode(MachineIo.cycle(instance.ioMode()));
        player.playSound(player.getLocation(), Sound.BLOCK_LEVER_CLICK, 0.4f, 1.5f);
        player.sendActionBar(Component.text("Auto I/O: " + MachineIo.name(instance.ioMode()),
                NamedTextColor.AQUA));
        refresh();
    }

    private boolean supportsIo() {
        return type.inputSlots() > 0 || type.outputSlots() > 0;
    }

    /**
     * Applies or removes one upgrade level with the cursor stack.
     */
    public void handleUpgradeClick(@NotNull InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!MachineUpgrades.supports(type)) {
            player.sendActionBar(Component.text("This machine cannot be upgraded.",
                    NamedTextColor.RED));
            return;
        }

        ItemStack cursor = event.getCursor();
        boolean holding = cursor != null && !cursor.getType().isAir();
        if (!holding) {
            removeUpgrade(player, event);
            return;
        }
        if (!MachineUpgrades.isUpgradeItem(plugin.itemRegistry(), cursor)) {
            player.sendActionBar(Component.text("Click with a Machine Upgrade.",
                    NamedTextColor.GRAY));
            return;
        }
        if (instance.upgradeLevel() >= MachineUpgrades.maxLevel()) {
            player.sendActionBar(Component.text("This machine is already maxed out.",
                    NamedTextColor.RED));
            return;
        }

        int left = cursor.getAmount() - 1;
        event.getView().setCursor(left <= 0 ? null : withAmount(cursor, left));
        instance.upgradeLevel(instance.upgradeLevel() + 1);
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.5f, 1.4f);
        player.sendActionBar(Component.text("Upgraded to level "
                + instance.upgradeLevel() + " / " + MachineUpgrades.maxLevel(),
                NamedTextColor.GREEN));
        refresh();
    }

    private void removeUpgrade(@NotNull Player player, @NotNull InventoryClickEvent event) {
        if (instance.upgradeLevel() <= 0) {
            return;
        }
        instance.upgradeLevel(instance.upgradeLevel() - 1);
        instance.energy(Math.min(instance.energy(), MachineUpgrades.capacity(instance, type)));
        event.getView().setCursor(plugin.itemRegistry().create(ItemKey.MACHINE_UPGRADE, 1));
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GENERIC, 0.5f, 0.9f);
        player.sendActionBar(Component.text("Removed one upgrade.",
                NamedTextColor.YELLOW));
        refresh();
    }

    /**
     * Maps a panel slot to the index used in {@link MachineInstance#inventory()}.
     *
     * @return the instance slot, or {@code -1} for decorative slots
     */
    public int instanceSlot(int guiSlot) {
        return instanceSlot(guiSlot, type.inputSlots(), type.outputSlots());
    }

    /**
     * Slot math shared with the layout unit tests.
     *
     * <p>Outputs begin after the last visible input slot, which is never earlier than the
     * second row. Their instance indices still begin at the full {@code inputSlots} count,
     * so machines wider than nine inputs keep their outputs reachable.</p>
     */
    static int instanceSlot(int guiSlot, int inputSlots, int outputSlots) {
        int inputs = Math.min(inputSlots, MAX_INPUTS);
        int outputs = Math.min(outputSlots, MAX_ROW);
        int start = Math.max(OUTPUT_ROW, inputs);
        if (guiSlot >= 0 && guiSlot < inputs) {
            return guiSlot;
        }
        if (guiSlot >= start && guiSlot < start + outputs) {
            return inputSlots + (guiSlot - start);
        }
        return -1;
    }

    /**
     * Persists one panel slot into the machine state after a click.
     */
    public void syncSlot(int guiSlot) {
        int slot = instanceSlot(guiSlot);
        if (slot < 0) {
            return;
        }
        String encoded = ItemSerializer.encode(inventory.getItem(guiSlot));
        if (encoded == null) {
            instance.inventory().remove(slot);
        } else {
            instance.inventory().put(slot, encoded);
        }
    }

    private void refreshSlots() {
        for (int guiSlot = 0; guiSlot < SIZE; guiSlot++) {
            int slot = instanceSlot(guiSlot);
            if (slot < 0) {
                continue;
            }
            ItemStack item = ItemSerializer.decode(instance.inventory().get(slot));
            if (item == null) {
                inventory.setItem(guiSlot, slotFiller());
            } else {
                inventory.setItem(guiSlot, item);
            }
        }
    }

    private void fillBackground() {
        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < SIZE; slot++) {
            inventory.setItem(slot, filler);
        }
    }

    /**
     * @return {@code true} when the stack is the decorative placeholder shown for an
     *         empty machine slot rather than a real item
     */
    public static boolean isEmptyPlaceholder(@Nullable ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return true;
        }
        ItemMeta meta = stack.getItemMeta();
        return meta != null && meta.getPersistentDataContainer()
                .has(EMPTY_SLOT, PersistentDataType.BYTE);
    }

    private static ItemStack slotFiller() {
        ItemStack stack = named(Material.LIGHT_GRAY_STAINED_GLASS_PANE, " ",
                List.of(line("Empty slot", NamedTextColor.DARK_GRAY)));
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(EMPTY_SLOT, PersistentDataType.BYTE, (byte) 1);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private ItemStack energyIcon() {
        double stored = instance.energy();
        double capacity = Math.max(1.0, MachineUpgrades.capacity(instance, type));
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

    private ItemStack progressIcon() {
        List<ProcessingRecipe> recipes = plugin.machineManager().recipes().forMachine(type.id());
        List<Component> lore = new ArrayList<>();

        if (recipes.isEmpty()) {
            if (ResourceMachine.supports(type.id())) {
                lore.add(line(String.format(Locale.ROOT, "Cycle: %.0f%%",
                        instance.progress() * 100.0), NamedTextColor.WHITE));
                lore.add(line(bar(instance.progress()), NamedTextColor.AQUA));
                lore.add(line(status(), NamedTextColor.GRAY));
                lore.add(line("No input needed; take items from the second row.",
                        NamedTextColor.DARK_GRAY));
                return named(Material.CLOCK, "Progress", lore);
            }
            if (VanillaProcessor.supports(type.id())) {
                lore.add(line(String.format(Locale.ROOT, "Cycle: %.0f%%",
                        instance.progress() * 100.0), NamedTextColor.WHITE));
                lore.add(line(bar(instance.progress()), NamedTextColor.AQUA));
                lore.add(line(status(), NamedTextColor.GRAY));
                lore.add(line("Put raw items in the top row; take results from the second.",
                        NamedTextColor.DARK_GRAY));
                return named(Material.CLOCK, "Progress", lore);
            }
            lore.add(line(status(), NamedTextColor.GRAY));
            if (type.id().equals("coal_generator") && instance.fuel() > 0.0) {
                lore.add(line(String.format(Locale.ROOT, "Burn buffer: %,.0f CE", instance.fuel()),
                        NamedTextColor.GOLD));
            }
            return named(Material.CLOCK, "Status", lore);
        }

        lore.add(line(String.format(Locale.ROOT, "Job: %.0f%%", instance.progress() * 100.0),
                NamedTextColor.WHITE));
        lore.add(line(bar(instance.progress()), NamedTextColor.AQUA));
        String active = instance.recipeId();
        lore.add(line(active == null ? "Idle" : active, NamedTextColor.GRAY));
        lore.add(line("Drop inputs in the input slots.", NamedTextColor.DARK_GRAY));
        return named(Material.CLOCK, "Progress", lore);
    }

    private ItemStack ioIcon() {
        List<Component> lore = new ArrayList<>();
        if (!supportsIo()) {
            lore.add(line("This machine has no item slots.", NamedTextColor.DARK_GRAY));
            return named(Material.GRAY_STAINED_GLASS_PANE, "Auto I/O", lore);
        }
        int mode = instance.ioMode();
        lore.add(line("Mode: " + MachineIo.name(mode), NamedTextColor.WHITE));
        lore.add(line("Push: outputs go to adjacent containers.", NamedTextColor.GRAY));
        lore.add(line("Pull: matching inputs come from them.", NamedTextColor.GRAY));
        lore.add(line("Click to cycle the mode.", NamedTextColor.GREEN));
        return named(Material.HOPPER, "Auto I/O", lore);
    }

    private ItemStack upgradeIcon() {        int level = instance.upgradeLevel();
        List<Component> lore = new ArrayList<>();
        if (!MachineUpgrades.supports(type)) {
            lore.add(line("This machine cannot be upgraded.", NamedTextColor.DARK_GRAY));
            return named(Material.GRAY_STAINED_GLASS_PANE, "Upgrade", lore);
        }
        lore.add(line("Level " + level + " / " + MachineUpgrades.maxLevel(),
                NamedTextColor.WHITE));
        lore.add(line("Speed +" + Math.round(MachineUpgrades.SPEED_PER_LEVEL * 100.0)
                + "% per level", NamedTextColor.GREEN));
        lore.add(line("Buffer +" + Math.round(MachineUpgrades.CAPACITY_PER_LEVEL * 100.0)
                + "% per level", NamedTextColor.AQUA));
        lore.add(line("Click with a Machine Upgrade to apply.", NamedTextColor.GRAY));
        if (level > 0) {
            lore.add(line("Click empty-handed to take one back.", NamedTextColor.DARK_GRAY));
        }
        return named(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE, "Machine Upgrade", lore);
    }

    private ItemStack infoIcon() {
        List<Component> lore = new ArrayList<>();
        lore.add(line("Tier " + type.tier(), NamedTextColor.AQUA));
        lore.add(line("ID: " + type.id(), NamedTextColor.DARK_GRAY));
        String network = plugin.energyManager().networkAt(instance.location())
                .map(found -> found.cables().size() + " cable(s)")
                .orElse("not connected");
        lore.add(line("Network: " + network, NamedTextColor.DARK_GRAY));
        if (!instance.channel().isBlank()) {
            lore.add(line("Signal channel: " + instance.channel(), NamedTextColor.AQUA));
        }

        List<ProcessingRecipe> recipes = plugin.machineManager().recipes().forMachine(type.id());
        if (!recipes.isEmpty()) {
            lore.add(line("Recipes: " + recipes.size(), NamedTextColor.DARK_GRAY));
        }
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
            return instance.energy() >= MachineUpgrades.capacity(instance, type)
                    ? "Charged" : "Storing";
        }
        if (ResourceMachine.supports(id)) {
            if (instance.energy() <= 0.0) {
                return "No power";
            }
            return ResourceMachine.verb(id) + " "
                    + Math.round(instance.progress() * 100.0) + "%";
        }
        if (VanillaProcessor.supports(id)) {
            if (instance.energy() <= 0.0) {
                return "No power";
            }
            if (instance.recipeId() != null) {
                return "Working " + Math.round(instance.progress() * 100.0) + "%";
            }
            return "Idle";
        }
        if (CargoService.isCargo(id)) {
            return instance.energy() > 0.0 ? "Collecting" : "No power";
        }
        if (!plugin.machineManager().recipes().forMachine(type.id()).isEmpty()) {
            if (instance.recipeId() != null) {
                return instance.energy() > 0.0 ? "Working" : "No power";
            }
            return "Idle";
        }
        return GeneratorLogic.isGenerator(type) ? "Generating" : "Idle";
    }

    private static String bar(double ratio) {
        int filled = (int) Math.round(Math.max(0.0, Math.min(1.0, ratio)) * 10.0);
        return "|".repeat(filled) + "-".repeat(10 - filled);
    }

    private static @NotNull ItemStack withAmount(@NotNull ItemStack stack, int amount) {
        ItemStack copy = stack.clone();
        copy.setAmount(amount);
        return copy;
    }

    private static @NotNull Component title(@NotNull MachineType type) {        return Component.text(type.display(), NamedTextColor.AQUA)
                .append(Component.text(" — Machine", NamedTextColor.DARK_GRAY))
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
