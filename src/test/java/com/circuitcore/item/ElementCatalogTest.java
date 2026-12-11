package com.circuitcore.item;

import com.circuitcore.recipe.ProcessingRecipe;
import com.circuitcore.recipe.RecipeRegistry;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that the curated periodic table is complete and wired into the item catalogue
 * and the chemistry chain.
 */
class ElementCatalogTest {

    @Test
    void periodicTableHasTheTwentyFiveFamousElements() {
        List<Element> elements = Element.all();
        assertEquals(25, elements.size(), "the curated table must have 25 elements");

        Set<String> ids = new HashSet<>();
        Set<String> symbols = new HashSet<>();
        Set<Integer> models = new HashSet<>();
        int previousNumber = 0;
        for (Element element : elements) {
            assertTrue(element.number() > previousNumber,
                    "elements must be sorted by atomic number: " + element.id());
            previousNumber = element.number();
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
        assertEquals(92, Element.bySymbol("U").orElseThrow().number());
        assertTrue(Element.bySymbol("Xx").isEmpty());
        assertTrue(Element.byId("unobtainium").isEmpty());
    }

    @Test
    void everyElementIsProducedByTheChemicalExtractor() {
        RecipeRegistry registry = new RecipeRegistry();
        Set<ItemKey> outputs = new HashSet<>();
        for (ProcessingRecipe recipe : registry.forMachine("chemical_extractor")) {
            outputs.add(recipe.output());
        }
        for (Element element : Element.all()) {
            assertTrue(outputs.contains(element.key()),
                    "no chemical extractor recipe for " + element.id());
        }
    }
}
