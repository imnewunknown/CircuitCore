package com.circuitcore.listener;

import com.circuitcore.CircuitCore;
import com.circuitcore.energy.EnergyNetwork;
import com.circuitcore.energy.FuelValues;
import com.circuitcore.energy.PortableBattery;
import com.circuitcore.gui.MachineGui;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import com.circuitcore.machine.MachineUpgrades;
import com.circuitcore.machine.SignalLink;
import com.circuitcore.util.ItemSerializer;
import com.circuitcore.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * Handles right-click interaction with placed machines.
 *
 * <ul>
 *     <li>normal right-click opens the machine panel (the hand crank generates CE instead);</li>
 *     <li>shift-right-click with coal inserts fuel into a coal generator;</li>
 *     <li>shift-right-click without fuel still opens the panel.</li>
 * </ul>
 */
public final class MachineInteractListener implements Listener {

    private static final long CRANK_COOLDOWN_MILLIS = 300L;
    private static final double CRANK_CHARGE = 8.0;

    private final CircuitCore plugin;

    public MachineInteractListener(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(@NotNull PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK
                || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }

        MachineInstance instance = plugin.machineManager().at(block.getLocation()).orElse(null);
        if (instance == null) {
            return;
        }
        MachineType type = plugin.machineManager().type(instance.typeId()).orElse(null);
        if (type == null) {
            return;
        }

        Player player = event.getPlayer();
        event.setCancelled(true);

        if (!com.circuitcore.machine.MachineSecurity.canAccess(player, instance)) {
            player.sendActionBar(Text.message(plugin, "messages.machine-locked",
                    "<red>This machine is locked by its owner.</red>"));
            return;
        }
        if (com.circuitcore.machine.MachineSecurity.isCard(plugin.itemRegistry(),
                event.getItem())) {
            com.circuitcore.machine.MachineSecurity.toggle(player, instance);
            return;
        }
        if (com.circuitcore.machine.MachineController.supports(type.id())) {
            com.circuitcore.machine.MachineController.use(plugin, player, instance);
            return;
        }

        if (com.circuitcore.machine.FluidTank.supports(type.id())) {
            useFluidTank(player, instance, event.getItem());
            return;
        }
        if (com.circuitcore.machine.ResourceScanner.supports(type.id())) {
            com.circuitcore.machine.ResourceScanner.use(plugin, player, instance);
            return;
        }

        if (MachineUpgrades.isUpgradeItem(plugin.itemRegistry(), event.getItem())) {
            applyUpgrade(player, instance, type, event.getItem());
            return;
        }

        String heldId = plugin.itemRegistry().idOf(event.getItem());
        if (PortableBattery.ID.equals(heldId)) {
            useBattery(player, instance, type, event.getItem());
            return;
        }
        if ("portable_charger".equals(heldId)) {
            useCharger(player, instance, type);
            return;
        }
        if ("energy_monitor".equals(heldId)) {
            showMonitor(player, instance);
            return;
        }
        if (SignalLink.isPanel(heldId)) {
            useSignalPanel(player, instance, type, event.getItem());
            return;
        }

        if (type.id().equals("workbench")) {
            com.circuitcore.gui.WorkbenchGui.open(plugin, player, instance);
            return;
        }

        if (type.id().equals("research_table")) {
            com.circuitcore.gui.ResearchGui.open(plugin, player);
            return;
        }

        if (com.circuitcore.machine.SmartStorage.isSmartStorage(type.id())) {
            com.circuitcore.gui.StorageGui.open(plugin, player, instance);
            return;
        }

        if (plugin.deviceService().isPlaceable(type.id())) {
            com.circuitcore.gui.DeviceGui.openPlaceable(plugin, player, instance, type);
            return;
        }

        if (player.isSneaking()) {
            if (tryInsertFuel(player, instance, type, event.getItem())) {
                return;
            }
            MachineGui.open(plugin, player, instance);
            return;
        }

        if (type.id().equals("hand_crank")) {
            crank(player, instance, type);
            return;
        }
        MachineGui.open(plugin, player, instance);
    }

