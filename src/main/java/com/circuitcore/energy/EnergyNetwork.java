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
    private final double productionMultiplier;

    public EnergyNetwork(@NotNull String world, @NotNull List<LocationKey> cables,
                         @NotNull List<MachineEnergy> members, double throughputPerTick) {
        this(world, cables, members, throughputPerTick, 1.0);
    }

    public EnergyNetwork(@NotNull String world, @NotNull List<LocationKey> cables,
                         @NotNull List<MachineEnergy> members, double throughputPerTick,
                         double productionMultiplier) {
        this.world = world;
        this.cables = List.copyOf(cables);
        this.members = List.copyOf(members);
        this.throughputPerTick = Math.max(0.0, throughputPerTick);
        this.productionMultiplier = Math.max(0.0, productionMultiplier);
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
            if (!member.instance().enabled()) {
                continue;
            }
            GeneratorLogic.produce(member.instance(), member.type(),
                    member.instance().location(), ticks, productionMultiplier);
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

    /**
     * Pushes CE into this network, batteries first and then working machines.
     *
     * <p>Used by wireless links and portable batteries. Returns how much the network accepted,
     * so the caller keeps the overflow instead of deleting energy.</p>
     */
    public double accept(double ce) {
        double remaining = Math.max(0.0, ce);
        if (remaining <= 0.0) {
            return 0.0;
        }
        for (MachineEnergy member : orderedSinks()) {
            remaining -= member.insert(remaining, false);
            if (remaining <= 0.0) {
                break;
            }
        }
        return Math.max(0.0, ce) - remaining;
    }

    private void moveToSinks(int ticks) {
        double budget = throughputPerRun(ticks);
        if (budget <= 0.0) {
            return;
        }

        List<MachineEnergy> sources = new ArrayList<>();
        List<MachineEnergy> consumers = new ArrayList<>();
        List<MachineEnergy> batteries = new ArrayList<>();
        for (MachineEnergy member : members) {
            if (GeneratorLogic.isGenerator(member.type())) {
                sources.add(member);
            } else if (GeneratorLogic.isBattery(member.type())) {
                batteries.add(member);
            } else if (member.type().storesEnergy()) {
                consumers.add(member);
            }
        }

        // Working machines are served before batteries so the PCB chain keeps running.
        List<MachineEnergy> sinks = new ArrayList<>(consumers);
        sinks.addAll(batteries);
        EnergyTransfer.move(sources, sinks, budget);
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
