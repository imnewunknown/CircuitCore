package com.circuitcore.machine;

import com.circuitcore.item.ItemRegistry;
import com.circuitcore.recipe.Ingredient;
import com.circuitcore.recipe.ProcessingRecipe;
import com.circuitcore.recipe.RecipeRegistry;
import com.circuitcore.util.ItemSerializer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/**
 * Runs {@link ProcessingRecipe recipes} inside processor machines.
 *
 * <p>Slot layout is inputs first ({@code 0 … inputSlots-1}) followed by outputs
 * ({@code inputSlots … inputSlots+outputSlots-1}). Ingredients are consumed when a job
 * starts, progress is stored as a {@code 0..1} fraction and the finished output is only
 * produced when an output slot has room. Energy is drawn from the machine's own buffer,
 * which the cable network fills.</p>
 */
public final class MachineProcessor {

    private final ItemRegistry items;
    private final RecipeRegistry recipes;

    public MachineProcessor(@NotNull ItemRegistry items, @NotNull RecipeRegistry recipes) {
        this.items = items;
        this.recipes = recipes;
    }

    /**
     * Advances one processor machine by one energy tick.
     *
     * @param instance   live machine state
     * @param type       machine definition
     * @param tickPeriod game ticks elapsed since the previous run
     */
    public void tick(@NotNull MachineInstance instance, @NotNull MachineType type, int tickPeriod) {
        tick(instance, type, tickPeriod, 1.0);
    }

    /**
     * Advances one processor machine by one energy tick.
     *
     * @param instance   live machine state
     * @param type       machine definition
     * @param tickPeriod game ticks elapsed since the previous run
     * @param costMultiplier server-wide recipe cost multiplier from {@code config.yml}
     */
    public void tick(@NotNull MachineInstance instance, @NotNull MachineType type, int tickPeriod,
                     double costMultiplier) {
        List<ProcessingRecipe> available = recipes.forMachine(type.id());
        if (available.isEmpty()) {
            return;
        }
        int inputSlots = type.inputSlots();
        int outputSlots = type.outputSlots();
        if (inputSlots <= 0 || outputSlots <= 0) {
            return;
        }

        ItemStack[] slots = read(instance, inputSlots + outputSlots);
        boolean changed = false;

        ProcessingRecipe active = instance.recipeId() == null
                ? null
                : recipes.byId(instance.recipeId()).orElse(null);
        if (active != null && !active.machine().equals(type.id())) {
            active = null;
        }

        if (active == null) {
            if (instance.progress() != 0.0 || instance.recipeId() != null) {
                instance.progress(0.0);
                instance.recipeId(null);
            }

            Match match = findMatch(available, slots, inputSlots);
            if (match == null || !addOutput(match.recipe(), slots, inputSlots, outputSlots, true)) {
                return;
            }

            consume(match, slots);
            instance.recipeId(match.recipe().id());
            instance.progress(0.0);
            active = match.recipe();
            changed = true;
        }

        double step = Math.max(1, tickPeriod) * MachineUpgrades.speed(instance)
                / (double) active.ticks();
        double next = Math.min(1.0, instance.progress() + step);
        double cost = (next - instance.progress()) * active.energy() * Math.max(0.0, costMultiplier);
        if (cost > instance.energy() + 1.0e-9) {
            if (changed) {
                write(instance, slots);
            }
            return;
        }

        instance.energy(Math.max(0.0, instance.energy() - cost));
        instance.progress(next);

        if (next >= 1.0) {
            if (!addOutput(active, slots, inputSlots, outputSlots, false)) {
                instance.progress(1.0);
                if (changed) {
                    write(instance, slots);
                }
                return;
            }
            instance.progress(0.0);
            instance.recipeId(null);
            changed = true;
        }

        if (changed) {
            write(instance, slots);
        }
    }

    private @Nullable Match findMatch(List<ProcessingRecipe> candidates, ItemStack[] slots,
                                      int inputSlots) {
        for (ProcessingRecipe recipe : candidates) {
            int[] assignment = new int[recipe.inputs().size()];
            Arrays.fill(assignment, -1);
            if (assign(recipe, 0, slots, inputSlots, assignment, new boolean[inputSlots])) {
                return new Match(recipe, assignment);
            }
        }
        return null;
    }

    private boolean assign(ProcessingRecipe recipe, int index, ItemStack[] slots, int inputSlots,
                           int[] assignment, boolean[] used) {
        if (index == recipe.inputs().size()) {
            return true;
        }
        Ingredient ingredient = recipe.inputs().get(index);
        for (int slot = 0; slot < inputSlots; slot++) {
            if (used[slot]) {
                continue;
            }
            ItemStack stack = slots[slot];
            if (stack == null || stack.getType().isAir() || stack.getAmount() < ingredient.amount()) {
                continue;
            }
            if (!ingredient.matches(stack, items.idOf(stack))) {
                continue;
            }
            used[slot] = true;
            assignment[index] = slot;
            if (assign(recipe, index + 1, slots, inputSlots, assignment, used)) {
                return true;
            }
            assignment[index] = -1;
            used[slot] = false;
        }
        return false;
    }

    private void consume(Match match, ItemStack[] slots) {
        List<Ingredient> inputs = match.recipe().inputs();
        for (int index = 0; index < inputs.size(); index++) {
            int slot = match.assignment()[index];
            ItemStack stack = slots[slot];
            if (stack == null) {
                continue;
            }
            int left = stack.getAmount() - inputs.get(index).amount();
            if (left <= 0) {
                slots[slot] = null;
            } else {
                stack.setAmount(left);
            }
        }
    }

    private boolean addOutput(ProcessingRecipe recipe, ItemStack[] slots, int start, int count,
                              boolean simulate) {
        int remaining = recipe.outputAmount();
        ItemStack sample = items.create(recipe.output(), 1);
        if (sample == null) {
            return false;
        }
        int maxStack = sample.getMaxStackSize();

        for (int slot = start; slot < start + count && remaining > 0; slot++) {
            ItemStack existing = slots[slot];
            if (existing == null || existing.getType().isAir()) {
                int add = Math.min(remaining, maxStack);
                if (!simulate) {
                    ItemStack output = sample.clone();
                    output.setAmount(add);
                    slots[slot] = output;
                }
                remaining -= add;
            } else if (existing.isSimilar(sample)) {
                int add = Math.min(remaining, maxStack - existing.getAmount());
                if (add > 0) {
                    if (!simulate) {
                        existing.setAmount(existing.getAmount() + add);
                    }
                    remaining -= add;
                }
            }
        }
        return remaining <= 0;
    }

    private ItemStack[] read(MachineInstance instance, int size) {
        ItemStack[] slots = new ItemStack[size];
        for (int slot = 0; slot < size; slot++) {
            slots[slot] = ItemSerializer.decode(instance.inventory().get(slot));
        }
        return slots;
    }

    private void write(MachineInstance instance, ItemStack[] slots) {
        for (int slot = 0; slot < slots.length; slot++) {
            String encoded = ItemSerializer.encode(slots[slot]);
            if (encoded == null) {
                instance.inventory().remove(slot);
            } else {
                instance.inventory().put(slot, encoded);
            }
        }
    }

    private record Match(ProcessingRecipe recipe, int[] assignment) {
    }
}
