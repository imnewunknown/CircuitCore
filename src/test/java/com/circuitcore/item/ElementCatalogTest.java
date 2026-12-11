package com.circuitcore.item;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that the periodic table is complete and wired into the item catalogue.
 */
class ElementCatalogTest {

    @Test
    void periodicTableHasAll118Elements() {
        List<Element> elements = Element.all();
        assertEquals(118, elements.size(), "periodic table must have 118 elements");

        Set<String> ids = new HashSet<>();
        Set<String> symbols = new HashSet<>();
        Set<Integer> models = new HashSet<>();
        for (int index = 0; index < elements.size(); index++) {
            Element element = elements.get(index);
            assertEquals(index + 1, element.number(), "elements must be sorted by atomic number");
            assertTrue(ids.add(element.id()), "duplicate element id: " + element.id());
            assertTrue(symbols.add(element.symbol()), "duplicate symbol: " + element.symbol());
            assertTrue(models.add(element.key().customModelData()),
                    "duplicate custom model data: " + element.id());
            assertTrue(ItemKey.CATALOG.contains(element.key()),
                    "element missing from ItemKey.CATALOG: " + element.id());
        }
    }

    @Test
    void elementLookupsWork() {
        assertEquals("uranium", Element.bySymbol("U").orElseThrow().id());
        assertEquals("Iridium", Element.byId("iridium").orElseThrow().name());
        assertEquals(Element.Category.ACTINIDE, Element.bySymbol("U").orElseThrow().category());
        assertTrue(Element.bySymbol("Xx").isEmpty());
        assertTrue(Element.byId("unobtainium").isEmpty());
    }
}
