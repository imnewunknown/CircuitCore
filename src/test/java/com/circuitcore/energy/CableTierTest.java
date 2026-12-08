package com.circuitcore.energy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CableTierTest {

    @Test
    void mapsEveryCableId() {
        assertEquals(CableTier.COPPER, CableTier.of("cable_copper").orElseThrow());
        assertEquals(CableTier.IRON, CableTier.of("cable_iron").orElseThrow());
        assertEquals(CableTier.GOLD, CableTier.of("cable_gold").orElseThrow());
        assertEquals(CableTier.DIAMOND, CableTier.of("cable_diamond").orElseThrow());
    }

    @Test
    void ignoresNonCables() {
        assertTrue(CableTier.of("compressor").isEmpty());
        assertFalse(CableTier.isCable("battery_bank"));
    }

    @Test
    void throughputMatchesDesign() {
        assertEquals(128.0, CableTier.COPPER.throughputPerTick());
        assertEquals(512.0, CableTier.IRON.throughputPerTick());
        assertEquals(2048.0, CableTier.GOLD.throughputPerTick());
        assertEquals(8192.0, CableTier.DIAMOND.throughputPerTick());
    }
}
