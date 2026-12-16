package com.circuitcore.item;

import com.circuitcore.device.DeviceService;
import com.circuitcore.energy.CableTier;
import com.circuitcore.energy.GeneratorLogic;
import com.circuitcore.machine.MachineType;
import com.circuitcore.machine.ResourceMachine;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * SlimeFun-style stat lines shown under every CircuitCore item name.
 *
 * <p>The lines are generated from the same {@link MachineType} and {@link CableTier}
 * definitions that drive machine behaviour, so the tooltip cannot drift away from the
 * actual numbers.</p>
 */
public final class ItemLore {

    private static final Set<String> REFINED = Set.of(
            "copper_plate", "gold_foil", "copper_wire", "silicon_chunk",
            "plastic_pellet", "fiberglass_sheet", "lithium_crystal", "etchant");

    private static final Set<String> BOARDS = Set.of(
            "blank_pcb", "copper_clad_board", "etched_board",
            "basic_circuit_board", "advanced_circuit_board", "master_circuit_board");

    private static final Set<String> COMPONENTS = Set.of(
            "resistor", "capacitor", "transistor", "ic_chip",
            "cpu_mk1", "cpu_mk2", "cpu_mk3", "gpu_mk1", "gpu_mk2",
            "ram_4gb", "ram_16gb", "ram_64gb", "ssd_256", "ssd_1tb", "ssd_4tb",
            "motherboard", "server_motherboard", "psu_300w", "psu_750w",
            "lcd_panel", "oled_panel", "li_cell", "battery_pack",
            "cooling_fan", "chassis", "compact_chassis", "keyboard", "mouse",
            "camera_module", "motion_sensor", "wifi_module", "motor", "ai_core");

    private ItemLore() {
    }

    /**
     * @return extra lore for an item using the base machine values, never {@code null}
     */
    public static @NotNull List<Component> describe(@NotNull ItemKey key) {
        return describe(key, 1.0, 1.0);
    }

