package com.circuitcore.cargo;

import com.circuitcore.CircuitCore;
import com.circuitcore.energy.MachineEnergy;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import com.circuitcore.machine.SmartStorage;
import com.circuitcore.util.ItemSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The item side of the cable network.
 *
 * <p>A Cargo Hub is an ordinary energy machine, so it joins the same cable network as the
 * factories around it. Every tick the hub pulls finished output out of every machine on its
 * network and pushes it into any container touching the hub (chest, barrel, hopper...),
 * falling back to its own nine slots. That turns a scattered factory into one pickup point
 * and lets players feed a storage wall without touching a machine panel.</p>
 */
public final class CargoService {

    public static final String CARGO_HUB = "cargo_hub";

    /** CE charged for every stack the hub moves. */
    public static final double COST_PER_STACK = 4.0;

    private final CircuitCore plugin;

    public CargoService(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    /**
     * @return {@code true} for cargo machines
     */
    public static boolean isCargo(@NotNull String machineId) {
        return CARGO_HUB.equals(machineId);
    }

    /**
     * Moves output from every network member into every connected cargo hub.
     */
    public void tick() {
        for (MachineInstance hub : plugin.machineManager().all()) {
            if (!isCargo(hub.typeId())) {
                continue;
            }
            MachineType hubType = plugin.machineManager().type(hub.typeId()).orElse(null);
            if (hubType == null || hubType.outputSlots() <= 0) {
                continue;
            }
            var network = plugin.energyManager().networkAt(hub.location()).orElse(null);
            if (network == null || hub.energy() < COST_PER_STACK) {
                continue;
            }

            List<Inventory> sinks = adjacentInventories(hub);
            List<MachineInstance> storages = adjacentStorages(hub);
            double budget = hub.energy();

            // Flush stored items into real containers first so the hub never clogs.
            budget -= flush(hub, hubType, sinks, storages, budget);

            for (MachineEnergy member : network.members()) {
                MachineInstance source = member.instance();
                if (source.id().equals(hub.id())) {
                    continue;
                }
                MachineType sourceType = plugin.machineManager()
                        .type(source.typeId()).orElse(null);
                if (sourceType == null || sourceType.outputSlots() <= 0
                        || isCargo(sourceType.id())) {
                    continue;
                }
                budget -= moveOutputs(source, sourceType, hub, hubType, sinks, storages, budget);
            }

            hub.energy(Math.max(0.0, budget));
        }
    }

    private double moveOutputs(MachineInstance source, MachineType sourceType,
                               MachineInstance hub, MachineType hubType,
                               List<Inventory> sinks, List<MachineInstance> storages,
                               double budget) {
        int start = sourceType.inputSlots();
        int end = start + sourceType.outputSlots();
        int hubStart = hubType.inputSlots();
        int hubEnd = hubStart + hubType.outputSlots();
        double spent = 0.0;

        for (int slot = start; slot < end; slot++) {
            if (budget - spent < COST_PER_STACK) {
                break;
            }
            ItemStack stack = ItemSerializer.decode(source.inventory().get(slot));
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            int before = stack.getAmount();
            ItemStack remaining = stack.clone();
            if (!pushToSinks(remaining, sinks, storages) && remaining.getAmount() > 0) {
                ItemStack left = insert(hub, hubStart, hubEnd, remaining);
                if (left != null && left.getAmount() > 0) {
                    remaining = left;
                } else {
                    remaining.setAmount(0);
                }
            }
            if (remaining.getAmount() >= before) {
                continue;
            }
            spent += COST_PER_STACK;
            if (remaining.getAmount() <= 0) {
                source.inventory().remove(slot);
            } else {
                source.inventory().put(slot, ItemSerializer.encode(remaining));
            }
        }
        return spent;
    }

    private double flush(MachineInstance hub, MachineType hubType,
                         List<Inventory> sinks, List<MachineInstance> storages, double budget) {
        if (sinks.isEmpty() && storages.isEmpty()) {
            return 0.0;
        }
        int start = hubType.inputSlots();
        int end = start + hubType.outputSlots();
        double spent = 0.0;
        for (int slot = start; slot < end; slot++) {
            if (budget - spent < COST_PER_STACK) {
                break;
            }
            ItemStack stack = ItemSerializer.decode(hub.inventory().get(slot));
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            int before = stack.getAmount();
            boolean movedAll = pushToSinks(stack, sinks, storages) || stack.getAmount() <= 0;
            if (movedAll) {
                hub.inventory().remove(slot);
            } else if (stack.getAmount() < before) {
                hub.inventory().put(slot, ItemSerializer.encode(stack));
            }
            if (stack.getAmount() < before) {
                spent += COST_PER_STACK;
            }
        }
        return spent;
    }

    /**
     * Tries to add the stack to the sinks, shrinking it as items are accepted.
     *
     * @return {@code true} when the whole stack was moved
     */
    private boolean pushToSinks(@NotNull ItemStack stack, @NotNull List<Inventory> sinks,
                                @NotNull List<MachineInstance> storages) {
        for (Inventory inventory : sinks) {
            if (stack.getAmount() <= 0) {
                return true;
            }
            Map<Integer, ItemStack> leftover = inventory.addItem(stack.clone());
            int kept = leftover.values().stream().mapToInt(ItemStack::getAmount).sum();
            int moved = stack.getAmount() - kept;
            if (moved > 0) {
                stack.setAmount(stack.getAmount() - moved);
            }
        }
        for (MachineInstance storage : storages) {
            if (stack.getAmount() <= 0) {
                return true;
            }
            if (!SmartStorage.accepts(storage, stack)) {
                continue;
            }
            ItemStack left = SmartStorage.insert(storage, stack);
            int moved = stack.getAmount() - (left == null ? 0 : left.getAmount());
            if (moved > 0) {
                stack.setAmount(stack.getAmount() - moved);
            }
        }
        return stack.getAmount() <= 0;
    }

    /**
     * @return every container inventory touching the hub, excluding other machines
     */
    private @NotNull List<Inventory> adjacentInventories(@NotNull MachineInstance hub) {
        World world = Bukkit.getWorld(hub.location().world());
        if (world == null) {
            return List.of();
        }
        if (!world.isChunkLoaded(hub.location().chunkX(), hub.location().chunkZ())) {
            return List.of();
        }
        Block origin = world.getBlockAt(hub.location().x(), hub.location().y(),
                hub.location().z());
        List<Inventory> found = new ArrayList<>(2);
        for (BlockFace face : new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH,
                BlockFace.EAST, BlockFace.WEST, BlockFace.UP, BlockFace.DOWN}) {
            Block neighbour = origin.getRelative(face);
            if (neighbour.getState() instanceof InventoryHolder holder) {
                Location location = neighbour.getLocation();
                if (plugin.machineManager().at(new com.circuitcore.util.LocationKey(world.getName(),
                        location.getBlockX(), location.getBlockY(), location.getBlockZ()))
                        .isPresent()) {
                    continue;
                }
                found.add(holder.getInventory());
            }
        }
        return found;
    }

