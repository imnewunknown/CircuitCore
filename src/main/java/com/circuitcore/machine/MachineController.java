package com.circuitcore.machine;

import com.circuitcore.CircuitCore;
import com.circuitcore.energy.CableTier;
import com.circuitcore.util.LocationKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Machine Controller: pauses or resumes every working machine around it with one click.
 *
 * <p>Paused machines keep their buffers, inventories and progress, skip processing and
 * auto I/O, and stop generating CE until the controller resumes them. The paused flag is
 * persisted, so a paused factory stays paused across restarts.</p>
 */
public final class MachineController {

    private MachineController() {
    }

    /**
     * @return {@code true} for the Machine Controller machine id
     */
    public static boolean supports(@NotNull String machineId) {
        return "machine_controller".equals(machineId);
    }

    /**
     * @return {@code true} if the controller is allowed to pause this machine type
     */
    public static boolean controllable(@NotNull MachineType type) {
        String id = type.id();
        if (supports(id) || CableTier.isCable(id)) {
            return false;
        }
        return !id.equals("workbench") && !id.equals("research_table")
                && !id.equals("fluid_tank") && !id.equals("resource_scanner")
                && !id.equals("smart_storage");
    }

    /**
     * Toggles every controllable machine within {@code radius} blocks of the controller.
     *
     * @return how many machines were targeted and whether they were paused
     */
    public static @NotNull Result toggle(@NotNull CircuitCore plugin,
                                         @NotNull MachineInstance controller,
                                         int radius) {
        LocationKey center = controller.location();
        int clamped = Math.max(1, Math.min(32, radius));
        int maxDistanceSq = clamped * clamped;
        List<MachineInstance> targets = new ArrayList<>();
        for (MachineInstance other : plugin.machineManager().all()) {
            if (other == controller || !other.location().world().equals(center.world())) {
                continue;
            }
            MachineType type = plugin.machineManager().type(other.typeId()).orElse(null);
            if (type == null || !controllable(type)) {
                continue;
            }
            int dx = other.location().x() - center.x();
            int dy = other.location().y() - center.y();
            int dz = other.location().z() - center.z();
            if (dx * dx + dy * dy + dz * dz > maxDistanceSq) {
                continue;
            }
            targets.add(other);
        }
        boolean pause = targets.stream().anyMatch(MachineInstance::enabled);
        for (MachineInstance target : targets) {
            target.enabled(!pause);
        }
        return new Result(targets.size(), pause);
    }

    /**
     * Handles a right-click on a placed controller.
     */
    public static void use(@NotNull CircuitCore plugin, @NotNull Player player,
                           @NotNull MachineInstance instance) {
        int radius = plugin.configManager().controllerRadius();
        Result result = toggle(plugin, instance, radius);
        if (result.count() == 0) {
            player.sendActionBar(Component.text("No machines within " + radius + " blocks.",
                    NamedTextColor.GRAY));
            return;
        }
        if (result.paused()) {
            player.playSound(player.getLocation(), Sound.BLOCK_LEVER_CLICK, 0.6f, 0.7f);
            player.sendActionBar(Component.text(String.format(Locale.ROOT,
                    "Paused %,d machine(s) within %d blocks.", result.count(), radius),
                    NamedTextColor.YELLOW));
        } else {
            player.playSound(player.getLocation(), Sound.BLOCK_LEVER_CLICK, 0.6f, 1.4f);
            player.sendActionBar(Component.text(String.format(Locale.ROOT,
                    "Resumed %,d machine(s) within %d blocks.", result.count(), radius),
                    NamedTextColor.GREEN));
        }
    }

    /**
     * Outcome of one controller click.
     */
    public record Result(int count, boolean paused) {
    }
}
