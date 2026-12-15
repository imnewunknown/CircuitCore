package com.circuitcore.storage;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Verifies that the on-disk JSON model round-trips without Bukkit.
 */
class MachineFileTest {

    private final Gson gson = new Gson();

    @Test
    void defaultsToCurrentVersion() {
        assertEquals(MachineFile.CURRENT_VERSION, new MachineFile().version);
    }

    @Test
    void roundTripsMachineEntries() {
        Map<String, String> inventory = new LinkedHashMap<>();
        inventory.put("0", "slot-payload");

        MachineFile file = new MachineFile();
        file.machines.add(new MachineFile.MachineEntry(
                "5f0d8b0a-0000-0000-0000-000000000001",
                "compressor", 10, 64, -3, 120.5, 0.4, 800.0, null, inventory,
                "5f0d8b0a-0000-0000-0000-000000000002", 2));
        file.machines.get(0).ioMode = 3;
        file.machines.get(0).channel = "base_1";
        file.machines.get(0).disabled = true;
        file.machines.get(0).locked = true;
        file.machines.get(0).fluidType = "water";
        file.machines.get(0).fluidAmount = 4000;

        MachineFile parsed = gson.fromJson(gson.toJson(file), MachineFile.class);

        assertNotNull(parsed);
        assertEquals(MachineFile.CURRENT_VERSION, parsed.version);
        assertEquals(1, parsed.machines.size());

        MachineFile.MachineEntry entry = parsed.machines.get(0);
        assertEquals(3, entry.ioMode);
        assertEquals("base_1", entry.channel);
        assertEquals(true, entry.disabled);
        assertEquals(true, entry.locked);
        assertEquals("water", entry.fluidType);
        assertEquals(4000, entry.fluidAmount);
        assertEquals("compressor", entry.type);
        assertEquals(10, entry.x);
        assertEquals(64, entry.y);
        assertEquals(-3, entry.z);
        assertEquals(120.5, entry.energy);
        assertEquals(0.4, entry.progress);
        assertEquals(800.0, entry.fuel);
        assertEquals("slot-payload", entry.inv.get("0"));
        assertEquals("5f0d8b0a-0000-0000-0000-000000000002", entry.owner);
        assertEquals(2, entry.upgrade);
    }

    @Test
    void toleratesMissingFields() {
        MachineFile parsed = gson.fromJson("{\"version\":1}", MachineFile.class);

        assertNotNull(parsed);
        assertEquals(1, parsed.version);
        assertEquals(0, parsed.machines.size());
    }
}
