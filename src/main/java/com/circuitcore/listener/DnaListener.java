package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.item.ItemKey;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import com.circuitcore.mob.MobDna;
import com.circuitcore.mob.MobGenerator;
import com.circuitcore.util.LocationKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Mob death handling for the DNA chain.
 *
 * <p>Mobs killed by a player occasionally drop a DNA sample. Mobs spawned by a
 * {@link MobGenerator} are marked, so their drops go straight into the machine and the world
 * never sees them.</p>
 */
public final class DnaListener implements Listener {

    private final CircuitCore plugin;

    public DnaListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDeath(@NotNull EntityDeathEvent event) {
        Entity entity = event.getEntity();
        String marker = entity.getPersistentDataContainer()
                .get(MobGenerator.MARKER, PersistentDataType.STRING);
        if (marker != null) {
            collect(event, marker);
            return;
        }

        Player killer = event.getEntity().getKiller();
        if (killer == null) {
            return;
        }
        if (MobDna.isBoss(entity.getType()) && !plugin.configManager().mobGeneratorAllowBosses()) {
            return;
        }
        if (!MobDna.isHarvestable(entity.getType())) {
            return;
        }
        if (ThreadLocalRandom.current().nextDouble() >= plugin.configManager().dnaDropChance()) {
            return;
        }

        ItemStack sample = plugin.itemRegistry().create(ItemKey.DNA_SAMPLE, 1);
        if (sample == null) {
            return;
        }
        MobDna.write(sample, entity.getType(), plugin.configManager().dnaMaxUses());
        event.getDrops().add(sample);
    }

    private void collect(@NotNull EntityDeathEvent event, @NotNull String marker) {
        LocationKey key = MobGenerator.parseMarker(marker);
        if (key == null) {
            return;
        }
        Optional<MachineInstance> found = plugin.machineManager().at(key);
        if (found.isEmpty()) {
            return;
        }
        MachineInstance instance = found.get();
        Optional<MachineType> type = plugin.machineManager().type(instance.typeId());
        if (type.isEmpty() || !MobGenerator.supports(type.get().id())) {
            return;
        }

        List<ItemStack> drops = new ArrayList<>(event.getDrops());
        event.getDrops().clear();
        MobGenerator.store(instance, type.get(), drops);
    }
}
