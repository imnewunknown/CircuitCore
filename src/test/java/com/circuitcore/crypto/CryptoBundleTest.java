package com.circuitcore.crypto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Checks the Converter payout notation parser.
 */
class CryptoBundleTest {

    @Test
    void parsesFullNotation() {
        CryptoBundle.Raw raw = CryptoBundle.parseRaw("minecraft:iron_ingot:4");
        assertEquals("iron_ingot", raw.material());
        assertEquals(4, raw.amount());
    }

    @Test
    void defaultsAmountToOne() {
        assertEquals(1, CryptoBundle.parseRaw("minecraft:redstone").amount());
        assertEquals("redstone", CryptoBundle.parseRaw("minecraft:redstone").material());
    }

    @Test
    void clampsLargeAmounts() {
        assertEquals(64, CryptoBundle.parseRaw("minecraft:gold_ingot:999").amount());
    }

    @Test
    void rejectsMalformed() {
        assertNull(CryptoBundle.parseRaw(""));
        assertNull(CryptoBundle.parseRaw("minecraft:iron_ingot:many"));
        assertNull(CryptoBundle.parseRaw("minecraft::4"));
    }
}
