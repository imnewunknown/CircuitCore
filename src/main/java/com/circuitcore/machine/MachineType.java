package com.circuitcore.machine;

import com.circuitcore.item.ItemKey;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Immutable definition of a placeable machine.
 *
 * <p>Instances of this record describe <em>what</em> a machine is; per-block state such as
 * stored energy lives in {@link MachineInstance}.</p>
 *
 * @param id             stable id, also used for the item and the JSON entry
 * @param display        English display name
 * @param tier           progression tier
 * @param maxEnergy      internal buffer in CE, {@code 0} for machines without a buffer
 * @param energyPerTick  CE consumed/produced per game tick (applied every energy tick)
 * @param inputSlots     input inventory size (GUI arrives in M3/M4)
 * @param outputSlots    output inventory size
 * @param block          vanilla block used as the placeholder appearance
 * @param recipe         crafting ingredients, populated when the crafting system lands
 */
public record MachineType(
        @NotNull String id,
        @NotNull String display,
        int tier,
        double maxEnergy,
        double energyPerTick,
        int inputSlots,
        int outputSlots,
        @NotNull Material block,
        @NotNull List<ItemKey> recipe
) {

    public MachineType {
        if (maxEnergy < 0 || energyPerTick < 0) {
            throw new IllegalArgumentException("Negative energy values for machine " + id);
        }
        if (inputSlots < 0 || outputSlots < 0) {
            throw new IllegalArgumentException("Negative slot count for machine " + id);
        }
        recipe = List.copyOf(recipe);
    }

    // ---------------------------------------------------------------------
    // Machines
    // ---------------------------------------------------------------------

    public static final MachineType WORKBENCH = new MachineType(
            "workbench", "Circuit Workbench", 0,
            0.0, 0.0, 9, 0, Material.CARTOGRAPHY_TABLE, List.of());

    public static final MachineType RESEARCH_TABLE = new MachineType(
            "research_table", "Research Table", 0,
            0.0, 0.0, 0, 0, Material.ENCHANTING_TABLE, List.of());

    public static final MachineType COMPRESSOR = new MachineType(
            "compressor", "Compressor", 1,
            1000.0, 20.0, 3, 3, Material.STONECUTTER, List.of());

    public static final MachineType SMELTER = new MachineType(
            "smelter", "Smelter", 1,
            1200.0, 15.0, 3, 3, Material.BLAST_FURNACE, List.of());

    public static final MachineType WIRE_DRAWER = new MachineType(
            "wire_drawer", "Wire Drawer", 2,
            800.0, 5.0, 2, 4, Material.GRINDSTONE, List.of());

    public static final MachineType PCB_ETCHER = new MachineType(
            "pcb_etcher", "PCB Etcher", 2,
            1000.0, 12.0, 2, 2, Material.CAULDRON, List.of());

    public static final MachineType SOLDER_STATION = new MachineType(
            "solder_station", "Solder Station", 2,
            2000.0, 10.0, 9, 2, Material.SMITHING_TABLE, List.of());

    public static final MachineType PRINTER_3D = new MachineType(
            "printer_3d", "3D Printer", 2,
            1500.0, 15.0, 3, 3, Material.LOOM, List.of());

    public static final MachineType ASSEMBLER = new MachineType(
            "assembler", "Assembler", 3,
            5000.0, 20.0, 12, 1, Material.CRAFTING_TABLE, List.of());

    public static final MachineType CHEMICAL_EXTRACTOR = new MachineType(
            "chemical_extractor", "Chemical Extractor", 2,
            3000.0, 20.0, 3, 3, Material.BREWING_STAND, List.of());

    public static final MachineType CHARGER = new MachineType(
            "charger", "Charger", 2,
            2000.0, 100.0, 1, 1, Material.RESPAWN_ANCHOR, List.of());

    public static final MachineType STONE_FINDER_BASIC = new MachineType(
            "stone_finder_basic", "Basic Stone Finder", 1,
            2000.0, 5.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType STONE_FINDER_ADVANCED = new MachineType(
            "stone_finder_advanced", "Advanced Stone Finder", 2,
            4000.0, 5.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType COAL_FINDER_BASIC = new MachineType(
            "coal_finder_basic", "Basic Coal Finder", 2,
            3000.0, 8.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType COAL_FINDER_ADVANCED = new MachineType(
            "coal_finder_advanced", "Advanced Coal Finder", 2,
            5000.0, 8.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType COPPER_FINDER_BASIC = new MachineType(
            "copper_finder_basic", "Basic Copper Finder", 2,
            3000.0, 10.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType COPPER_FINDER_ADVANCED = new MachineType(
            "copper_finder_advanced", "Advanced Copper Finder", 3,
            5000.0, 10.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType IRON_FINDER_BASIC = new MachineType(
            "iron_finder_basic", "Basic Iron Finder", 2,
            4000.0, 12.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType IRON_FINDER_ADVANCED = new MachineType(
            "iron_finder_advanced", "Advanced Iron Finder", 3,
            6000.0, 12.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType QUARTZ_FINDER_BASIC = new MachineType(
            "quartz_finder_basic", "Basic Quartz Finder", 3,
            4000.0, 12.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType QUARTZ_FINDER_ADVANCED = new MachineType(
            "quartz_finder_advanced", "Advanced Quartz Finder", 3,
            6000.0, 12.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType REDSTONE_FINDER_BASIC = new MachineType(
            "redstone_finder_basic", "Basic Redstone Finder", 3,
            5000.0, 15.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType REDSTONE_FINDER_ADVANCED = new MachineType(
            "redstone_finder_advanced", "Advanced Redstone Finder", 4,
            7000.0, 15.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType LAPIS_FINDER_BASIC = new MachineType(
            "lapis_finder_basic", "Basic Lapis Finder", 3,
            5000.0, 15.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType LAPIS_FINDER_ADVANCED = new MachineType(
            "lapis_finder_advanced", "Advanced Lapis Finder", 4,
            7000.0, 15.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType GOLD_FINDER_BASIC = new MachineType(
            "gold_finder_basic", "Basic Gold Finder", 3,
            5000.0, 15.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType GOLD_FINDER_ADVANCED = new MachineType(
            "gold_finder_advanced", "Advanced Gold Finder", 4,
            7000.0, 15.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType DIAMOND_FINDER_BASIC = new MachineType(
            "diamond_finder_basic", "Basic Diamond Finder", 4,
            8000.0, 25.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType DIAMOND_FINDER_ADVANCED = new MachineType(
            "diamond_finder_advanced", "Advanced Diamond Finder", 4,
            12000.0, 25.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType EMERALD_FINDER_BASIC = new MachineType(
            "emerald_finder_basic", "Basic Emerald Finder", 4,
            8000.0, 25.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType EMERALD_FINDER_ADVANCED = new MachineType(
            "emerald_finder_advanced", "Advanced Emerald Finder", 4,
            12000.0, 25.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType CARGO_HUB = new MachineType(
            "cargo_hub", "Cargo Hub", 3,
            2000.0, 1.0, 0, 9, Material.PLAYER_HEAD, List.of());

    public static final MachineType SMART_STORAGE = new MachineType(
            "smart_storage", "Smart Storage", 3,
            0.0, 0.0, 0, 0, Material.BARREL, List.of());

    public static final MachineType RESOURCE_GENERATOR_MK1 = new MachineType(
            "resource_generator_mk1", "Resource Generator Mk I", 2,
            4000.0, 10.0, 0, 9, Material.DISPENSER, List.of());

    public static final MachineType RESOURCE_GENERATOR_MK2 = new MachineType(
            "resource_generator_mk2", "Resource Generator Mk II", 3,
            6000.0, 15.0, 0, 9, Material.DROPPER, List.of());

    public static final MachineType RESOURCE_GENERATOR_MK3 = new MachineType(
            "resource_generator_mk3", "Resource Generator Mk III", 4,
            10000.0, 25.0, 0, 9, Material.CRAFTER, List.of());

    // ---------------------------------------------------------------------
    // Devices
    // ---------------------------------------------------------------------

    public static final MachineType MONITOR = new MachineType(
            "monitor", "Monitor", 4,
            1000.0, 1.0, 0, 0, Material.OBSERVER, List.of());

    public static final MachineType TV = new MachineType(
            "tv", "TV", 4,
            2000.0, 2.0, 0, 0, Material.BLACK_CONCRETE, List.of());

    public static final MachineType DESKTOP_PC = new MachineType(
            "desktop_pc", "Desktop PC", 4,
            6000.0, 5.0, 0, 0, Material.CHISELED_QUARTZ_BLOCK, List.of());

    public static final MachineType SERVER = new MachineType(
            "server", "Server", 4,
            20000.0, 20.0, 0, 0, Material.IRON_BLOCK, List.of());

    public static final MachineType ROUTER = new MachineType(
            "router", "Router", 4,
            1500.0, 2.0, 0, 0, Material.SCULK_SENSOR, List.of());

    public static final MachineType CONSOLE = new MachineType(
            "console", "Game Console", 4,
            3000.0, 4.0, 0, 0, Material.NOTE_BLOCK, List.of());

    // ---------------------------------------------------------------------
    // Energy
    // ---------------------------------------------------------------------

    public static final MachineType HAND_CRANK = new MachineType(
            "hand_crank", "Hand Crank", 1,
            64.0, 0.0, 0, 0, Material.LEVER, List.of());

    public static final MachineType COAL_GENERATOR = new MachineType(
            "coal_generator", "Coal Generator", 1,
            2000.0, 8.0, 1, 0, Material.FURNACE, List.of());

    public static final MachineType SOLAR_MK1 = new MachineType(
            "solar_mk1", "Solar Panel Mk I", 1,
            500.0, 1.0, 0, 0, Material.DAYLIGHT_DETECTOR, List.of());

    public static final MachineType SOLAR_MK2 = new MachineType(
            "solar_mk2", "Solar Panel Mk II", 2,
            1200.0, 3.0, 0, 0, Material.DAYLIGHT_DETECTOR, List.of());

    public static final MachineType SOLAR_MK3 = new MachineType(
            "solar_mk3", "Solar Panel Mk III", 3,
            3000.0, 8.0, 0, 0, Material.DAYLIGHT_DETECTOR, List.of());

    public static final MachineType WIND_TURBINE = new MachineType(
            "wind_turbine", "Wind Turbine", 3,
            1200.0, 2.0, 0, 0, Material.LIGHTNING_ROD, List.of());

    public static final MachineType CABLE_COPPER = new MachineType(
            "cable_copper", "Copper Cable", 1,
            0.0, 0.0, 0, 0, Material.PLAYER_HEAD, List.of());

    public static final MachineType CABLE_IRON = new MachineType(
            "cable_iron", "Iron Cable", 2,
            0.0, 0.0, 0, 0, Material.PLAYER_HEAD, List.of());

    public static final MachineType CABLE_GOLD = new MachineType(
            "cable_gold", "Gold Cable", 3,
            0.0, 0.0, 0, 0, Material.PLAYER_HEAD, List.of());

    public static final MachineType CABLE_DIAMOND = new MachineType(
            "cable_diamond", "Diamond Cable", 3,
            0.0, 0.0, 0, 0, Material.PLAYER_HEAD, List.of());

    public static final MachineType BATTERY_BANK = new MachineType(
            "battery_bank", "Battery Bank", 2,
            100_000.0, 0.0, 0, 0, Material.LODESTONE, List.of());

    public static final MachineType BATTERY_BANK_LARGE = new MachineType(
            "battery_bank_large", "Large Battery Bank", 4,
            500_000.0, 0.0, 0, 0, Material.LODESTONE, List.of());

    public static final MachineType REACTOR = new MachineType(
            "reactor", "Reactor", 4,
            25_000.0, 150.0, 1, 0, Material.CONDUIT, List.of());

    public static final MachineType MOB_GENERATOR = new MachineType(
            "mob_generator", "Mob Generator", 4,
            5000.0, 0.0, 1, 9, Material.SPAWNER, List.of());

    public static final MachineType CRYPTO_MINER = new MachineType(
            "crypto_miner", "Crypto Miner", 4,
            5000.0, 0.0, 0, 9, Material.CRYING_OBSIDIAN, List.of());

    public static final MachineType COIN_CONVERTER = new MachineType(
            "coin_converter", "Coin Converter", 4,
            3000.0, 0.0, 1, 9, Material.CRAFTER, List.of());

    public static final MachineType CRUSHER = new MachineType(
            "crusher", "Industrial Crusher", 2,
            1600.0, 8.0, 3, 3, Material.MAGMA_BLOCK, List.of());

    public static final MachineType ELECTRIC_FURNACE = new MachineType(
            "electric_furnace", "Electric Furnace", 2,
            2000.0, 10.0, 3, 3, Material.SMOKER, List.of());

    public static final MachineType FLUID_TANK = new MachineType(
            "fluid_tank", "Fluid Tank", 2,
            0.0, 0.0, 0, 0, Material.TINTED_GLASS, List.of());

    public static final MachineType RESOURCE_SCANNER = new MachineType(
            "resource_scanner", "Resource Scanner", 3,
            3000.0, 0.0, 0, 0, Material.SCULK_SHRIEKER, List.of());

    public static final MachineType MACHINE_CONTROLLER = new MachineType(
            "machine_controller", "Machine Controller", 3,
            0.0, 0.0, 0, 0, Material.REDSTONE_LAMP, List.of());

    public static final MachineType WASTE_RECYCLER = new MachineType(
            "waste_recycler", "Waste Recycler", 2,
            1200.0, 8.0, 3, 3, Material.COMPOSTER, List.of());

    public static final MachineType SIGNAL_SENDER = new MachineType(
            "signal_sender", "Signal Sender", 3,
            2000.0, 0.0, 9, 0, Material.TARGET, List.of());

    public static final MachineType SIGNAL_RECEIVER = new MachineType(
            "signal_receiver", "Signal Receiver", 3,
            0.0, 0.0, 0, 9, Material.SCULK_SENSOR, List.of());

    public static final MachineType ROBOT_DOCK = new MachineType(
            "robot_dock", "Utility Robot Dock", 4,
            5000.0, 0.0, 1, 9, Material.SMITHING_TABLE, List.of());

    public static final MachineType AUTO_HARVESTER = new MachineType(
            "auto_harvester", "Auto Harvester", 3,
            2000.0, 0.0, 0, 9, Material.HAY_BLOCK, List.of());

    public static final MachineType WIRELESS_TRANSMITTER = new MachineType(
            "wireless_transmitter", "Wireless Transmitter", 4,
            500.0, 0.0, 0, 0, Material.BEACON, List.of());

    public static final MachineType WIRELESS_RECEIVER = new MachineType(
            "wireless_receiver", "Wireless Receiver", 4,
            500.0, 0.0, 0, 0, Material.SEA_LANTERN, List.of());

    /**
     * Every built-in machine definition.
     */
    public static final List<MachineType> CATALOG = List.of(
            WORKBENCH, RESEARCH_TABLE,
            COMPRESSOR, SMELTER, WIRE_DRAWER, PCB_ETCHER, SOLDER_STATION, PRINTER_3D,
            ASSEMBLER, CHEMICAL_EXTRACTOR, CHARGER,
            STONE_FINDER_BASIC, STONE_FINDER_ADVANCED,
            COAL_FINDER_BASIC, COAL_FINDER_ADVANCED,
            COPPER_FINDER_BASIC, COPPER_FINDER_ADVANCED,
            IRON_FINDER_BASIC, IRON_FINDER_ADVANCED,
            QUARTZ_FINDER_BASIC, QUARTZ_FINDER_ADVANCED,
            REDSTONE_FINDER_BASIC, REDSTONE_FINDER_ADVANCED,
            LAPIS_FINDER_BASIC, LAPIS_FINDER_ADVANCED,
            GOLD_FINDER_BASIC, GOLD_FINDER_ADVANCED,
            DIAMOND_FINDER_BASIC, DIAMOND_FINDER_ADVANCED,
            EMERALD_FINDER_BASIC, EMERALD_FINDER_ADVANCED,
            CARGO_HUB,
            SMART_STORAGE,
            RESOURCE_GENERATOR_MK1, RESOURCE_GENERATOR_MK2, RESOURCE_GENERATOR_MK3,
            MONITOR, TV, DESKTOP_PC, SERVER, ROUTER, CONSOLE,
            HAND_CRANK, COAL_GENERATOR, SOLAR_MK1, SOLAR_MK2, SOLAR_MK3, WIND_TURBINE,
            CABLE_COPPER, CABLE_IRON, CABLE_GOLD, CABLE_DIAMOND,
            BATTERY_BANK, BATTERY_BANK_LARGE, REACTOR,
            MOB_GENERATOR,
            CRYPTO_MINER, COIN_CONVERTER,
            CRUSHER, ELECTRIC_FURNACE, FLUID_TANK, RESOURCE_SCANNER, MACHINE_CONTROLLER,
            WASTE_RECYCLER,
            SIGNAL_SENDER, SIGNAL_RECEIVER,
            ROBOT_DOCK, AUTO_HARVESTER, WIRELESS_TRANSMITTER, WIRELESS_RECEIVER
    );

    /**
     * @return {@code true} if this machine can store energy
     */
    public boolean storesEnergy() {
        return maxEnergy > 0.0;
    }
}
