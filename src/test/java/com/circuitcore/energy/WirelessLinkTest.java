package com.circuitcore.energy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the pure wireless link math.
 */
class WirelessLinkTest {

    @Test
    void lossIsAppliedToDeliveredEnergy() {
        assertEquals(80.0, WirelessLink.delivered(100.0, 0.2), 1.0e-9);
        assertEquals(100.0, WirelessLink.delivered(100.0, 0.0), 1.0e-9);
        assertEquals(0.0, WirelessLink.delivered(100.0, 1.0), 1.0e-9);
    }

    @Test
    void extractedRespectsStorageAndRate() {
        assertEquals(256.0, WirelessLink.extracted(10_000.0, 256.0, 1), 1.0e-9);
        assertEquals(512.0, WirelessLink.extracted(10_000.0, 256.0, 2), 1.0e-9);
        assertEquals(120.0, WirelessLink.extracted(120.0, 256.0, 1), 1.0e-9);
    }

    @Test
    void rangeRequiresTheSameWorldAndRadius() {
        assertTrue(WirelessLink.inRange("world", 0, 64, 0, "world", 10, 64, 0, 32));
        assertFalse(WirelessLink.inRange("world", 0, 64, 0, "world", 40, 64, 0, 32));
        assertFalse(WirelessLink.inRange("world", 0, 64, 0, "nether", 0, 64, 0, 32));
    }
}
