package com.circuitcore.energy;

import org.jetbrains.annotations.NotNull;

/**
 * Pure math for wireless energy links.
 *
 * <p>Keeping the range and loss rules here makes them testable without a running server and
 * keeps {@link WirelessService} focused on finding blocks.</p>
 */
public final class WirelessLink {

    private WirelessLink() {
    }

    /**
     * @return the CE that would actually arrive after the configured loss
     */
    public static double delivered(double extracted, double loss) {
        double safeLoss = Math.max(0.0, Math.min(1.0, loss));
        return Math.max(0.0, extracted) * (1.0 - safeLoss);
    }

    /**
     * @return the CE that may be extracted this tick, limited by the source and the link rate
     */
    public static double extracted(double stored, double ratePerTick, int ticks) {
        double budget = Math.max(0.0, ratePerTick) * Math.max(1, ticks);
        return Math.min(Math.max(0.0, stored), budget);
    }

    /**
     * @return {@code true} when two block positions share a world and fit inside the radius
     */
    public static boolean inRange(@NotNull String worldA, int xA, int yA, int zA,
                                  @NotNull String worldB, int xB, int yB, int zB,
                                  double range) {
        if (!worldA.equals(worldB)) {
            return false;
        }
        double dx = xA - xB;
        double dy = yA - yB;
        double dz = zA - zB;
        double limit = Math.max(0.0, range);
        return dx * dx + dy * dy + dz * dz <= limit * limit;
    }
}
