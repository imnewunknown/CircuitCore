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

    private final CircuitCore plugin;
    private int tickPeriod = DEFAULT_TICK_PERIOD;
    private int saveIntervalMinutes = DEFAULT_SAVE_INTERVAL_MINUTES;
    private boolean debug;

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
}
