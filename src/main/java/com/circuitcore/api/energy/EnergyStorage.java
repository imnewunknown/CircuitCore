package com.circuitcore.api.energy;

import org.jetbrains.annotations.NotNull;

/**
 * Public contract for anything that can hold Circuit Energy (CE).
 *
 * <p>All amounts are in CE and must stay within {@code 0..capacity()}. Implementations are
 * expected to be cheap; the energy network calls them several times per tick.</p>
 */
public interface EnergyStorage {

    /**
     * @return energy currently stored, in CE
     */
    double stored();

    /**
     * @return maximum energy this storage can hold, in CE
     */
    double capacity();

    /**
     * Inserts energy into this storage.
     *
     * @param ce       amount to insert, never negative
     * @param simulate when {@code true} no state is changed
     * @return the amount that was (or would be) accepted
     */
    double insert(double ce, boolean simulate);

    /**
     * Extracts energy from this storage.
     *
     * @param ce       amount to extract, never negative
     * @param simulate when {@code true} no state is changed
     * @return the amount that was (or could be) extracted
     */
    double extract(double ce, boolean simulate);

    /**
     * @return the free space left, in CE
     */
    default double free() {
        return Math.max(0.0, capacity() - stored());
    }

    /**
     * @return {@code true} when the storage is at capacity
     */
    default boolean isFull() {
        return free() <= 0.0;
    }

    /**
     * @return {@code true} when the storage holds no energy
     */
    default boolean isEmpty() {
        return stored() <= 0.0;
    }

    /**
     * @return a short human-readable form such as {@code 1200.0 / 4000.0 CE}
     */
    default @NotNull String display() {
        return String.format(java.util.Locale.ROOT, "%.1f / %.1f CE", stored(), capacity());
    }
}
