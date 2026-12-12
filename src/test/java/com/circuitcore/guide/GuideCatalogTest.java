package com.circuitcore.guide;

import com.circuitcore.item.ItemKey;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Guards the guide against item ids that were renamed or removed.
 */
class GuideCatalogTest {

    private final Set<String> known = new HashSet<>();
    private final Set<ItemKey> keys = new HashSet<>(ItemKey.CATALOG);

    @Test
    void chainItemsExist() {
        assertItemsExist(GuideCatalog.CHAIN);
    }

    @Test
    void componentItemsExist() {
        assertItemsExist(GuideCatalog.COMPONENTS);
    }

    @Test
    void deviceItemsExist() {
        assertItemsExist(GuideCatalog.DEVICES);
    }

    @Test
    void gearItemsExist() {
        assertItemsExist(GuideCatalog.GEAR);
    }

    @Test
    void chainStartsAtRawCopperAndEndsAtTheMasterBoard() {
        List<String> chain = GuideCatalog.CHAIN;
        assertTrue(chain.contains("copper_plate"), "chain must refine copper");
        assertTrue(chain.indexOf("copper_plate") < chain.indexOf("copper_wire"),
                "wire comes after plate");
        assertTrue(chain.indexOf("basic_circuit_board") < chain.indexOf("advanced_circuit_board"),
                "basic board comes before the advanced board");
        assertTrue(chain.indexOf("advanced_circuit_board") < chain.indexOf("master_circuit_board"),
                "advanced board comes before the master board");
    }

    private void assertItemsExist(List<String> ids) {
        known.clear();
        for (ItemKey key : keys) {
            known.add(key.id());
        }
        for (String id : ids) {
            assertTrue(known.contains(id), "Guide references unknown item id: " + id);
        }
    }
}
