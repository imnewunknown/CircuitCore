package com.circuitcore.item;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Head skins used by the head-based cables, finders and the cargo hub.
 *
 * <p>Minecraft has no coloured cable block, so these machines are player heads. Each entry
 * carries a real skin texture (a signed {@code textures} property) instead of a head owner
 * name, so the look works even when Mojang's name lookup is slow or offline. The texture is
 * the ore or block the item represents, which makes a cable run or a row of finders readable
 * at a glance.</p>
 *
 * <p>Server owners can still override the model with a resource pack through the item's
 * custom model data (cables use {@code 1001}-{@code 1004}).</p>
 */
public final class Heads {

    /**
     * A skin texture: the fake profile UUID plus the base64 {@code textures} property.
     */
    public record Texture(@NotNull String uuid, @NotNull String value) {
    }

    private static final Map<String, Texture> TEXTURES = Map.ofEntries(
            Map.entry("cable_copper", new Texture(
                    "024c6eae-1c38-44a1-8476-b49e4a6a2119",
                    "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWFiNWY5MjQzMjc5NjYxMTMzM2FmNmQ1YjQ1YTI1MzE3ODBmY2EyN2IwZGU1ZGQyZWRkNDI0ZjMzMGIzNTVjNSJ9fX0=")),
            Map.entry("cable_iron", new Texture(
                    "122a4458-9888-41c5-996f-33a7afa354c7",
                    "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDZhNWRhNWE0ZDJiODIxM2IyZTk4ZTJjNWJlNWJkODlhNWM3OTE0OTJjYTdjNDZjMTc0ZDlhMTM3NmYwNTAzZCJ9fX0=")),
            Map.entry("cable_gold", new Texture(
                    "0019aa3d-b677-415f-a2e5-8edf2036eb0c",
                    "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTdmNTdlN2FhOGRlODY1OTFiYjBiYzUyY2JhMzBhNDlkOTMxYmZhYmJkNDdiYmM4MGJkZDY2MjI1MTM5MjE2MSJ9fX0=")),
            Map.entry("cable_diamond", new Texture(
                    "08d04f58-36b0-4521-b13b-416aec183692",
                    "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGJmYzdmYTRlNzRiNmU0MDFhZTA2NDE0OGFlNWU3NjhiODkzZjFkOTI5N2Y4NzQ3NTEwMWY3MjI1YTJhNWE2YSJ9fX0=")),
            Map.entry("cargo_hub", new Texture(
                    "4599b98f-9861-52ef-b792-a5884519edf3",
                    "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTI4MGQ5ZTVhNGE0Yzk4YWYwYWU5NGNmMTA5ODA4YTkxZDBhODBiNWNkM2ZiYmZmZGY2NGFkNTkyNDIxMGVkNyJ9fX0=")),
            Map.entry("stone_finder_basic", stone()),
            Map.entry("stone_finder_advanced", stone()),
            Map.entry("coal_finder_basic", coal()),
            Map.entry("coal_finder_advanced", coal()),
            Map.entry("copper_finder_basic", copper()),
            Map.entry("copper_finder_advanced", copper()),
            Map.entry("iron_finder_basic", iron()),
            Map.entry("iron_finder_advanced", iron()),
            Map.entry("quartz_finder_basic", quartz()),
            Map.entry("quartz_finder_advanced", quartz()),
            Map.entry("redstone_finder_basic", redstone()),
            Map.entry("redstone_finder_advanced", redstone()),
            Map.entry("lapis_finder_basic", lapis()),
            Map.entry("lapis_finder_advanced", lapis()),
            Map.entry("gold_finder_basic", gold()),
            Map.entry("gold_finder_advanced", gold()),
            Map.entry("diamond_finder_basic", diamond()),
            Map.entry("diamond_finder_advanced", diamond()),
            Map.entry("emerald_finder_basic", emerald()),
            Map.entry("emerald_finder_advanced", emerald())
    );

    private Heads() {
    }

