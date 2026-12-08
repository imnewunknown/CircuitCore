package com.circuitcore.command;

import com.circuitcore.CircuitCore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Handles {@code /circuitcore} (alias {@code /cc}) and its subcommands.
 */
public final class CircuitCoreCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("help", "info", "reload");

    private final CircuitCore plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public CircuitCoreCommand(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        String sub = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);

        switch (sub) {
            case "help" -> sendHelp(sender);
            case "info" -> sendInfo(sender);
            case "reload" -> reload(sender);
            default -> {
                sender.sendMessage(prefix().append(message("messages.unknown-subcommand",
                        "<red>Unknown subcommand: <white>%input%</white></red>", "%input%", args[0])));
                sendHelp(sender);
            }
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(prefix().append(message("messages.help-header", "<gray>Commands:</gray>")));

        List<String> lines = plugin.getConfig().getStringList("messages.help");
        if (lines.isEmpty()) {
            lines = List.of(
                    "<gray>/cc info <dark_gray>-</dark_gray> <white>Plugin information</white></gray>",
                    "<gray>/cc reload <dark_gray>-</dark_gray> <white>Reload configuration</white></gray>");
        }
        for (String line : lines) {
            sender.sendMessage(miniMessage.deserialize(line));
        }
    }

    private void sendInfo(CommandSender sender) {
        sender.sendMessage(prefix().append(message("messages.info",
                "<gray>CircuitCore <white>v%version%</white> <dark_gray>-</dark_gray> "
                        + "<gray>technology machines for Paper.</gray>")));
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission("circuitcore.admin")) {
            sender.sendMessage(prefix().append(message("messages.no-permission",
                    "<red>You don't have permission to do that.</red>")));
            return;
        }

        plugin.reloadConfig();
        sender.sendMessage(prefix().append(message("messages.reloaded",
                "<green>Configuration reloaded.</green>")));
        plugin.getLogger().info("Configuration reloaded by " + sender.getName());
    }

    private Component prefix() {
        String raw = plugin.getConfig().getString("messages.prefix", "");
        return miniMessage.deserialize(raw == null ? "" : raw);
    }

    private Component message(String path, String fallback, String... placeholders) {
        String raw = plugin.getConfig().getString(path, fallback);
        if (raw == null) {
            raw = fallback;
        }

        raw = raw.replace("%version%", plugin.pluginVersion());
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            raw = raw.replace(placeholders[i], placeholders[i + 1]);
        }
        return miniMessage.deserialize(raw);
    }

    @Override
    public @NotNull List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                               @NotNull String alias, @NotNull String[] args) {
        if (args.length != 1) {
            return List.of();
        }

        String current = args[0].toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String sub : SUBCOMMANDS) {
            if (!sub.startsWith(current)) {
                continue;
            }
            if (sub.equals("reload") && !sender.hasPermission("circuitcore.admin")) {
                continue;
            }
            result.add(sub);
        }
        return result;
    }
}
