package com.circuitcore.core;

import com.circuitcore.CircuitCore;
import org.jetbrains.annotations.NotNull;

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

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
