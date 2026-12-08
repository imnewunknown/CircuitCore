package com.circuitcore.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

/**
 * Small MiniMessage helpers shared by commands, GUIs and listeners.
 */
public final class Text {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private Text() {
    }

    /**
     * @return the parsed MiniMessage string
     */
    public static @NotNull Component parse(@NotNull String value) {
        return MINI_MESSAGE.deserialize(value);
    }

    /**
     * Reads a message from {@code config.yml} and substitutes {@code %key%} placeholders.
     *
     * @param plugin       plugin providing the config
     * @param path         config path
     * @param fallback     value used when the config key is missing
     * @param placeholders alternating placeholder/value pairs
     */
    public static @NotNull Component message(@NotNull Plugin plugin, @NotNull String path,
                                             @NotNull String fallback, String... placeholders) {
        String raw = plugin.getConfig().getString(path, fallback);
        if (raw == null) {
            raw = fallback;
        }
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            raw = raw.replace(placeholders[i], placeholders[i + 1]);
        }
        return MINI_MESSAGE.deserialize(raw);
    }
}
