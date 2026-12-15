package com.circuitcore.storage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON model of one {@code machines/<world>.json} file.
 *
 * <p>Plain mutable fields keep Gson happy and avoid pulling Bukkit types into the data
 * model, which also makes the format unit-testable.</p>
 */
public final class MachineFile {

    public static final int CURRENT_VERSION = 5;

    public int version = CURRENT_VERSION;
    public List<MachineEntry> machines = new ArrayList<>();

    public MachineFile() {
    }

    public MachineFile(int version, List<MachineEntry> machines) {
        this.version = version;
        this.machines = new ArrayList<>(machines);
    }

    /**
     * Persisted state of a single machine.
     */
    public static final class MachineEntry {

        public String id;
        public String type;
        public int x;
        public int y;
        public int z;
        public double energy;
        public double progress;
        public double fuel;
        public String recipe;
        public Map<String, String> inv = new LinkedHashMap<>();
        public String owner;
        public int upgrade;
        public int ioMode;
        public String channel = "";
        public boolean disabled;
        public boolean locked;
        public String fluidType = "";
        public int fluidAmount;

        public MachineEntry() {
        }

        public MachineEntry(String id, String type, int x, int y, int z,
                            double energy, double progress, double fuel,
                            Map<String, String> inv, String owner) {
            this(id, type, x, y, z, energy, progress, fuel, null, inv, owner);
        }

        public MachineEntry(String id, String type, int x, int y, int z,
                            double energy, double progress, double fuel, String recipe,
                            Map<String, String> inv, String owner) {
            this(id, type, x, y, z, energy, progress, fuel, recipe, inv, owner, 0);
        }

        public MachineEntry(String id, String type, int x, int y, int z,
                            double energy, double progress, double fuel, String recipe,
                            Map<String, String> inv, String owner, int upgrade) {
            this.id = id;
            this.type = type;
            this.x = x;
            this.y = y;
            this.z = z;
            this.energy = energy;
            this.progress = progress;
            this.fuel = fuel;
            this.recipe = recipe;
            this.inv = new LinkedHashMap<>(inv);
            this.owner = owner;
            this.upgrade = upgrade;
        }
    }
}