    private void useFluidTank(Player player, MachineInstance instance, ItemStack hand) {
        int capacity = plugin.configManager().tankCapacityMb();
        org.bukkit.Material material = hand == null ? org.bukkit.Material.AIR : hand.getType();
        String fluid = com.circuitcore.machine.FluidTank.fluidOf(material);

        if (fluid != null) {
            int stored = com.circuitcore.machine.FluidTank.insert(instance, fluid,
                    com.circuitcore.machine.FluidTank.BUCKET_MB, capacity);
            if (stored <= 0) {
                boolean wrong = !instance.fluidType().isBlank()
                        && !instance.fluidType().equals(fluid);
                player.sendActionBar(Text.message(plugin,
                        wrong ? "messages.tank-wrong-fluid" : "messages.tank-full",
                        wrong
                                ? "<red>Tank already holds <white>%fluid%</white>.</red>"
                                : "<red>Fluid Tank is full.</red>",
                        "%fluid%", com.circuitcore.machine.FluidTank
                                .displayName(instance.fluidType())));
                return;
            }
            replaceHand(player, hand, org.bukkit.Material.BUCKET);
            player.playSound(player.getLocation(), Sound.ITEM_BUCKET_EMPTY, 0.6f, 1.2f);
            sendTankStatus(player, instance, capacity);
            return;
        }

        if (material == org.bukkit.Material.BUCKET) {
            if (instance.fluidAmount() < com.circuitcore.machine.FluidTank.BUCKET_MB) {
                player.sendActionBar(Text.message(plugin, "messages.tank-empty",
                        "<gray>Fluid Tank is empty.</gray>"));
                return;
            }
            org.bukkit.Material result = com.circuitcore.machine.FluidTank
                    .bucketFor(instance.fluidType());
            if (result == null) {
                return;
            }
            com.circuitcore.machine.FluidTank.drain(instance,
                    com.circuitcore.machine.FluidTank.BUCKET_MB);
            replaceHand(player, hand, result);
            player.playSound(player.getLocation(), Sound.ITEM_BUCKET_FILL, 0.6f, 1.2f);
            sendTankStatus(player, instance, capacity);
            return;
        }

        sendTankStatus(player, instance, capacity);
    }

    private void sendTankStatus(Player player, MachineInstance instance, int capacity) {
        String fluid = instance.fluidType().isBlank() ? "empty"
                : com.circuitcore.machine.FluidTank.displayName(instance.fluidType());
        player.sendActionBar(Text.message(plugin, "messages.tank-status",
                "<aqua>Fluid Tank <dark_gray>»</dark_gray> <white>%fluid%</white> "
                        + "<white>%amount%/%capacity% mB</white></aqua>",
                "%fluid%", fluid,
                "%amount%", String.format(Locale.ROOT, "%,d", instance.fluidAmount()),
                "%capacity%", String.format(Locale.ROOT, "%,d", capacity)));
    }

    private static void replaceHand(Player player, ItemStack hand,
                                    org.bukkit.Material replacement) {
        ItemStack result = new ItemStack(replacement);
        if (hand == null || hand.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(result);
            return;
        }
        ItemStack remaining = hand.clone();
        remaining.setAmount(hand.getAmount() - 1);
        player.getInventory().setItemInMainHand(remaining);
        player.getInventory().addItem(result).values()
                .forEach(leftover -> player.getWorld()
                        .dropItemNaturally(player.getLocation(), leftover));
    }

