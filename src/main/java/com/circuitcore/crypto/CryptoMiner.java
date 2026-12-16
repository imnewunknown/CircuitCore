package com.circuitcore.crypto;

import com.circuitcore.CircuitCore;
import com.circuitcore.item.ItemKey;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import com.circuitcore.machine.MachineUpgrades;
import com.circuitcore.util.ItemSerializer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Crypto Miner: slowly turns CE into {@code digital_coin} items.
 */
public final class CryptoMiner {

    public static final String ID = "crypto_miner";
    public static final String COIN = "digital_coin";

    private CryptoMiner() {
    }

    /**
     * @return {@code true} for the Crypto Miner machine id
     */
    public static boolean supports(@NotNull String machineId) {
        return ID.equals(machineId);
    }

    /**
     * Advances one energy tick and mints coins when the cycle completes.
     */
    public static void tick(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                            @NotNull MachineType type) {
        if (!plugin.configManager().cryptoEnabled() || type.outputSlots() <= 0) {
            instance.progress(0.0);
            return;
        }

        int interval = Math.max(1, plugin.configManager().cryptoMinerIntervalTicks());
        double step = Math.max(1, plugin.configManager().tickPeriod())
                * MachineUpgrades.speed(instance) / (double) interval;
        double next = Math.min(1.0, instance.progress() + step);
        instance.progress(next);
        if (next < 1.0) {
            return;
        }

        double cost = plugin.configManager().cryptoMinerCost()
                * plugin.configManager().consumptionMultiplier();
        if (instance.energy() + 1.0e-9 < cost) {
            instance.progress(1.0);
            return;
        }

        ItemStack coin = plugin.itemRegistry().create(ItemKey.DIGITAL_COIN, 1);
        int amount = Math.max(1, plugin.configManager().cryptoCoinsPerCycle());
        int inserted = 0;
        while (inserted < amount && insert(instance, type, coin.clone())) {
            inserted++;
        }
        if (inserted <= 0) {
            instance.progress(1.0);
            return;
        }

        double charge = inserted < amount ? cost * (inserted / (double) amount) : cost;
        instance.energy(Math.max(0.0, instance.energy() - charge));
        instance.progress(0.0);
    }

    private static boolean insert(@NotNull MachineInstance instance, @NotNull MachineType type,
                                  @NotNull ItemStack stack) {
        int start = type.inputSlots();
        int end = start + type.outputSlots();
        for (int slot = start; slot < end; slot++) {
            ItemStack existing = ItemSerializer.decode(instance.inventory().get(slot));
            if (existing == null) {
                instance.inventory().put(slot, ItemSerializer.encode(stack));
                return true;
            }
            if (existing.isSimilar(stack)
                    && existing.getAmount() < existing.getMaxStackSize()) {
                existing.setAmount(existing.getAmount() + 1);
                instance.inventory().put(slot, ItemSerializer.encode(existing));
                return true;
            }
        }
        return false;
    }
}
