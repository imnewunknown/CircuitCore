package com.circuitcore.machine;

import com.circuitcore.CircuitCore;
import com.circuitcore.item.ItemRegistry;
import com.circuitcore.recipe.Ingredient;
import com.circuitcore.recipe.ProcessingRecipe;
import com.circuitcore.util.ItemSerializer;
import com.circuitcore.util.LocationKey;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Adjacent-container automation for placed machines.
 *
 * <p>Each machine can push finished outputs into neighbouring containers, pull matching
 * inputs out of them, or do both. Only vanilla containers are used; neighbouring machines are
 * ignored so their block states cannot swallow items. A machine moves at most one stack per
 * direction per energy tick.</p>
 */
public final class MachineIo {

    public static final int OFF = 0;
    public static final int PUSH = 1;
    public static final int PULL = 2;
    public static final int BOTH = 3;

    private static final List<BlockFace> FACES = List.of(
            BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH,
            BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST);

    private MachineIo() {
    }

    /**
     * @return display name of an I/O mode
     */
    public static @NotNull String name(int mode) {
        return switch (mode) {
            case PUSH -> "Push outputs";
            case PULL -> "Pull inputs";
            case BOTH -> "Push and pull";
            default -> "Off";
        };
    }

    /**
     * @return the next mode when the player clicks the panel button
     */
    public static int cycle(int mode) {
        return (mode + 1) % 4;
    }

    /**
     * Moves one stack from an adjacent container into the machine's input slots.
     */
    public static void pull(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                            @NotNull MachineType type) {
        if ((instance.ioMode() & PULL) == 0 || type.inputSlots() <= 0) {
            return;
        }
        List<ProcessingRecipe> recipes = plugin.machineManager().recipes().forMachine(type.id());
        boolean conversion = VanillaProcessor.supports(type.id());
        if (recipes.isEmpty() && !conversion) {
            return;
        }
        Location location = instance.location().toLocation();
        if (location == null || location.getWorld() == null) {
            return;
        }

        ItemRegistry items = plugin.itemRegistry();
        for (BlockFace face : FACES) {
            Container container = containerAt(plugin, location, face);
            if (container == null) {
                continue;
            }
            Inventory source = container.getInventory();
            for (int slot = 0; slot < source.getSize(); slot++) {
                ItemStack stack = source.getItem(slot);
                if (stack == null || stack.getType().isAir()) {
                    continue;
                }
                if (!isIngredient(recipes, stack, items)
                        && !(conversion && VanillaProcessor.accepts(type.id(),
                        items.idOf(stack), stack.getType()))) {
                    continue;
                }
                if (insertInput(instance, type, stack)) {
                    source.setItem(slot, stack.getAmount() <= 0 ? null : stack);
                    return;
                }
            }
        }
    }

    /**
     * Moves one output stack into an adjacent container.
     */
    public static void push(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                            @NotNull MachineType type) {
        if ((instance.ioMode() & PUSH) == 0 || type.outputSlots() <= 0) {
            return;
        }
        Location location = instance.location().toLocation();
        if (location == null || location.getWorld() == null) {
            return;
        }

        int start = type.inputSlots();
        int end = start + type.outputSlots();
        for (int slot = start; slot < end; slot++) {
            ItemStack stack = ItemSerializer.decode(instance.inventory().get(slot));
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            for (BlockFace face : FACES) {
                Container container = containerAt(plugin, location, face);
                if (container == null) {
                    continue;
                }
                ItemStack moving = stack.clone();
                var leftover = container.getInventory().addItem(moving);
                int left = leftover.values().stream().mapToInt(ItemStack::getAmount).sum();
                if (left >= stack.getAmount()) {
                    continue;
                }
                if (left <= 0) {
                    instance.inventory().remove(slot);
                } else {
                    stack.setAmount(left);
                    instance.inventory().put(slot, ItemSerializer.encode(stack));
                }
                return;
            }
        }
    }

    private static boolean insertInput(@NotNull MachineInstance instance,
                                       @NotNull MachineType type, @NotNull ItemStack stack) {
        int max = stack.getMaxStackSize();
        int inputSlots = type.inputSlots();
        for (int slot = 0; slot < inputSlots; slot++) {
            ItemStack existing = ItemSerializer.decode(instance.inventory().get(slot));
            if (existing != null && existing.isSimilar(stack)) {
                int room = max - existing.getAmount();
                if (room <= 0) {
                    continue;
                }
                int moved = Math.min(room, stack.getAmount());
                existing.setAmount(existing.getAmount() + moved);
                stack.setAmount(stack.getAmount() - moved);
                instance.inventory().put(slot, ItemSerializer.encode(existing));
                return true;
            }
            if (existing == null) {
                instance.inventory().put(slot, ItemSerializer.encode(stack.clone()));
                stack.setAmount(0);
                return true;
            }
        }
        return false;
    }

    private static boolean isIngredient(@NotNull List<ProcessingRecipe> recipes,
                                        @NotNull ItemStack stack, @NotNull ItemRegistry items) {
        String id = items.idOf(stack);
        for (ProcessingRecipe recipe : recipes) {
            for (Ingredient ingredient : recipe.inputs()) {
                if (ingredient.matches(stack, id)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Container containerAt(@NotNull CircuitCore plugin, @NotNull Location location,
                                         @NotNull BlockFace face) {
        Block neighbor = location.getBlock().getRelative(face);
        if (!(neighbor.getState() instanceof Container container)) {
            return null;
        }
        LocationKey key = LocationKey.of(neighbor.getLocation());
        if (plugin.machineManager().isMachine(key)) {
            return null;
        }
        return container;
    }
}
