package com.circuitcore.machine;

import com.circuitcore.CircuitCore;
import com.circuitcore.util.ItemSerializer;
import com.circuitcore.util.LocationKey;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Signal Sender/Receiver pair.
 *
 * <p>The Signal Panel item carries a channel name (the item's anvil name, "default" when it
 * is not renamed). Right-clicking a sender or receiver with the panel writes that channel into
 * the block. Senders then move one stack per cycle to every matching receiver inside the
 * configured range, spending CE per stack.</p>
 */
public final class SignalLink {

    public static final String SENDER = "signal_sender";
    public static final String RECEIVER = "signal_receiver";
    public static final String PANEL = "signal_panel";
    public static final String DEFAULT_CHANNEL = "default";

    private SignalLink() {
    }

    /**
     * @return {@code true} for the Signal Sender machine id
     */
    public static boolean supports(@NotNull String machineId) {
        return SENDER.equals(machineId);
    }

    /**
     * @return {@code true} for the Signal Panel item id
     */
    public static boolean isPanel(@Nullable String id) {
        return PANEL.equals(id);
    }

    /**
     * Reads the channel from a Signal Panel. An unrenamed panel means "default".
     */
    public static @NotNull String channelOf(@Nullable ItemStack panel, @NotNull String defaultName) {
        if (panel == null || panel.getType().isAir()) {
            return DEFAULT_CHANNEL;
        }
        ItemMeta meta = panel.getItemMeta();
        if (meta == null || meta.displayName() == null) {
            return DEFAULT_CHANNEL;
        }
        String name = PlainTextComponentSerializer.plainText()
                .serialize(meta.displayName()).trim();
        if (name.isEmpty() || name.equalsIgnoreCase(defaultName)) {
            return DEFAULT_CHANNEL;
        }
        return normalize(name);
    }

    /**
     * @return a channel name safe for display and comparison
     */
    public static @NotNull String normalize(@NotNull String channel) {
        String value = channel.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9 _-]", "").replace(' ', '_');
        if (value.isBlank()) {
            return DEFAULT_CHANNEL;
        }
        return value.length() > 24 ? value.substring(0, 24) : value;
    }

    /**
     * Advances a sender by one energy tick and moves a stack when the interval is reached.
     */
    public static void tick(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                            @NotNull MachineType type) {
        String channel = instance.channel();
        if (channel.isBlank()) {
            instance.progress(0.0);
            return;
        }

        int interval = Math.max(1, plugin.configManager().signalIntervalTicks());
        double step = Math.max(1, plugin.configManager().tickPeriod()) / (double) interval;
        double next = Math.min(1.0, instance.progress() + step);
        instance.progress(next);
        if (next < 1.0) {
            return;
        }
        send(plugin, instance, type);
        instance.progress(0.0);
    }

    private static void send(@NotNull CircuitCore plugin, @NotNull MachineInstance sender,
                             @NotNull MachineType type) {
        double cost = plugin.configManager().signalCost()
                * plugin.configManager().consumptionMultiplier();
        if (sender.energy() + 1.0e-9 < cost) {
            return;
        }

        double range = plugin.configManager().signalRange();
        for (int slot = 0; slot < type.inputSlots(); slot++) {
            ItemStack stack = ItemSerializer.decode(sender.inventory().get(slot));
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            for (MachineInstance receiver : plugin.machineManager().all()) {
                if (!RECEIVER.equals(receiver.typeId())
                        || !sender.channel().equals(receiver.channel())) {
                    continue;
                }
                LocationKey a = sender.location();
                LocationKey b = receiver.location();
                if (!sameWorldAndRange(a, b, range)) {
                    continue;
                }
                World world = Bukkit.getWorld(b.world());
                if (world == null || !world.isChunkLoaded(b.chunkX(), b.chunkZ())) {
                    continue;
                }
                MachineType receiverType = plugin.machineManager()
                        .type(receiver.typeId()).orElse(null);
                if (receiverType == null || receiverType.outputSlots() <= 0) {
                    continue;
                }
                ItemStack remaining = stack.clone();
                insert(receiver, receiverType, remaining);
                int moved = stack.getAmount() - remaining.getAmount();
                if (moved <= 0) {
                    continue;
                }

                if (remaining.getAmount() <= 0) {
                    sender.inventory().remove(slot);
                } else {
                    sender.inventory().put(slot, ItemSerializer.encode(remaining));
                }
                sender.energy(Math.max(0.0, sender.energy() - cost));
                return;
            }
        }
    }

    private static void insert(@NotNull MachineInstance receiver, @NotNull MachineType type,
                               @NotNull ItemStack remaining) {
        for (int slot = 0; slot < type.outputSlots() && remaining.getAmount() > 0; slot++) {
            ItemStack existing = ItemSerializer.decode(receiver.inventory().get(slot));
            if (existing == null) {
                receiver.inventory().put(slot, ItemSerializer.encode(remaining.clone()));
                remaining.setAmount(0);
            } else if (existing.isSimilar(remaining)) {
                int room = existing.getMaxStackSize() - existing.getAmount();
                int moved = Math.min(room, remaining.getAmount());
                if (moved > 0) {
                    existing.setAmount(existing.getAmount() + moved);
                    receiver.inventory().put(slot, ItemSerializer.encode(existing));
                    remaining.setAmount(remaining.getAmount() - moved);
                }
            }
        }
    }

    private static boolean sameWorldAndRange(@NotNull LocationKey a, @NotNull LocationKey b,
                                             double range) {
        if (!a.world().equals(b.world())) {
            return false;
        }
        double dx = a.x() - b.x();
        double dy = a.y() - b.y();
        double dz = a.z() - b.z();
        return dx * dx + dy * dy + dz * dz <= range * range;
    }
}
