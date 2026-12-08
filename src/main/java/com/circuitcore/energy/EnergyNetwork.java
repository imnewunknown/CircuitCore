package com.circuitcore.energy;

import com.circuitcore.util.LocationKey;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
/**
 * One connected component of cables plus every energy machine touching it.
 *
 * <p>Energy flows in three steps each tick:</p>
 * <ol>
 *     <li>generators fill their own buffer ({@link GeneratorLogic});</li>
 *     <li>the network drains generator buffers, limited by the weakest cable's throughput;</li>
 *     <li>the drained energy fills battery banks first, then other machine buffers.</li>
 * </ol>
 */
public final class EnergyNetwork {

    private final String world;
    private final List<LocationKey> cables;
    private final List<MachineEnergy> members;
    private final double throughputPerTick;

    public EnergyNetwork(@NotNull String world, @NotNull List<LocationKey> cables,
                         @NotNull List<MachineEnergy> members, double throughputPerTick) {
        this.world = world;
        this.cables = List.copyOf(cables);
        this.members = List.copyOf(members);
        this.throughputPerTick = Math.max(0.0, throughputPerTick);
    }

    /**
     * @return world name this network lives in
     */
    public @NotNull String world() {
        return world;
    }

    /**
     * @return every cable block of the component
     */
    public @NotNull List<LocationKey> cables() {
        return cables;
    }

    /**
     * @return every energy machine attached to the component
     */
    public @NotNull List<MachineEnergy> members() {
        return members;
    }

    /**
     * @return throughput of the weakest cable, in CE per game tick
     */
    public double throughputPerTick() {
        return throughputPerTick;
    }

    /**
     * @return maximum CE movable during a run of {@code ticks} game ticks
     */
    public double throughputPerRun(int ticks) {
        return throughputPerTick * Math.max(1, ticks);
    }

    /**
     * Runs one energy tick.
     *
     * @param ticks ticks elapsed since the previous run
     */
    public void tick(int ticks) {
        if (members.isEmpty()) {
            return;
        }

        for (MachineEnergy member : members) {
            GeneratorLogic.produce(member.instance(), member.type(),
                    member.instance().location(), ticks);
        }

        moveToSinks(ticks);
    }

    /**
     * Extracts up to {@code ce} from the network, batteries first.
     *
     * <p>This is the hook used by consumer machines (M4) and device charging.</p>
     *
     * @return the amount actually extracted
     */
    public double drain(double ce) {
        double remaining = Math.max(0.0, ce);
        if (remaining <= 0.0) {
            return 0.0;
        }

        double taken = 0.0;
        for (MachineEnergy member : orderedSinks()) {
            taken += member.extract(remaining - taken, false);
            if (taken >= remaining) {
                return taken;
            }
        }
        for (MachineEnergy member : members) {
            taken += member.extract(remaining - taken, false);
            if (taken >= remaining) {
                return taken;
            }
        }
        return taken;
    }

    private void moveToSinks(int ticks) {
        double budget = throughputPerRun(ticks);
        if (budget <= 0.0) {
            return;
        }

        List<MachineEnergy> sources = new ArrayList<>();
        List<MachineEnergy> sinks = new ArrayList<>();
        for (MachineEnergy member : members) {
            if (GeneratorLogic.isGenerator(member.type())) {
                sources.add(member);
            } else {
                sinks.add(member);
            }
        }
        if (sources.isEmpty() || sinks.isEmpty()) {
            return;
        }

        // Batteries are filled before other machine buffers, as the design requires.
        sinks.sort((left, right) -> Boolean.compare(
                GeneratorLogic.isBattery(right.type()), GeneratorLogic.isBattery(left.type())));

        double available = 0.0;
        for (MachineEnergy source : sources) {
            available += source.stored();
        }
        double capacity = 0.0;
        for (MachineEnergy sink : sinks) {
            capacity += sink.free();
        }

        double move = Math.min(budget, Math.min(available, capacity));
        if (move <= 0.0) {
            return;
        }

        double taken = 0.0;
        for (MachineEnergy source : sources) {
            taken += source.extract(move - taken, false);
            if (taken >= move) {
                break;
            }
        }

        double left = taken;
        for (MachineEnergy sink : sinks) {
            if (left <= 0.0) {
                break;
            }
            left -= sink.insert(left, false);
        }

        // If a sink rejected energy (race with another network), keep it in the sources.
        for (MachineEnergy source : sources) {
            if (left <= 0.0) {
                break;
            }
            left -= source.insert(left, false);
        }
    }

    private List<MachineEnergy> orderedSinks() {
        List<MachineEnergy> ordered = new ArrayList<>();
        for (MachineEnergy member : members) {
            if (GeneratorLogic.isBattery(member.type())) {
                ordered.add(member);
            }
        }
        for (MachineEnergy member : members) {
            if (!GeneratorLogic.isGenerator(member.type())
                    && !GeneratorLogic.isBattery(member.type())) {
                ordered.add(member);
            }
        }
        return ordered;
    }

    /**
     * @return total energy currently stored across every member
     */
    public double totalStored() {
        double total = 0.0;
        for (MachineEnergy member : members) {
            total += member.stored();
        }
        return total;
    }

    /**
     * @return total buffer capacity across every member
     */
    public double totalCapacity() {
        double total = 0.0;
        for (MachineEnergy member : members) {
            total += member.capacity();
        }
        return total;
    }

    /**
     * @return a type-id summary such as {@code hand_crank, cable_copper, battery_bank}
     */
    public @NotNull String summary() {
        List<String> ids = new ArrayList<>();
        for (MachineEnergy member : members) {
            ids.add(member.type().id());
        }
        return String.join(", ", ids);
    }

    /**
     * @return the machine state for a location inside this network, if present
     */
    public MachineEnergy memberAt(@NotNull LocationKey location) {
        for (MachineEnergy member : members) {
            if (member.instance().location().equals(location)) {
                return member;
            }
        }
        return null;
    }

    /**
     * @return {@code true} when the location is one of the cables of this network
     */
    public boolean containsCable(@NotNull LocationKey location) {
        return cables.contains(location);
    }
}
