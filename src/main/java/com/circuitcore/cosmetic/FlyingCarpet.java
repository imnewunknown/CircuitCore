package com.circuitcore.cosmetic;

import com.circuitcore.CircuitCore;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Flying Carpet: flight while the item is held, paid for with wool.
 *
 * <p>The service only revokes flight it granted itself, so creative, spectator and
 * server-granted flight are never touched.</p>
 */
public final class FlyingCarpet {

    public static final String ID = "flying_carpet";

    private final CircuitCore plugin;
    private final Set<UUID> granted = new HashSet<>();
    private final Set<UUID> starved = new HashSet<>();
    private final Map<UUID, Integer> burned = new HashMap<>();

    public FlyingCarpet(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    /**
     * @return {@code true} for the Flying Carpet item id
     */
    public static boolean isCarpet(@NotNull String id) {
        return ID.equals(id);
    }

    /**
     * Runs once per energy tick.
     */
    public void tick(int periodTicks) {
        if (!plugin.configManager().flyingCarpetEnabled()) {
            releaseAll();
            return;
        }

        int interval = Math.max(20, plugin.configManager().flyingCarpetFuelTicks());
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID id = player.getUniqueId();
            if (!holdsCarpet(player)
                    || plugin.configManager().flyingCarpetDisabledWorlds()
                    .contains(player.getWorld().getName())) {
                release(player);
                burned.remove(id);
                starved.remove(id);
                continue;
            }

            GameMode mode = player.getGameMode();
            boolean free = mode == GameMode.CREATIVE || mode == GameMode.SPECTATOR;
            if (!free) {
                if (starved.contains(id)) {
                    if (hasWool(player)) {
                        starved.remove(id);
                    } else {
                        release(player);
                        continue;
                    }
                }
                int progress = burned.getOrDefault(id, 0) + Math.max(1, periodTicks);
                if (progress >= interval) {
                    if (!burnWool(player)) {
                        release(player);
                        burned.remove(id);
                        starved.add(id);
                        player.sendActionBar(net.kyori.adventure.text.Component.text(
                                "The Flying Carpet needs wool.", net.kyori.adventure.text.format.NamedTextColor.RED));
                        continue;
                    }
                    progress -= interval;
                }
                burned.put(id, progress);
            } else {
                starved.remove(id);
            }

            if (!player.getAllowFlight()) {
                player.setAllowFlight(true);
                granted.add(id);
            }
        }
    }

    /**
     * Revokes flight from every player the service granted it to.
     */
    public void releaseAll() {
        for (UUID id : Set.copyOf(granted)) {
            Player player = Bukkit.getPlayer(id);
            if (player != null && player.getGameMode() != GameMode.CREATIVE
                    && player.getGameMode() != GameMode.SPECTATOR) {
                player.setAllowFlight(false);
                player.setFlying(false);
            }
        }
        granted.clear();
        starved.clear();
        burned.clear();
    }

    private void release(@NotNull Player player) {
        if (granted.remove(player.getUniqueId())) {
            player.setAllowFlight(false);
            player.setFlying(false);
        }
    }

    private boolean holdsCarpet(@NotNull Player player) {
        return isCarpetId(player.getInventory().getItemInMainHand())
                || isCarpetId(player.getInventory().getItemInOffHand());
    }

    private boolean isCarpetId(ItemStack stack) {
        String id = plugin.itemRegistry().idOf(stack);
        return id != null && isCarpet(id);
    }

    private static boolean hasWool(@NotNull Player player) {
        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack != null && Tag.WOOL.isTagged(stack.getType())) {
                return true;
            }
        }
        return false;
    }

    private static boolean burnWool(@NotNull Player player) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack stack = contents[slot];
            if (stack != null && Tag.WOOL.isTagged(stack.getType())) {
                stack.setAmount(stack.getAmount() - 1);
                player.getInventory().setItem(slot, stack.getAmount() <= 0 ? null : stack);
                return true;
            }
        }
        return false;
    }
}