    private static @NotNull Texture stone() {
        return new Texture("1307a172-64ac-4d4d-8c44-1decdbf11d89",
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjlmMjc3NzNmMDhkY2M2ODU0NzNhMjFmNjQ3NmZlYjZhYWQ4OWFjMjRhMTNmMDRlZjYzNjkyYjlhYzlmZWE5MCJ9fX0=");
    }

    private static @NotNull Texture coal() {
        return new Texture("88fef717-958e-45f6-8fd6-9ddfa70a35bb",
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTY3YjQ3ZmJkMzdjNmQ5ZDhkMjJkOTczZTcyOTBlODA4NTJlOTI2NmEwNzZmYjdhYjIxNWFmZTkxYjgxZWQ2YyJ9fX0=");
    }

    private static @NotNull Texture copper() {
        return new Texture("024c6eae-1c38-44a1-8476-b49e4a6a2119",
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWFiNWY5MjQzMjc5NjYxMTMzM2FmNmQ1YjQ1YTI1MzE3ODBmY2EyN2IwZGU1ZGQyZWRkNDI0ZjMzMGIzNTVjNSJ9fX0=");
    }

    private static @NotNull Texture iron() {
        return new Texture("122a4458-9888-41c5-996f-33a7afa354c7",
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDZhNWRhNWE0ZDJiODIxM2IyZTk4ZTJjNWJlNWJkODlhNWM3OTE0OTJjYTdjNDZjMTc0ZDlhMTM3NmYwNTAzZCJ9fX0=");
    }

    private static @NotNull Texture gold() {
        return new Texture("0019aa3d-b677-415f-a2e5-8edf2036eb0c",
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTdmNTdlN2FhOGRlODY1OTFiYjBiYzUyY2JhMzBhNDlkOTMxYmZhYmJkNDdiYmM4MGJkZDY2MjI1MTM5MjE2MSJ9fX0=");
    }

    private static @NotNull Texture diamond() {
        return new Texture("08d04f58-36b0-4521-b13b-416aec183692",
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGJmYzdmYTRlNzRiNmU0MDFhZTA2NDE0OGFlNWU3NjhiODkzZjFkOTI5N2Y4NzQ3NTEwMWY3MjI1YTJhNWE2YSJ9fX0=");
    }

    private static @NotNull Texture emerald() {
        return new Texture("02af2683-c3fb-4a9c-8f4c-d11e96164c61",
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmMwZTZkOWUyNDI3MzU0ODE5MThjNWZkMTQ0OThiZDc2MGJiOWY0ZmY2NDMwYWQ0Njk2YjM4ZThhODgzZGE5NyJ9fX0=");
    }

    private static @NotNull Texture lapis() {
        return new Texture("4e492663-4445-474d-b0c9-e7590cb42186",
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODZmNDc2ODcxZWQyM2Y3OWU3YjlkNDk1NDg5ODg3ZTI0NGM2MTljNWUxOWU0MWNmOTViMjcxYTJlYmU3NSJ9fX0=");
    }

    private static @NotNull Texture redstone() {
        return new Texture("372bf82b-4e7b-4db1-ba81-675815f82ae5",
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmI3OGZhNWRlZmU3MmRlYmNkOWM3NmFiOWY0ZTExNDI1MDQ3OWJiOWI0NGY0Mjg4N2JiZjZmNzM4NjEyYiJ9fX0=");
    }

    private static @NotNull Texture quartz() {
        return new Texture("10df7ad8-ce49-4132-9434-99e6c465a313",
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDNiNTAwMWE2NzAwN2E5M2FkZTY2NTkxNzVlOTA1NGE5Mjk3NmIwODdmYzYyOWYwNDJiY2Q1N2U3NzU3NjQ2YSJ9fX0=");
    }

    /**
     * @return the skin texture for a head item, or {@code null} for other items
     */
    public static @Nullable Texture textureFor(@NotNull String id) {
        return TEXTURES.get(id.toLowerCase(Locale.ROOT));
    }

    /**
     * Builds a Paper profile carrying the item's embedded skin texture.
     *
     * @return the profile, or {@code null} when the id has no head texture
     */
    public static @Nullable PlayerProfile profileFor(@NotNull String id) {
        Texture texture = textureFor(id);
        if (texture == null) {
            return null;
        }
        PlayerProfile profile = Bukkit.createProfile(UUID.fromString(texture.uuid()));
        profile.setProperty(new ProfileProperty("textures", texture.value()));
        return profile;
    }

    /**
     * Makes sure a placed head block carries the expected skin. Used when a legacy block is
     * converted or a chunk is repaired after an update.
     *
     * @return {@code true} when the block was changed
     */
    public static boolean ensureBlock(@NotNull Block block, @NotNull String id) {
        Texture texture = textureFor(id);
        if (texture == null) {
            return false;
        }
        if (block.getType() != Material.PLAYER_HEAD) {
            block.setType(Material.PLAYER_HEAD, false);
        }
        if (!(block.getState() instanceof Skull skull)) {
            return false;
        }
        PlayerProfile current = skull.getPlayerProfile();
        boolean textured = current != null && current.getProperties().stream()
                .anyMatch(property -> "textures".equals(property.getName()));
        if (textured) {
            return false;
        }
        PlayerProfile profile = profileFor(id);
        if (profile == null) {
            return false;
        }
        skull.setPlayerProfile(profile);
        return skull.update(true, false);
    }
}
