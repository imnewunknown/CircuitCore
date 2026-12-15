package com.circuitcore.core;

import com.circuitcore.CircuitCore;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Typed access to {@code config.yml} settings.
 *
 * <p>Values are re-read on {@link #reload()} so {@code /cc reload} takes effect without a
 * server restart.</p>
 */
public final class ConfigManager {

    private static final int DEFAULT_TICK_PERIOD = 10;
    private static final int DEFAULT_SAVE_INTERVAL_MINUTES = 5;
    private static final double DEFAULT_GENERATOR_MULTIPLIER = 1.0;
    private static final double DEFAULT_CONSUMPTION_MULTIPLIER = 1.0;
    private static final int DEFAULT_HOLOGRAM_INTERVAL = 20;
    private static final double DEFAULT_HOLOGRAM_HEIGHT = 1.35;
    private static final double DEFAULT_HOLOGRAM_SCALE = 0.5;
    private static final double DEFAULT_HOLOGRAM_VIEW_RANGE = 16.0;
    private static final int DEFAULT_GUIDE_RESEARCH_MIN_TIER = 3;
    private static final double DEFAULT_PORTABLE_BATTERY_CAPACITY = 10_000.0;
    private static final double DEFAULT_PORTABLE_BATTERY_RATE = 500.0;
    private static final double DEFAULT_PORTABLE_CHARGER_RATE = 2_000.0;
    private static final double DEFAULT_WIRELESS_RANGE = 32.0;
    private static final double DEFAULT_WIRELESS_LOSS = 0.2;
    private static final double DEFAULT_WIRELESS_RATE = 256.0;
    private static final int DEFAULT_HARVESTER_RADIUS = 4;
    private static final int DEFAULT_HARVESTER_INTERVAL = 100;
    private static final int DEFAULT_HARVESTER_BLOCKS = 8;
    private static final double DEFAULT_HARVESTER_COST = 20.0;
    private static final int DEFAULT_ROBOT_RADIUS = 3;
    private static final int DEFAULT_ROBOT_INTERVAL = 100;
    private static final int DEFAULT_ROBOT_BLOCKS = 4;
    private static final double DEFAULT_ROBOT_COST = 30.0;
    private static final double DEFAULT_SIGNAL_RANGE = 64.0;
    private static final int DEFAULT_SIGNAL_INTERVAL = 20;
    private static final double DEFAULT_SIGNAL_COST = 5.0;
    private static final int DEFAULT_CRYPTO_MINER_INTERVAL = 600;
    private static final double DEFAULT_CRYPTO_MINER_COST = 1000.0;
    private static final int DEFAULT_CRYPTO_COINS = 1;
    private static final int DEFAULT_CRYPTO_CONVERTER_INTERVAL = 100;
    private static final double DEFAULT_CRYPTO_CONVERTER_COST = 200.0;
    private static final List<String> DEFAULT_CRYPTO_BUNDLES = List.of(
            "minecraft:iron_ingot:4",
            "minecraft:redstone:8",
            "minecraft:gold_ingot:2");
    private static final double DEFAULT_DNA_DROP_CHANCE = 0.02;
    private static final int DEFAULT_DNA_MAX_USES = 10;
    private static final int DEFAULT_MOB_GENERATOR_INTERVAL = 200;
    private static final double DEFAULT_MOB_GENERATOR_COST = 500.0;
    private static final int DEFAULT_CARPET_FUEL_TICKS = 200;
    private static final double DEFAULT_CRUSHER_ENERGY = 40.0;
    private static final int DEFAULT_CRUSHER_TICKS = 80;
    private static final double DEFAULT_FURNACE_ENERGY = 25.0;
    private static final int DEFAULT_FURNACE_TICKS = 40;
    private static final int DEFAULT_SCANNER_RADIUS = 12;
    private static final double DEFAULT_SCANNER_COST = 100.0;
    private static final int DEFAULT_TANK_CAPACITY_MB = 16000;
    private static final int DEFAULT_CONTROLLER_RADIUS = 10;

    private final CircuitCore plugin;
    private int tickPeriod = DEFAULT_TICK_PERIOD;
    private int saveIntervalMinutes = DEFAULT_SAVE_INTERVAL_MINUTES;
    private boolean debug;
    private boolean guideSounds = true;
    private int guideResearchMinTier = DEFAULT_GUIDE_RESEARCH_MIN_TIER;
    private double generatorMultiplier = DEFAULT_GENERATOR_MULTIPLIER;
    private double consumptionMultiplier = DEFAULT_CONSUMPTION_MULTIPLIER;
    private boolean hologramsEnabled = true;
    private int hologramIntervalTicks = DEFAULT_HOLOGRAM_INTERVAL;
    private double hologramHeight = DEFAULT_HOLOGRAM_HEIGHT;
    private double hologramScale = DEFAULT_HOLOGRAM_SCALE;
    private double hologramViewRange = DEFAULT_HOLOGRAM_VIEW_RANGE;
    private double portableBatteryCapacity = DEFAULT_PORTABLE_BATTERY_CAPACITY;
    private double portableBatteryRate = DEFAULT_PORTABLE_BATTERY_RATE;
    private double portableChargerRate = DEFAULT_PORTABLE_CHARGER_RATE;
    private double wirelessRange = DEFAULT_WIRELESS_RANGE;
    private double wirelessLoss = DEFAULT_WIRELESS_LOSS;
    private double wirelessRate = DEFAULT_WIRELESS_RATE;
    private int harvesterRadius = DEFAULT_HARVESTER_RADIUS;
    private int harvesterIntervalTicks = DEFAULT_HARVESTER_INTERVAL;
    private int harvesterBlocksPerCycle = DEFAULT_HARVESTER_BLOCKS;
    private double harvesterCost = DEFAULT_HARVESTER_COST;
    private int robotRadius = DEFAULT_ROBOT_RADIUS;
    private int robotIntervalTicks = DEFAULT_ROBOT_INTERVAL;
    private int robotBlocksPerCycle = DEFAULT_ROBOT_BLOCKS;
    private double robotCost = DEFAULT_ROBOT_COST;
    private double signalRange = DEFAULT_SIGNAL_RANGE;
    private int signalIntervalTicks = DEFAULT_SIGNAL_INTERVAL;
    private double signalCost = DEFAULT_SIGNAL_COST;
    private boolean cryptoEnabled = true;
    private int cryptoMinerIntervalTicks = DEFAULT_CRYPTO_MINER_INTERVAL;
    private double cryptoMinerCost = DEFAULT_CRYPTO_MINER_COST;
    private int cryptoCoinsPerCycle = DEFAULT_CRYPTO_COINS;
    private int cryptoConverterIntervalTicks = DEFAULT_CRYPTO_CONVERTER_INTERVAL;
    private double cryptoConverterCost = DEFAULT_CRYPTO_CONVERTER_COST;
    private List<com.circuitcore.crypto.CryptoBundle> cryptoBundles = List.of();
    private double dnaDropChance = DEFAULT_DNA_DROP_CHANCE;
    private int dnaMaxUses = DEFAULT_DNA_MAX_USES;
    private boolean mobGeneratorAllowBosses;
    private int mobGeneratorIntervalTicks = DEFAULT_MOB_GENERATOR_INTERVAL;
    private double mobGeneratorCost = DEFAULT_MOB_GENERATOR_COST;
    private boolean flyingCarpetEnabled = true;
    private int flyingCarpetFuelTicks = DEFAULT_CARPET_FUEL_TICKS;
    private java.util.Set<String> flyingCarpetDisabledWorlds = java.util.Set.of();
    private double crusherEnergy = DEFAULT_CRUSHER_ENERGY;
    private int crusherTicks = DEFAULT_CRUSHER_TICKS;
    private double furnaceEnergy = DEFAULT_FURNACE_ENERGY;
    private int furnaceTicks = DEFAULT_FURNACE_TICKS;
    private int scannerRadius = DEFAULT_SCANNER_RADIUS;
    private double scannerCost = DEFAULT_SCANNER_COST;
    private int tankCapacityMb = DEFAULT_TANK_CAPACITY_MB;
    private int controllerRadius = DEFAULT_CONTROLLER_RADIUS;

    public ConfigManager(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
        reload();
    }

    /**
     * Re-reads {@code config.yml} from disk.
     */
    public void reload() {
        plugin.reloadConfig();
        tickPeriod = Math.max(1, plugin.getConfig().getInt(
                "settings.tick-period", DEFAULT_TICK_PERIOD));
        saveIntervalMinutes = Math.max(0, plugin.getConfig().getInt(
                "settings.save-interval-minutes", DEFAULT_SAVE_INTERVAL_MINUTES));
        debug = plugin.getConfig().getBoolean("settings.debug", false);
        guideSounds = plugin.getConfig().getBoolean("settings.guide.sounds", true);
        guideResearchMinTier = Math.max(0, plugin.getConfig().getInt(
                "settings.guide.research-min-tier", DEFAULT_GUIDE_RESEARCH_MIN_TIER));
        generatorMultiplier = clamp(plugin.getConfig().getDouble(
                "settings.energy.generator-multiplier", DEFAULT_GENERATOR_MULTIPLIER), 0.05, 10.0);
        consumptionMultiplier = clamp(plugin.getConfig().getDouble(
                "settings.energy.consumption-multiplier", DEFAULT_CONSUMPTION_MULTIPLIER),
                0.05, 10.0);
        hologramsEnabled = plugin.getConfig().getBoolean("settings.holograms.enabled", true);
        hologramIntervalTicks = Math.max(1, plugin.getConfig().getInt(
                "settings.holograms.interval-ticks", DEFAULT_HOLOGRAM_INTERVAL));
        hologramHeight = clamp(plugin.getConfig().getDouble(
                "settings.holograms.height", DEFAULT_HOLOGRAM_HEIGHT), 0.5, 4.0);
        hologramScale = clamp(plugin.getConfig().getDouble(
                "settings.holograms.scale", DEFAULT_HOLOGRAM_SCALE), 0.2, 1.5);
        hologramViewRange = clamp(plugin.getConfig().getDouble(
                "settings.holograms.view-range", DEFAULT_HOLOGRAM_VIEW_RANGE), 1.0, 64.0);
        portableBatteryCapacity = clamp(plugin.getConfig().getDouble(
                "settings.energy.portable-battery-capacity",
                DEFAULT_PORTABLE_BATTERY_CAPACITY), 100.0, 1_000_000.0);
        portableBatteryRate = clamp(plugin.getConfig().getDouble(
                "settings.energy.portable-battery-rate", DEFAULT_PORTABLE_BATTERY_RATE),
                1.0, 100_000.0);
        portableChargerRate = clamp(plugin.getConfig().getDouble(
                "settings.energy.portable-charger-rate", DEFAULT_PORTABLE_CHARGER_RATE),
                1.0, 100_000.0);
        wirelessRange = clamp(plugin.getConfig().getDouble(
                "settings.energy.wireless-range", DEFAULT_WIRELESS_RANGE), 1.0, 256.0);
        wirelessLoss = clamp(plugin.getConfig().getDouble(
                "settings.energy.wireless-loss", DEFAULT_WIRELESS_LOSS), 0.0, 0.9);
        wirelessRate = clamp(plugin.getConfig().getDouble(
                "settings.energy.wireless-rate", DEFAULT_WIRELESS_RATE), 1.0, 100_000.0);
        harvesterRadius = Math.max(1, Math.min(8, plugin.getConfig().getInt(
                "settings.farming.harvester-radius", DEFAULT_HARVESTER_RADIUS)));
        harvesterIntervalTicks = Math.max(10, Math.min(1200, plugin.getConfig().getInt(
                "settings.farming.harvester-interval-ticks", DEFAULT_HARVESTER_INTERVAL)));
        harvesterBlocksPerCycle = Math.max(1, Math.min(64, plugin.getConfig().getInt(
                "settings.farming.harvester-blocks-per-cycle", DEFAULT_HARVESTER_BLOCKS)));
        harvesterCost = clamp(plugin.getConfig().getDouble(
                "settings.farming.harvester-cost", DEFAULT_HARVESTER_COST), 0.0, 10_000.0);
        robotRadius = Math.max(1, Math.min(8, plugin.getConfig().getInt(
                "settings.robotics.robot-radius", DEFAULT_ROBOT_RADIUS)));
        robotIntervalTicks = Math.max(10, Math.min(1200, plugin.getConfig().getInt(
                "settings.robotics.robot-interval-ticks", DEFAULT_ROBOT_INTERVAL)));
        robotBlocksPerCycle = Math.max(1, Math.min(64, plugin.getConfig().getInt(
                "settings.robotics.robot-blocks-per-cycle", DEFAULT_ROBOT_BLOCKS)));
        robotCost = clamp(plugin.getConfig().getDouble(
                "settings.robotics.robot-cost", DEFAULT_ROBOT_COST), 0.0, 10_000.0);
        signalRange = clamp(plugin.getConfig().getDouble(
                "settings.signals.range", DEFAULT_SIGNAL_RANGE), 1.0, 512.0);
        signalIntervalTicks = Math.max(5, Math.min(1200, plugin.getConfig().getInt(
                "settings.signals.interval-ticks", DEFAULT_SIGNAL_INTERVAL)));
        signalCost = clamp(plugin.getConfig().getDouble(
                "settings.signals.cost", DEFAULT_SIGNAL_COST), 0.0, 10_000.0);
        cryptoEnabled = plugin.getConfig().getBoolean("settings.crypto.enabled", true);
        cryptoMinerIntervalTicks = Math.max(20, Math.min(72_000, plugin.getConfig().getInt(
                "settings.crypto.miner-interval-ticks", DEFAULT_CRYPTO_MINER_INTERVAL)));
        cryptoMinerCost = clamp(plugin.getConfig().getDouble(
                "settings.crypto.miner-cost", DEFAULT_CRYPTO_MINER_COST), 0.0, 1_000_000.0);
        cryptoCoinsPerCycle = Math.max(1, Math.min(64, plugin.getConfig().getInt(
                "settings.crypto.coins-per-cycle", DEFAULT_CRYPTO_COINS)));
        cryptoConverterIntervalTicks = Math.max(20, Math.min(72_000, plugin.getConfig().getInt(
                "settings.crypto.converter-interval-ticks",
                DEFAULT_CRYPTO_CONVERTER_INTERVAL)));
        cryptoConverterCost = clamp(plugin.getConfig().getDouble(
                "settings.crypto.converter-cost", DEFAULT_CRYPTO_CONVERTER_COST),
                0.0, 1_000_000.0);
        List<String> bundleNames = plugin.getConfig().getStringList("settings.crypto.bundles");
        if (bundleNames.isEmpty()) {
            bundleNames = DEFAULT_CRYPTO_BUNDLES;
        }
        cryptoBundles = bundleNames.stream()
                .map(com.circuitcore.crypto.CryptoBundle::parse)
                .filter(java.util.Objects::nonNull)
                .toList();
        dnaDropChance = clamp(plugin.getConfig().getDouble(
                "settings.dna.drop-chance", DEFAULT_DNA_DROP_CHANCE), 0.0, 1.0);
        dnaMaxUses = Math.max(1, Math.min(100, plugin.getConfig().getInt(
                "settings.dna.max-uses", DEFAULT_DNA_MAX_USES)));
        mobGeneratorAllowBosses = plugin.getConfig().getBoolean(
                "settings.dna.allow-bosses", false);
        mobGeneratorIntervalTicks = Math.max(20, Math.min(72_000, plugin.getConfig().getInt(
                "settings.mob-generator.interval-ticks", DEFAULT_MOB_GENERATOR_INTERVAL)));
        mobGeneratorCost = clamp(plugin.getConfig().getDouble(
                "settings.mob-generator.cost", DEFAULT_MOB_GENERATOR_COST),
                0.0, 1_000_000.0);
        flyingCarpetEnabled = plugin.getConfig().getBoolean(
                "settings.cosmetics.flying-carpet.enabled", true);
        flyingCarpetFuelTicks = Math.max(20, Math.min(72_000, plugin.getConfig().getInt(
                "settings.cosmetics.flying-carpet.fuel-interval-ticks",
                DEFAULT_CARPET_FUEL_TICKS)));
        flyingCarpetDisabledWorlds = java.util.Set.copyOf(plugin.getConfig()
                .getStringList("settings.cosmetics.flying-carpet.disabled-worlds"));
        crusherEnergy = clamp(plugin.getConfig().getDouble(
                "settings.supporting.crusher.energy", DEFAULT_CRUSHER_ENERGY), 0.0, 100_000.0);
        crusherTicks = Math.max(1, Math.min(2400, plugin.getConfig().getInt(
                "settings.supporting.crusher.ticks", DEFAULT_CRUSHER_TICKS)));
        furnaceEnergy = clamp(plugin.getConfig().getDouble(
                "settings.supporting.electric-furnace.energy", DEFAULT_FURNACE_ENERGY),
                0.0, 100_000.0);
        furnaceTicks = Math.max(1, Math.min(2400, plugin.getConfig().getInt(
                "settings.supporting.electric-furnace.ticks", DEFAULT_FURNACE_TICKS)));
        scannerRadius = Math.max(1, Math.min(32, plugin.getConfig().getInt(
                "settings.supporting.scanner.radius", DEFAULT_SCANNER_RADIUS)));
        scannerCost = clamp(plugin.getConfig().getDouble(
                "settings.supporting.scanner.cost", DEFAULT_SCANNER_COST), 0.0, 100_000.0);
        tankCapacityMb = Math.max(1000, Math.min(1_000_000, plugin.getConfig().getInt(
                "settings.supporting.fluid-tank.capacity-mb", DEFAULT_TANK_CAPACITY_MB)));
        controllerRadius = Math.max(1, Math.min(32, plugin.getConfig().getInt(
                "settings.supporting.controller.radius", DEFAULT_CONTROLLER_RADIUS)));
    }

    /**
     * @return ticks between energy/machine updates ({@code 10} = twice per second)
     */
    public int tickPeriod() {
        return tickPeriod;
    }

    /**
     * @return minutes between automatic saves, {@code 0} to disable
     */
    public int saveIntervalMinutes() {
        return saveIntervalMinutes;
    }

    /**
     * @return {@code true} when extra debug output is enabled
     */
    public boolean debug() {
        return debug;
    }

    /**
     * @return {@code true} when the guide plays navigation sounds
     */
    public boolean guideSounds() {
        return guideSounds;
    }

    /**
     * @return lowest item/machine tier that must be researched before the guide shows it
     */
    public int guideResearchMinTier() {
        return guideResearchMinTier;
    }

    /**
     * @return multiplier applied to every generator's CE output ({@code 1.0} = base)
     */
    public double generatorMultiplier() {
        return generatorMultiplier;
    }

    /**
     * @return multiplier applied to recipe energy costs and device draw ({@code 1.0} = base)
     */
    public double consumptionMultiplier() {
        return consumptionMultiplier;
    }

    /**
     * @return {@code true} when floating machine labels are visible
     */
    public boolean hologramsEnabled() {
        return hologramsEnabled;
    }

    /**
     * @return ticks between hologram refreshes
     */
    public int hologramIntervalTicks() {
        return hologramIntervalTicks;
    }

    /**
     * @return height of the floating label above the machine block
     */
    public double hologramHeight() {
        return hologramHeight;
    }

    /**
     * @return text scale of the floating label ({@code 1.0} = vanilla size)
     */
    public double hologramScale() {
        return hologramScale;
    }

    /**
     * @return maximum distance at which floating labels are visible
     */
    public double hologramViewRange() {
        return hologramViewRange;
    }

    /**
     * @return maximum CE one Portable Battery can hold
     */
    public double portableBatteryCapacity() {
        return portableBatteryCapacity;
    }

    /**
     * @return CE moved per Portable Battery click
     */
    public double portableBatteryRate() {
        return portableBatteryRate;
    }

    /**
     * @return CE the Portable Charger moves into batteries per click
     */
    public double portableChargerRate() {
        return portableChargerRate;
    }

    /**
     * @return maximum distance between a wireless transmitter and receiver
     */
    public double wirelessRange() {
        return wirelessRange;
    }

    /**
     * @return fraction of CE lost on every wireless hop ({@code 0.2} = 20%)
     */
    public double wirelessLoss() {
        return wirelessLoss;
    }

    /**
     * @return CE a wireless link can move per game tick
     */
    public double wirelessRate() {
        return wirelessRate;
    }

    /**
     * @return horizontal radius the Auto Harvester scans
     */
    public int harvesterRadius() {
        return harvesterRadius;
    }

    /**
     * @return ticks between harvest cycles
     */
    public int harvesterIntervalTicks() {
        return harvesterIntervalTicks;
    }

    /**
     * @return maximum crops harvested per cycle
     */
    public int harvesterBlocksPerCycle() {
        return harvesterBlocksPerCycle;
    }

    /**
     * @return CE cost of one harvested block
     */
    public double harvesterCost() {
        return harvesterCost;
    }

    /**
     * @return base work radius of a Utility Robot dock (upgrades add one block each)
     */
    public int robotRadius() {
        return robotRadius;
    }

    /**
     * @return ticks between robot work cycles
     */
    public int robotIntervalTicks() {
        return robotIntervalTicks;
    }

    /**
     * @return maximum blocks or stacks handled per robot cycle
     */
    public int robotBlocksPerCycle() {
        return robotBlocksPerCycle;
    }

    /**
     * @return CE cost per robot action
     */
    public double robotCost() {
        return robotCost;
    }

    /**
     * @return maximum distance between a signal sender and receiver
     */
    public double signalRange() {
        return signalRange;
    }

    /**
     * @return ticks between signal stack transfers
     */
    public int signalIntervalTicks() {
        return signalIntervalTicks;
    }

    /**
     * @return CE cost of one signal stack
     */
    public double signalCost() {
        return signalCost;
    }

    /**
     * @return {@code false} disables Crypto Miner and Converter entirely
     */
    public boolean cryptoEnabled() {
        return cryptoEnabled;
    }

    /**
     * @return ticks per Crypto Miner cycle
     */
    public int cryptoMinerIntervalTicks() {
        return cryptoMinerIntervalTicks;
    }

    /**
     * @return CE cost of one mining cycle
     */
    public double cryptoMinerCost() {
        return cryptoMinerCost;
    }

    /**
     * @return coins produced per mining cycle
     */
    public int cryptoCoinsPerCycle() {
        return cryptoCoinsPerCycle;
    }

    /**
     * @return ticks per Converter cycle
     */
    public int cryptoConverterIntervalTicks() {
        return cryptoConverterIntervalTicks;
    }

    /**
     * @return CE cost of one conversion
     */
    public double cryptoConverterCost() {
        return cryptoConverterCost;
    }

    /**
     * @return parsed Converter payouts, never {@code null}
     */
    public @NotNull List<com.circuitcore.crypto.CryptoBundle> cryptoBundles() {
        return cryptoBundles;
    }

    /**
     * @return chance a player kill leaves a DNA sample
     */
    public double dnaDropChance() {
        return dnaDropChance;
    }

    /**
     * @return spawns encoded in one DNA sample
     */
    public int dnaMaxUses() {
        return dnaMaxUses;
    }

    /**
     * @return {@code true} when bosses may be encoded and spawned
     */
    public boolean mobGeneratorAllowBosses() {
        return mobGeneratorAllowBosses;
    }

    /**
     * @return ticks per Mob Generator cycle
     */
    public int mobGeneratorIntervalTicks() {
        return mobGeneratorIntervalTicks;
    }

    /**
     * @return CE cost of one spawn
     */
    public double mobGeneratorCost() {
        return mobGeneratorCost;
    }

    /**
     * @return {@code false} disables Flying Carpet flight entirely
     */
    public boolean flyingCarpetEnabled() {
        return flyingCarpetEnabled;
    }

    /**
     * @return ticks between wool burns
     */
    public int flyingCarpetFuelTicks() {
        return flyingCarpetFuelTicks;
    }

    /**
     * @return worlds where the carpet grants no flight
     */
    public @NotNull java.util.Set<String> flyingCarpetDisabledWorlds() {
        return flyingCarpetDisabledWorlds;
    }

    /**
     * @return CE cost of crushing one item
     */
    public double crusherEnergy() {
        return crusherEnergy;
    }

    /**
     * @return ticks needed to crush one item
     */
    public int crusherTicks() {
        return crusherTicks;
    }

    /**
     * @return CE cost of smelting one item in the Electric Furnace
     */
    public double furnaceEnergy() {
        return furnaceEnergy;
    }

    /**
     * @return ticks needed to smelt one item in the Electric Furnace
     */
    public int furnaceTicks() {
        return furnaceTicks;
    }

    /**
     * @return cube radius scanned by the Resource Scanner
     */
    public int scannerRadius() {
        return scannerRadius;
    }

    /**
     * @return CE cost of one scan
     */
    public double scannerCost() {
        return scannerCost;
    }

    /**
     * @return Fluid Tank capacity in millibuckets (1000 per bucket)
     */
    public int tankCapacityMb() {
        return tankCapacityMb;
    }

    /**
     * @return block radius controlled by one Machine Controller
     */
    public int controllerRadius() {
        return controllerRadius;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
