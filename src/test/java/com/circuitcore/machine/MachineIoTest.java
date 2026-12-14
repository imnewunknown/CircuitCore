package com.circuitcore.machine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the auto I/O mode cycle and labels.
 */
class MachineIoTest {

    @Test
    void cyclesThroughEveryModeAndWraps() {
        int mode = MachineIo.OFF;
        mode = MachineIo.cycle(mode);
        assertEquals(MachineIo.PUSH, mode);
        mode = MachineIo.cycle(mode);
        assertEquals(MachineIo.PULL, mode);
        mode = MachineIo.cycle(mode);
        assertEquals(MachineIo.BOTH, mode);
        mode = MachineIo.cycle(mode);
        assertEquals(MachineIo.OFF, mode);
    }

    @Test
    void modesHaveLabels() {
        assertEquals("Off", MachineIo.name(MachineIo.OFF));
        assertTrue(MachineIo.name(MachineIo.PUSH).contains("Push"));
        assertTrue(MachineIo.name(MachineIo.PULL).contains("Pull"));
        assertTrue(MachineIo.name(MachineIo.BOTH).contains("Push"));
    }
}
