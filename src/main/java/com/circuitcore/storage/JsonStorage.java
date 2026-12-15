package com.circuitcore.storage;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineManager;
import com.circuitcore.util.LocationKey;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * JSON persistence for placed machines.
 *
 * <p>Layout matches the design docs:</p>
 * <pre>
 * plugins/CircuitCore/machines/&lt;world&gt;.json
 * {"version":1,"machines":[{"id":"...","type":"compressor","x":10,"y":64,"z":-3,
 *   "energy":120.0,"progress":0.4,"inv":{}}]}
 * </pre>
 */
public final class JsonStorage {

    private final CircuitCore plugin;
    private final MachineManager machines;
    private final Path folder;
    private final Gson gson;
    private final Object writeLock = new Object();
    private final Set<String> knownWorlds = new LinkedHashSet<>();
    private BukkitTask autoSaveTask;

    public JsonStorage(@NotNull CircuitCore plugin, @NotNull MachineManager machines) {
        this.plugin = plugin;
        this.machines = machines;
        this.folder = plugin.getDataFolder().toPath().resolve("machines");
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .create();
    }

    /**
     * Reads every machine file. Unknown machine types are skipped with a warning.
     */
    public void loadAll() {
        if (!Files.isDirectory(folder)) {
            return;
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, "*.json")) {
            for (Path file : stream) {
                String fileName = file.getFileName().toString();
                String world = fileName.substring(0, fileName.length() - ".json".length());
                if (world.isBlank() || world.contains("/") || world.contains("\\")) {
                    plugin.getLogger().warning("Skipping invalid machine file: " + fileName);
                    continue;
                }
                loadWorld(file, world);
            }
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not read machine storage: " + exception.getMessage());
        }
    }

    private void loadWorld(Path file, String world) {
        MachineFile data;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            data = gson.fromJson(reader, MachineFile.class);
        } catch (Exception exception) {
            plugin.getLogger().warning("Could not parse " + file.getFileName() + ": "
                    + exception.getMessage());
            return;
        }

        if (data == null || data.machines == null) {
            return;
        }
        knownWorlds.add(world);
        if (data.version > MachineFile.CURRENT_VERSION) {
            plugin.getLogger().warning(file.getFileName() + " was written by a newer CircuitCore (v"
                    + data.version + "); trying anyway.");
        }

        int loaded = 0;
        int skipped = 0;
        for (MachineFile.MachineEntry entry : data.machines) {
            if (entry == null || entry.type == null) {
                skipped++;
                continue;
            }
            UUID id = parseUuid(entry.id);
            UUID owner = parseUuid(entry.owner);
            LocationKey location = new LocationKey(world, entry.x, entry.y, entry.z);
            MachineInstance instance = new MachineInstance(
                    id == null ? UUID.randomUUID() : id, entry.type, location, owner);

            instance.energy(entry.energy);
            instance.progress(entry.progress);
            instance.fuel(entry.fuel);
            instance.recipeId(entry.recipe);
            instance.upgradeLevel(entry.upgrade);
            instance.ioMode(entry.ioMode);
            if (entry.channel != null) {
                instance.channel(entry.channel);
            }
            instance.enabled(!entry.disabled);
            instance.locked(entry.locked);
            if (entry.fluidType != null) {
                instance.fluidType(entry.fluidType);
            }
            instance.fluidAmount(entry.fluidAmount);
            if (entry.inv != null) {
                for (Map.Entry<String, String> slot : entry.inv.entrySet()) {
                    try {
                        instance.inventory().put(Integer.parseInt(slot.getKey()), slot.getValue());
                    } catch (NumberFormatException ignored) {
                        // ignore malformed slots, the machine itself is still usable
                    }
                }
            }

            if (machines.addLoaded(instance)) {
                loaded++;
            } else {
                skipped++;
            }
        }

        if (loaded > 0 || skipped > 0) {
            plugin.getLogger().info("Loaded " + loaded + " machine(s) from " + world
                    + (skipped > 0 ? " (" + skipped + " skipped)" : ""));
        }
    }

    /**
     * Writes all machines synchronously. Called on disable and by {@code /cc debug machine save}.
     */
    public void saveAll() {
        writeToDisk(snapshot());
    }

    /**
     * Schedules an asynchronous write. The snapshot itself is taken on the calling thread so
     * no machine state is touched off the main thread.
     */
    public void saveAsync() {
        Map<String, MachineFile> snapshot = snapshot();
        if (!plugin.isEnabled()) {
            writeToDisk(snapshot);
            return;
        }
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> writeToDisk(snapshot));
    }

    /**
     * Starts the periodic save task.
     *
     * @param intervalMinutes minutes between saves, {@code 0} disables auto-save
     */
    public void startAutoSave(int intervalMinutes) {
        stopAutoSave();
        if (intervalMinutes <= 0) {
            return;
        }
        long period = intervalMinutes * 60L * 20L;
        autoSaveTask = Bukkit.getScheduler().runTaskTimer(plugin, this::saveAsync, period, period);
    }

    /**
     * Cancels the periodic save task, if running.
     */
    public void stopAutoSave() {
        if (autoSaveTask != null) {
            autoSaveTask.cancel();
            autoSaveTask = null;
        }
    }

    private Map<String, MachineFile> snapshot() {
        Map<String, MachineFile> byWorld = new LinkedHashMap<>();
        for (MachineInstance instance : machines.all()) {
            MachineFile file = byWorld.computeIfAbsent(instance.location().world(),
                    world -> new MachineFile(MachineFile.CURRENT_VERSION, new ArrayList<>()));
            file.machines.add(toEntry(instance));
        }
        return byWorld;
    }

    private static MachineFile.MachineEntry toEntry(MachineInstance instance) {
        Map<String, String> inventory = new LinkedHashMap<>();
        instance.inventory().forEach((slot, data) -> inventory.put(Integer.toString(slot), data));

        LocationKey location = instance.location();
        MachineFile.MachineEntry entry = new MachineFile.MachineEntry(
                instance.id().toString(),
                instance.typeId(),
                location.x(), location.y(), location.z(),
                instance.energy(),
                instance.progress(),
                instance.fuel(),
                instance.recipeId(),
                inventory,
                instance.owner() == null ? null : instance.owner().toString(),
                instance.upgradeLevel());
        entry.ioMode = instance.ioMode();
        entry.channel = instance.channel();
        entry.disabled = !instance.enabled();
        entry.locked = instance.locked();
        entry.fluidType = instance.fluidType();
        entry.fluidAmount = instance.fluidAmount();
        return entry;
    }

    private void writeToDisk(Map<String, MachineFile> files) {
        synchronized (writeLock) {
            try {
                Files.createDirectories(folder);
            } catch (IOException exception) {
                plugin.getLogger().severe("Could not create machine folder: " + exception.getMessage());
                return;
            }

            Set<String> worlds = new LinkedHashSet<>(knownWorlds);
            worlds.addAll(files.keySet());

            for (String world : worlds) {
                MachineFile data = files.get(world);
                if (data == null) {
                    data = new MachineFile(MachineFile.CURRENT_VERSION, new ArrayList<>());
                }
                Path target = folder.resolve(world + ".json");
                Path temporary = folder.resolve(world + ".json.tmp");
                try {
                    String json = gson.toJson(data);
                    try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                        writer.write(json);
                    }
                    moveIntoPlace(temporary, target);
                    knownWorlds.add(world);
                } catch (IOException exception) {
                    plugin.getLogger().severe("Could not save machines for "
                            + world + ": " + exception.getMessage());
                }
            }
        }
    }

    private static void moveIntoPlace(Path temporary, Path target) throws IOException {
        try {
            Files.move(temporary, target,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static UUID parseUuid(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
