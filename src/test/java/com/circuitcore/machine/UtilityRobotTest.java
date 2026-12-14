package com.circuitcore.machine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the robot module ids used by the dock.
 */
class UtilityRobotTest {

    @Test
    void recognisesEveryModule() {
        assertTrue(UtilityRobot.isModule(UtilityRobot.MODULE_FARMING));
        assertTrue(UtilityRobot.isModule(UtilityRobot.MODULE_WOODCUTTING));
        assertTrue(UtilityRobot.isModule(UtilityRobot.MODULE_MINING));
        assertTrue(UtilityRobot.isModule(UtilityRobot.MODULE_SORTING));
        assertFalse(UtilityRobot.isModule("machine_upgrade"));
        assertFalse(UtilityRobot.isModule(null));
    }

    @Test
    void modulesHaveNames() {
        assertEquals("Farming", UtilityRobot.moduleName(UtilityRobot.MODULE_FARMING));
        assertEquals("Mining", UtilityRobot.moduleName(UtilityRobot.MODULE_MINING));
    }
}
