package com.circuitcore.machine;

import com.circuitcore.CircuitCore;
import com.circuitcore.util.LocationKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Resource Scanner: spends CE to count nearby ore blocks and report them to the player.
 *
 * <p>The scan is a cube around the machine sized by {@code settings.supporting.scanner}.
 * Only ore blocks and Ancient Debris are counted, so the report stays short and useful.</p>
 */
public final class ResourceScanner {

    private static final int MAX_LISTED_TYPES = 8;

    private ResourceScanner() {
    }

    /**
     * @return {@code true} for the Resource Scanner machine id
     */
    public static boolean supports(@NotNull String machineId) {
        return "resource_scanner".equals(machineId);
    }

    /**
     * @return {@code true} for vanilla ore blocks and Ancient Debris
     */
    public static boolean isOre(@NotNull Material material) {
        String name = material.name();
        return name.endsWith("_ORE") || material == Material.ANCIENT_DEBRIS;
    }

    /**
     * Counts ores in a cube around the machine.
     *
     * @return ore → count, or an empty list when the world is not loaded
     */
    public static @NotNull List<Entry> scan(@NotNull LocationKey center, int radius) {
        World world = org.bukkit.Bukkit.getWorld(center.world());
        if (world == null) {
            return List.of();
        }
        Map<Material, Integer> counts = new EnumMap<>(Material.class);
        int clamped = Math.max(1, Math.min(32, radius));
        int minY = world.getMinHeight();
        int maxY = world.getMaxHeight() - 1;
        for (int x = center.x() - clamped; x <= center.x() + clamped; x++) {
            for (int z = center.z() - clamped; z <= center.z() + clamped; z++) {
                if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                    continue;
                }
                for (int y = Math.max(minY, center.y() - clamped);
                     y <= Math.min(maxY, center.y() + clamped); y++) {
                    Block block = world.getBlockAt(x, y, z);
                    Material material = block.getType();
                    if (isOre(material)) {
                        counts.merge(material, 1, Integer::sum);
                    }
                }
            }
        }
        List<Entry> entries = new ArrayList<>();
        for (Map.Entry<Material, Integer> item : counts.entrySet()) {
            entries.add(new Entry(item.getKey(), item.getValue()));
        }
        entries.sort((left, right) -> {
            int byCount = Integer.compare(right.count(), left.count());
            return byCount != 0 ? byCount : left.material().name().compareTo(right.material().name());
        });
        return List.copyOf(entries);
    }

    /**
     * Handles a right-click on a placed scanner: charges CE and reports the result.
     */
    public static void use(@NotNull CircuitCore plugin, @NotNull Player player,
                           @NotNull MachineInstance instance) {
        double cost = plugin.configManager().scannerCost();
        if (instance.energy() + 1.0e-9 < cost) {
            player.sendActionBar(Component.text(String.format(Locale.ROOT,
                            "Resource Scanner needs %,.0f CE (buffer has %,.0f CE).", cost,
                            instance.energy()),
                    NamedTextColor.RED));
            return;
        }
        instance.energy(Math.max(0.0, instance.energy() - cost));

        int radius = plugin.configManager().scannerRadius();
        List<Entry> found = scan(instance.location(), radius);
        player.sendMessage(Component.text("Resource scan — radius " + radius, NamedTextColor.AQUA));
        if (found.isEmpty()) {
            player.sendMessage(Component.text("No ores found nearby.", NamedTextColor.GRAY));
            return;
        }
        int total = 0;
        for (Entry entry : found) {
            total += entry.count();
        }
        player.sendMessage(Component.text("Found " + total + " ore block(s):", NamedTextColor.WHITE));
        int listed = Math.min(MAX_LISTED_TYPES, found.size());
        for (int index = 0; index < listed; index++) {
            Entry entry = found.get(index);
            player.sendMessage(Component.text(" • " + pretty(entry.material()) + " × "
                    + entry.count(), NamedTextColor.GRAY));
        }
        if (found.size() > listed) {
            player.sendMessage(Component.text(" • and " + (found.size() - listed)
                    + " more type(s)", NamedTextColor.DARK_GRAY));
        }
    }

    private static @NotNull String pretty(@NotNull Material material) {
        String[] words = material.name().toLowerCase(Locale.ROOT).split("_");
        StringBuilder text = new StringBuilder();
        for (String word : words) {
            if (text.length() > 0) {
                text.append(' ');
            }
            text.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return text.toString();
    }

    /**
     * One ore type and how many blocks of it were found.
     */
    public record Entry(@NotNull Material material, int count) {
    }
}
