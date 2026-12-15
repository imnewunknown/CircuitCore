package com.circuitcore;

import com.circuitcore.command.CircuitCoreCommand;
import com.circuitcore.core.ConfigManager;
import com.circuitcore.core.CraftingService;
import com.circuitcore.core.TickService;
import com.circuitcore.cargo.CargoService;
import com.circuitcore.device.DeviceService;
import com.circuitcore.energy.EnergyNetworkManager;
import com.circuitcore.item.ItemRegistry;
import com.circuitcore.listener.BackpackListener;
import com.circuitcore.listener.BlockBreakListener;
import com.circuitcore.listener.BlockPlaceListener;
import com.circuitcore.listener.ChunkListener;
import com.circuitcore.listener.DeviceGuiListener;
import com.circuitcore.listener.DnaListener;
import com.circuitcore.listener.GuideListener;
import com.circuitcore.listener.GuiListener;
import com.circuitcore.listener.MachineInteractListener;
import com.circuitcore.listener.PlannedBlockListener;
import com.circuitcore.listener.PortableDeviceListener;
import com.circuitcore.listener.ResearchListener;
import com.circuitcore.listener.StorageListener;
import com.circuitcore.listener.WorkbenchListener;
import com.circuitcore.machine.MachineManager;
import com.circuitcore.machine.HologramService;
import com.circuitcore.research.ResearchService;
import com.circuitcore.storage.JsonStorage;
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

    private ConfigManager configManager;
    private ItemRegistry itemRegistry;
    private MachineManager machineManager;
    private HologramService holograms;
    private EnergyNetworkManager energyManager;
    private com.circuitcore.energy.WirelessService wirelessService;
    private DeviceService deviceService;
    private CargoService cargoService;
    private JsonStorage storage;
    private TickService tickService;
    private CraftingService craftingService;
    private ResearchService researchService;
    private com.circuitcore.cosmetic.FlyingCarpet flyingCarpet;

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
        configManager = new ConfigManager(this);
        itemRegistry = new ItemRegistry(this);
        machineManager = new MachineManager(this, itemRegistry);
        holograms = new HologramService(this);
        energyManager = new EnergyNetworkManager(this, machineManager);
        wirelessService = new com.circuitcore.energy.WirelessService(this);
        deviceService = new DeviceService(this);
        cargoService = new CargoService(this);
        researchService = new ResearchService(this);
        flyingCarpet = new com.circuitcore.cosmetic.FlyingCarpet(this);

        storage = new JsonStorage(this, machineManager);
        storage.loadAll();

        tickService = new TickService(this, machineManager, energyManager, configManager);

        registerListeners();
        registerCommands();

        craftingService = new CraftingService(this, itemRegistry);
        craftingService.register();
        craftingService.registerVanillaRecipes();

        tickService.start();
        storage.startAutoSave(configManager.saveIntervalMinutes());

        getLogger().info("CircuitCore v" + pluginVersion() + " enabled ("
                + itemRegistry.size() + " items, " + machineManager.types().size()
                + " machine types, " + machineManager.count() + " placed).");
    }

    @Override
    public void onDisable() {
        if (flyingCarpet != null) {
            flyingCarpet.releaseAll();
        }
        if (holograms != null) {
            holograms.clear();
        }
        if (tickService != null) {
            tickService.stop();
        }
        if (craftingService != null) {
            craftingService.unregister();
        }
        if (storage != null) {
            storage.stopAutoSave();
            storage.saveAll();
        }
        getLogger().info("CircuitCore disabled.");
        instance = null;
    }

    /**
     * Re-reads config and applies every setting that can change at runtime.
     */
    public void reloadSettings() {
        configManager.reload();
        tickService.restart(configManager.tickPeriod());
        storage.startAutoSave(configManager.saveIntervalMinutes());
        holograms.reload();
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

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new BlockPlaceListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockBreakListener(this), this);
        getServer().getPluginManager().registerEvents(new ChunkListener(this), this);
        getServer().getPluginManager().registerEvents(new MachineInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new PortableDeviceListener(this), this);
        getServer().getPluginManager().registerEvents(new GuiListener(), this);
        getServer().getPluginManager().registerEvents(new DeviceGuiListener(), this);
        getServer().getPluginManager().registerEvents(new GuideListener(this), this);
        getServer().getPluginManager().registerEvents(new WorkbenchListener(), this);
        getServer().getPluginManager().registerEvents(new ResearchListener(), this);
        getServer().getPluginManager().registerEvents(new StorageListener(), this);
        getServer().getPluginManager().registerEvents(new BackpackListener(this), this);
        getServer().getPluginManager().registerEvents(new DnaListener(this), this);
        getServer().getPluginManager().registerEvents(new PlannedBlockListener(this), this);
    }

    /**
     * @return typed config access
     */
    public @NotNull ConfigManager configManager() {
        return configManager;
    }

    /**
     * @return the item catalog
     */
    public @NotNull ItemRegistry itemRegistry() {
        return itemRegistry;
    }

    /**
     * @return placed machine registry
     */
    public @NotNull MachineManager machineManager() {
        return machineManager;
    }

    /**
     * @return floating machine labels
     */
    public @NotNull HologramService holograms() {
        return holograms;
    }

    /**
     * @return JSON persistence for machines
     */
    public @NotNull JsonStorage storage() {
        return storage;
    }

    /**
     * @return the cable network cache and energy tick logic
     */
    public @NotNull EnergyNetworkManager energyManager() {
        return energyManager;
    }

    public @NotNull com.circuitcore.energy.WirelessService wirelessService() {
        return wirelessService;
    }

    /**
     * @return device behaviour and portable device ids
     */
    public @NotNull DeviceService deviceService() {
        return deviceService;
    }

    /**
     * @return the cargo network that collects finished machine output
     */
    public @NotNull CargoService cargoService() {
        return cargoService;
    }

    /**
     * @return the global tick loop
     */
    public @NotNull TickService tickService() {
        return tickService;
    }

    /**
     * @return the Flying Carpet flight service
     */
    public @NotNull com.circuitcore.cosmetic.FlyingCarpet flyingCarpet() {
        return flyingCarpet;
    }

    /**
     * @return the Circuit Workbench recipe catalog
     */
    public @NotNull CraftingService craftingService() {
        return craftingService;
    }

    /**
     * @return per-player guide research state
     */
    public @NotNull ResearchService research() {
        return researchService;
    }

    /**
     * @return the plugin version declared in plugin.yml.
     */
    public @NotNull String pluginVersion() {
        return getPluginMeta().getVersion();
    }
}