    private void useBattery(Player player, MachineInstance instance, MachineType type,
                            ItemStack battery) {
        double capacity = PortableBattery.capacity(plugin.configManager());
        double rate = plugin.configManager().portableBatteryRate();
        double current = PortableBattery.charge(battery);
        EnergyNetwork network = plugin.energyManager()
                .networkAt(instance.location()).orElse(null);

        double moved;
        if (player.isSneaking()) {
            double want = Math.min(rate, current);
            moved = network != null ? network.accept(want)
                    : insertIntoMachine(instance, type, want);
            current -= moved;
        } else {
            double need = Math.min(rate, capacity - current);
            moved = network != null ? network.drain(need)
                    : extractFromMachine(instance, need);
            current += moved;
        }

        if (moved <= 0.0) {
            player.sendActionBar(Text.message(plugin, player.isSneaking()
                            ? "messages.battery-empty" : "messages.battery-full",
                    player.isSneaking()
                            ? "<red>The battery has no charge to release.</red>"
                            : "<gray>The battery is already full.</gray>"));
            return;
        }

        PortableBattery.charge(battery, current);
        player.getInventory().setItemInMainHand(battery);
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 0.4f,
                player.isSneaking() ? 0.8f : 1.4f);
        player.sendActionBar(Text.message(plugin, player.isSneaking()
                        ? "messages.battery-discharged" : "messages.battery-charged",
                player.isSneaking()
                        ? "<yellow>Battery released <white>%amount% CE</white>.</yellow>"
                        : "<green>Battery charged <white>%amount% CE</white>.</green>",
                "%amount%", String.format(Locale.ROOT, "%.0f", moved),
                "%charge%", String.format(Locale.ROOT, "%.0f", current),
                "%max%", String.format(Locale.ROOT, "%.0f", capacity)));
    }

    private void useCharger(Player player, MachineInstance instance, MachineType type) {
        double rate = plugin.configManager().portableChargerRate();
        double capacity = PortableBattery.capacity(plugin.configManager());
        EnergyNetwork network = plugin.energyManager()
                .networkAt(instance.location()).orElse(null);
        double budget = network != null ? network.drain(rate)
                : extractFromMachine(instance, rate);
        if (budget <= 0.0) {
            player.sendActionBar(Text.message(plugin, "messages.charger-empty",
                    "<red>No CE available at this machine.</red>"));
            return;
        }

        double moved = 0.0;
        int charged = 0;
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getSize() && moved < budget; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!PortableBattery.isBattery(plugin.itemRegistry(), stack)) {
                continue;
            }
            double current = PortableBattery.charge(stack);
            double give = Math.min(capacity - current, budget - moved);
            if (give <= 0.0) {
                continue;
            }
            PortableBattery.charge(stack, current + give);
            inventory.setItem(slot, stack);
            moved += give;
            charged++;
        }

        double leftover = budget - moved;
        if (leftover > 0.0) {
            if (network != null) {
                network.accept(leftover);
            } else {
                insertIntoMachine(instance, type, leftover);
            }
        }

        if (moved <= 0.0) {
            player.sendActionBar(Text.message(plugin, "messages.charger-no-battery",
                    "<gray>No empty Portable Battery in your inventory.</gray>"));
            return;
        }

        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 0.4f, 1.6f);
        player.sendActionBar(Text.message(plugin, "messages.charger-charged",
                "<green>Charged <white>%count%</white> batterie(s) with <white>%amount% CE</white>.</green>",
                "%count%", Integer.toString(charged),
                "%amount%", String.format(Locale.ROOT, "%.0f", moved)));
    }

    private void useSignalPanel(Player player, MachineInstance instance, MachineType type,
                                ItemStack panel) {
        if (!type.id().equals(SignalLink.SENDER) && !type.id().equals(SignalLink.RECEIVER)) {
            player.sendActionBar(Text.message(plugin, "messages.signal-not-signal",
                    "<gray>Use the panel on a Signal Sender or Receiver.</gray>"));
            return;
        }
        String channel = SignalLink.channelOf(panel, "Signal Panel");
        instance.channel(channel);
        player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.5f, 1.4f);
        player.sendActionBar(Text.message(plugin, "messages.signal-channel-set",
                "<aqua>Signal channel: <white>%channel%</white></aqua>",
                "%channel%", instance.channel()));
    }

    private void showMonitor(Player player, MachineInstance instance) {
        EnergyNetwork network = plugin.energyManager()
                .networkAt(instance.location()).orElse(null);
        if (network == null) {
            player.sendActionBar(Text.message(plugin, "messages.monitor-no-network",
                    "<red>This block is not connected to an energy network.</red>"));
            return;
        }

        player.sendMessage(Component.text("Energy network — " + network.world(),
                NamedTextColor.AQUA));
        player.sendMessage(Component.text(String.format(Locale.ROOT,
                        "Stored: %,.0f / %,.0f CE", network.totalStored(),
                        network.totalCapacity()), NamedTextColor.WHITE));
        player.sendMessage(Component.text("Members: " + network.members().size()
                + " — " + network.summary(), NamedTextColor.GRAY));
        player.sendMessage(Component.text(String.format(Locale.ROOT,
                        "Cable throughput: %,.0f CE/t", network.throughputPerTick()),
                NamedTextColor.GRAY));
    }

    private double insertIntoMachine(MachineInstance instance, MachineType type, double amount) {
        double room = Math.max(0.0,
                MachineUpgrades.capacity(instance, type) - instance.energy());
        double moved = Math.min(Math.max(0.0, amount), room);
        instance.energy(instance.energy() + moved);
        return moved;
    }

    private static double extractFromMachine(MachineInstance instance, double amount) {
        double moved = Math.min(Math.max(0.0, amount), instance.energy());
        instance.energy(instance.energy() - moved);
        return moved;
    }

    private void applyUpgrade(Player player, MachineInstance instance, MachineType type,
                              ItemStack hand) {
        if (!MachineUpgrades.supports(type)) {
            player.sendActionBar(Text.message(plugin, "messages.upgrade-unsupported",
                    "<red>This machine cannot be upgraded.</red>"));
            return;
        }
        if (instance.upgradeLevel() >= MachineUpgrades.maxLevel()) {
            player.sendActionBar(Text.message(plugin, "messages.upgrade-max",
                    "<red>This machine is already maxed out.</red>"));
            return;
        }

        instance.upgradeLevel(instance.upgradeLevel() + 1);
        int left = hand.getAmount() - 1;
        if (left <= 0) {
            player.getInventory().setItemInMainHand(null);
        } else {
            ItemStack remaining = hand.clone();
            remaining.setAmount(left);
            player.getInventory().setItemInMainHand(remaining);
        }

        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.5f, 1.4f);
        player.sendActionBar(Text.message(plugin, "messages.upgrade-applied",
                "<green>Machine upgraded to level <white>%level%</white>.</green>",
                "%level%", instance.upgradeLevel() + " / " + MachineUpgrades.maxLevel()));
    }

    private boolean tryInsertFuel(Player player, MachineInstance instance, MachineType type,
                                  ItemStack hand) {
        if (!acceptsFuel(type) || hand == null || !FuelValues.isFuel(hand.getType())) {
            return false;
        }

        ItemStack stored = ItemSerializer.decode(instance.inventory().get(0));
        if (stored != null && stored.getType() != hand.getType()) {
            player.sendActionBar(Text.message(plugin, "messages.fuel-wrong-type",
                    "<red>This generator is already stocked with another fuel type.</red>"));
            return true;
        }

        int capacity = hand.getMaxStackSize();
        int current = stored == null ? 0 : stored.getAmount();
        int insert = Math.min(hand.getAmount(), capacity - current);
        if (insert <= 0) {
            player.sendActionBar(Text.message(plugin, "messages.fuel-full",
                    "<red>The fuel slot is full.</red>"));
            return true;
        }

        ItemStack updated = stored == null ? hand.clone() : stored;
        updated.setAmount(current + insert);
        instance.inventory().put(0, ItemSerializer.encode(updated));

        int left = hand.getAmount() - insert;
        if (left <= 0) {
            player.getInventory().setItemInMainHand(null);
        } else {
            ItemStack remaining = hand.clone();
            remaining.setAmount(left);
            player.getInventory().setItemInMainHand(remaining);
        }

        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GENERIC, 0.5f, 1.6f);
        player.sendActionBar(Text.message(plugin, "messages.fuel-inserted",
                "<green>Inserted <white>%amount%x</white> <white>%fuel%</white>.</green>",
                "%amount%", Integer.toString(insert),
                "%fuel%", hand.getType().name().toLowerCase(Locale.ROOT)
                        .replace('_', ' ')));
        return true;
    }

    private void crank(Player player, MachineInstance instance, MachineType type) {
        long now = System.currentTimeMillis();
        if (now - instance.lastCrankMillis() < CRANK_COOLDOWN_MILLIS) {
            return;
        }
        instance.lastCrankMillis(now);

        double charge = CRANK_CHARGE * plugin.configManager().generatorMultiplier();
        double added = Math.min(charge, com.circuitcore.machine.MachineUpgrades
                .capacity(instance, type) - instance.energy());
        if (added <= 0.0) {
            player.sendActionBar(Text.message(plugin, "messages.hand-crank-full",
                    "<gray>Hand Crank buffer is full.</gray>"));
            return;
        }

        instance.energy(instance.energy() + added);
        player.playSound(player.getLocation(), Sound.BLOCK_LEVER_CLICK, 0.7f, 1.3f);
        player.sendActionBar(Text.message(plugin, "messages.hand-crank",
                "<aqua>Hand Crank <dark_gray>»</dark_gray> <white>%energy%/%max% CE</white></aqua>",
                "%energy%", String.format(Locale.ROOT, "%.0f", instance.energy()),
                "%max%", String.format(Locale.ROOT, "%.0f",
                        com.circuitcore.machine.MachineUpgrades.capacity(instance, type))));
    }

    private static boolean acceptsFuel(MachineType type) {
        return type.id().equals("coal_generator") || type.id().equals("reactor");
    }
}
