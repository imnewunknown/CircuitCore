package com.circuitcore.machine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks signal channel names and ids.
 */
class SignalLinkTest {

    @Test
    void normalizesChannelNames() {
        assertEquals("base_1", SignalLink.normalize(" Base 1 "));
        assertEquals("default", SignalLink.normalize("   "));
        assertEquals("a".repeat(24), SignalLink.normalize("a".repeat(40)));
    }

    @Test
    void recognisesSignalIds() {
        assertTrue(SignalLink.supports(SignalLink.SENDER));
        assertFalse(SignalLink.supports(SignalLink.RECEIVER));
        assertTrue(SignalLink.isPanel(SignalLink.PANEL));
    }
}
