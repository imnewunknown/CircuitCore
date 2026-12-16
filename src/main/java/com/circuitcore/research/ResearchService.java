package com.circuitcore.research;

import com.circuitcore.CircuitCore;
import com.circuitcore.item.Element;
import com.circuitcore.item.ItemKey;
import com.circuitcore.machine.MachineType;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Per-player guide research.
 *
 * <p>Advanced guide pages start locked and are unlocked permanently by scanning the item at
 * a Research Table. The item is the key: it is never consumed. Progress is stored on the
 * player's persistent data container, so it survives restarts and follows the player.</p>
 */
public final class ResearchService {

    /** Entries that must always stay readable so new players can bootstrap. */
    private static final Set<String> ALWAYS_UNLOCKED =
            Set.of("guide_book", "workbench", "research_table");

    private final CircuitCore plugin;
    private final NamespacedKey key;

    public ResearchService(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "research");
    }

    /**
     * @return {@code true} when the player cannot read this guide entry yet
     */
    public boolean isLocked(@NotNull Player player, @NotNull String id) {
        if (ALWAYS_UNLOCKED.contains(id) || Element.byId(id).isPresent()) {
            return false;
        }
        int minTier = plugin.configManager().guideResearchMinTier();
        if (tierOf(id) < minTier) {
            return false;
        }
        return !unlocked(player).contains(id);
    }

    /**
     * Unlocks one entry. Already unlocked entries are left untouched.
     *
     * @return {@code true} when this call unlocked the entry
     */
    public boolean research(@NotNull Player player, @NotNull String id) {
        if (!isLocked(player, id)) {
            return false;
        }
        Set<String> unlocked = unlocked(player);
        unlocked.add(id);
        player.getPersistentDataContainer().set(key, PersistentDataType.STRING,
                String.join(",", unlocked));
        return true;
    }

    /**
     * @return every entry this player has researched
     */
    public @NotNull Set<String> unlocked(@NotNull Player player) {
        String raw = player.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (raw == null || raw.isBlank()) {
            return new LinkedHashSet<>();
        }
        Set<String> ids = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            if (!part.isBlank()) {
                ids.add(part.trim());
            }
        }
        return ids;
    }

    /**
     * @return how many entries above the research tier this player has unlocked
     */
    public int unlockedCount(@NotNull Player player) {
        Set<String> unlocked = unlocked(player);
        int count = 0;
        for (String id : lockableIds()) {
            if (unlocked.contains(id)) {
                count++;
            }
        }
        return count;
    }

    /**
     * @return total number of entries that can be researched with the current config
     */
    public int lockableCount() {
        return lockableIds().size();
    }

    /**
     * @return every researchable entry, ordered by tier and display name
     */
    public @NotNull List<String> researchableIds() {
        List<String> ids = new ArrayList<>(lockableIds());
        ids.sort(Comparator.comparingInt(this::tierOf)
                .thenComparing(this::displayOf, String.CASE_INSENSITIVE_ORDER));
        return ids;
    }

    private @NotNull String displayOf(@NotNull String id) {
        ItemKey item = plugin.itemRegistry().byId(id).orElse(null);
        if (item != null) {
            return item.display();
        }
        MachineType type = plugin.machineManager().type(id).orElse(null);
        return type == null ? id : type.display();
    }

    private @NotNull Set<String> lockableIds() {
        Set<String> ids = new LinkedHashSet<>();
        int minTier = plugin.configManager().guideResearchMinTier();
        for (String id : plugin.itemRegistry().ids()) {
            addLockable(ids, id, minTier);
        }
        for (MachineType type : plugin.machineManager().types()) {
            addLockable(ids, type.id(), minTier);
        }
        return ids;
    }

    private void addLockable(@NotNull Set<String> ids, @NotNull String id, int minTier) {
        if (ALWAYS_UNLOCKED.contains(id) || Element.byId(id).isPresent()) {
            return;
        }
        if (tierOf(id) >= minTier) {
            ids.add(id);
        }
    }

    private int tierOf(@NotNull String id) {
        ItemKey item = plugin.itemRegistry().byId(id).orElse(null);
        if (item != null) {
            return item.tier();
        }
        MachineType type = plugin.machineManager().type(id).orElse(null);
        return type == null ? 0 : type.tier();
    }
}
