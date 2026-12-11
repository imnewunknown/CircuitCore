package com.circuitcore.gui;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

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
