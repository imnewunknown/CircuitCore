package com.circuitcore.gui;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Guards the hand-written GUI slot tables against inventory-size mistakes.
 *
 * <p>Bukkit silently rejects slots outside the inventory size at runtime, which used to
 * break the workbench when its grid was enlarged without resizing the inventory.</p>
 */
class GuiLayoutTest {

    @Test
    void workbenchSlotsFitInventory() throws Exception {
        int size = staticInt(WorkbenchGui.class, "SIZE");
        int result = staticInt(WorkbenchGui.class, "RESULT_SLOT");
        int help = staticInt(WorkbenchGui.class, "HELP_SLOT");
        int[] grid = staticInts(WorkbenchGui.class, "GRID_SLOTS");

        assertTrue(result >= 0 && result < size, "result slot outside inventory");
        assertTrue(help >= 0 && help < size, "help slot outside inventory");
        for (int slot : grid) {
            assertTrue(slot >= 0 && slot < size, "grid slot " + slot + " outside " + size);
        }
    }

    @Test
    void guideNavigationSlotsFitInventory() throws Exception {
        int size = staticInt(GuideGui.class, "SIZE");
        for (String name : new String[]{"BACK_SLOT", "CLOSE_SLOT", "SETTINGS_SLOT",
                "COMMANDS_SLOT"}) {
            int slot = staticInt(GuideGui.class, name);
            assertTrue(slot >= 0 && slot < size, name + " outside " + size);
        }
        int[] content = staticInts(GuideGui.class, "CONTENT");
        int[] grid = staticInts(GuideGui.class, "GRID");
        for (int slot : content) {
            assertTrue(slot >= 0 && slot < size, "guide content slot " + slot + " outside " + size);
        }
        for (int slot : grid) {
            assertTrue(slot >= 0 && slot < size, "guide grid slot " + slot + " outside " + size);
        }
    }

    @Test
    void machineSlotsMapToTheRightInstanceIndices() {
        // Assembler: 12 inputs, 1 output, so the output follows the inputs in the panel
        // but its instance index is still the first slot after all 12 inputs.
        assertEquals(0, MachineGui.instanceSlot(0, 12, 1));
        assertEquals(8, MachineGui.instanceSlot(8, 12, 1));
        assertEquals(11, MachineGui.instanceSlot(11, 12, 1));
        assertEquals(12, MachineGui.instanceSlot(12, 12, 1));
        assertEquals(-1, MachineGui.instanceSlot(13, 12, 1));
        assertEquals(-1, MachineGui.instanceSlot(18, 12, 1));

        // Solder Station: 9 inputs, 2 outputs keeps the classic second-row layout.
        assertEquals(9, MachineGui.instanceSlot(9, 9, 2));
        assertEquals(10, MachineGui.instanceSlot(10, 9, 2));
        assertEquals(-1, MachineGui.instanceSlot(11, 9, 2));
        assertEquals(-1, MachineGui.instanceSlot(3, 3, 3));

        // Finders have no inputs and start their nine outputs at panel slot 9.
        assertEquals(-1, MachineGui.instanceSlot(8, 0, 9));
        assertEquals(0, MachineGui.instanceSlot(9, 0, 9));
        assertEquals(8, MachineGui.instanceSlot(17, 0, 9));
        assertEquals(-1, MachineGui.instanceSlot(18, 0, 9));
    }

    private static int staticInt(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(null);
    }

    private static int[] staticInts(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return (int[]) field.get(null);
    }
}
