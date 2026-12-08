package com.circuitcore.item;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.regex.Pattern;

/**
 * A single CircuitCore item definition.
 *
 * <p>Every custom item in the plugin is declared as a constant here. Items are never
 * created directly from a {@link Material}; they always go through
 * {@link ItemRegistry} so that the persistent data container is attached consistently.</p>
 *
 * @param id               stable identifier used in recipes, configs and NBT ({@code cc:item})
 * @param tier             progression tier, {@code 0} (raw) to {@code 6} (AI)
 * @param material         vanilla item used as the base icon until a resource pack exists
 * @param display          English display name shown in-game
 * @param customModelData  resource-pack model id, {@code 0} when unused
 */
public record ItemKey(@NotNull String id, int tier, @NotNull Material material,
                      @NotNull String display, int customModelData) {

    private static final Pattern ID_PATTERN = Pattern.compile("[a-z0-9_]{2,40}");

    public ItemKey {
        if (!ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException("Invalid item id: " + id);
        }
        if (tier < 0 || tier > 6) {
            throw new IllegalArgumentException("Tier out of range for " + id + ": " + tier);
        }
        if (display.isBlank()) {
            throw new IllegalArgumentException("Empty display name for " + id);
        }
    }

    /**
     * Creates a definition without a custom model.
     */
    public static @NotNull ItemKey of(@NotNull String id, int tier, @NotNull Material material,
                                      @NotNull String display) {
        return new ItemKey(id, tier, material, display, 0);
    }

    // ---------------------------------------------------------------------
    // Refined raw materials (T1)
    // ---------------------------------------------------------------------

    public static final ItemKey COPPER_PLATE =
            new ItemKey("copper_plate", 1, Material.COPPER_INGOT, "Copper Plate", 1);
    public static final ItemKey GOLD_FOIL =
            new ItemKey("gold_foil", 1, Material.GOLD_NUGGET, "Gold Foil", 2);
    public static final ItemKey COPPER_WIRE =
            new ItemKey("copper_wire", 1, Material.STRING, "Copper Wire", 3);
    public static final ItemKey SILICON_CHUNK =
            new ItemKey("silicon_chunk", 1, Material.QUARTZ, "Silicon Chunk", 4);
    public static final ItemKey PLASTIC_PELLET =
            new ItemKey("plastic_pellet", 1, Material.SLIME_BALL, "Plastic Pellet", 5);
    public static final ItemKey FIBERGLASS_SHEET =
            new ItemKey("fiberglass_sheet", 1, Material.PAPER, "Fiberglass Sheet", 6);
    public static final ItemKey LITHIUM_CRYSTAL =
            new ItemKey("lithium_crystal", 1, Material.AMETHYST_SHARD, "Lithium Crystal", 7);
    public static final ItemKey ETCHANT =
            new ItemKey("etchant", 1, Material.GLASS_BOTTLE, "Etchant", 8);

    // ---------------------------------------------------------------------
    // Circuit boards (T2)
    // ---------------------------------------------------------------------

    public static final ItemKey BLANK_PCB =
            new ItemKey("blank_pcb", 2, Material.PAPER, "Blank PCB", 101);
    public static final ItemKey COPPER_CLAD_BOARD =
            new ItemKey("copper_clad_board", 2, Material.PAPER, "Copper-Clad Board", 102);
    public static final ItemKey ETCHED_BOARD =
            new ItemKey("etched_board", 2, Material.PAPER, "Etched Board", 103);
    public static final ItemKey BASIC_CIRCUIT_BOARD =
            new ItemKey("basic_circuit_board", 2, Material.PAPER, "Basic Circuit Board", 104);
    public static final ItemKey ADVANCED_CIRCUIT_BOARD =
            new ItemKey("advanced_circuit_board", 3, Material.PAPER, "Advanced Circuit Board", 105);
    public static final ItemKey MASTER_CIRCUIT_BOARD =
            new ItemKey("master_circuit_board", 4, Material.PAPER, "Master Circuit Board", 106);

    // ---------------------------------------------------------------------
    // Components (T3)
    // ---------------------------------------------------------------------

    public static final ItemKey RESISTOR =
            new ItemKey("resistor", 3, Material.STICK, "Resistor", 201);
    public static final ItemKey CAPACITOR =
            new ItemKey("capacitor", 3, Material.IRON_NUGGET, "Capacitor", 202);
    public static final ItemKey TRANSISTOR =
            new ItemKey("transistor", 3, Material.PRISMARINE_SHARD, "Transistor", 203);
    public static final ItemKey IC_CHIP =
            new ItemKey("ic_chip", 3, Material.BLACK_DYE, "Integrated Circuit", 204);

    // ---------------------------------------------------------------------
    // Machines (T0-T3)
    // ---------------------------------------------------------------------

    public static final ItemKey RESEARCH_TABLE =
            ItemKey.of("research_table", 0, Material.ENCHANTING_TABLE, "Research Table");
    public static final ItemKey COMPRESSOR =
            ItemKey.of("compressor", 1, Material.STONECUTTER, "Compressor");
    public static final ItemKey SMELTER =
            ItemKey.of("smelter", 1, Material.BLAST_FURNACE, "Smelter");
    public static final ItemKey WIRE_DRAWER =
            ItemKey.of("wire_drawer", 2, Material.GRINDSTONE, "Wire Drawer");
    public static final ItemKey PCB_ETCHER =
            ItemKey.of("pcb_etcher", 2, Material.CAULDRON, "PCB Etcher");
    public static final ItemKey SOLDER_STATION =
            ItemKey.of("solder_station", 2, Material.SMITHING_TABLE, "Solder Station");
    public static final ItemKey PRINTER_3D =
            ItemKey.of("printer_3d", 2, Material.LOOM, "3D Printer");
    public static final ItemKey ASSEMBLER =
            ItemKey.of("assembler", 3, Material.CRAFTING_TABLE, "Assembler");
    public static final ItemKey CHARGER =
            ItemKey.of("charger", 2, Material.RESPAWN_ANCHOR, "Charger");

    // ---------------------------------------------------------------------
    // Energy (T1-T4)
    // ---------------------------------------------------------------------

    public static final ItemKey HAND_CRANK =
            ItemKey.of("hand_crank", 1, Material.LEVER, "Hand Crank");
    public static final ItemKey COAL_GENERATOR =
            ItemKey.of("coal_generator", 1, Material.FURNACE, "Coal Generator");
    public static final ItemKey SOLAR_MK1 =
            ItemKey.of("solar_mk1", 1, Material.DAYLIGHT_DETECTOR, "Solar Panel Mk I");
    public static final ItemKey SOLAR_MK2 =
            ItemKey.of("solar_mk2", 2, Material.DAYLIGHT_DETECTOR, "Solar Panel Mk II");
    public static final ItemKey SOLAR_MK3 =
            ItemKey.of("solar_mk3", 3, Material.DAYLIGHT_DETECTOR, "Solar Panel Mk III");
    public static final ItemKey WIND_TURBINE =
            ItemKey.of("wind_turbine", 3, Material.LIGHTNING_ROD, "Wind Turbine");
    public static final ItemKey CABLE_COPPER =
            ItemKey.of("cable_copper", 1, Material.COPPER_BLOCK, "Copper Cable");
    public static final ItemKey CABLE_IRON =
            ItemKey.of("cable_iron", 2, Material.COPPER_BLOCK, "Iron Cable");
    public static final ItemKey CABLE_GOLD =
            ItemKey.of("cable_gold", 3, Material.COPPER_BLOCK, "Gold Cable");
    public static final ItemKey CABLE_DIAMOND =
            ItemKey.of("cable_diamond", 3, Material.COPPER_BLOCK, "Diamond Cable");
    public static final ItemKey BATTERY_BANK =
            ItemKey.of("battery_bank", 2, Material.LODESTONE, "Battery Bank");
    public static final ItemKey BATTERY_BANK_LARGE =
            ItemKey.of("battery_bank_large", 4, Material.LODESTONE, "Large Battery Bank");
    public static final ItemKey REACTOR =
            ItemKey.of("reactor", 4, Material.CONDUIT, "Reactor");

    /**
     * All registered item definitions, in progression order.
     */
    public static final List<ItemKey> CATALOG = List.of(
            COPPER_PLATE, GOLD_FOIL, COPPER_WIRE, SILICON_CHUNK, PLASTIC_PELLET,
            FIBERGLASS_SHEET, LITHIUM_CRYSTAL, ETCHANT,
            BLANK_PCB, COPPER_CLAD_BOARD, ETCHED_BOARD, BASIC_CIRCUIT_BOARD,
            ADVANCED_CIRCUIT_BOARD, MASTER_CIRCUIT_BOARD,
            RESISTOR, CAPACITOR, TRANSISTOR, IC_CHIP,
            RESEARCH_TABLE, COMPRESSOR, SMELTER, WIRE_DRAWER, PCB_ETCHER,
            SOLDER_STATION, PRINTER_3D, ASSEMBLER, CHARGER,
            HAND_CRANK, COAL_GENERATOR, SOLAR_MK1, SOLAR_MK2, SOLAR_MK3,
            WIND_TURBINE, CABLE_COPPER, CABLE_IRON, CABLE_GOLD, CABLE_DIAMOND,
            BATTERY_BANK, BATTERY_BANK_LARGE, REACTOR
    );
}
