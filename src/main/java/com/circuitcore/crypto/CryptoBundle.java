package com.circuitcore.crypto;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * One configurable Converter payout, written as {@code minecraft:iron_ingot:4}.
 */
public record CryptoBundle(@NotNull Material material, int amount) {

    /**
     * The material name and amount before Bukkit resolves the material.
     */
    public record Raw(@NotNull String material, int amount) {
    }

    /**
     * @return the parsed bundle, or {@code null} for a malformed or unknown material
     */
    public static @Nullable CryptoBundle parse(@Nullable String raw) {
        Raw parts = parseRaw(raw);
        if (parts == null) {
            return null;
        }
        Material material = Material.matchMaterial(parts.material().toUpperCase(Locale.ROOT));
        if (material == null || material.isAir()) {
            return null;
        }
        return new CryptoBundle(material, parts.amount());
    }

    /**
     * Splits {@code namespace:material:amount} without touching the Bukkit material registry.
     */
    public static @Nullable Raw parseRaw(@Nullable String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String[] parts = raw.trim().split(":");
        if (parts.length < 2) {
            return null;
        }
        String materialName = parts[0].equalsIgnoreCase("minecraft")
                ? parts[1] : parts[0];
        int amount = 1;
        if (parts.length >= 3) {
            try {
                amount = Integer.parseInt(parts[2]);
            } catch (NumberFormatException exception) {
                return null;
            }
        } else if (parts.length == 2) {
            try {
                amount = Integer.parseInt(parts[1]);
                materialName = parts[0];
            } catch (NumberFormatException ignored) {
                // parts[1] is the material name, keep amount 1.
            }
        }
        if (materialName.isBlank()) {
            return null;
        }
        return new Raw(materialName, Math.max(1, Math.min(64, amount)));
    }
}
