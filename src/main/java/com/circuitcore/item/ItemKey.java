package com.circuitcore.item;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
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
    // Guide
    // ---------------------------------------------------------------------

    public static final ItemKey GUIDE_BOOK =
            new ItemKey("guide_book", 0, Material.BOOK, "CircuitCore Guide", 400);

    public static final ItemKey WORKBENCH =
            new ItemKey("workbench", 0, Material.CARTOGRAPHY_TABLE, "Circuit Workbench", 401);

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
    public static final ItemKey AIR_CANISTER =
            new ItemKey("air_canister", 1, Material.GLASS_BOTTLE, "Air Canister", 9);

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

    public static final ItemKey CPU_MK1 =
            new ItemKey("cpu_mk1", 3, Material.NETHERITE_SCRAP, "CPU Mk I", 205);
    public static final ItemKey CPU_MK2 =
            new ItemKey("cpu_mk2", 4, Material.NETHERITE_SCRAP, "CPU Mk II", 206);
    public static final ItemKey CPU_MK3 =
            new ItemKey("cpu_mk3", 4, Material.NETHERITE_SCRAP, "CPU Mk III", 207);
    public static final ItemKey GPU_MK1 =
            new ItemKey("gpu_mk1", 3, Material.PRISMARINE_CRYSTALS, "GPU Mk I", 208);
    public static final ItemKey GPU_MK2 =
            new ItemKey("gpu_mk2", 4, Material.PRISMARINE_CRYSTALS, "GPU Mk II", 209);
    public static final ItemKey RAM_4GB =
            new ItemKey("ram_4gb", 3, Material.AMETHYST_CLUSTER, "RAM 4GB", 210);
    public static final ItemKey RAM_16GB =
            new ItemKey("ram_16gb", 3, Material.AMETHYST_CLUSTER, "RAM 16GB", 211);
    public static final ItemKey RAM_64GB =
            new ItemKey("ram_64gb", 4, Material.AMETHYST_CLUSTER, "RAM 64GB", 212);
    public static final ItemKey SSD_256 =
            new ItemKey("ssd_256", 3, Material.ECHO_SHARD, "SSD 256GB", 213);
    public static final ItemKey SSD_1TB =
            new ItemKey("ssd_1tb", 4, Material.ECHO_SHARD, "SSD 1TB", 214);
    public static final ItemKey SSD_4TB =
            new ItemKey("ssd_4tb", 4, Material.ECHO_SHARD, "SSD 4TB", 215);
    public static final ItemKey MOTHERBOARD =
            new ItemKey("motherboard", 4, Material.GILDED_BLACKSTONE, "Motherboard", 216);
    public static final ItemKey SERVER_MOTHERBOARD =
            new ItemKey("server_motherboard", 4, Material.GILDED_BLACKSTONE, "Server Motherboard", 217);
    public static final ItemKey PSU_300W =
            new ItemKey("psu_300w", 3, Material.REDSTONE_BLOCK, "PSU 300W", 218);
    public static final ItemKey PSU_750W =
            new ItemKey("psu_750w", 4, Material.REDSTONE_BLOCK, "PSU 750W", 219);
    public static final ItemKey LCD_PANEL =
            new ItemKey("lcd_panel", 3, Material.GLASS_PANE, "LCD Panel", 220);
    public static final ItemKey OLED_PANEL =
            new ItemKey("oled_panel", 3, Material.BLACK_STAINED_GLASS_PANE, "OLED Panel", 221);
    public static final ItemKey LI_CELL =
            new ItemKey("li_cell", 3, Material.GLOWSTONE_DUST, "Lithium Cell", 222);
    public static final ItemKey BATTERY_PACK =
            new ItemKey("battery_pack", 3, Material.RESPAWN_ANCHOR, "Battery Pack", 223);
    public static final ItemKey COOLING_FAN =
            new ItemKey("cooling_fan", 3, Material.FEATHER, "Cooling Fan", 224);
    public static final ItemKey CHASSIS =
            new ItemKey("chassis", 3, Material.IRON_BARS, "Chassis", 225);
    public static final ItemKey COMPACT_CHASSIS =
            new ItemKey("compact_chassis", 3, Material.IRON_BARS, "Compact Chassis", 226);
    public static final ItemKey KEYBOARD =
            new ItemKey("keyboard", 3, Material.LEVER, "Keyboard", 227);
    public static final ItemKey MOUSE =
            new ItemKey("mouse", 3, Material.FIREWORK_STAR, "Mouse", 228);
    public static final ItemKey CAMERA_MODULE =
            new ItemKey("camera_module", 3, Material.ENDER_EYE, "Camera Module", 229);
    public static final ItemKey MOTION_SENSOR =
            new ItemKey("motion_sensor", 3, Material.SCULK_SENSOR, "Motion Sensor", 230);
    public static final ItemKey WIFI_MODULE =
            new ItemKey("wifi_module", 3, Material.END_CRYSTAL, "Wi-Fi Module", 231);
    public static final ItemKey MOTOR =
            new ItemKey("motor", 3, Material.PISTON, "Motor", 232);
    public static final ItemKey AI_CORE =
            new ItemKey("ai_core", 6, Material.NETHER_STAR, "AI Core", 233);
    public static final ItemKey MACHINE_UPGRADE =
            new ItemKey("machine_upgrade", 3, Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE,
                    "Machine Upgrade", 240);
    public static final ItemKey PORTABLE_BATTERY =
            new ItemKey("portable_battery", 3, Material.REDSTONE_BLOCK, "Portable Battery", 242);
    public static final ItemKey ENERGY_MONITOR =
            new ItemKey("energy_monitor", 3, Material.COMPARATOR, "Energy Monitor", 243);
    public static final ItemKey PORTABLE_CHARGER =
            new ItemKey("portable_charger", 4, Material.LIGHTNING_ROD, "Portable Charger", 244);
    public static final ItemKey PLANNED_BLOCK =
            new ItemKey("planned_block", 3, Material.BARRIER, "Planned Block", 261);
    public static final ItemKey FLYING_CARPET =
            new ItemKey("flying_carpet", 4, Material.PHANTOM_MEMBRANE, "Flying Carpet", 262);
    public static final ItemKey SCRAP =
            new ItemKey("scrap", 1, Material.FLINT, "Scrap", 263);
    public static final ItemKey CRUSHER =
            new ItemKey("crusher", 2, Material.MAGMA_BLOCK, "Industrial Crusher", 264);
    public static final ItemKey ELECTRIC_FURNACE =
            new ItemKey("electric_furnace", 2, Material.SMOKER, "Electric Furnace", 265);
    public static final ItemKey FLUID_TANK =
            new ItemKey("fluid_tank", 2, Material.TINTED_GLASS, "Fluid Tank", 266);
    public static final ItemKey RESOURCE_SCANNER =
            new ItemKey("resource_scanner", 3, Material.SCULK_SHRIEKER, "Resource Scanner", 267);
    public static final ItemKey MACHINE_CONTROLLER =
            new ItemKey("machine_controller", 3, Material.REDSTONE_LAMP,
                    "Machine Controller", 268);
    public static final ItemKey SECURITY_CARD =
            new ItemKey("security_card", 3, Material.TRIPWIRE_HOOK,
                    "Machine Security Card", 269);
    public static final ItemKey INDUSTRIAL_BACKPACK =
            new ItemKey("industrial_backpack", 3, Material.BUNDLE,
                    "Industrial Backpack", 271);
    public static final ItemKey WASTE_RECYCLER =
            new ItemKey("waste_recycler", 2, Material.COMPOSTER, "Waste Recycler", 270);
    public static final ItemKey DNA_SAMPLE =
            new ItemKey("dna_sample", 3, Material.SLIME_BALL, "DNA Sample", 259);
    public static final ItemKey MOB_GENERATOR =
            new ItemKey("mob_generator", 4, Material.SPAWNER, "Mob Generator", 260);
    public static final ItemKey DIGITAL_COIN =
            new ItemKey("digital_coin", 3, Material.GOLD_NUGGET, "Digital Coin", 256);
    public static final ItemKey CRYPTO_MINER =
            new ItemKey("crypto_miner", 4, Material.CRYING_OBSIDIAN, "Crypto Miner", 257);
    public static final ItemKey COIN_CONVERTER =
            new ItemKey("coin_converter", 4, Material.CRAFTER, "Coin Converter", 258);
    public static final ItemKey SIGNAL_PANEL =
            new ItemKey("signal_panel", 3, Material.ECHO_SHARD, "Signal Panel", 253);
    public static final ItemKey SIGNAL_SENDER =
            new ItemKey("signal_sender", 3, Material.TARGET, "Signal Sender", 254);
    public static final ItemKey SIGNAL_RECEIVER =
            new ItemKey("signal_receiver", 3, Material.SCULK_SENSOR, "Signal Receiver", 255);
    public static final ItemKey ROBOT_DOCK =
            new ItemKey("robot_dock", 4, Material.SMITHING_TABLE, "Utility Robot Dock", 248);
    public static final ItemKey ROBOT_MODULE_FARMING =
            new ItemKey("robot_module_farming", 4, Material.IRON_HOE, "Farming Module", 249);
    public static final ItemKey ROBOT_MODULE_WOODCUTTING =
            new ItemKey("robot_module_woodcutting", 4, Material.IRON_AXE,
                    "Woodcutting Module", 250);
    public static final ItemKey ROBOT_MODULE_MINING =
            new ItemKey("robot_module_mining", 4, Material.IRON_PICKAXE,
                    "Mining Module", 251);
    public static final ItemKey ROBOT_MODULE_SORTING =
            new ItemKey("robot_module_sorting", 4, Material.HOPPER, "Sorting Module", 252);
    public static final ItemKey AUTO_HARVESTER =
            new ItemKey("auto_harvester", 3, Material.HAY_BLOCK, "Auto Harvester", 247);
    public static final ItemKey WIRELESS_TRANSMITTER =
            new ItemKey("wireless_transmitter", 4, Material.BEACON,
                    "Wireless Transmitter", 245);
    public static final ItemKey WIRELESS_RECEIVER =
            new ItemKey("wireless_receiver", 4, Material.SEA_LANTERN,
                    "Wireless Receiver", 246);

    // ---------------------------------------------------------------------
    // Devices (T4)
    // ---------------------------------------------------------------------

    public static final ItemKey MONITOR =
            new ItemKey("monitor", 4, Material.OBSERVER, "Monitor", 301);
    public static final ItemKey TV =
            new ItemKey("tv", 4, Material.BLACK_CONCRETE, "TV", 302);
    public static final ItemKey DESKTOP_PC =
            new ItemKey("desktop_pc", 4, Material.CHISELED_QUARTZ_BLOCK, "Desktop PC", 303);
    public static final ItemKey LAPTOP =
            new ItemKey("laptop", 4, Material.WRITABLE_BOOK, "Laptop", 304);
    public static final ItemKey SMARTPHONE =
            new ItemKey("smartphone", 4, Material.RECOVERY_COMPASS, "Smartphone", 305);
    public static final ItemKey TABLET =
            new ItemKey("tablet", 4, Material.MAP, "Tablet", 306);
    public static final ItemKey SMARTWATCH =
            new ItemKey("smartwatch", 4, Material.CLOCK, "Smartwatch", 307);
    public static final ItemKey SERVER =
            new ItemKey("server", 4, Material.IRON_BLOCK, "Server", 308);
    public static final ItemKey ROUTER =
            new ItemKey("router", 4, Material.SCULK_SENSOR, "Router", 309);
    public static final ItemKey CONSOLE =
            new ItemKey("console", 4, Material.NOTE_BLOCK, "Game Console", 310);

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
    public static final ItemKey CHEMICAL_EXTRACTOR =
            ItemKey.of("chemical_extractor", 2, Material.BREWING_STAND, "Chemical Extractor");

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
            new ItemKey("cable_copper", 1, Material.PLAYER_HEAD, "Copper Cable", 1001);
    public static final ItemKey CABLE_IRON =
            new ItemKey("cable_iron", 2, Material.PLAYER_HEAD, "Iron Cable", 1002);
    public static final ItemKey CABLE_GOLD =
            new ItemKey("cable_gold", 3, Material.PLAYER_HEAD, "Gold Cable", 1003);
    public static final ItemKey CABLE_DIAMOND =
            new ItemKey("cable_diamond", 3, Material.PLAYER_HEAD, "Diamond Cable", 1004);
    public static final ItemKey BATTERY_BANK =
            ItemKey.of("battery_bank", 2, Material.LODESTONE, "Battery Bank");
    public static final ItemKey BATTERY_BANK_LARGE =
            ItemKey.of("battery_bank_large", 4, Material.LODESTONE, "Large Battery Bank");
    public static final ItemKey REACTOR =
            ItemKey.of("reactor", 4, Material.CONDUIT, "Reactor");

    // ---------------------------------------------------------------------
    // Technology gear and resource machines
    // ---------------------------------------------------------------------

    public static final ItemKey PYTHON_SWORD =
            ItemKey.of("python_sword", 4, Material.NETHERITE_SWORD, "Python Sword");
    public static final ItemKey JAVA_BLADE =
            ItemKey.of("java_blade", 4, Material.NETHERITE_SWORD, "Java Blade");
    public static final ItemKey CSHARP_SABER =
            ItemKey.of("csharp_saber", 4, Material.NETHERITE_SWORD, "C# Saber");
    public static final ItemKey CPP_CLEAVER =
            ItemKey.of("cpp_cleaver", 4, Material.NETHERITE_AXE, "C++ Cleaver");
    public static final ItemKey ASSEMBLY_AXE =
            ItemKey.of("assembly_axe", 3, Material.DIAMOND_AXE, "Assembly Axe");
    public static final ItemKey RUST_PICKAXE =
            ItemKey.of("rust_pickaxe", 3, Material.DIAMOND_PICKAXE, "Rust Pickaxe");
    public static final ItemKey JAVASCRIPT_SHOVEL =
            ItemKey.of("javascript_shovel", 3, Material.DIAMOND_SHOVEL, "JavaScript Shovel");
    public static final ItemKey KOTLIN_HOE =
            ItemKey.of("kotlin_hoe", 3, Material.DIAMOND_HOE, "Kotlin Hoe");

    public static final ItemKey CYBER_HELMET =
            ItemKey.of("cyber_helmet", 4, Material.NETHERITE_HELMET, "Cyber Helmet");
    public static final ItemKey CYBER_CHESTPLATE =
            ItemKey.of("cyber_chestplate", 4, Material.NETHERITE_CHESTPLATE, "Cyber Chestplate");
    public static final ItemKey CYBER_LEGGINGS =
            ItemKey.of("cyber_leggings", 4, Material.NETHERITE_LEGGINGS, "Cyber Leggings");
    public static final ItemKey CYBER_BOOTS =
            ItemKey.of("cyber_boots", 4, Material.NETHERITE_BOOTS, "Cyber Boots");

    public static final ItemKey SERVO_HELMET =
            ItemKey.of("servo_helmet", 3, Material.DIAMOND_HELMET, "Servo Helmet");
    public static final ItemKey SERVO_CHESTPLATE =
            ItemKey.of("servo_chestplate", 3, Material.DIAMOND_CHESTPLATE, "Servo Chestplate");
    public static final ItemKey SERVO_LEGGINGS =
            ItemKey.of("servo_leggings", 3, Material.DIAMOND_LEGGINGS, "Servo Leggings");
    public static final ItemKey SERVO_BOOTS =
            ItemKey.of("servo_boots", 3, Material.DIAMOND_BOOTS, "Servo Boots");

    public static final ItemKey STONE_FINDER_BASIC =
            ItemKey.of("stone_finder_basic", 1, Material.PLAYER_HEAD, "Basic Stone Finder");
    public static final ItemKey STONE_FINDER_ADVANCED =
            ItemKey.of("stone_finder_advanced", 2, Material.PLAYER_HEAD, "Advanced Stone Finder");
    public static final ItemKey COAL_FINDER_BASIC =
            ItemKey.of("coal_finder_basic", 2, Material.PLAYER_HEAD, "Basic Coal Finder");
    public static final ItemKey COAL_FINDER_ADVANCED =
            ItemKey.of("coal_finder_advanced", 2, Material.PLAYER_HEAD, "Advanced Coal Finder");
    public static final ItemKey COPPER_FINDER_BASIC =
            ItemKey.of("copper_finder_basic", 2, Material.PLAYER_HEAD, "Basic Copper Finder");
    public static final ItemKey COPPER_FINDER_ADVANCED =
            ItemKey.of("copper_finder_advanced", 3, Material.PLAYER_HEAD, "Advanced Copper Finder");
    public static final ItemKey IRON_FINDER_BASIC =
            ItemKey.of("iron_finder_basic", 2, Material.PLAYER_HEAD, "Basic Iron Finder");
    public static final ItemKey IRON_FINDER_ADVANCED =
            ItemKey.of("iron_finder_advanced", 3, Material.PLAYER_HEAD, "Advanced Iron Finder");
    public static final ItemKey QUARTZ_FINDER_BASIC =
            ItemKey.of("quartz_finder_basic", 3, Material.PLAYER_HEAD, "Basic Quartz Finder");
    public static final ItemKey QUARTZ_FINDER_ADVANCED =
            ItemKey.of("quartz_finder_advanced", 3, Material.PLAYER_HEAD, "Advanced Quartz Finder");
    public static final ItemKey REDSTONE_FINDER_BASIC =
            ItemKey.of("redstone_finder_basic", 3, Material.PLAYER_HEAD, "Basic Redstone Finder");
    public static final ItemKey REDSTONE_FINDER_ADVANCED =
            ItemKey.of("redstone_finder_advanced", 4, Material.PLAYER_HEAD, "Advanced Redstone Finder");
    public static final ItemKey LAPIS_FINDER_BASIC =
            ItemKey.of("lapis_finder_basic", 3, Material.PLAYER_HEAD, "Basic Lapis Finder");
    public static final ItemKey LAPIS_FINDER_ADVANCED =
            ItemKey.of("lapis_finder_advanced", 4, Material.PLAYER_HEAD, "Advanced Lapis Finder");
    public static final ItemKey GOLD_FINDER_BASIC =
            ItemKey.of("gold_finder_basic", 3, Material.PLAYER_HEAD, "Basic Gold Finder");
    public static final ItemKey GOLD_FINDER_ADVANCED =
            ItemKey.of("gold_finder_advanced", 4, Material.PLAYER_HEAD, "Advanced Gold Finder");
    public static final ItemKey DIAMOND_FINDER_BASIC =
            ItemKey.of("diamond_finder_basic", 4, Material.PLAYER_HEAD, "Basic Diamond Finder");
    public static final ItemKey DIAMOND_FINDER_ADVANCED =
            ItemKey.of("diamond_finder_advanced", 4, Material.PLAYER_HEAD, "Advanced Diamond Finder");
    public static final ItemKey EMERALD_FINDER_BASIC =
            ItemKey.of("emerald_finder_basic", 4, Material.PLAYER_HEAD, "Basic Emerald Finder");
    public static final ItemKey EMERALD_FINDER_ADVANCED =
            ItemKey.of("emerald_finder_advanced", 4, Material.PLAYER_HEAD, "Advanced Emerald Finder");

    public static final ItemKey CARGO_HUB =
            ItemKey.of("cargo_hub", 3, Material.PLAYER_HEAD, "Cargo Hub");

    public static final ItemKey SMART_STORAGE =
            new ItemKey("smart_storage", 3, Material.BARREL, "Smart Storage", 241);

    public static final ItemKey RESOURCE_GENERATOR_MK1 =
            ItemKey.of("resource_generator_mk1", 2, Material.DISPENSER, "Resource Generator Mk I");
    public static final ItemKey RESOURCE_GENERATOR_MK2 =
            ItemKey.of("resource_generator_mk2", 3, Material.DROPPER, "Resource Generator Mk II");
    public static final ItemKey RESOURCE_GENERATOR_MK3 =
            ItemKey.of("resource_generator_mk3", 4, Material.CRAFTER, "Resource Generator Mk III");


    private static final String[][] GEAR_TIERS = {
            {"copper", "2"},
            {"titanium", "3"},
            {"iridium", "4"}
    };

    private static final String[] GEAR_PIECES = {
            "sword", "pickaxe", "axe", "shovel", "hoe",
            "helmet", "chestplate", "leggings", "boots"
    };

    /** Copper, titanium and iridium tools and armour. */
    public static final List<ItemKey> GEAR = gearCatalog();

    private static List<ItemKey> gearCatalog() {
        List<ItemKey> gear = new ArrayList<>();
        for (String[] tier : GEAR_TIERS) {
            String prefix = tier[0];
            int level = Integer.parseInt(tier[1]);
            for (String piece : GEAR_PIECES) {
                gear.add(ItemKey.of(prefix + "_" + piece, level,
                        gearMaterial(prefix, piece), gearName(prefix, piece)));
            }
        }
        return List.copyOf(gear);
    }

    private static Material gearMaterial(String prefix, String piece) {
        String metal = switch (prefix) {
            case "copper" -> "IRON";
            case "titanium" -> "DIAMOND";
            default -> "NETHERITE";
        };
        String kind = switch (piece) {
            case "sword" -> "SWORD";
            case "pickaxe" -> "PICKAXE";
            case "axe" -> "AXE";
            case "shovel" -> "SHOVEL";
            case "hoe" -> "HOE";
            case "helmet" -> "HELMET";
            case "chestplate" -> "CHESTPLATE";
            case "leggings" -> "LEGGINGS";
            default -> "BOOTS";
        };
        return Material.valueOf(metal + "_" + kind);
    }

    private static String gearName(String prefix, String piece) {
        return Character.toUpperCase(prefix.charAt(0)) + prefix.substring(1)
                + " " + Character.toUpperCase(piece.charAt(0)) + piece.substring(1);
    }

    /**
     * All registered item definitions, in progression order.
     *
     * <p>The 25 famous chemical elements are appended from {@link Element}, so the
     * periodic table and the item catalogue can never drift apart.</p>
     */
    public static final List<ItemKey> CATALOG = catalog();

    private static List<ItemKey> catalog() {
        List<ItemKey> items = new ArrayList<>(List.of(
                GUIDE_BOOK, WORKBENCH,
                COPPER_PLATE, GOLD_FOIL, COPPER_WIRE, SILICON_CHUNK, PLASTIC_PELLET,
                FIBERGLASS_SHEET, LITHIUM_CRYSTAL, ETCHANT, AIR_CANISTER,
                BLANK_PCB, COPPER_CLAD_BOARD, ETCHED_BOARD, BASIC_CIRCUIT_BOARD,
                ADVANCED_CIRCUIT_BOARD, MASTER_CIRCUIT_BOARD,
                RESISTOR, CAPACITOR, TRANSISTOR, IC_CHIP,
                CPU_MK1, CPU_MK2, CPU_MK3, GPU_MK1, GPU_MK2,
                RAM_4GB, RAM_16GB, RAM_64GB, SSD_256, SSD_1TB, SSD_4TB,
                MOTHERBOARD, SERVER_MOTHERBOARD, PSU_300W, PSU_750W,
                LCD_PANEL, OLED_PANEL, LI_CELL, BATTERY_PACK,
                COOLING_FAN, CHASSIS, COMPACT_CHASSIS, KEYBOARD, MOUSE,
                CAMERA_MODULE, MOTION_SENSOR, WIFI_MODULE, MOTOR, AI_CORE,
                MACHINE_UPGRADE, PORTABLE_BATTERY, ENERGY_MONITOR, PORTABLE_CHARGER,
                PLANNED_BLOCK, FLYING_CARPET,
                SCRAP, CRUSHER, ELECTRIC_FURNACE, FLUID_TANK, RESOURCE_SCANNER,
                MACHINE_CONTROLLER, SECURITY_CARD, INDUSTRIAL_BACKPACK,
                WASTE_RECYCLER,
                DNA_SAMPLE, MOB_GENERATOR,
                DIGITAL_COIN, CRYPTO_MINER, COIN_CONVERTER,
                SIGNAL_PANEL, SIGNAL_SENDER, SIGNAL_RECEIVER,
                ROBOT_DOCK, ROBOT_MODULE_FARMING, ROBOT_MODULE_WOODCUTTING,
                ROBOT_MODULE_MINING, ROBOT_MODULE_SORTING,
                AUTO_HARVESTER, WIRELESS_TRANSMITTER, WIRELESS_RECEIVER,
                MONITOR, TV, DESKTOP_PC, LAPTOP, SMARTPHONE, TABLET, SMARTWATCH,
                SERVER, ROUTER, CONSOLE,
                RESEARCH_TABLE, COMPRESSOR, SMELTER, WIRE_DRAWER, PCB_ETCHER,
                SOLDER_STATION, PRINTER_3D, ASSEMBLER, CHARGER, CHEMICAL_EXTRACTOR,
                HAND_CRANK, COAL_GENERATOR, SOLAR_MK1, SOLAR_MK2, SOLAR_MK3,
                WIND_TURBINE, CABLE_COPPER, CABLE_IRON, CABLE_GOLD, CABLE_DIAMOND,
                BATTERY_BANK, BATTERY_BANK_LARGE, REACTOR,
                PYTHON_SWORD, JAVA_BLADE, CSHARP_SABER, CPP_CLEAVER, ASSEMBLY_AXE,
                RUST_PICKAXE, JAVASCRIPT_SHOVEL, KOTLIN_HOE,
                CYBER_HELMET, CYBER_CHESTPLATE, CYBER_LEGGINGS, CYBER_BOOTS,
                SERVO_HELMET, SERVO_CHESTPLATE, SERVO_LEGGINGS, SERVO_BOOTS,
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
                RESOURCE_GENERATOR_MK1, RESOURCE_GENERATOR_MK2, RESOURCE_GENERATOR_MK3
        ));
        items.addAll(GEAR);
        items.addAll(Element.keys());
        return List.copyOf(items);
    }
}
