package com.circuitcore.energy;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineManager;
import com.circuitcore.machine.MachineType;
import com.circuitcore.util.LocationKey;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Finds and caches the connected cable networks of every world.
 *
 * <p>Place, break and chunk events call {@link #invalidate()}; the next tick rebuilds the
 * cache lazily. Rebuilding uses a breadth-first search capped at
 * {@value #MAX_CABLES_PER_NETWORK} cable blocks per component, as specified in the design
 * docs.</p>
 */
public final class EnergyNetworkManager {

    public static final int MAX_CABLES_PER_NETWORK = 4096;

    private final CircuitCore plugin;
    private final MachineManager machines;
    private boolean dirty = true;
    private List<EnergyNetwork> networks = List.of();

    public EnergyNetworkManager(@NotNull CircuitCore plugin, @NotNull MachineManager machines) {
        this.plugin = plugin;
        this.machines = machines;
    }

    /**
     * Marks the cached networks as stale.
     */
    public void invalidate() {
        dirty = true;
    }

    /**
     * @return an up-to-date snapshot of every network
     */
    public @NotNull List<EnergyNetwork> networks() {
        if (dirty) {
            rebuild();
        }
        return networks;
    }

    /**
     * @return number of connected cable networks
     */
    public int networkCount() {
        return networks().size();
    }

    /**
     * @return number of energy machines attached to any network
     */
    public int memberCount() {
        int total = 0;
        for (EnergyNetwork network : networks()) {
            total += network.members().size();
        }
        return total;
    }

    /**
     * Finds the network that contains the given cable or energy machine.
     */
    public @NotNull java.util.Optional<EnergyNetwork> networkAt(@NotNull LocationKey location) {
        for (EnergyNetwork network : networks()) {
            if (network.containsCable(location) || network.memberAt(location) != null) {
                return java.util.Optional.of(network);
            }
        }
        return java.util.Optional.empty();
    }

    /**
     * Runs one energy tick for every cached network.
     *
     * @param ticks ticks elapsed since the previous run
     */
    public void tickAll(int ticks) {
        if (dirty) {
            rebuild();
            if (plugin.configManager().debug()) {
                plugin.getLogger().info("Energy networks rebuilt: " + networks.size()
                        + " network(s), " + memberCount() + " member(s).");
            }
        }
        for (EnergyNetwork network : networks) {
            network.tick(ticks);
        }
    }

    private void rebuild() {
        dirty = false;
        List<EnergyNetwork> found = new ArrayList<>();
        Set<LocationKey> visitedCables = new HashSet<>();

        for (MachineInstance instance : machines.all()) {
            if (!CableTier.isCable(instance.typeId())) {
                continue;
            }
            LocationKey start = instance.location();
            if (visitedCables.contains(start) || !isLoaded(start)) {
                continue;
            }
            EnergyNetwork network = explore(start, visitedCables);
            if (network != null) {
                found.add(network);
            }
        }
        networks = List.copyOf(found);
    }

    private EnergyNetwork explore(LocationKey start, Set<LocationKey> visitedCables) {
        World world = Bukkit.getWorld(start.world());
        if (world == null) {
            return null;
        }

        Set<LocationKey> cables = new LinkedHashSet<>();
        Deque<LocationKey> queue = new ArrayDeque<>();
        queue.add(start);
        visitedCables.add(start);

        double throughput = Double.MAX_VALUE;
        while (!queue.isEmpty() && cables.size() < MAX_CABLES_PER_NETWORK) {
            LocationKey current = queue.poll();
            MachineInstance cableInstance = machines.at(current).orElse(null);
            if (cableInstance == null) {
                continue;
            }
            CableTier tier = CableTier.of(cableInstance.typeId()).orElse(null);
            if (tier == null) {
                continue;
            }

            cables.add(current);
            throughput = Math.min(throughput, tier.throughputPerTick());

            for (LocationKey neighbour : current.neighbours()) {
                if (!visitedCables.contains(neighbour)
                        && isLoaded(neighbour)
                        && machines.at(neighbour)
                        .map(machine -> CableTier.isCable(machine.typeId()))
                        .orElse(false)) {
                    visitedCables.add(neighbour);
                    queue.add(neighbour);
                }
            }
        }

        if (cables.isEmpty()) {
            return null;
        }
        if (cables.size() >= MAX_CABLES_PER_NETWORK && plugin.configManager().debug()) {
            plugin.getLogger().warning("Energy network at " + start.display()
                    + " hit the " + MAX_CABLES_PER_NETWORK + " cable limit.");
        }

        List<MachineEnergy> members = new ArrayList<>();
        Set<LocationKey> memberKeys = new HashSet<>();
        for (LocationKey cable : cables) {
            for (LocationKey neighbour : cable.neighbours()) {
                if (!memberKeys.add(neighbour) || !isLoaded(neighbour)) {
                    continue;
                }
                MachineInstance machine = machines.at(neighbour).orElse(null);
                if (machine == null || CableTier.isCable(machine.typeId())) {
                    continue;
                }
                MachineType type = machines.type(machine.typeId()).orElse(null);
                if (type == null || !type.storesEnergy()) {
                    continue;
                }
                members.add(new MachineEnergy(machine, type));
            }
        }

        return new EnergyNetwork(start.world(), new ArrayList<>(cables), members,
                throughput == Double.MAX_VALUE ? 0.0 : throughput,
                plugin.configManager().generatorMultiplier());
    }

    private boolean isLoaded(LocationKey key) {
        World world = Bukkit.getWorld(key.world());
        return world != null && world.isChunkLoaded(key.chunkX(), key.chunkZ());
    }
}
