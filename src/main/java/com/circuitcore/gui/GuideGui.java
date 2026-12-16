package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.device.DeviceService;
import com.circuitcore.energy.GeneratorLogic;
import com.circuitcore.guide.GuideCatalog;
import com.circuitcore.item.Element;
import com.circuitcore.item.ItemKey;
import com.circuitcore.machine.MachineType;
import com.circuitcore.machine.MachineUpgrades;
import com.circuitcore.recipe.Ingredient;
import com.circuitcore.recipe.ProcessingRecipe;
import com.circuitcore.recipe.WorkbenchRecipe;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The in-game CircuitCore guide.
 *
 * <p>The guide is a read-only inventory with chapters for the quick start, machines,
 * the PCB chain, components, devices and gear. Item and machine pages are built from
 * the live recipe catalogue, so the guide can never drift away from the actual recipes.</p>
 */
public final class GuideGui implements InventoryHolder {

    private static final int SIZE = 54;
    private static final int CLOSE_SLOT = 45;
    private static final int BACK_SLOT = 40;
    private static final int SETTINGS_SLOT = 48;
    private static final int COMMANDS_SLOT = 49;
    private static final int[] CONTENT = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };
    private static final int[] GRID = {10, 11, 12, 19, 20, 21, 28, 29, 30};
    private static final NamespacedKey GUIDE_SOUNDS =
            new NamespacedKey("circuitcore", "guide_sounds");

    private enum View {
        MAIN, START, MACHINES, MACHINE, MACHINE_RECIPES,
        CHAIN, COMPONENTS, ELEMENTS, DEVICES, GEAR, SETTINGS, HELP, ITEM
    }

    private record Page(@NotNull View view, @Nullable String id, int index) {
        static @NotNull Page of(@NotNull View view) {
            return new Page(view, null, 0);
        }
    }

    private record Entry(@NotNull ItemStack icon, @NotNull Page target) {
    }

    private static final List<String> CHAIN = GuideCatalog.CHAIN;

    private static final List<String> COMPONENTS = GuideCatalog.COMPONENTS;

    private static final List<String> DEVICES = GuideCatalog.DEVICES;

    private static final List<String> GEAR = GuideCatalog.GEAR;

    private final CircuitCore plugin;
    private final Player player;
    private final Inventory inventory;
    private final Map<Integer, Consumer<Player>> actions = new HashMap<>();
    private Page page;

    private GuideGui(@NotNull CircuitCore plugin, @NotNull Player player, @NotNull Page first) {
        this.plugin = plugin;
        this.player = player;
        this.page = first;
        this.inventory = Bukkit.createInventory(this, SIZE, title());
        render();
    }

    /**
     * Opens the guide at its main menu.
     */
    public static void open(@NotNull CircuitCore plugin, @NotNull Player player) {
        player.openInventory(new GuideGui(plugin, player, Page.of(View.MAIN)).inventory);
        playOpenSound(plugin, player);
    }

    /**
     * Opens the guide directly on its settings page.
     */
    public static void openSettings(@NotNull CircuitCore plugin, @NotNull Player player) {
        player.openInventory(new GuideGui(plugin, player, Page.of(View.SETTINGS)).inventory);
        playOpenSound(plugin, player);
    }

    /**
     * Opens the guide directly on one item page.
     */
    public static void openItem(@NotNull CircuitCore plugin, @NotNull Player player,
                                @NotNull String itemId) {
        player.openInventory(new GuideGui(plugin, player,
                new Page(View.ITEM, itemId, 0)).inventory);
        playOpenSound(plugin, player);
    }

    /**
     * Opens the guide directly on the periodic table.
     */
    public static void openElements(@NotNull CircuitCore plugin, @NotNull Player player) {
        player.openInventory(new GuideGui(plugin, player, Page.of(View.ELEMENTS)).inventory);
        playOpenSound(plugin, player);
    }

    /**
     * Opens the guide directly on one machine page.
     */
    public static void openMachine(@NotNull CircuitCore plugin, @NotNull Player player,
                                   @NotNull String machineId) {
        player.openInventory(new GuideGui(plugin, player,
                new Page(View.MACHINE, machineId, 0)).inventory);
        playOpenSound(plugin, player);
    }

    private static void playOpenSound(@NotNull CircuitCore plugin, @NotNull Player player) {
        if (guideSounds(plugin, player)) {
            player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.6f, 1.3f);
        }
    }

    private static boolean guideSounds(@NotNull CircuitCore plugin, @NotNull Player player) {
        Byte stored = player.getPersistentDataContainer().get(GUIDE_SOUNDS,
                PersistentDataType.BYTE);
        return stored == null ? plugin.configManager().guideSounds() : stored != 0;
    }

    private static void guideSounds(@NotNull Player player, boolean enabled) {
        player.getPersistentDataContainer().set(GUIDE_SOUNDS, PersistentDataType.BYTE,
                (byte) (enabled ? 1 : 0));
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    /**
     * Handles one click in the guide. The listener cancels the event first, so the
     * guide can never move items.
     */
    public void handleClick(int slot, @NotNull Player clicker) {
        Consumer<Player> action = actions.get(slot);
        if (guideSounds(plugin, clicker)) {
            clicker.playSound(clicker.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.6f);
        }
        if (action != null) {
            action.accept(clicker);
        }
    }

    private void render() {
        actions.clear();
        inventory.clear();
        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < SIZE; slot++) {
            inventory.setItem(slot, filler);
        }

        switch (page.view()) {
            case MAIN -> renderMain();
            case START -> renderStart();
            case MACHINES -> renderMachines();
            case MACHINE -> renderMachine();
            case MACHINE_RECIPES -> renderMachineRecipes();
            case CHAIN -> renderChain();
            case COMPONENTS -> renderComponents();
            case ELEMENTS -> renderElements();
            case DEVICES -> renderDevices();
            case GEAR -> renderGear();
            case SETTINGS -> renderSettings();
            case HELP -> renderHelp();
            case ITEM -> renderItem();
        }
    }

    // ---------------------------------------------------------------------
    // Chapters
    // ---------------------------------------------------------------------

    private void renderMain() {
        inventory.setItem(4, named(Material.NETHER_STAR, "CircuitCore Guide",
                List.of(line("Build a factory, from raw ore to AI.", NamedTextColor.GRAY),
                        line("Pick a chapter below.", NamedTextColor.DARK_GRAY))));

        addEntry(19, Material.BOOK, "Quick Start",
                List.of(line("Seven steps from raw materials to a device.", NamedTextColor.GRAY)),
                Page.of(View.START));
        addEntry(20, Material.NETHERITE_SWORD, "Gear",
                List.of(line("Metal sets plus developer-themed weapons, tools and armour.",
                        NamedTextColor.GRAY)),
                Page.of(View.GEAR));
        addEntry(21, Material.STONECUTTER, "Machines",
                List.of(line("Every machine, how to craft it and what it runs.", NamedTextColor.GRAY)),
                Page.of(View.MACHINES));
        addEntry(22, Material.PAPER, "PCB Chain",
                List.of(line("Copper, plastic and sand to a circuit board.", NamedTextColor.GRAY)),
                Page.of(View.CHAIN));
        addEntry(23, Material.REDSTONE, "Components",
                List.of(line("T3 and T4 electronics and their recipes.", NamedTextColor.GRAY)),
                Page.of(View.COMPONENTS));
        addEntry(24, Material.BREWING_STAND, "Elements",
                List.of(line("25 famous elements and the chemistry chain.", NamedTextColor.GRAY)),
                Page.of(View.ELEMENTS));
        addEntry(25, Material.OBSERVER, "Devices",
                List.of(line("Monitors, PCs, phones, servers and consoles.", NamedTextColor.GRAY)),
                Page.of(View.DEVICES));

        // Utility chapters live in the bottom bar, like the SlimeFun guide.
        addEntry(SETTINGS_SLOT, Material.COMPARATOR, "Settings",
                List.of(line("Your guide preferences and live server rates.",
                        NamedTextColor.GRAY)),
                Page.of(View.SETTINGS));
        addEntry(COMMANDS_SLOT, Material.COMMAND_BLOCK, "Commands",
                List.of(line("Every command and debug tool.", NamedTextColor.GRAY)),
                Page.of(View.HELP));

        closeButton();
    }

    private void renderStart() {
        inventory.setItem(4, named(Material.WRITABLE_BOOK, "Quick Start",
                List.of(line("Follow these steps in order.", NamedTextColor.GRAY))));

        addEntry(10, Material.CARTOGRAPHY_TABLE, "1. Build the first machines",
                List.of(line("Place the Circuit Workbench you received", NamedTextColor.GRAY),
                        line("on your first join, then craft a Compressor,", NamedTextColor.GRAY),
                        line("Smelter, Wire Drawer, PCB Etcher, 3D Printer,", NamedTextColor.GRAY),
                        line("Solder Station and Assembler there.", NamedTextColor.GRAY)),
                Page.of(View.MACHINES));
        addEntry(11, Material.FURNACE, "2. Power the factory",
                List.of(line("Craft a Coal Generator and put coal in it.", NamedTextColor.GRAY),
                        line("Connect machines with cables.", NamedTextColor.GRAY),
                        line("A machine must touch a cable or battery.", NamedTextColor.GRAY)),
                Page.of(View.MACHINES));
        addEntry(12, Material.PAPER, "3. Make a circuit board",
                List.of(line("Copper ingot -> plate -> wire.", NamedTextColor.GRAY),
                        line("Coal -> plastic. Sand + plastic -> fiberglass.", NamedTextColor.GRAY),
                        line("Then laminate, etch and finish the board.", NamedTextColor.GRAY)),
                Page.of(View.CHAIN));
        addEntry(13, Material.SMITHING_TABLE, "4. Solder components",
                List.of(line("The Solder Station turns boards into", NamedTextColor.GRAY),
                        line("resistors, ICs, CPUs, RAM, SSDs and PSUs.", NamedTextColor.GRAY)),
                Page.of(View.COMPONENTS));
        addEntry(14, Material.CARTOGRAPHY_TABLE, "5. Build the machines",
                List.of(line("The Circuit Workbench builds machines.", NamedTextColor.GRAY),
                        line("The Assembler builds T4 parts and devices.", NamedTextColor.GRAY)),
                Page.of(View.MACHINES));
        addEntry(15, Material.COMPASS, "6. Use the panels",
                List.of(line("Right-click a machine to open its panel.", NamedTextColor.GRAY),
                        line("Right-click a device to open its terminal.", NamedTextColor.GRAY),
                        line("Portable devices open from the inventory.", NamedTextColor.GRAY)),
                Page.of(View.DEVICES));
        addEntry(16, Material.COMMAND_BLOCK, "7. Commands",
                List.of(line("/cc guide, /cc give, /cc info", NamedTextColor.GRAY)),
                Page.of(View.HELP));
        addEntry(19, Material.BREWING_STAND, "8. Refine elements",
                List.of(line("Compressor makes Air Canisters.", NamedTextColor.GRAY),
                        line("Chemical Extractor turns ore into elements.", NamedTextColor.GRAY)),
                Page.of(View.ELEMENTS));

        addBackAndClose();
    }

    private void renderMachines() {
        inventory.setItem(4, named(Material.STONECUTTER, "Machines",
                List.of(line("Click a machine for its recipe and uses.", NamedTextColor.GRAY))));

        List<MachineType> types = new ArrayList<>(plugin.machineManager().types());
        types.sort(Comparator.comparingInt(MachineType::tier)
                .thenComparing(MachineType::display));

        List<Entry> entries = new ArrayList<>();
        for (MachineType type : types) {
            entries.add(new Entry(machineListIcon(type),
                    new Page(View.MACHINE, type.id(), 0)));
        }
        renderEntries(entries);
    }

    private void renderMachine() {
        MachineType type = page.id() == null ? null
                : plugin.machineManager().type(page.id()).orElse(null);
        if (type == null) {
            unknownPage("Unknown machine");
            return;
        }
        if (plugin.research().isLocked(player, type.id())) {
            renderLocked(type.display());
            return;
        }

        List<ProcessingRecipe> recipes = plugin.machineManager().recipes().forMachine(type.id());
        ItemStack icon = custom(type.id());
        if (icon == null) {
            icon = new ItemStack(type.block());
        }
        List<Component> lore = new ArrayList<>();
        lore.add(line("Tier " + type.tier(), NamedTextColor.AQUA));
        lore.add(line(energySummary(type), NamedTextColor.YELLOW));
        lore.add(line("Input slots: " + type.inputSlots()
                + "  Output slots: " + type.outputSlots(), NamedTextColor.GRAY));
        lore.add(line("Recipes: " + recipes.size(), NamedTextColor.GRAY));
        if (MachineUpgrades.supports(type)) {
            lore.add(line("Upgrades: " + MachineUpgrades.maxLevel()
                    + " levels, +" + Math.round(MachineUpgrades.SPEED_PER_LEVEL * 100)
                    + "% speed, +" + Math.round(MachineUpgrades.CAPACITY_PER_LEVEL * 100)
                    + "% buffer each", NamedTextColor.GREEN));
        }
        lore.add(line("Place it, then right-click to open.", NamedTextColor.DARK_GRAY));
        appendLore(icon, lore);
        inventory.setItem(4, icon);

        WorkbenchRecipe craft = plugin.craftingService().forResult(type.id()).orElse(null);
        if (craft != null && craft.shapeless()) {
            renderShapeless(craft);
            inventory.setItem(22, named(Material.CARTOGRAPHY_TABLE, "Circuit Workbench recipe",
                    List.of(line("Combine these items in the Circuit Workbench.", NamedTextColor.GRAY),
                            line("Needs: " + workbenchNeeds(craft), NamedTextColor.WHITE))));
        } else if (craft != null) {
            renderShaped(craft);
            boolean bootstrap = type.id().equals("workbench");
            inventory.setItem(22, named(Material.CARTOGRAPHY_TABLE,
                    bootstrap ? "Vanilla crafting table recipe" : "Circuit Workbench recipe",
                    List.of(line(bootstrap
                            ? "Craft this in a normal crafting table, or in the workbench."
                            : "Arrange these items in the Circuit Workbench.", NamedTextColor.GRAY),
                            line("Needs: " + workbenchNeeds(craft), NamedTextColor.WHITE))));
        } else if (type.id().equals("workbench")) {
            inventory.setItem(22, named(Material.BARRIER, "Starter item",
                    List.of(line("Given to every player with the guide.", NamedTextColor.GRAY),
                            line("Use /cc workbench to get another.", NamedTextColor.DARK_GRAY))));
        } else {
            inventory.setItem(22, named(Material.BARRIER, "No workbench recipe",
                    List.of(line("Use /cc give " + type.id(), NamedTextColor.DARK_GRAY))));
        }

        if (!recipes.isEmpty()) {
            inventory.setItem(31, named(Material.BOOK, "Recipes (" + recipes.size() + ")",
                    List.of(line("Click to browse this machine's recipes.", NamedTextColor.GRAY))));
            actions.put(31, clicker -> go(new Page(View.MACHINE_RECIPES, type.id(), 0)));
        }

        addBackAndClose();
    }

    private void renderMachineRecipes() {
        MachineType type = page.id() == null ? null
                : plugin.machineManager().type(page.id()).orElse(null);
        if (type == null) {
            unknownPage("Unknown machine");
            return;
        }
        if (plugin.research().isLocked(player, type.id())) {
            renderLocked(type.display());
            return;
        }

        inventory.setItem(4, named(Material.BOOK, type.display() + " recipes",
                List.of(line("Click a result for its full recipe.", NamedTextColor.GRAY))));

        List<ProcessingRecipe> recipes = plugin.machineManager().recipes().forMachine(type.id());
        List<Entry> entries = new ArrayList<>();
        for (ProcessingRecipe recipe : recipes) {
            entries.add(new Entry(recipeIcon(recipe),
                    new Page(View.ITEM, recipe.output().id(), 0)));
        }
        renderEntries(entries);
    }

    private void renderChain() {
        inventory.setItem(4, named(Material.PAPER, "PCB Chain",
                List.of(line("Follow the order below. Click an item", NamedTextColor.GRAY),
                        line("to see its exact machine recipe.", NamedTextColor.GRAY))));
        renderEntries(itemEntries(CHAIN));
    }

    private void renderComponents() {
        inventory.setItem(4, named(Material.REDSTONE, "Components",
                List.of(line("Click a component for its recipe.", NamedTextColor.GRAY))));
        renderEntries(itemEntries(COMPONENTS));
    }

    private void renderElements() {
        inventory.setItem(4, named(Material.BREWING_STAND, "Periodic Table",
                List.of(line(Element.all().size() + " famous elements, sorted by atomic number.",
                                NamedTextColor.GRAY),
                        line("Refine ore and reagents in the Chemical Extractor.",
                                NamedTextColor.GRAY),
                        line("Click to open the Chemical Extractor.", NamedTextColor.DARK_GRAY))));
        actions.put(4, clicker -> go(new Page(View.MACHINE, "chemical_extractor", 0)));

        List<Entry> entries = new ArrayList<>();
        for (Element element : Element.all()) {
            ItemStack icon = custom(element.id());
            if (icon == null) {
                icon = new ItemStack(element.key().material());
            }
            List<ProcessingRecipe> sources = recipesFor(element.key());
            String source = sources.isEmpty() ? "No recipe yet."
                    : "Source: " + machineName(sources.get(0).machine());
            appendLore(icon, List.of(
                    line(element.symbol() + "  ·  atomic number " + element.number(),
                            NamedTextColor.AQUA),
                    line(element.category().display(), NamedTextColor.GRAY),
                    line(source, NamedTextColor.YELLOW),
                    line(element.hint(), NamedTextColor.DARK_GRAY)));
            entries.add(new Entry(icon, new Page(View.ITEM, element.id(), 0)));
        }
        renderEntries(entries);
    }

    private void renderDevices() {
        inventory.setItem(4, named(Material.OBSERVER, "Devices",
                List.of(line("Devices consume CE and open a remote terminal.", NamedTextColor.GRAY),
                        line("Portable devices work from the hand.", NamedTextColor.GRAY))));
        List<Entry> entries = new ArrayList<>();
        for (String id : DEVICES) {
            ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
            if (key == null) {
                continue;
            }
            if (plugin.research().isLocked(player, id)) {
                entries.add(new Entry(lockedIcon(key.display()),
                        new Page(View.ITEM, id, 0)));
                continue;
            }
            ItemStack icon = custom(id);
            if (icon == null) {
                icon = new ItemStack(key.material());
            }
            int range = DeviceService.rangeOf(id);
            appendLore(icon, List.of(
                    line(deviceFunction(id), NamedTextColor.GRAY),
                    line("Remote range: " + (range < 0 ? "global" : range + " blocks"),
                            NamedTextColor.DARK_GRAY)));
            entries.add(new Entry(icon, new Page(View.ITEM, id, 0)));
        }
        renderEntries(entries);
    }

    private void renderGear() {
        inventory.setItem(4, named(Material.NETHERITE_SWORD, "Gear",
                List.of(line("Metal sets plus developer-themed weapons and tools.",
                                NamedTextColor.GRAY),
                        line("Every piece is crafted in the Circuit Workbench.",
                                NamedTextColor.DARK_GRAY))));
        List<Entry> entries = new ArrayList<>();
        for (String id : GEAR) {
            ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
            if (key != null && plugin.research().isLocked(player, id)) {
                entries.add(new Entry(lockedIcon(key.display()), new Page(View.ITEM, id, 0)));
                continue;
            }
            ItemStack icon = custom(id);
            if (icon == null) {
                continue;
            }
            entries.add(new Entry(icon, new Page(View.ITEM, id, 0)));
        }
        renderEntries(entries);
    }

    private void renderSettings() {
        boolean staff = player.hasPermission("circuitcore.settings");
        inventory.setItem(4, named(Material.COMPARATOR, "Settings",
                List.of(line(staff ? "Live server values and your guide preferences."
                                : "Your guide preferences and live server rates.",
                                NamedTextColor.GRAY),
                        line(staff ? "Staff switches can be changed here."
                                        : "Ask staff to change the server values.",
                                NamedTextColor.DARK_GRAY))));

        List<Component> energy = new ArrayList<>();
        energy.add(line("Tick period: " + plugin.configManager().tickPeriod() + " ticks",
                NamedTextColor.WHITE));
        energy.add(line("Generator output: "
                        + multiplier(plugin.configManager().generatorMultiplier()),
                NamedTextColor.YELLOW));
        energy.add(line("Recipe and device cost: "
                        + multiplier(plugin.configManager().consumptionMultiplier()),
                NamedTextColor.YELLOW));
        energy.add(line("Guide research: tier "
                        + plugin.configManager().guideResearchMinTier() + " and above",
                NamedTextColor.AQUA));
        energy.add(line("Lower output or higher cost makes the factory slower.",
                NamedTextColor.DARK_GRAY));
        inventory.setItem(10, named(Material.REDSTONE, "Server rates", energy));

        boolean sounds = guideSounds(plugin, player);
        inventory.setItem(12, named(sounds ? Material.NOTE_BLOCK : Material.BARRIER,
                "Guide sounds",
                List.of(line("Navigation sounds: " + (sounds ? "On" : "Off"),
                                NamedTextColor.WHITE),
                        line("This preference belongs to your player only.",
                                NamedTextColor.GRAY),
                        line("Click to toggle.", NamedTextColor.DARK_GRAY))));
        actions.put(12, clicker -> {
            boolean next = !guideSounds(plugin, clicker);
            guideSounds(clicker, next);
            clicker.sendActionBar(Component.text("Guide sounds "
                    + (next ? "on." : "off."), NamedTextColor.GREEN));
            render();
        });

        inventory.setItem(14, named(Material.NETHER_STAR, "About CircuitCore",
                List.of(line("Version " + plugin.pluginVersion(), NamedTextColor.WHITE),
                        line(plugin.itemRegistry().ids().size() + " items, "
                                        + plugin.machineManager().types().size() + " machines",
                                NamedTextColor.GRAY),
                        line("Researched " + plugin.research().unlockedCount(player)
                                        + " / " + plugin.research().lockableCount()
                                        + " guide entries",
                                NamedTextColor.GRAY),
                        line("Use /cc info for live machines and networks.",
                                NamedTextColor.DARK_GRAY))));

        if (!staff) {
            addBackAndClose();
            return;
        }

        boolean holograms = plugin.configManager().hologramsEnabled();
        inventory.setItem(16, named(holograms ? Material.NAME_TAG : Material.BARRIER, "Holograms",
                List.of(line("Floating labels: " + (holograms ? "On" : "Off"),
                                NamedTextColor.WHITE),
                        line("Refresh: " + plugin.configManager().hologramIntervalTicks()
                                + " ticks", NamedTextColor.GRAY),
                        line("Height: " + decimal(plugin.configManager().hologramHeight())
                                + " blocks", NamedTextColor.GRAY),
                        line("Scale: " + decimal(plugin.configManager().hologramScale()),
                                NamedTextColor.GRAY),
                        line("View range: " + decimal(
                                plugin.configManager().hologramViewRange()) + " blocks",
                                NamedTextColor.GRAY),
                        line(adminHint(), NamedTextColor.DARK_GRAY))));
        actions.put(16, clicker -> toggleSetting(clicker, "settings.holograms.enabled",
                holograms));

        inventory.setItem(22, named(Material.CLOCK, "Storage",
                List.of(line("Auto-save: " + plugin.configManager().saveIntervalMinutes()
                                + " min", NamedTextColor.WHITE),
                        line("Debug output: "
                                + (plugin.configManager().debug() ? "On" : "Off"),
                                NamedTextColor.GRAY),
                        line("Run /cc reload after editing config.yml.",
                                NamedTextColor.DARK_GRAY))));

        inventory.setItem(24, named(Material.PAPER, "config.yml",
                List.of(line("Path: plugins/CircuitCore/config.yml",
                                NamedTextColor.GRAY),
                        line("/cc reload applies energy, hologram and guide changes.",
                                NamedTextColor.GRAY))));

        addBackAndClose();
    }

    private void toggleSetting(@NotNull Player clicker, @NotNull String path,
                               boolean current) {
        if (!clicker.hasPermission("circuitcore.settings")) {
            clicker.sendActionBar(Component.text("You need circuitcore.settings for that.",
                    NamedTextColor.RED));
            return;
        }
        plugin.getConfig().set(path, !current);
        plugin.saveConfig();
        plugin.reloadSettings();
        clicker.sendActionBar(Component.text("Setting updated.", NamedTextColor.GREEN));
        render();
    }

    private @NotNull String adminHint() {
        return "Admins can click to toggle this.";
    }

    private void renderHelp() {
        inventory.setItem(4, named(Material.COMMAND_BLOCK, "Commands",
                List.of(line("Everything you can type.", NamedTextColor.GRAY),
                        line("Click one for a click-to-use link.", NamedTextColor.DARK_GRAY))));

        addCommand(10, Material.PAPER, "/cc guide", "Open this guide.",
                "Use /cc guide search <text> to find any entry.");
        addCommand(11, Material.BOOK, "/cc guidebook", "Get another CircuitCore Guide book.",
                "Right-click the book to open this guide.");
        addCommand(12, Material.CARTOGRAPHY_TABLE, "/cc workbench",
                "Get another Circuit Workbench.", null);
        addCommand(14, Material.COMPASS, "/cc info",
                "Plugin version, item count and placed machines.", null);
        if (player.hasPermission("circuitcore.give")) {
            addCommand(13, Material.CHEST, "/cc give ",
                    "Give yourself a CircuitCore item.", "Requires circuitcore.give.");
        }
        if (player.hasPermission("circuitcore.admin")) {
            addCommand(15, Material.REDSTONE_TORCH, "/cc debug machine ",
                    "Admin tools: list, place, break, energy,", "fuel, insert and items.");
            addCommand(16, Material.FURNACE, "/cc reload",
                    "Reload config.yml.", "Requires circuitcore.admin.");
        }
        inventory.setItem(22, named(Material.WRITABLE_BOOK, "Guide book",
                List.of(line("Every player receives a guide and a", NamedTextColor.GRAY),
                        line("Circuit Workbench on first join.", NamedTextColor.GRAY),
                        line("Right-click the book to open this guide.", NamedTextColor.GRAY))));

        addBackAndClose();
    }

    private void addCommand(int slot, @NotNull Material icon, @NotNull String command,
                            @NotNull String description, @Nullable String hint) {
        List<Component> lore = new ArrayList<>();
        lore.add(line(description, NamedTextColor.GRAY));
        if (hint != null) {
            lore.add(line(hint, NamedTextColor.GRAY));
        }
        lore.add(line("Click to copy it into chat.", NamedTextColor.DARK_GRAY));
        String display = command.stripTrailing();
        ItemStack stack = named(icon, display, lore);
        inventory.setItem(slot, stack);
        actions.put(slot, clicker -> clicker.sendMessage(Component.text("Click to use ", NamedTextColor.GRAY)
                .append(Component.text(display, NamedTextColor.AQUA)
                        .clickEvent(ClickEvent.suggestCommand(display)))
                .append(Component.text(" — or type it yourself.", NamedTextColor.DARK_GRAY))));
    }

    // ---------------------------------------------------------------------
    // Item and recipe detail
    // ---------------------------------------------------------------------

    private void renderItem() {
        ItemKey key = page.id() == null ? null : plugin.itemRegistry().byId(page.id()).orElse(null);
        if (key == null) {
            unknownPage("Unknown item");
            return;
        }
        if (plugin.research().isLocked(player, key.id())) {
            renderLocked(key.display());
            return;
        }

        List<ProcessingRecipe> recipes = recipesFor(key);
        ItemStack result = custom(key.id());
        if (result == null) {
            result = new ItemStack(key.material());
        }

        List<Component> lore = new ArrayList<>();
        lore.add(line("Tier " + key.tier(), NamedTextColor.AQUA));
        Element element = Element.byId(key.id()).orElse(null);
        if (element != null) {
            lore.add(line("Element " + element.symbol() + "  ·  atomic number "
                    + element.number(), NamedTextColor.AQUA));
            lore.add(line(element.category().display(), NamedTextColor.GRAY));
            if (!element.hint().isBlank()) {
                lore.add(line(element.hint(), NamedTextColor.DARK_GRAY));
            }
        }
        if (!recipes.isEmpty()) {
            lore.add(line("Produced in:", NamedTextColor.GRAY));
            for (ProcessingRecipe recipe : recipes) {
                lore.add(line(" - " + machineName(recipe.machine()), NamedTextColor.WHITE));
                lore.add(line("   Needs: " + processingNeeds(recipe), NamedTextColor.GRAY));
            }
            ProcessingRecipe first = recipes.get(0);
            lore.add(line("Energy: " + money(recipeEnergy(first)) + " CE",
                    NamedTextColor.YELLOW));
            lore.add(line("Time: " + duration(first.seconds()), NamedTextColor.YELLOW));
            lore.add(line("Output: " + first.outputAmount() + "x", NamedTextColor.GRAY));
            if (recipes.size() > 1) {
                lore.add(line("Alternate recipes: " + (recipes.size() - 1), NamedTextColor.DARK_GRAY));
            }
        } else if (plugin.craftingService().forResult(key.id()).isPresent()) {
            WorkbenchRecipe craft = plugin.craftingService().forResult(key.id()).orElseThrow();
            lore.add(line("Crafted at the Circuit Workbench", NamedTextColor.GREEN));
            lore.add(line("Needs: " + workbenchNeeds(craft), NamedTextColor.WHITE));
        } else {
            lore.add(line("No recipe yet.", NamedTextColor.RED));
            lore.add(line("Use /cc give " + key.id(), NamedTextColor.DARK_GRAY));
        }

        List<ProcessingRecipe> usedIn = usedIn(key);
        if (!usedIn.isEmpty()) {
            lore.add(line("Used in " + usedIn.size() + " recipes:", NamedTextColor.GRAY));
            int shown = 0;
            for (ProcessingRecipe recipe : usedIn) {
                if (shown >= 5) {
                    lore.add(line(" - and " + (usedIn.size() - shown) + " more", NamedTextColor.DARK_GRAY));
                    break;
                }
                lore.add(line(" - " + recipe.output().display(), NamedTextColor.DARK_GRAY));
                shown++;
            }
        }
        appendLore(result, lore);
        inventory.setItem(4, result);

        if (!recipes.isEmpty()) {
            ProcessingRecipe recipe = recipes.get(0);
            renderProcessingInputs(recipe);
            MachineType machine = plugin.machineManager().type(recipe.machine()).orElse(null);
            if (machine != null) {
                inventory.setItem(31, named(Material.STONECUTTER, machine.display(),
                        List.of(line("Click for machine details.", NamedTextColor.GRAY))));
                actions.put(31, clicker -> go(new Page(View.MACHINE, machine.id(), 0)));
            }
        } else {
            WorkbenchRecipe craft = plugin.craftingService().forResult(key.id()).orElse(null);
            if (craft != null && craft.shapeless()) {
                renderShapeless(craft);
                inventory.setItem(31, named(Material.CARTOGRAPHY_TABLE, "Circuit Workbench",
                        List.of(line("Combine these items in the workbench.", NamedTextColor.GRAY),
                                line("Needs: " + workbenchNeeds(craft), NamedTextColor.WHITE))));
            } else if (craft != null) {
                renderShaped(craft);
                boolean bootstrap = key.id().equals("workbench");
                inventory.setItem(31, named(Material.CARTOGRAPHY_TABLE,
                        bootstrap ? "Vanilla crafting table" : "Circuit Workbench",
                        List.of(line(bootstrap
                                ? "Arrange these items in a crafting table." :
                                "Arrange these items in a 3x3 grid.", NamedTextColor.GRAY),
                                line("Needs: " + workbenchNeeds(craft), NamedTextColor.WHITE))));
            } else {
                inventory.setItem(22, named(Material.BARRIER, "No recipe yet",
                        List.of(line("Use /cc give " + key.id(), NamedTextColor.DARK_GRAY))));
            }
        }

        addBackAndClose();
    }

    private void renderProcessingInputs(@NotNull ProcessingRecipe recipe) {
        for (int slot : CONTENT) {
            inventory.setItem(slot, null);
        }
        int index = 0;
        for (Ingredient ingredient : recipe.inputs()) {
            if (index >= 14) {
                break;
            }
            ItemStack icon = ingredientIcon(ingredient);
            List<Component> extra = new ArrayList<>();
            extra.add(line("Needed: " + ingredient.amount(), NamedTextColor.DARK_GRAY));
            if (ingredient.item() != null) {
                extra.add(line("Click for details.", NamedTextColor.DARK_GRAY));
                String itemId = ingredient.item().id();
                actions.put(CONTENT[index], clicker -> go(new Page(View.ITEM, itemId, 0)));
            }
            appendLore(icon, extra);
            inventory.setItem(CONTENT[index], icon);
            index++;
        }
    }

    private void renderShaped(@NotNull WorkbenchRecipe recipe) {
        for (int slot : GRID) {
            inventory.setItem(slot, null);
        }

        List<String> shape = recipe.shape();
        Map<Character, ItemStack> ingredients = recipe.ingredients();
        for (int row = 0; row < 3; row++) {
            String line = row < shape.size() ? shape.get(row) : "";
            for (int column = 0; column < 3; column++) {
                char symbol = column < line.length() ? line.charAt(column) : ' ';
                ItemStack ingredient = ingredients.get(symbol);
                if (ingredient != null && !ingredient.getType().isAir()) {
                    placeIngredient(GRID[row * 3 + column], ingredient);
                }
            }
        }
    }

    private void renderShapeless(@NotNull WorkbenchRecipe recipe) {
        for (int slot : GRID) {
            inventory.setItem(slot, null);
        }
        List<ItemStack> ingredients = recipe.shapelessIngredients();
        for (int index = 0; index < ingredients.size() && index < GRID.length; index++) {
            placeIngredient(GRID[index], ingredients.get(index));
        }
    }

    private void placeIngredient(int slot, @NotNull ItemStack stack) {
        String id = plugin.itemRegistry().idOf(stack);
        if (id == null || plugin.itemRegistry().byId(id).isEmpty()) {
            inventory.setItem(slot, stack);
            return;
        }
        ItemStack icon = stack.clone();
        appendLore(icon, List.of(line("Click for details.", NamedTextColor.DARK_GRAY)));
        inventory.setItem(slot, icon);
        actions.put(slot, clicker -> go(new Page(View.ITEM, id, 0)));
    }

    // ---------------------------------------------------------------------
    // Entries, icons and helpers
    // ---------------------------------------------------------------------

    private void renderEntries(@NotNull List<Entry> entries) {
        int start = page.index() * CONTENT.length;
        for (int index = 0; index < CONTENT.length && start + index < entries.size(); index++) {
            Entry entry = entries.get(start + index);
            inventory.setItem(CONTENT[index], entry.icon());
            Page target = entry.target();
            actions.put(CONTENT[index], clicker -> go(target));
        }
        pager(entries.size(), page.index());
        addBackAndClose();
    }

    private @NotNull List<Entry> itemEntries(@NotNull List<String> ids) {
        List<Entry> entries = new ArrayList<>();
        for (String id : ids) {
            ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
            if (key == null) {
                continue;
            }
            if (plugin.research().isLocked(player, key.id())) {
                entries.add(new Entry(lockedIcon(key.display()), new Page(View.ITEM, id, 0)));
                continue;
            }
            ItemStack icon = custom(id);
            if (icon == null) {
                icon = new ItemStack(key.material());
            }
            appendLore(icon, List.of(line("Click for the recipe.", NamedTextColor.DARK_GRAY)));
            entries.add(new Entry(icon, new Page(View.ITEM, id, 0)));
        }
        return entries;
    }

    private @NotNull ItemStack lockedIcon(@NotNull String display) {
        return named(Material.BARRIER, display + " (locked)",
                List.of(line("Locked - research at the Research Table.",
                                NamedTextColor.RED),
                        line("Click for details.", NamedTextColor.DARK_GRAY)));
    }

    private void renderLocked(@NotNull String display) {
        inventory.setItem(4, named(Material.BARRIER, display + " (locked)",
                List.of(line("This guide entry is locked for you.", NamedTextColor.GRAY),
                        line("Open a Research Table, pick this entry from the list", NamedTextColor.GRAY),
                        line("and research it permanently for your player.", NamedTextColor.GRAY),
                        line("Nothing in your inventory is consumed.",
                                NamedTextColor.DARK_GRAY))));
        inventory.setItem(22, named(Material.ENCHANTING_TABLE, "Research Table",
                List.of(line("How research works.", NamedTextColor.GRAY))));
        actions.put(22, clicker -> go(new Page(View.MACHINE, "research_table", 0)));
        addBackAndClose();
    }

    private @NotNull ItemStack machineListIcon(@NotNull MachineType type) {
        ItemStack icon = custom(type.id());
        if (icon == null) {
            icon = new ItemStack(type.block());
        }
        if (plugin.research().isLocked(player, type.id())) {
            return lockedIcon(type.display());
        }
        List<Component> lore = new ArrayList<>();
        lore.add(line("Tier " + type.tier(), NamedTextColor.AQUA));
        lore.add(line(energySummary(type), NamedTextColor.YELLOW));
        lore.add(line("Recipes: " + plugin.machineManager().recipes()
                .forMachine(type.id()).size(), NamedTextColor.GRAY));
        lore.add(line("Click for details.", NamedTextColor.DARK_GRAY));
        appendLore(icon, lore);
        return icon;
    }

    private @NotNull ItemStack recipeIcon(@NotNull ProcessingRecipe recipe) {
        if (plugin.research().isLocked(player, recipe.output().id())) {
            return lockedIcon(recipe.output().display());
        }
        ItemStack icon = custom(recipe.output().id());
        if (icon == null) {
            icon = new ItemStack(recipe.output().material());
        }
        List<Component> lore = new ArrayList<>();
        lore.add(line("Energy: " + money(recipeEnergy(recipe)) + " CE", NamedTextColor.YELLOW));
        lore.add(line("Time: " + duration(recipe.seconds()), NamedTextColor.YELLOW));
        lore.add(line("Inputs:", NamedTextColor.GRAY));
        for (Ingredient ingredient : recipe.inputs()) {
            lore.add(line(" - " + ingredient.amount() + "x " + ingredientName(ingredient),
                    NamedTextColor.DARK_GRAY));
        }
        lore.add(line("Click for the full recipe.", NamedTextColor.DARK_GRAY));
        appendLore(icon, lore);
        return icon;
    }

    private @NotNull String processingNeeds(@NotNull ProcessingRecipe recipe) {
        List<String> parts = new ArrayList<>();
        for (Ingredient ingredient : recipe.inputs()) {
            parts.add(ingredient.amount() + "x " + ingredientName(ingredient));
        }
        return parts.isEmpty() ? "nothing" : String.join(" + ", parts);
    }

    private @NotNull String workbenchNeeds(@NotNull WorkbenchRecipe recipe) {
        Map<String, String> names = new LinkedHashMap<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        if (recipe.shapeless()) {
            for (ItemStack stack : recipe.shapelessIngredients()) {
                addNeeded(names, counts, stack);
            }
        } else {
            for (String row : recipe.shape()) {
                for (int column = 0; column < row.length(); column++) {
                    ItemStack stack = recipe.ingredients().get(row.charAt(column));
                    if (stack != null && !stack.getType().isAir()) {
                        addNeeded(names, counts, stack);
                    }
                }
            }
        }
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            parts.add(entry.getValue() + "x " + names.get(entry.getKey()));
        }
        return parts.isEmpty() ? "nothing" : String.join(" + ", parts);
    }

    private void addNeeded(@NotNull Map<String, String> names,
                           @NotNull Map<String, Integer> counts,
                           @NotNull ItemStack stack) {
        String id = plugin.itemRegistry().idOf(stack);
        String key = id == null ? "minecraft:" + stack.getType().name() : "cc:" + id;
        String name = id == null ? prettify(stack.getType().name())
                : plugin.itemRegistry().byId(id).map(ItemKey::display)
                .orElse(prettify(stack.getType().name()));
        names.putIfAbsent(key, name);
        counts.merge(key, stack.getAmount(), Integer::sum);
    }

    private @NotNull ItemStack ingredientIcon(@NotNull Ingredient ingredient) {
        int amount = Math.min(64, ingredient.amount());
        if (ingredient.item() != null) {
            ItemStack icon = custom(ingredient.item().id());
            if (icon != null) {
                icon.setAmount(amount);
                return icon;
            }
        }

        Material material = ingredient.material() == null ? Material.PAPER : ingredient.material();
        if (material == Material.POTION) {
            ItemStack potion = new ItemStack(Material.POTION, amount);
            if (potion.getItemMeta() instanceof PotionMeta meta) {
                meta.setBasePotionType(PotionType.WATER);
                potion.setItemMeta(meta);
            }
            return potion;
        }
        return new ItemStack(material, amount);
    }

    private @NotNull String ingredientName(@NotNull Ingredient ingredient) {
        if (ingredient.item() != null) {
            return ingredient.item().display();
        }
        if (ingredient.material() == Material.POTION) {
            return "Water Bottle";
        }
        return ingredient.material() == null ? "Unknown" : prettify(ingredient.material().name());
    }

    private @NotNull List<ProcessingRecipe> recipesFor(@NotNull ItemKey key) {
        List<ProcessingRecipe> found = new ArrayList<>();
        for (ProcessingRecipe recipe : plugin.machineManager().recipes().all()) {
            if (recipe.output().equals(key)) {
                found.add(recipe);
            }
        }
        return found;
    }

    private @NotNull List<ProcessingRecipe> usedIn(@NotNull ItemKey key) {
        List<ProcessingRecipe> found = new ArrayList<>();
        for (ProcessingRecipe recipe : plugin.machineManager().recipes().all()) {
            for (Ingredient ingredient : recipe.inputs()) {
                if (ingredient.item() == key) {
                    found.add(recipe);
                    break;
                }
            }
        }
        return found;
    }

    private @NotNull String machineName(@NotNull String machineId) {
        return plugin.machineManager().type(machineId)
                .map(MachineType::display)
                .orElse(machineId);
    }

    private @NotNull String energySummary(@NotNull MachineType type) {
        if (GeneratorLogic.isGenerator(type)) {
            return "Produces " + money(type.energyPerTick()
                    * plugin.configManager().generatorMultiplier()) + " CE/t";
        }
        if (GeneratorLogic.isBattery(type)) {
            return "Stores up to " + money(type.maxEnergy()) + " CE";
        }
        if (type.maxEnergy() > 0.0) {
            return "Draws " + money(type.energyPerTick()
                    * plugin.configManager().consumptionMultiplier()) + " CE/t";
        }
        return "No energy buffer";
    }

    private double recipeEnergy(@NotNull ProcessingRecipe recipe) {
        return recipe.energy() * plugin.configManager().consumptionMultiplier();
    }

    private static @NotNull String multiplier(double value) {
        return String.format(Locale.ROOT, "%.2fx", value);
    }

    private static @NotNull String decimal(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private @NotNull String deviceFunction(@NotNull String id) {
        return DeviceService.functionOf(id);
    }

    private void pager(int total, int pageIndex) {
        int pages = Math.max(1, (total + CONTENT.length - 1) / CONTENT.length);
        if (pageIndex > 0) {
            int previous = pageIndex - 1;
            inventory.setItem(48, named(Material.SPECTRAL_ARROW, "Previous page",
                    List.of(line("Page " + pageIndex + " of " + pages, NamedTextColor.GRAY))));
            actions.put(48, clicker -> go(new Page(page.view(), page.id(), previous)));
        }
        if (pageIndex + 1 < pages) {
            int next = pageIndex + 1;
            inventory.setItem(50, named(Material.SPECTRAL_ARROW, "Next page",
                    List.of(line("Page " + (next + 1) + " of " + pages, NamedTextColor.GRAY))));
            actions.put(50, clicker -> go(new Page(page.view(), page.id(), next)));
        }
    }

    private void addBackAndClose() {
        inventory.setItem(BACK_SLOT, named(Material.ARROW, "Back",
                List.of(line("Go up one level.", NamedTextColor.GRAY))));
        actions.put(BACK_SLOT, this::goBack);
        closeButton();
    }

    private void closeButton() {
        inventory.setItem(CLOSE_SLOT, named(Material.BARRIER, "Close",
                List.of(line("Close the guide.", NamedTextColor.GRAY))));
        actions.put(CLOSE_SLOT, Player::closeInventory);
    }

    private void addEntry(int slot, @NotNull Material material, @NotNull String name,
                          @NotNull List<Component> lore, @NotNull Page target) {
        inventory.setItem(slot, named(material, name, lore));
        actions.put(slot, clicker -> go(target));
    }

    private void go(@NotNull Page next) {
        page = next;
        render();
    }

    private void goBack(@NotNull Player clicker) {
        Page parent = parentOf(page);
        if (parent == null) {
            clicker.closeInventory();
            return;
        }
        page = parent;
        render();
    }

    /**
     * @return the page one level above {@code current}, or {@code null} at the main menu
     */
    private @Nullable Page parentOf(@NotNull Page current) {
        return switch (current.view()) {
            case MAIN -> null;
            case START -> Page.of(View.MAIN);
            case MACHINES -> Page.of(View.START);
            case MACHINE -> Page.of(View.MACHINES);
            case MACHINE_RECIPES -> new Page(View.MACHINE, current.id(), 0);
            case ITEM -> Page.of(categoryOfItem(current.id()));
            default -> Page.of(View.MAIN);
        };
    }

    private @NotNull View categoryOfItem(@Nullable String id) {
        if (id == null) {
            return View.MAIN;
        }
        if (DEVICES.contains(id)) {
            return View.DEVICES;
        }
        if (COMPONENTS.contains(id)) {
            return View.COMPONENTS;
        }
        if (CHAIN.contains(id)) {
            return View.CHAIN;
        }
        if (GEAR.contains(id)) {
            return View.GEAR;
        }
        if (Element.byId(id).isPresent()) {
            return View.ELEMENTS;
        }
        if (plugin.machineManager().type(id).isPresent()) {
            return View.MACHINES;
        }
        return View.MAIN;
    }

    private void unknownPage(@NotNull String message) {
        inventory.setItem(4, named(Material.BARRIER, message,
                List.of(line("Go back and pick another entry.", NamedTextColor.GRAY))));
        addBackAndClose();
    }

    private static @NotNull Component title() {
        return Component.text("CircuitCore Guide", NamedTextColor.AQUA)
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

    private @Nullable ItemStack custom(@NotNull String id) {
        return plugin.itemRegistry().byId(id)
                .map(key -> plugin.itemRegistry().create(key, 1))
                .orElse(null);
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

    private static @NotNull String money(double value) {
        return String.format(Locale.ROOT, "%,.0f", value);
    }

    private static @NotNull String duration(double seconds) {
        if (seconds >= 60.0) {
            return String.format(Locale.ROOT, "%.1f min", seconds / 60.0);
        }
        return String.format(Locale.ROOT, "%.1fs", seconds);
    }

    private static @NotNull String prettify(@NotNull String raw) {
        String[] parts = raw.toLowerCase(Locale.ROOT).split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return builder.toString();
    }
}
