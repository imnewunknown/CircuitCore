package com.circuitcore.machine;

import com.circuitcore.util.LocationKey;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks tank capacity, single-fluid locking and draining.
 */
class FluidTankTest {

    private MachineInstance tank() {
        return new MachineInstance(UUID.randomUUID(), "fluid_tank",
                new LocationKey("world", 0, 64, 0), null);
    }

    @Test
    void fillsUpToCapacity() {
        MachineInstance instance = tank();
        assertEquals(1000, FluidTank.insert(instance, "water", 1000, 1500));
        assertEquals(500, FluidTank.insert(instance, "water", 1000, 1500));
        assertEquals(0, FluidTank.insert(instance, "water", 1000, 1500));
        assertEquals("water", instance.fluidType());
        assertEquals(1500, instance.fluidAmount());
    }

    @Test
    void rejectsOtherFluids() {
        MachineInstance instance = tank();
        FluidTank.insert(instance, "water", 1000, 4000);
        assertEquals(0, FluidTank.insert(instance, "lava", 1000, 4000));
        assertEquals("water", instance.fluidType());
        assertEquals(1000, instance.fluidAmount());
    }

    @Test
    void drainClearsTypeWhenEmpty() {
        MachineInstance instance = tank();
        FluidTank.insert(instance, "lava", 2000, 4000);
        assertEquals(1000, FluidTank.drain(instance, 1000));
        assertEquals("lava", instance.fluidType());
        assertEquals(1000, FluidTank.drain(instance, 5000));
        assertTrue(instance.fluidType().isBlank());
        assertEquals(0, instance.fluidAmount());
    }
}