    /**
     * @return every Smart Storage machine touching the hub
     */
    private @NotNull List<MachineInstance> adjacentStorages(@NotNull MachineInstance hub) {
        World world = Bukkit.getWorld(hub.location().world());
        if (world == null || !world.isChunkLoaded(hub.location().chunkX(),
                hub.location().chunkZ())) {
            return List.of();
        }
        Block origin = world.getBlockAt(hub.location().x(), hub.location().y(),
                hub.location().z());
        List<MachineInstance> found = new ArrayList<>(1);
        for (BlockFace face : new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH,
                BlockFace.EAST, BlockFace.WEST, BlockFace.UP, BlockFace.DOWN}) {
            Location location = origin.getRelative(face).getLocation();
            MachineInstance neighbour = plugin.machineManager()
                    .at(new com.circuitcore.util.LocationKey(world.getName(),
                            location.getBlockX(), location.getBlockY(), location.getBlockZ()))
                    .orElse(null);
            if (neighbour != null && SmartStorage.isSmartStorage(neighbour.typeId())) {
                found.add(neighbour);
            }
        }
        return found;
    }

    /**
     * @return the part of {@code stack} that did not fit, or {@code null} when it all fit
     */
    private @Nullable ItemStack insert(MachineInstance destination, int start, int end,
                                       @NotNull ItemStack stack) {
        ItemStack remaining = stack.clone();

        for (int slot = start; slot < end && remaining.getAmount() > 0; slot++) {
            ItemStack existing = ItemSerializer.decode(destination.inventory().get(slot));
            if (existing == null || existing.getType().isAir() || !existing.isSimilar(remaining)) {
                continue;
            }
            int space = existing.getMaxStackSize() - existing.getAmount();
            if (space <= 0) {
                continue;
            }
            int moved = Math.min(space, remaining.getAmount());
            existing.setAmount(existing.getAmount() + moved);
            destination.inventory().put(slot, ItemSerializer.encode(existing));
            remaining.setAmount(remaining.getAmount() - moved);
        }

        for (int slot = start; slot < end && remaining.getAmount() > 0; slot++) {
            ItemStack existing = ItemSerializer.decode(destination.inventory().get(slot));
            if (existing != null && !existing.getType().isAir()) {
                continue;
            }
            destination.inventory().put(slot, ItemSerializer.encode(remaining));
            remaining.setAmount(0);
        }

        return remaining.getAmount() <= 0 ? null : remaining;
    }
}