    /**
     * @param key                  item definition
     * @param generatorMultiplier  server generator output multiplier
     * @param consumptionMultiplier server recipe/device cost multiplier
     * @return extra lore for an item, never {@code null}
     */
    public static @NotNull List<Component> describe(@NotNull ItemKey key,
                                                    double generatorMultiplier,
                                                    double consumptionMultiplier) {
        List<Component> lore = new ArrayList<>();
        String id = key.id();

        MachineType machine = machine(id);
        if (machine != null) {
            describeMachine(lore, machine, generatorMultiplier, consumptionMultiplier);
            return lore;
        }

        Element element = Element.byId(id).orElse(null);
        if (element != null) {
            lore.add(line("Element " + element.symbol() + "  ·  atomic number "
                    + element.number(), NamedTextColor.AQUA));
            lore.add(line(element.category().display(), NamedTextColor.GRAY));
            if (!element.hint().isBlank()) {
                lore.add(line(element.hint(), NamedTextColor.DARK_GRAY));
            }
            return lore;
        }

        if (id.equals("machine_upgrade")) {
            lore.add(line("Type: Machine upgrade", NamedTextColor.GRAY));
            lore.add(line("Right-click a placed machine to add one level.", NamedTextColor.WHITE));
            lore.add(line("Speed +25% and CE buffer +50% per level (max 3).",
                    NamedTextColor.GRAY));
            lore.add(line("Take levels back from the machine panel.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (id.equals("planned_block")) {
            lore.add(line("Type: Cosmetic block", NamedTextColor.GRAY));
            lore.add(line("Places a barrier that looks like any block.", NamedTextColor.WHITE));
            lore.add(line("Right-click it with a full block to change texture.", NamedTextColor.GRAY));
            lore.add(line("The barrier stays solid; breaking it returns the item.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (id.equals("flying_carpet")) {
            lore.add(line("Type: Cosmetic tool", NamedTextColor.GRAY));
            lore.add(line("Hold it to gain flight.", NamedTextColor.WHITE));
            lore.add(line("Burns one wool from your inventory while you fly.", NamedTextColor.GRAY));
            lore.add(line("Server owners can disable it per world.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (id.equals("security_card")) {
            lore.add(line("Type: Security tool", NamedTextColor.GRAY));
            lore.add(line("Right-click a machine to lock it to its owner.", NamedTextColor.WHITE));
            lore.add(line("Right-click again to unlock it.", NamedTextColor.GRAY));
            lore.add(line("Locked machines block other players from use and breaking.",
                    NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (id.equals("industrial_backpack")) {
            lore.add(line("Type: Portable storage", NamedTextColor.GRAY));
            lore.add(line("Holds 27 stacks inside the item.", NamedTextColor.WHITE));
            lore.add(line("Right-click to open; contents stay with the backpack.", NamedTextColor.GRAY));
            lore.add(line("Sneak-right-click near a container to open it instead.",
                    NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (id.equals("scrap")) {
            lore.add(line("Type: Recycled material", NamedTextColor.GRAY));
            lore.add(line("Made by a Waste Recycler from common junk.", NamedTextColor.WHITE));
            lore.add(line("Nine scraps compact into an iron nugget.", NamedTextColor.GRAY));
            return lore;
        }

        if (id.equals("dna_sample")) {
            lore.add(line("Type: DNA sample", NamedTextColor.GRAY));
            lore.add(line("Drops rarely from player kills.", NamedTextColor.WHITE));
            lore.add(line("Encodes one mob; insert it into a Mob Generator.", NamedTextColor.GRAY));
            lore.add(line("Each spawn burns one use.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (id.equals("digital_coin")) {
            lore.add(line("Type: Digital currency", NamedTextColor.GRAY));
            lore.add(line("Mined slowly by a Crypto Miner using CE.", NamedTextColor.WHITE));
            lore.add(line("Convert it into the server's configured bundles.", NamedTextColor.GRAY));
            return lore;
        }

        if (id.equals("signal_panel")) {
            lore.add(line("Type: Signal tool", NamedTextColor.GRAY));
            lore.add(line("Rename it in an anvil to choose a channel.", NamedTextColor.WHITE));
            lore.add(line("Right-click a Sender and Receiver with it.", NamedTextColor.GRAY));
            lore.add(line("Unrenamed panels use the default channel.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (com.circuitcore.machine.UtilityRobot.isModule(id)) {
            lore.add(line("Type: Robot module", NamedTextColor.GRAY));
            lore.add(line("Place it in the first slot of a Utility Robot Dock.", NamedTextColor.WHITE));
            lore.add(line(com.circuitcore.machine.UtilityRobot.moduleName(id)
                    + " work; costs CE per action.", NamedTextColor.GRAY));
            lore.add(line("Higher dock upgrade levels extend the radius.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (id.equals("portable_battery")) {
            lore.add(line("Type: Portable energy", NamedTextColor.GRAY));
            lore.add(line("Right-click a machine to charge from its network.", NamedTextColor.WHITE));
            lore.add(line("Sneak-right-click to release CE back into it.", NamedTextColor.GRAY));
            lore.add(line("Charge stays inside the item.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (id.equals("energy_monitor")) {
            lore.add(line("Type: Diagnostic tool", NamedTextColor.GRAY));
            lore.add(line("Right-click a cable or machine.", NamedTextColor.WHITE));
            lore.add(line("Shows stored CE, members and cable throughput.", NamedTextColor.GRAY));
            return lore;
        }

        if (id.equals("portable_charger")) {
            lore.add(line("Type: Portable charger", NamedTextColor.GRAY));
            lore.add(line("Right-click a powered machine.", NamedTextColor.WHITE));
            lore.add(line("Fills every Portable Battery in your inventory.", NamedTextColor.GRAY));
            lore.add(line("Right-click air to open its device panel.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (id.equals("guide_book")) {
            lore.add(line("Type: Guide", NamedTextColor.GRAY));
            lore.add(line("Right-click to open the guide.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (id.equals("air_canister")) {
            lore.add(line("Type: Compressed air", NamedTextColor.GRAY));
            lore.add(line("Split into nitrogen and oxygen.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (DeviceService.isPortableId(id)) {
            lore.add(line("Type: Portable device", NamedTextColor.GRAY));
            lore.add(line(DeviceService.functionOf(id), NamedTextColor.WHITE));
            lore.add(line("Remote range: " + range(DeviceService.rangeOf(id)),
                    NamedTextColor.DARK_GRAY));
            lore.add(line("Right-click to open the device panel.", NamedTextColor.DARK_GRAY));
            return lore;
        }

        if (REFINED.contains(id)) {
            lore.add(line("Type: Refined material", NamedTextColor.GRAY));
            lore.add(line("Made in a CircuitCore machine.", NamedTextColor.DARK_GRAY));
        } else if (BOARDS.contains(id)) {
            lore.add(line("Type: Circuit board", NamedTextColor.GRAY));
            lore.add(line("PCB production chain.", NamedTextColor.DARK_GRAY));
        } else if (COMPONENTS.contains(id)) {
            lore.add(line("Type: Component", NamedTextColor.GRAY));
            addComponentHint(lore, id);
        }

        return lore;
    }

    private static void describeMachine(List<Component> lore, MachineType machine,
                                        double generatorMultiplier,
                                        double consumptionMultiplier) {
        String id = machine.id();
        lore.add(line("Type: Machine", NamedTextColor.GRAY));

        if (id.equals("workbench")) {
            lore.add(line("Crafts every CircuitCore machine.", NamedTextColor.WHITE));
            lore.add(line("Uses a read-only 3x3 recipe grid.", NamedTextColor.DARK_GRAY));
            lore.add(line("Place it, then right-click to open.", NamedTextColor.DARK_GRAY));
            return;
        }

        if (id.equals("research_table")) {
            lore.add(line("Unlocks locked guide entries.", NamedTextColor.WHITE));
            lore.add(line("Right-click, pick an entry, then research it.", NamedTextColor.GRAY));
            lore.add(line("Research is per player and costs no item.", NamedTextColor.DARK_GRAY));
            return;
        }

        CableTier cable = CableTier.of(id).orElse(null);
        if (cable != null) {
            lore.add(line("Coloured player head, one skin per ore tier.",
                    NamedTextColor.GRAY));
            lore.add(line("Throughput: " + money(cable.throughputPerTick()) + " CE/t",
                    NamedTextColor.YELLOW));
            lore.add(line("Network speed = weakest cable.", NamedTextColor.DARK_GRAY));
            return;
        }

        if (DeviceService.isPlaceableId(id)) {
            lore.add(line(DeviceService.functionOf(id), NamedTextColor.WHITE));
            lore.add(line("Remote range: " + range(DeviceService.rangeOf(id)),
                    NamedTextColor.DARK_GRAY));
            lore.add(line("Draws: " + money(machine.energyPerTick()
                    * consumptionMultiplier) + " CE/t", NamedTextColor.YELLOW));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            lore.add(line("Place it, then right-click to open.", NamedTextColor.DARK_GRAY));
            return;
        }

        if (id.equals("crusher")) {
            lore.add(line("Doubles raw ore into ingots.", NamedTextColor.WHITE));
            lore.add(line("Accepts raw iron, gold and copper in the top row.", NamedTextColor.GRAY));
            lore.add(line("Cost and time live under settings.supporting.crusher.", NamedTextColor.GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("electric_furnace")) {
            lore.add(line("Fast CE-powered smelting.", NamedTextColor.WHITE));
            lore.add(line("Smelts ores, sand, food and logs from the top row.", NamedTextColor.GRAY));
            lore.add(line("Cost and time live under settings.supporting.electric-furnace.",
                    NamedTextColor.GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("waste_recycler")) {
            lore.add(line("Turns common junk into Scrap.", NamedTextColor.WHITE));
            lore.add(line("Accepts rotten flesh, bones, string, eyes, seeds and gravel.",
                    NamedTextColor.GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("fluid_tank")) {
            lore.add(line("Stores one fluid type in a CE-free tank.", NamedTextColor.WHITE));
            lore.add(line("Right-click with a filled bucket to pour in 1,000 mB.", NamedTextColor.GRAY));
            lore.add(line("Right-click with an empty bucket to fill it again.", NamedTextColor.GRAY));
            lore.add(line("Capacity is configured under settings.supporting.fluid-tank.",
                    NamedTextColor.DARK_GRAY));
            return;
        }

        if (id.equals("resource_scanner")) {
            lore.add(line("Reports nearby ore blocks in chat.", NamedTextColor.WHITE));
            lore.add(line("Right-click to scan the configured cube around it.", NamedTextColor.GRAY));
            lore.add(line("Each scan costs CE from its buffer.", NamedTextColor.GRAY));
            lore.add(line("Tuning lives under settings.supporting.scanner.", NamedTextColor.DARK_GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("machine_controller")) {
            lore.add(line("Pauses or resumes nearby machines.", NamedTextColor.WHITE));
            lore.add(line("Right-click to toggle every machine in range.", NamedTextColor.GRAY));
            lore.add(line("Paused machines keep their buffers and stop working.", NamedTextColor.GRAY));
            lore.add(line("Radius lives under settings.supporting.controller.",
                    NamedTextColor.DARK_GRAY));
            return;
        }

        if (id.equals("mob_generator")) {
            lore.add(line("Spawns the mob encoded in a DNA sample.", NamedTextColor.WHITE));
            lore.add(line("Kills it and stores the drops in the output row.", NamedTextColor.GRAY));
            lore.add(line("Costs CE per spawn; bosses stay disabled by default.", NamedTextColor.GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("crypto_miner")) {
            lore.add(line("Turns CE into Digital Coins over time.", NamedTextColor.WHITE));
            lore.add(line("Slow by design; admin-configurable and disableable.", NamedTextColor.GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("coin_converter")) {
            lore.add(line("Consumes one Digital Coin per cycle.", NamedTextColor.WHITE));
            lore.add(line("Payouts come from settings.crypto.bundles.", NamedTextColor.GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("signal_sender")) {
            lore.add(line("Sends one stack per cycle to matching receivers.", NamedTextColor.WHITE));
            lore.add(line("Set the channel with a Signal Panel.", NamedTextColor.GRAY));
            lore.add(line("Costs CE per stack; range is configurable.", NamedTextColor.GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("signal_receiver")) {
            lore.add(line("Receives stacks on its channel.", NamedTextColor.WHITE));
            lore.add(line("Set the same channel as the sender.", NamedTextColor.GRAY));
            lore.add(line("Take items from the output row.", NamedTextColor.DARK_GRAY));
            return;
        }

        if (id.equals("robot_dock")) {
            lore.add(line("One dock, one module, one work area.", NamedTextColor.WHITE));
            lore.add(line("Put a module in the first slot.", NamedTextColor.GRAY));
            lore.add(line("Farming, woodcutting, mining or item sorting.", NamedTextColor.GRAY));
            lore.add(line("Machine upgrades add radius and speed.", NamedTextColor.DARK_GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("auto_harvester")) {
            lore.add(line("Harvests mature crops in a radius and replants them.", NamedTextColor.WHITE));
            lore.add(line("Stores the drops in its output row.", NamedTextColor.GRAY));
            lore.add(line("Costs CE per harvested block; owner protection events are fired.",
                    NamedTextColor.GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("wireless_transmitter")) {
            lore.add(line("Sends CE from its network to the nearest receiver.", NamedTextColor.WHITE));
            lore.add(line("Configured range and loss; cables stay more efficient.",
                    NamedTextColor.GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("wireless_receiver")) {
            lore.add(line("Receives wireless CE into its own cable network.", NamedTextColor.WHITE));
            lore.add(line("Pair it with a transmitter inside range.", NamedTextColor.GRAY));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            return;
        }

        if (id.equals("smart_storage")) {
            lore.add(line("45 storage slots with eight item filters.", NamedTextColor.WHITE));
            lore.add(line("Filters keep cargo from filling it with junk.", NamedTextColor.GRAY));
            lore.add(line("Sort button merges and orders the contents.", NamedTextColor.GRAY));
            lore.add(line("Works as a cargo sink next to a Cargo Hub.", NamedTextColor.DARK_GRAY));
            return;
        }

        if (id.equals("cargo_hub")) {
            lore.add(line("Collects finished output from every machine on its cable network.",
                    NamedTextColor.WHITE));
            lore.add(line("9 storage slots; take items from the second row.", NamedTextColor.GRAY));
            lore.add(line("Needs a cable connection to the network.", NamedTextColor.DARK_GRAY));
            return;
        }

        if (ResourceMachine.supports(id)) {
            lore.add(line("Produces: " + ResourceMachine.describe(id), NamedTextColor.WHITE));
            lore.add(line("Yield: " + ResourceMachine.yieldOf(id) + " item(s) per cycle",
                    NamedTextColor.GRAY));
            lore.add(line("Fully automatic; no input items needed.", NamedTextColor.GRAY));
            lore.add(line("Cost: " + money(ResourceMachine.costOf(id) * consumptionMultiplier)
                    + " CE per cycle", NamedTextColor.YELLOW));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            lore.add(line("Place it, then right-click to open.", NamedTextColor.DARK_GRAY));
            return;
        }

        if (GeneratorLogic.isBattery(machine)) {            lore.add(line("Stores: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            lore.add(line("Working machines are served first.", NamedTextColor.DARK_GRAY));
            return;
        }

        if (GeneratorLogic.isGenerator(machine)) {
            if (id.equals("hand_crank")) {
                lore.add(line("Generates: " + money(8.0 * generatorMultiplier)
                        + " CE per crank", NamedTextColor.YELLOW));
                lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE",
                        NamedTextColor.YELLOW));
                lore.add(line("Right-click to crank.", NamedTextColor.DARK_GRAY));
                return;
            }
            lore.add(line("Generates: " + money(machine.energyPerTick()
                    * generatorMultiplier) + " CE/t", NamedTextColor.YELLOW));
            lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
            if (id.startsWith("solar_mk")) {
                lore.add(line("Needs daylight and open sky.", NamedTextColor.DARK_GRAY));
            } else if (id.equals("wind_turbine")) {
                lore.add(line("Needs open sky; storms double output.", NamedTextColor.DARK_GRAY));
            } else {
                lore.add(line("Fuel slot: coal and other furnace fuels.", NamedTextColor.DARK_GRAY));
            }
            return;
        }

        lore.add(line("Draws: " + money(machine.energyPerTick()
                * consumptionMultiplier) + " CE/t", NamedTextColor.YELLOW));
        lore.add(line("Buffer: " + money(machine.maxEnergy()) + " CE", NamedTextColor.YELLOW));
        if (machine.inputSlots() > 0 || machine.outputSlots() > 0) {
            lore.add(line("Slots: " + machine.inputSlots() + " in / "
                    + machine.outputSlots() + " out", NamedTextColor.GRAY));
        }
        lore.add(line("Place it, then right-click to open.", NamedTextColor.DARK_GRAY));
    }

    private static void addComponentHint(List<Component> lore, String id) {
        switch (id) {
            case "psu_300w", "psu_750w" -> lore.add(line("Power supply for T4 devices.",
                    NamedTextColor.DARK_GRAY));
            case "battery_pack" -> lore.add(line("Portable battery assembly.",
                    NamedTextColor.DARK_GRAY));
            case "li_cell" -> lore.add(line("Lithium storage cell.",
                    NamedTextColor.DARK_GRAY));
            case "motor" -> lore.add(line("Mechanical drive for moving parts.",
                    NamedTextColor.DARK_GRAY));
            case "ic_chip" -> lore.add(line("Integrated circuit for logic and memory.",
                    NamedTextColor.DARK_GRAY));
            case "ai_core" -> lore.add(line("Tier 6 computing core.", NamedTextColor.DARK_GRAY));
            default -> lore.add(line("Used in higher-tier recipes.", NamedTextColor.DARK_GRAY));
        }
    }

    private static MachineType machine(String id) {
        for (MachineType type : MachineType.CATALOG) {
            if (type.id().equals(id)) {
                return type;
            }
        }
        return null;
    }

    private static String range(int blocks) {
        return blocks < 0 ? "global" : blocks + " blocks";
    }

    private static String money(double value) {
        return String.format(Locale.ROOT, "%,.0f", value);
    }

    private static Component line(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
