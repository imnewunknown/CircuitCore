package com.circuitcore.energy;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.util.LocationKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Moves CE between separate cable networks through Wireless Transmitter/Receiver pairs.
 *
 * <p>The transmitter drains its own network and the nearest receiver inside the configured
 * radius feeds its network. A configurable loss is removed on the way, so wireless links are
 * convenient but never better than a cable.</p>
 */
public final class WirelessService {

    public static final String TRANSMITTER = "wireless_transmitter";
    public static final String RECEIVER = "wireless_receiver";

    private final CircuitCore plugin;

    public WirelessService(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    /**
     * Runs one wireless transfer cycle. Called once per energy tick.
     */
    public void tick(int ticks) {
        List<MachineInstance> transmitters = new ArrayList<>();
        List<MachineInstance> receivers = new ArrayList<>();
        for (MachineInstance instance : plugin.machineManager().all()) {
            if (TRANSMITTER.equals(instance.typeId())) {
                transmitters.add(instance);
            } else if (RECEIVER.equals(instance.typeId())) {
                receivers.add(instance);
            }
        }
        if (transmitters.isEmpty() || receivers.isEmpty()) {
            return;
        }

        double range = plugin.configManager().wirelessRange();
        double loss = plugin.configManager().wirelessLoss();
        double rate = plugin.configManager().wirelessRate();

        for (MachineInstance transmitter : transmitters) {
            EnergyNetwork source = plugin.energyManager()
                    .networkAt(transmitter.location()).orElse(null);
            if (source == null) {
                continue;
            }
            MachineInstance receiver = nearest(transmitter, receivers, range);
            if (receiver == null) {
                continue;
            }
            EnergyNetwork target = plugin.energyManager()
                    .networkAt(receiver.location()).orElse(null);
            if (target == null || target == source) {
                continue;
            }

            double free = Math.max(0.0, target.totalCapacity() - target.totalStored());
            double wanted = Math.min(
                    WirelessLink.delivered(source.totalStored(), loss), free);
            if (wanted <= 0.0) {
                continue;
            }

            double extracted = Math.min(
                    WirelessLink.extracted(source.totalStored(), rate, ticks),
                    wanted / Math.max(0.0001, 1.0 - Math.min(0.99, loss)));
            double taken = source.drain(extracted);
            double leftover = target.accept(WirelessLink.delivered(taken, loss));
            double wasted = WirelessLink.delivered(taken, loss) - leftover;
            if (wasted > 0.0) {
                source.accept(wasted);
            }
        }
    }

    private static @Nullable MachineInstance nearest(@NotNull MachineInstance transmitter,
                                                     @NotNull List<MachineInstance> receivers,
                                                     double range) {
        LocationKey from = transmitter.location();
        MachineInstance best = null;
        double bestDistance = Double.MAX_VALUE;
        for (MachineInstance receiver : receivers) {
            LocationKey to = receiver.location();
            if (!WirelessLink.inRange(from.world(), from.x(), from.y(), from.z(),
                    to.world(), to.x(), to.y(), to.z(), range)) {
                continue;
            }
            double dx = from.x() - to.x();
            double dy = from.y() - to.y();
            double dz = from.z() - to.z();
            double distance = dx * dx + dy * dy + dz * dz;
            if (distance < bestDistance) {
                bestDistance = distance;
                best = receiver;
            }
        }
        return best;
    }
}
