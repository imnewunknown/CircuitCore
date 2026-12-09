package com.circuitcore.gui;

import com.circuitcore.CircuitCore;
import com.circuitcore.energy.CableTier;
import com.circuitcore.energy.GeneratorLogic;
import com.circuitcore.item.ItemKey;
import com.circuitcore.machine.MachineType;
import com.circuitcore.recipe.Ingredient;
import com.circuitcore.recipe.ProcessingRecipe;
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
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The in-game CircuitCore guide.
 *
 * <p>The guide is a read-only inventory with chapters for the quick start, machines,
 * the PCB chain, components, devices and energy. Item and machine pages are built from
 * the live recipe catalogue, so the guide can never drift away from the actual recipes.</p>
 */
public final class GuideGui implements InventoryHolder {

    private static final int SIZE = 54;
    private static final int[] CONTENT = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };
    private static final int[] GRID = {10, 11, 12, 19, 20, 21, 28, 29, 30};

    private enum View {
        MAIN, START, MACHINES, MACHINE, MACHINE_RECIPES,
        CHAIN, COMPONENTS, DEVICES, ENERGY, HELP, ITEM
    }

    private record Page(@NotNull View view, @Nullable String id, int index) {
        static @NotNull Page of(@NotNull View view) {
            return new Page(view, null, 0);
        }
    }

    private record Entry(@NotNull ItemStack icon, @NotNull Page target) {
    }

    private static final List<String> CHAIN = List.of(
            "copper_plate", "copper_wire", "gold_foil", "plastic_pellet",
            "silicon_chunk", "fiberglass_sheet", "blank_pcb", "copper_clad_board",
            "etchant", "etched_board", "basic_circuit_board",
            "advanced_circuit_board", "master_circuit_board", "lithium_crystal");

    private static final List<String> COMPONENTS = List.of(
            "resistor", "capacitor", "transistor", "ic_chip",
            "cpu_mk1", "cpu_mk2", "cpu_mk3", "gpu_mk1", "gpu_mk2",
            "ram_4gb", "ram_16gb", "ram_64gb", "ssd_256", "ssd_1tb", "ssd_4tb",
            "motherboard", "server_motherboard", "psu_300w", "psu_750w",
            "lcd_panel", "oled_panel", "li_cell", "battery_pack",
            "cooling_fan", "chassis", "compact_chassis", "keyboard", "mouse",
            "camera_module", "motion_sensor", "wifi_module", "motor", "ai_core");

    private static final List<String> DEVICES = List.of(
            "monitor", "tv", "desktop_pc", "laptop", "smartphone",
            "tablet", "smartwatch", "server", "router", "console");

    private final CircuitCore plugin;
    private final Player player;
    private final Inventory inventory;
    private final Deque<Page> history = new ArrayDeque<>();
    private final Map<Integer, Consumer<Player>> actions = new HashMap<>();
    private Page page;

    private GuideGui(@NotNull CircuitCore plugin, @NotNull Player player, @NotNull Page first) {
        this.plugin = plugin;
        this.player = player;
        this.page = first;
        if (first.view() != View.MAIN) {
            history.push(Page.of(View.MAIN));
        }
        this.inventory = Bukkit.createInventory(this, SIZE, title());
        render();
    }

    /**
     * Opens the guide at its main menu.
     */
    public static void open(@NotNull CircuitCore plugin, @NotNull Player player) {
        player.openInventory(new GuideGui(plugin, player, Page.of(View.MAIN)).inventory);
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.6f, 1.3f);
    }

    /**
     * Opens the guide directly on one item page.
     */
    public static void openItem(@NotNull CircuitCore plugin, @NotNull Player player,
                                @NotNull String itemId) {
        player.openInventory(new GuideGui(plugin, player,
                new Page(View.ITEM, itemId, 0)).inventory);
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.6f, 1.3f);
    }

    /**
     * Opens the guide directly on one machine page.
     */
    public static void openMachine(@NotNull CircuitCore plugin, @NotNull Player player,
                                   @NotNull String machineId) {
        player.openInventory(new GuideGui(plugin, player,
                new Page(View.MACHINE, machineId, 0)).inventory);
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.6f, 1.3f);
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
        clicker.playSound(clicker.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.6f);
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
            case DEVICES -> renderDevices();
            case ENERGY -> renderEnergy();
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
        addEntry(20, Material.STONECUTTER, "Machines",
                List.of(line("Every machine, how to craft it and what it runs.", NamedTextColor.GRAY)),
                Page.of(View.MACHINES));
        addEntry(21, Material.PAPER, "PCB Chain",
                List.of(line("Copper, plastic and sand to a circuit board.", NamedTextColor.GRAY)),
                Page.of(View.CHAIN));
        addEntry(22, Material.REDSTONE, "Components",
                List.of(line("T3 and T4 electronics and their recipes.", NamedTextColor.GRAY)),
                Page.of(View.COMPONENTS));
        addEntry(23, Material.OBSERVER, "Devices",
                List.of(line("Monitors, PCs, phones, servers and consoles.", NamedTextColor.GRAY)),
                Page.of(View.DEVICES));
        addEntry(24, Material.REDSTONE_BLOCK, "Energy",
                List.of(line("Generators, cables, batteries and CE.", NamedTextColor.GRAY)),
                Page.of(View.ENERGY));
        addEntry(25, Material.COMMAND_BLOCK, "Commands",
                List.of(line("Every command and debug tool.", NamedTextColor.GRAY)),
                Page.of(View.HELP));

        closeButton();
    }

    private void renderStart() {
        inventory.setItem(4, named(Material.WRITABLE_BOOK, "Quick Start",
                List.of(line("Follow these steps in order.", NamedTextColor.GRAY))));

        addEntry(10, Material.CRAFTING_TABLE, "1. Build the first machines",
                List.of(line("Craft a Compressor, Smelter, Wire Drawer,", NamedTextColor.GRAY),
                        line("PCB Etcher, 3D Printer, Solder Station", NamedTextColor.GRAY),
                        line("and Assembler at a crafting table.", NamedTextColor.GRAY)),
                Page.of(View.MACHINES));
        addEntry(11, Material.FURNACE, "2. Power the factory",
                List.of(line("Craft a Coal Generator and put coal in it.", NamedTextColor.GRAY),
                        line("Connect machines with cables.", NamedTextColor.GRAY),
                        line("A machine must touch a cable or battery.", NamedTextColor.GRAY)),
                Page.of(View.ENERGY));
        addEntry(12, Material.PAPER, "3. Make a circuit board",
                List.of(line("Copper ingot -> plate -> wire.", NamedTextColor.GRAY),
                        line("Coal -> plastic. Sand + plastic -> fiberglass.", NamedTextColor.GRAY),
                        line("Then laminate, etch and finish the board.", NamedTextColor.GRAY)),
                Page.of(View.CHAIN));
        addEntry(13, Material.SMITHING_TABLE, "4. Solder components",
                List.of(line("The Solder Station turns boards into", NamedTextColor.GRAY),
                        line("resistors, ICs, CPUs, RAM, SSDs and PSUs.", NamedTextColor.GRAY)),
                Page.of(View.COMPONENTS));
        addEntry(14, Material.CRAFTING_TABLE, "5. Assemble devices",
                List.of(line("The Assembler builds T4 parts", NamedTextColor.GRAY),
                        line("and the finished devices.", NamedTextColor.GRAY)),
                Page.of(View.DEVICES));
        addEntry(15, Material.COMPASS, "6. Use the panels",
                List.of(line("Right-click a machine to open its panel.", NamedTextColor.GRAY),
                        line("Right-click a device for live factory stats.", NamedTextColor.GRAY),
                        line("Portable devices open from the inventory.", NamedTextColor.GRAY)),
                Page.of(View.DEVICES));
        addEntry(16, Material.COMMAND_BLOCK, "7. Commands",
                List.of(line("/cc guide, /cc give, /cc info", NamedTextColor.GRAY)),
                Page.of(View.HELP));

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
        lore.add(line("Place it, then right-click to open.", NamedTextColor.DARK_GRAY));
        appendLore(icon, lore);
        inventory.setItem(4, icon);

        Recipe craft = findCraftingRecipe(type.id());
        if (craft instanceof ShapedRecipe shaped) {
            renderShaped(shaped);
            inventory.setItem(22, named(Material.CRAFTING_TABLE, "Crafting recipe",
                    List.of(line("Arrange these items in a crafting table.", NamedTextColor.GRAY))));
        } else if (craft instanceof ShapelessRecipe shapeless) {
            renderShapeless(shapeless);
            inventory.setItem(22, named(Material.CRAFTING_TABLE, "Crafting recipe",
                    List.of(line("Combine these items in a crafting table.", NamedTextColor.GRAY))));
        } else {
            inventory.setItem(22, named(Material.BARRIER, "No crafting recipe yet",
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

    private void renderDevices() {
        inventory.setItem(4, named(Material.OBSERVER, "Devices",
                List.of(line("Placeable devices need CE and open a panel.", NamedTextColor.GRAY),
                        line("Portable devices open the panel from the hand.", NamedTextColor.GRAY))));
        List<Entry> entries = new ArrayList<>();
        for (String id : DEVICES) {
            ItemKey key = plugin.itemRegistry().byId(id).orElse(null);
            if (key == null) {
                continue;
            }
            ItemStack icon = custom(id);
            if (icon == null) {
                icon = new ItemStack(key.material());
            }
            appendLore(icon, List.of(line(deviceFunction(id), NamedTextColor.GRAY)));
            entries.add(new Entry(icon, new Page(View.ITEM, id, 0)));
        }
        renderEntries(entries);
    }

    private void renderEnergy() {
        inventory.setItem(4, named(Material.REDSTONE_BLOCK, "Energy",
                List.of(line("CE = Circuit Energy.", NamedTextColor.WHITE),
                        line("Generators fill their buffer; cables move it.", NamedTextColor.GRAY),
                        line("A machine must touch a cable or battery.", NamedTextColor.GRAY))));

        inventory.setItem(10, named(Material.FURNACE, "Generators",
                List.of(line("Coal Generator: 20 CE/t", NamedTextColor.WHITE),
                        line("Put coal in its fuel slot.", NamedTextColor.GRAY),
                        line("Solar Mk I/II/III: 10/25/60 CE/t", NamedTextColor.WHITE),
                        line("Wind Turbine: 15 CE/t (needs open sky)", NamedTextColor.WHITE))));

        List<Component> cableLore = new ArrayList<>();
        for (CableTier tier : CableTier.values()) {
            cableLore.add(line(prettify(tier.machineId().replace("cable_", ""))
                    + " Cable: " + money(tier.throughputPerTick()) + " CE/t", NamedTextColor.WHITE));
        }
        cableLore.add(line("Network speed = weakest cable.", NamedTextColor.GRAY));
        inventory.setItem(12, named(Material.COPPER_BLOCK, "Cables", cableLore));

        inventory.setItem(14, named(Material.LODESTONE, "Storage",
                List.of(line("Battery Bank: 100,000 CE", NamedTextColor.WHITE),
                        line("Large Battery Bank: 500,000 CE", NamedTextColor.WHITE),
                        line("Working machines are served before batteries.", NamedTextColor.GRAY))));

        inventory.setItem(16, named(Material.BARRIER, "Offline",
                List.of(line("A device without power shows Offline.", NamedTextColor.GRAY),
                        line("Connect a cable or charge its buffer.", NamedTextColor.GRAY))));

        addBackAndClose();
    }

    private void renderHelp() {
        inventory.setItem(4, named(Material.COMMAND_BLOCK, "Commands",
                List.of(line("Everything you can type.", NamedTextColor.GRAY))));

        inventory.setItem(10, named(Material.PAPER, "/cc guide [item]",
                List.of(line("Open this guide or jump to one item.", NamedTextColor.GRAY))));
        inventory.setItem(12, named(Material.CHEST, "/cc give <id> [amount]",
                List.of(line("Give yourself a CircuitCore item.", NamedTextColor.GRAY),
                        line("Requires circuitcore.give.", NamedTextColor.DARK_GRAY))));
        inventory.setItem(14, named(Material.COMPASS, "/cc info",
                List.of(line("Plugin version, item count and placed machines.", NamedTextColor.GRAY))));
        inventory.setItem(16, named(Material.REDSTONE_TORCH, "/cc debug machine ...",
                List.of(line("Admin tools: list, place, break, energy,", NamedTextColor.GRAY),
                        line("fuel, insert and items.", NamedTextColor.GRAY))));
        inventory.setItem(22, named(Material.WRITABLE_BOOK, "Guide book",
                List.of(line("New players receive a CircuitCore Guide book.", NamedTextColor.GRAY),
                        line("Right-click it to open this guide.", NamedTextColor.GRAY))));

        addBackAndClose();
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

        List<ProcessingRecipe> recipes = recipesFor(key);
        ItemStack result = custom(key.id());
        if (result == null) {
            result = new ItemStack(key.material());
        }

        List<Component> lore = new ArrayList<>();
        lore.add(line("Tier " + key.tier(), NamedTextColor.AQUA));
        if (!recipes.isEmpty()) {
            lore.add(line("Produced in:", NamedTextColor.GRAY));
            for (ProcessingRecipe recipe : recipes) {
                lore.add(line(" - " + machineName(recipe.machine()), NamedTextColor.WHITE));
            }
            ProcessingRecipe first = recipes.get(0);
            lore.add(line("Energy: " + money(first.energy()) + " CE", NamedTextColor.YELLOW));
            lore.add(line("Time: " + duration(first.seconds()), NamedTextColor.YELLOW));
            lore.add(line("Output: " + first.outputAmount() + "x", NamedTextColor.GRAY));
            if (recipes.size() > 1) {
                lore.add(line("Alternate recipes: " + (recipes.size() - 1), NamedTextColor.DARK_GRAY));
            }
        } else if (findCraftingRecipe(key) != null) {
            lore.add(line("Crafted at a crafting table", NamedTextColor.GREEN));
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
                inventory.setItem(31, named(Material.CRAFTING_TABLE, machine.display(),
                        List.of(line("Click for machine details.", NamedTextColor.GRAY))));
                actions.put(31, clicker -> go(new Page(View.MACHINE, machine.id(), 0)));
            }
        } else {
            Recipe craft = findCraftingRecipe(key);
            if (craft instanceof ShapedRecipe shaped) {
                renderShaped(shaped);
                inventory.setItem(31, named(Material.CRAFTING_TABLE, "Crafting table",
                        List.of(line("Arrange these items in a 3x3 grid.", NamedTextColor.GRAY))));
            } else if (craft instanceof ShapelessRecipe shapeless) {
                renderShapeless(shapeless);
                inventory.setItem(31, named(Material.CRAFTING_TABLE, "Crafting table",
                        List.of(line("Combine these items anywhere.", NamedTextColor.GRAY))));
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
            appendLore(icon, List.of(line("Needed: " + ingredient.amount(), NamedTextColor.DARK_GRAY)));
            inventory.setItem(CONTENT[index], icon);
            index++;
        }
    }

    private void renderShaped(@NotNull ShapedRecipe recipe) {
        for (int slot : GRID) {
            inventory.setItem(slot, null);
        }

        String[] shape = recipe.getShape();
        Map<Character, ItemStack> ingredients = recipe.getIngredientMap();
        for (int row = 0; row < 3; row++) {
            String line = row < shape.length ? shape[row] : "";
            for (int column = 0; column < 3; column++) {
                char symbol = column < line.length() ? line.charAt(column) : ' ';
                ItemStack ingredient = ingredients.get(symbol);
                if (ingredient != null && !ingredient.getType().isAir()) {
                    inventory.setItem(GRID[row * 3 + column], ingredient);
                }
            }
        }
    }

    private void renderShapeless(@NotNull ShapelessRecipe recipe) {
        for (int slot : GRID) {
            inventory.setItem(slot, null);
        }
        List<ItemStack> ingredients = recipe.getIngredientList();
        for (int index = 0; index < ingredients.size() && index < GRID.length; index++) {
            inventory.setItem(GRID[index], ingredients.get(index));
        }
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
            ItemStack icon = custom(id);
            if (icon == null) {
                icon = new ItemStack(key.material());
            }
            appendLore(icon, List.of(line("Click for the recipe.", NamedTextColor.DARK_GRAY)));
            entries.add(new Entry(icon, new Page(View.ITEM, id, 0)));
        }
        return entries;
    }

    private @NotNull ItemStack machineListIcon(@NotNull MachineType type) {
        ItemStack icon = custom(type.id());
        if (icon == null) {
            icon = new ItemStack(type.block());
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
        ItemStack icon = custom(recipe.output().id());
        if (icon == null) {
            icon = new ItemStack(recipe.output().material());
        }
        List<Component> lore = new ArrayList<>();
        lore.add(line("Energy: " + money(recipe.energy()) + " CE", NamedTextColor.YELLOW));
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

    private @Nullable Recipe findCraftingRecipe(@NotNull String itemId) {
        ItemKey key = plugin.itemRegistry().byId(itemId).orElse(null);
        return key == null ? null : findCraftingRecipe(key);
    }

    private @Nullable Recipe findCraftingRecipe(@NotNull ItemKey key) {
        ItemStack result = plugin.itemRegistry().create(key, 1);
        if (result == null) {
            return null;
        }
        for (Recipe recipe : Bukkit.getRecipesFor(result)) {
            if (recipe instanceof ShapedRecipe || recipe instanceof ShapelessRecipe) {
                return recipe;
            }
        }
        return null;
    }

    private @NotNull String machineName(@NotNull String machineId) {
        return plugin.machineManager().type(machineId)
                .map(MachineType::display)
                .orElse(machineId);
    }

    private @NotNull String energySummary(@NotNull MachineType type) {
        if (GeneratorLogic.isGenerator(type)) {
            return "Produces " + money(type.energyPerTick()) + " CE/t";
        }
        if (GeneratorLogic.isBattery(type)) {
            return "Stores up to " + money(type.maxEnergy()) + " CE";
        }
        if (type.maxEnergy() > 0.0) {
            return "Draws " + money(type.energyPerTick()) + " CE/t";
        }
        return "No energy buffer";
    }

    private @NotNull String deviceFunction(@NotNull String id) {
        return switch (id) {
            case "monitor" -> "Live server, factory and energy overview.";
            case "tv" -> "Large display and status board.";
            case "desktop_pc" -> "Factory control panel and network status.";
            case "laptop", "smartphone", "tablet", "smartwatch" ->
                    "Portable panel: right-click it in the inventory.";
            case "server" -> "Network and infrastructure overview.";
            case "router" -> "Network overview and link status.";
            case "console" -> "Game console status panel.";
            default -> "CircuitCore device.";
        };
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
        inventory.setItem(49, named(Material.ARROW, "Back",
                List.of(line("Return to the previous page.", NamedTextColor.GRAY))));
        actions.put(49, this::goBack);
        closeButton();
    }

    private void closeButton() {
        inventory.setItem(45, named(Material.BARRIER, "Close",
                List.of(line("Close the guide.", NamedTextColor.GRAY))));
        actions.put(45, Player::closeInventory);
    }

    private void addEntry(int slot, @NotNull Material material, @NotNull String name,
                          @NotNull List<Component> lore, @NotNull Page target) {
        inventory.setItem(slot, named(material, name, lore));
        actions.put(slot, clicker -> go(target));
    }

    private void go(@NotNull Page next) {
        if (history.size() >= 32) {
            history.removeLast();
        }
        history.push(page);
        page = next;
        render();
    }

    private void goBack(@NotNull Player clicker) {
        if (history.isEmpty()) {
            clicker.closeInventory();
            return;
        }
        page = history.pop();
        render();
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
