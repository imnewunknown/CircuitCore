package com.circuitcore.cosmetic;

import com.circuitcore.CircuitCore;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Planned Block: a barrier that renders any chosen block through a {@link BlockDisplay}.
 *
 * <p>The barrier keeps the block solid and non-replaceable; the display only carries the look.
 * The display is marked with the barrier position so it can be found after restarts.</p>
 */
public final class PlannedBlock {

    public static final String ID = "planned_block";

    private static final NamespacedKey MARKER =
            Objects.requireNonNull(NamespacedKey.fromString("circuitcore:planned_block"));

    private PlannedBlock() {
    }

    /**
     * @return {@code true} for the Planned Block item id
     */
    public static boolean isPlanned(@NotNull String id) {
        return ID.equals(id);
    }

    /**
     * Turns the placed block into a barrier with a display entity.
     */
    public static void place(@NotNull Block block) {
        block.setType(Material.BARRIER, false);
        ensureDisplay(block, Material.STONE.createBlockData());
    }

    /**
     * Replaces the rendered texture.
     *
     * @return {@code true} when the display was updated
     */
    public static boolean texture(@NotNull Block block, @NotNull BlockData data) {
        BlockDisplay display = find(block);
        if (display == null) {
            return false;
        }
        display.setBlock(data);
        return true;
    }

    /**
     * @return the rendered block data, or {@code null} when the block is not planned
     */
    public static @Nullable BlockData textureOf(@NotNull Block block) {
        BlockDisplay display = find(block);
        return display == null ? null : display.getBlock();
    }

    /**
     * Removes the display and the barrier.
     */
    public static void remove(@NotNull Block block) {
        BlockDisplay display = find(block);
        if (display != null) {
            display.remove();
        }
        if (block.getType() == Material.BARRIER) {
            block.setType(Material.AIR, false);
        }
    }

    /**
     * @return the display entity anchored to the block, or {@code null}
     */
    public static @Nullable BlockDisplay find(@NotNull Block block) {
        String marker = marker(block);
        for (Entity entity : block.getWorld().getNearbyEntities(
                block.getLocation().add(0.5, 0.5, 0.5), 1.0, 1.0, 1.0)) {
            if (entity instanceof BlockDisplay display
                    && marker.equals(display.getPersistentDataContainer()
                    .get(MARKER, PersistentDataType.STRING))) {
                return display;
            }
        }
        return null;
    }

    private static void ensureDisplay(@NotNull Block block, @NotNull BlockData data) {
        BlockDisplay display = find(block);
        if (display == null) {
            display = block.getWorld().spawn(block.getLocation(), BlockDisplay.class);
            display.getPersistentDataContainer().set(MARKER, PersistentDataType.STRING,
                    marker(block));
            display.setBillboard(Display.Billboard.FIXED);
        }
        display.setBlock(data);
    }

    private static @NotNull String marker(@NotNull Block block) {
        return block.getWorld().getName() + "|" + block.getX() + "|"
                + block.getY() + "|" + block.getZ();
    }
}
