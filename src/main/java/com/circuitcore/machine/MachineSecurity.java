package com.circuitcore.machine;

import com.circuitcore.item.ItemRegistry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Owner-only machine locks toggled with a Machine Security Card.
 *
 * <p>A locked machine can only be used, edited or broken by its owner or by a player with
 * {@code circuitcore.admin}. Lock state is persisted with the machine.</p>
 */
public final class MachineSecurity {

    public static final String CARD_ID = "security_card";
    public static final String ADMIN_PERMISSION = "circuitcore.admin";

    private MachineSecurity() {
    }

    /**
     * @return {@code true} if the stack is a Machine Security Card
     */
    public static boolean isCard(@Nullable ItemRegistry items, @Nullable ItemStack stack) {
        return items != null && CARD_ID.equals(items.idOf(stack));
    }

    /**
     * @return {@code true} if the player may use or break this machine
     */
    public static boolean canAccess(@NotNull Player player, @NotNull MachineInstance instance) {
        if (!instance.locked()) {
            return true;
        }
        if (player.hasPermission(ADMIN_PERMISSION)) {
            return true;
        }
        UUID owner = instance.owner();
        return owner == null || owner.equals(player.getUniqueId());
    }

    /**
     * @return {@code true} if the player may change this machine's lock state
     */
    public static boolean canManage(@NotNull Player player, @NotNull MachineInstance instance) {
        if (player.hasPermission(ADMIN_PERMISSION)) {
            return true;
        }
        UUID owner = instance.owner();
        return owner == null || owner.equals(player.getUniqueId());
    }

    /**
     * Flips the lock state and reports the result to the player.
     */
    public static void toggle(@NotNull Player player, @NotNull MachineInstance instance) {
        if (!canManage(player, instance)) {
            player.sendActionBar(Component.text("Only the machine owner can change its lock.",
                    NamedTextColor.RED));
            return;
        }
        instance.locked(!instance.locked());
        if (instance.locked()) {
            player.playSound(player.getLocation(), Sound.BLOCK_TRIPWIRE_ATTACH, 0.6f, 1.2f);
            player.sendActionBar(Component.text("Machine locked — owner only.",
                    NamedTextColor.GREEN));
        } else {
            player.playSound(player.getLocation(), Sound.BLOCK_TRIPWIRE_CLICK_OFF, 0.6f, 1.2f);
            player.sendActionBar(Component.text("Machine unlocked.", NamedTextColor.YELLOW));
        }
    }
}
