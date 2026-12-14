package com.circuitcore.crypto;

import com.circuitcore.CircuitCore;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import com.circuitcore.machine.MachineUpgrades;
import com.circuitcore.util.ItemSerializer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Coin Converter: consumes one Digital Coin and outputs a configured resource bundle.
 *
 * <p>The payout table lives in {@code settings.crypto.bundles}; the machine cycles through it
 * so a server owner controls the economy without code changes.</p>
 */
public final class CoinConverter {

    public static final String ID = "coin_converter";

    private CoinConverter() {
    }

    /**
     * @return {@code true} for the Coin Converter machine id
     */
    public static boolean supports(@NotNull String machineId) {
        return ID.equals(machineId);
    }

    /**
     * Advances one energy tick and converts a coin when the cycle completes.
     */
    public static void tick(@NotNull CircuitCore plugin, @NotNull MachineInstance instance,
                            @NotNull MachineType type) {
        if (!plugin.configManager().cryptoEnabled()
                || type.inputSlots() <= 0 || type.outputSlots() <= 0) {
            instance.progress(0.0);
            return;
        }

        int interval = Math.max(1, plugin.configManager().cryptoConverterIntervalTicks());
        double step = Math.max(1, plugin.configManager().tickPeriod())
                * MachineUpgrades.speed(instance) / (double) interval;
        double next = Math.min(1.0, instance.progress() + step);
        instance.progress(next);
        if (next < 1.0) {
            return;
        }

        ItemStack coin = ItemSerializer.decode(instance.inventory().get(0));
        if (coin == null || !CryptoMiner.COIN.equals(plugin.itemRegistry().idOf(coin))) {
            instance.progress(0.0);
            return;
        }

        List<CryptoBundle> bundles = plugin.configManager().cryptoBundles();
        if (bundles.isEmpty()) {
            instance.progress(0.0);
            return;
        }

        double cost = plugin.configManager().cryptoConverterCost()
                * plugin.configManager().consumptionMultiplier();
        if (instance.energy() + 1.0e-9 < cost) {
            instance.progress(1.0);
            return;
        }

        int index = (int) Math.floor(instance.fuel()) % bundles.size();
        CryptoBundle bundle = bundles.get(index);
        ItemStack result = new ItemStack(bundle.material(), bundle.amount());
        if (!insert(instance, type, result)) {
            instance.progress(1.0);
            return;
        }

        int left = coin.getAmount() - 1;
        if (left <= 0) {
            instance.inventory().remove(0);
        } else {
            coin.setAmount(left);
            instance.inventory().put(0, ItemSerializer.encode(coin));
        }
        instance.energy(Math.max(0.0, instance.energy() - cost));
        instance.fuel(instance.fuel() + 1.0);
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
            if (existing.isSimilar(stack)) {
                int room = existing.getMaxStackSize() - existing.getAmount();
                if (room >= stack.getAmount()) {
                    existing.setAmount(existing.getAmount() + stack.getAmount());
                    instance.inventory().put(slot, ItemSerializer.encode(existing));
                    return true;
                }
            }
        }
        return false;
    }
}
