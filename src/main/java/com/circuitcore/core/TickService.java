package com.circuitcore.core;

import com.circuitcore.CircuitCore;
import com.circuitcore.energy.EnergyNetworkManager;
import com.circuitcore.machine.MachineManager;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

/**
 * Global machine/energy tick loop.
 *
 * <p>One task runs every {@code settings.tick-period} ticks (10 by default, i.e. twice per
 * second) and ticks every loaded machine. Keeping a single global task avoids one scheduler
 * entry per machine and matches the design docs.</p>
 */
public final class TickService {

    private final CircuitCore plugin;
    private final MachineManager machines;
    private final EnergyNetworkManager energy;
    private final ConfigManager config;
    private BukkitTask task;

    public TickService(@NotNull CircuitCore plugin, @NotNull MachineManager machines,
                       @NotNull EnergyNetworkManager energy, @NotNull ConfigManager config) {
        this.plugin = plugin;
        this.machines = machines;
        this.energy = energy;
        this.config = config;
    }

    /**
     * Starts the loop with the configured period.
     */
    public void start() {
        restart(config.tickPeriod());
    }

    /**
     * Restarts the loop, e.g. after {@code /cc reload} changed the period.
     *
     * @param period ticks between runs, at least {@code 1}
     */
    public void restart(int period) {
        stop();
        long ticks = Math.max(1, period);
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, ticks, ticks);
        if (config.debug()) {
            plugin.getLogger().info("Machine tick loop started (every " + ticks + " ticks).");
        }
    }

    /**
     * Cancels the loop.
     */
    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private void tick() {
        machines.tickAll();
        energy.tickAll(config.tickPeriod());
        plugin.wirelessService().tick(config.tickPeriod());
        plugin.cargoService().tick();
        plugin.deviceService().tick(config.tickPeriod());
        plugin.holograms().tick(config.tickPeriod());
        plugin.flyingCarpet().tick(config.tickPeriod());
        com.circuitcore.gui.MachineGui.refreshOpen(plugin);
        com.circuitcore.gui.DeviceGui.refreshOpen(plugin);
    }
}
