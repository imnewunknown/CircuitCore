package com.circuitcore;

import com.circuitcore.command.CircuitCoreCommand;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * CircuitCore main plugin class.
 *
 * <p>Technology machines, energy and progression for Paper servers.</p>
 */
public final class CircuitCore extends JavaPlugin {

    private static @Nullable CircuitCore instance;

    /**
     * @return the active plugin instance, or {@code null} while disabled.
     */
    public static @Nullable CircuitCore get() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        registerCommands();

        getLogger().info("CircuitCore v" + pluginVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("CircuitCore disabled.");
        instance = null;
    }

    private void registerCommands() {
        PluginCommand command = getCommand("circuitcore");
        if (command == null) {
            getLogger().severe("Command 'circuitcore' is missing from plugin.yml!");
            return;
        }

        CircuitCoreCommand executor = new CircuitCoreCommand(this);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }

    /**
     * @return the plugin version declared in plugin.yml.
     */
    public @NotNull String pluginVersion() {
        return getPluginMeta().getVersion();
    }
}
