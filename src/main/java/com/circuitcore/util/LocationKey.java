package com.circuitcore.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * World + block coordinates, usable as a map key and serializable to JSON without Bukkit types.
 */
public record LocationKey(@NotNull String world, int x, int y, int z) {

    public LocationKey {
        if (world.isBlank()) {
            throw new IllegalArgumentException("World name must not be blank");
        }
    }

    /**
     * @return block coordinates of the given location
     */
    public static @NotNull LocationKey of(@NotNull Location location) {
        World world = location.getWorld();
        if (world == null) {
            throw new IllegalArgumentException("Location has no world");
        }
        return new LocationKey(world.getName(), location.getBlockX(),
                location.getBlockY(), location.getBlockZ());
    }

    /**
     * @return the Bukkit location, or {@code null} if the world is not loaded
     */
    public @Nullable Location toLocation() {
        World world = Bukkit.getWorld(this.world);
        return world == null ? null : new Location(world, x, y, z);
    }

    /**
     * @return chunk x coordinate containing this block
     */
    public int chunkX() {
        return x >> 4;
    }

    /**
     * @return chunk z coordinate containing this block
     */
    public int chunkZ() {
        return z >> 4;
    }

    /**
     * @return a short human-readable form, e.g. {@code world 10 64 -3}
     */
    public @NotNull String display() {
        return world + " " + x + " " + y + " " + z;
    }

    /**
     * @return the six block positions sharing a face with this one
     */
    public @NotNull java.util.List<LocationKey> neighbours() {
        return java.util.List.of(
                new LocationKey(world, x + 1, y, z),
                new LocationKey(world, x - 1, y, z),
                new LocationKey(world, x, y + 1, z),
                new LocationKey(world, x, y - 1, z),
                new LocationKey(world, x, y, z + 1),
                new LocationKey(world, x, y, z - 1)
        );
    }
}
