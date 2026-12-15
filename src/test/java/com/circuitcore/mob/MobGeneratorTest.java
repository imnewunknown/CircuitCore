package com.circuitcore.mob;

import com.circuitcore.util.LocationKey;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Checks the Mob Generator entity markers.
 */
class MobGeneratorTest {

    @Test
    void markerRoundTrips() {
        LocationKey key = new LocationKey("world", 12, 64, -30);
        assertEquals(key, MobGenerator.parseMarker(MobGenerator.marker(key)));
    }

    @Test
    void rejectsBrokenMarkers() {
        assertNull(MobGenerator.parseMarker("world|1|2"));
        assertNull(MobGenerator.parseMarker("world|a|2|3"));
    }
}
