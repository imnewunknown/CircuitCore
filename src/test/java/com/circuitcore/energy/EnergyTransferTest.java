package com.circuitcore.energy;

import com.circuitcore.api.energy.EnergyStorage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnergyTransferTest {

    @Test
    void movesEnergyIntoFreeCapacity() {
        FakeStorage source = new FakeStorage(100.0, 1000.0);
        FakeStorage sink = new FakeStorage(0.0, 50.0);

        double moved = EnergyTransfer.move(List.of(source), List.of(sink), 100.0);

        assertEquals(50.0, moved);
        assertEquals(50.0, source.stored());
        assertEquals(50.0, sink.stored());
    }

    @Test
    void respectsThroughputBudget() {
        FakeStorage source = new FakeStorage(1000.0, 1000.0);
        FakeStorage sink = new FakeStorage(0.0, 1000.0);

        double moved = EnergyTransfer.move(List.of(source), List.of(sink), 128.0);

        assertEquals(128.0, moved);
        assertEquals(872.0, source.stored());
    }

    @Test
    void fillsSinksInPriorityOrder() {
        FakeStorage source = new FakeStorage(500.0, 500.0);
        FakeStorage first = new FakeStorage(0.0, 30.0);
        FakeStorage second = new FakeStorage(0.0, 100.0);

        double moved = EnergyTransfer.move(List.of(source), List.of(first, second), 500.0);

        assertEquals(130.0, moved);
        assertEquals(30.0, first.stored());
        assertEquals(100.0, second.stored());
    }

    @Test
    void doesNothingWithoutCapacity() {
        FakeStorage source = new FakeStorage(100.0, 100.0);
        FakeStorage sink = new FakeStorage(50.0, 50.0);

        assertEquals(0.0, EnergyTransfer.move(List.of(source), List.of(sink), 100.0));
        assertEquals(100.0, source.stored());
    }

    @Test
    void keepsEnergyInSourcesWhenSinksReject() {
        FakeStorage source = new FakeStorage(10.0, 100.0);
        FakeStorage sink = new FakeStorage(0.0, 100.0);

        EnergyTransfer.move(List.of(source), List.of(sink), 5.0);

        assertEquals(5.0, source.stored());
        assertEquals(5.0, sink.stored());
    }

    private static final class FakeStorage implements EnergyStorage {

        private double stored;
        private final double capacity;

        private FakeStorage(double stored, double capacity) {
            this.stored = stored;
            this.capacity = capacity;
        }

        @Override
        public double stored() {
            return stored;
        }

        @Override
        public double capacity() {
            return capacity;
        }

        @Override
        public double insert(double ce, boolean simulate) {
            double accepted = Math.max(0.0, Math.min(ce, capacity - stored));
            if (!simulate) {
                stored += accepted;
            }
            return accepted;
        }

        @Override
        public double extract(double ce, boolean simulate) {
            double taken = Math.max(0.0, Math.min(ce, stored));
            if (!simulate) {
                stored -= taken;
            }
            return taken;
        }
    }
}
