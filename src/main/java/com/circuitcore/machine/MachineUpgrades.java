package com.circuitcore.machine;

import com.circuitcore.energy.CableTier;
import com.circuitcore.item.ItemKey;
import com.circuitcore.item.ItemRegistry;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Machine upgrade rules.
 *
 * <p>One {@code machine_upgrade} item adds one level to a placed machine, up to
 * {@link #MAX_LEVEL}. Every level speeds up processing by {@link #SPEED_PER_LEVEL} and
 * enlarges the internal CE buffer by {@link #CAPACITY_PER_LEVEL}. Upgrades are stored on the
 * machine instance, so they survive restarts.</p>
 */
public final class MachineUpgrades {

    public static final int MAX_LEVEL = 3;
    public static final double SPEED_PER_LEVEL = 0.25;
    public static final double CAPACITY_PER_LEVEL = 0.5;

    private MachineUpgrades() {
    }

    /**
     * @return {@code true} when this machine accepts upgrades
     */
    public static boolean supports(@NotNull MachineType type) {
        if (type.maxEnergy() <= 0.0) {
            return false;
        }
        if (type.id().equals("workbench") || type.id().equals("research_table")) {
            return false;
        }
        return CableTier.of(type.id()).isEmpty();
    }

    /**
     * @return process speed multiplier, {@code 1.0} at level 0
     */
    public static double speed(@NotNull MachineInstance instance) {
        return 1.0 + SPEED_PER_LEVEL * instance.upgradeLevel();
    }

    /**
     * @return CE buffer multiplier, {@code 1.0} at level 0
     */
    public static double capacity(@NotNull MachineInstance instance) {
        return 1.0 + CAPACITY_PER_LEVEL * instance.upgradeLevel();
    }

    /**
     * @return effective buffer of the machine, including its upgrades
     */
    public static double capacity(@NotNull MachineInstance instance, @NotNull MachineType type) {
        return type.maxEnergy() * capacity(instance);
    }

    /**
     * @return the highest level a machine may reach
     */
    public static int maxLevel() {
        return MAX_LEVEL;
    }

    /**
     * @return {@code true} when the stack is the Machine Upgrade item
     */
    public static boolean isUpgradeItem(@NotNull ItemRegistry items, ItemStack stack) {
        return stack != null
                && !stack.getType().isAir()
                && ItemKey.MACHINE_UPGRADE.id().equals(items.idOf(stack));
    }
}
