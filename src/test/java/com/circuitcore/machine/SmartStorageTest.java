package com.circuitcore.machine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the Smart Storage machine identity.
 */
class SmartStorageTest {

    @Test
    void identifiesOnlyTheSmartStorageId() {
        assertTrue(SmartStorage.isSmartStorage("smart_storage"));
        assertFalse(SmartStorage.isSmartStorage("cargo_hub"));
    }
}
