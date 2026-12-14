package com.circuitcore.machine;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the upgrade math and which machines accept upgrades.
 */
class MachineUpgradesTest {

    private static MachineInstance instance(int level) {
        MachineInstance instance = new MachineInstance(UUID.randomUUID(), "compressor",
                new com.circuitcore.util.LocationKey("world", 0, 64, 0), null);
        instance.upgradeLevel(level);
        return instance;
    }

    @Test
    void levelZeroKeepsBaseValues() {
        MachineInstance instance = instance(0);
        assertEquals(1.0, MachineUpgrades.speed(instance));
        assertEquals(1.0, MachineUpgrades.capacity(instance));
        assertEquals(1000.0, MachineUpgrades.capacity(instance, MachineType.COMPRESSOR));
    }

    @Test
    void levelsScaleSpeedAndCapacity() {
        MachineInstance instance = instance(3);
        assertEquals(1.75, MachineUpgrades.speed(instance), 1.0e-9);
        assertEquals(2.5, MachineUpgrades.capacity(instance), 1.0e-9);
        assertEquals(2500.0, MachineUpgrades.capacity(instance, MachineType.COMPRESSOR), 1.0e-9);
    }

    @Test
    void levelsAreClampedToTheMaximum() {
        MachineInstance instance = instance(9);
        assertEquals(MachineUpgrades.MAX_LEVEL, instance.upgradeLevel());

        instance.upgradeLevel(-4);
        assertEquals(0, instance.upgradeLevel());
    }

    @Test
    void onlyMachinesWithBuffersAndNoCablesAcceptUpgrades() {
        assertTrue(MachineUpgrades.supports(MachineType.COMPRESSOR));
        assertTrue(MachineUpgrades.supports(MachineType.BATTERY_BANK));
        assertFalse(MachineUpgrades.supports(MachineType.CABLE_COPPER));
        assertFalse(MachineUpgrades.supports(MachineType.WORKBENCH));
        assertFalse(MachineUpgrades.supports(MachineType.RESEARCH_TABLE));
    }
}
