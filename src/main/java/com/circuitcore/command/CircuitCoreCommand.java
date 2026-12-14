package com.circuitcore.command;

import com.circuitcore.CircuitCore;
import com.circuitcore.gui.GuideGui;
import com.circuitcore.item.ItemKey;
import com.circuitcore.machine.MachineInstance;
import com.circuitcore.machine.MachineType;
import com.circuitcore.util.LocationKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Handles {@code /circuitcore} (alias {@code /cc}) and its subcommands.
 */
public final class CircuitCoreCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS =
            List.of("help", "guide", "guidebook", "workbench", "info", "research", "reload",
                    "give", "debug");
    private static final List<String> DEBUG_TARGETS = List.of("machine", "energy", "item");
    private static final List<String> DEBUG_ACTIONS =
            List.of("list", "place", "break", "save", "energy", "fuel", "insert", "items");

    private final CircuitCore plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public CircuitCoreCommand(@NotNull CircuitCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        String sub = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);

        switch (sub) {
            case "help" -> sendHelp(sender);
            case "guide" -> guide(sender, args);
            case "guidebook" -> giveStarter(sender, ItemKey.GUIDE_BOOK,
                    "messages.guidebook-success",
                    "<green>You received a <white>CircuitCore Guide</white>. Right-click it to open.</green>");
            case "workbench" -> giveStarter(sender, ItemKey.WORKBENCH,
                    "messages.workbench-success",
                    "<green>You received a <white>Circuit Workbench</white>.</green>");
            case "info" -> sendInfo(sender);
            case "research" -> research(sender);
            case "reload" -> reload(sender);
            case "give" -> give(sender, args);
            case "debug" -> debug(sender, args);
            default -> {
                sender.sendMessage(prefix().append(message("messages.unknown-subcommand",
                        "<red>Unknown subcommand: <white>%input%</white></red>", "%input%", args[0])));
                sendHelp(sender);
            }
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(prefix().append(message("messages.help-header", "<gray>Commands:</gray>")));

        List<String> lines = plugin.getConfig().getStringList("messages.help");
        if (lines.isEmpty()) {
            lines = List.of(
                    "<gray>/cc info <dark_gray>-</dark_gray> <white>Plugin information</white></gray>",
                    "<gray>/cc give <id> [n] <dark_gray>-</dark_gray> <white>Get an item</white></gray>",
                    "<gray>/cc reload <dark_gray>-</dark_gray> <white>Reload configuration</white></gray>");
        }
        // Older config files do not contain the starter-item commands yet.
        if (lines.stream().noneMatch(line -> line.contains("/cc workbench"))) {
            lines = new ArrayList<>(lines);
            lines.add("<gray>/cc guidebook <dark_gray>-</dark_gray> "
                    + "<white>Get another guide book</white></gray>");
            lines.add("<gray>/cc workbench <dark_gray>-</dark_gray> "
                    + "<white>Get another Circuit Workbench</white></gray>");
        }
        for (String line : lines) {
            if (!canSeeHelpLine(sender, line)) {
                continue;
            }
            sender.sendMessage(miniMessage.deserialize(line));
        }
    }

    /**
     * Hides admin-only command lines from players who cannot use them.
     */
    private boolean canSeeHelpLine(@NotNull CommandSender sender, @NotNull String line) {
        String lower = line.toLowerCase(Locale.ROOT);
        if (lower.contains("/cc give")) {
            return sender.hasPermission("circuitcore.give");
        }
        if (lower.contains("/cc reload") || lower.contains("/cc debug")) {
            return sender.hasPermission("circuitcore.admin");
        }
        return true;
    }

    private void guide(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(prefix().append(message("messages.player-only",
                    "<red>This command can only be used by a player.</red>")));
            return;
        }
        if (!sender.hasPermission("circuitcore.guide")) {
            sendNoPermission(sender);
            return;
        }

        if (args.length >= 2) {
            String id = args[1].toLowerCase(Locale.ROOT);
            if (id.equals("search") || id.equals("find")) {
                if (args.length < 3) {
                    player.sendMessage(prefix().append(message("messages.guide-search-usage",
                            "<gray>Usage: <white>/cc guide search <text></white></gray>")));
                    return;
                }
                searchGuide(player, String.join(" ",
                        java.util.Arrays.copyOfRange(args, 2, args.length)));
                return;
            }
            if (id.equals("elements") || id.equals("periodic")) {
                GuideGui.openElements(plugin, player);
                return;
            }
            if (id.equals("settings") || id.equals("config")) {
                GuideGui.openSettings(plugin, player);
                return;
            }
            if (plugin.machineManager().type(id).isPresent()) {
                GuideGui.openMachine(plugin, player, id);
                return;
            }
            if (plugin.itemRegistry().byId(id).isPresent()) {
                GuideGui.openItem(plugin, player, id);
                return;
            }
            sender.sendMessage(prefix().append(message("messages.guide-unknown",
                    "<red>Unknown guide entry: <white>%input%</white></red>", "%input%", args[1])));
            return;
        }

        GuideGui.open(plugin, player);
    }

    private void sendInfo(CommandSender sender) {
        sender.sendMessage(prefix().append(message("messages.info",
                "<gray>CircuitCore <white>v%version%</white> <dark_gray>-</dark_gray> "
                        + "<gray>technology machines for Paper.</gray>")));
        sender.sendMessage(message("messages.info-stats",
                "<dark_gray>Items: <white>%items%</white> <dark_gray>|</dark_gray> "
                        + "<gray>Machines placed: <white>%machines%</white> <dark_gray>|</dark_gray> "
                        + "<gray>Energy networks: <white>%networks%</white></dark_gray>",
                "%items%", Integer.toString(plugin.itemRegistry().size()),
                "%machines%", Integer.toString(plugin.machineManager().count()),
                "%networks%", Integer.toString(plugin.energyManager().networkCount())));
    }

    private void research(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(prefix().append(message("messages.player-only",
                    "<red>This command can only be used by a player.</red>")));
            return;
        }
        if (!sender.hasPermission("circuitcore.research")) {
            sendNoPermission(sender);
            return;
        }
        GuideGui.openMachine(plugin, player, "research_table");
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission("circuitcore.admin")) {
            sendNoPermission(sender);
            return;
        }

        plugin.reloadSettings();
        sender.sendMessage(prefix().append(message("messages.reloaded",
                "<green>Configuration reloaded.</green>")));
        plugin.getLogger().info("Configuration reloaded by " + sender.getName());
    }

    private void giveStarter(CommandSender sender, ItemKey item, String messagePath,
                             String fallback) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(prefix().append(message("messages.player-only",
                    "<red>This command can only be used by a player.</red>")));
            return;
        }
        if (!sender.hasPermission("circuitcore.guide")) {
            sendNoPermission(sender);
            return;
        }

        ItemStack stack = plugin.itemRegistry().create(item, 1);
        player.getInventory().addItem(stack).values().forEach(leftover ->
                player.getWorld().dropItemNaturally(player.getLocation(), leftover));
        sender.sendMessage(prefix().append(message(messagePath, fallback)));
    }

    private void give(CommandSender sender, String[] args) {
        if (!sender.hasPermission("circuitcore.give")) {
            sendNoPermission(sender);
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(prefix().append(message("messages.player-only",
                    "<red>This command can only be used by a player.</red>")));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(prefix().append(message("messages.give-usage",
                    "<gray>Usage: <white>/cc give <id> [amount]</white></gray>")));
            return;
        }

        ItemKey key = plugin.itemRegistry().byId(args[1]).orElse(null);
        if (key == null) {
            sender.sendMessage(prefix().append(message("messages.give-unknown-item",
                    "<red>Unknown item: <white>%input%</white></red>", "%input%", args[1])));
            return;
        }

        int amount = 1;
        if (args.length >= 3) {
            try {
                amount = Integer.parseInt(args[2]);
            } catch (NumberFormatException exception) {
                sender.sendMessage(prefix().append(message("messages.give-invalid-amount",
                        "<red>Invalid amount: <white>%input%</white></red>", "%input%", args[2])));
                return;
            }
        }
        amount = Math.max(1, Math.min(64, amount));

        ItemStack stack = plugin.itemRegistry().create(key, amount);
        player.getInventory().addItem(stack).forEach((slot, leftover) ->
                player.getWorld().dropItemNaturally(player.getLocation(), leftover));

        sender.sendMessage(prefix().append(message("messages.give-success",
                "<green>Gave <white>%amount%x</white> <white>%item%</white><green>.</green>",
                "%amount%", Integer.toString(amount), "%item%", key.display())));
    }

    private void debug(CommandSender sender, String[] args) {
        if (!sender.hasPermission("circuitcore.admin")) {
            sendNoPermission(sender);
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(prefix().append(message("messages.debug-usage",
                    "<gray>Usage: <white>/cc debug <machine|energy></white></gray>")));
            return;
        }

        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "machine" -> debugMachine(sender, args);
            case "energy" -> debugEnergy(sender);
            case "item" -> debugItem(sender, args);
            default -> sender.sendMessage(prefix().append(message("messages.debug-usage",
                    "<gray>Usage: <white>/cc debug <machine|energy|item></white></gray>")));
        }
    }

    private void debugItem(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(prefix().append(message("messages.debug-usage",
                    "<gray>Usage: <white>/cc debug item <id|all></white></gray>")));
            return;
        }

        if (args[2].equalsIgnoreCase("all")) {
            int built = 0;
            List<String> failed = new ArrayList<>();
            for (ItemKey key : ItemKey.CATALOG) {
                try {
                    if (plugin.itemRegistry().create(key, 1) != null) {
                        built++;
                    } else {
                        failed.add(key.id());
                    }
                } catch (RuntimeException exception) {
                    failed.add(key.id());
                }
            }
            sender.sendMessage(prefix().append(Component.text(
                    "Built " + built + "/" + ItemKey.CATALOG.size() + " items"
                            + (failed.isEmpty() ? "." : ", failed: " + String.join(", ", failed)),
                    failed.isEmpty() ? NamedTextColor.GREEN : NamedTextColor.RED)));
            return;
        }

        ItemStack stack = plugin.itemRegistry().create(args[2], 1);
        if (stack == null) {
            sender.sendMessage(prefix().append(message("messages.guide-unknown",
                    "<red>Unknown item: <white>%input%</white></red>", "%input%", args[2])));
            return;
        }
        var meta = stack.getItemMeta();
        int model = meta != null && meta.hasCustomModelData() ? meta.getCustomModelData() : 0;
        int lore = meta != null && meta.lore() != null ? meta.lore().size() : 0;
        int attrs = meta != null && meta.hasAttributeModifiers()
                ? meta.getAttributeModifiers().size() : 0;
        sender.sendMessage(prefix().append(Component.text(
                args[2] + " -> " + stack.getType() + " model=" + model + " lore=" + lore
                        + " attrs=" + attrs,
                NamedTextColor.GREEN)));
    }

    private void debugMachine(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(prefix().append(message("messages.debug-usage",
                    "<gray>Usage: <white>/cc debug machine <list|place|break|save|energy|fuel|insert|items></white></gray>")));
            return;
        }

        switch (args[2].toLowerCase(Locale.ROOT)) {
            case "list" -> debugList(sender);
            case "save" -> {
                plugin.storage().saveAll();
                sender.sendMessage(prefix().append(message("messages.debug-saved",
                        "<green>Machines saved to disk.</green>")));
            }
            case "place" -> debugPlace(sender, args);
            case "break" -> debugBreak(sender, args);
            case "energy" -> debugSet(sender, args, true);
            case "fuel" -> debugSet(sender, args, false);
            case "insert" -> debugInsert(sender, args);
            case "items" -> debugItems(sender, args);
            default -> sender.sendMessage(prefix().append(message("messages.debug-usage",
                    "<gray>Usage: <white>/cc debug machine <list|place|break|save|energy|fuel|insert|items></white></gray>")));
        }
    }

    private void debugEnergy(CommandSender sender) {
        var networks = plugin.energyManager().networks();
        sender.sendMessage(prefix().append(message("messages.debug-energy-header",
                "<gray>Energy networks: <white>%count%</white></gray>",
                "%count%", Integer.toString(networks.size()))));

        int index = 1;
        for (var network : networks) {
            sender.sendMessage(miniMessage.deserialize(String.format(Locale.ROOT,
                    "<dark_gray>#%d</dark_gray> <white>%s</white> <gray>- %d cable(s), "
                            + "throughput %.0f CE/t, stored %,.0f / %,.0f CE</gray>",
                    index++, network.world(), network.cables().size(),
                    network.throughputPerTick(), network.totalStored(),
                    network.totalCapacity())));
            if (!network.members().isEmpty()) {
                sender.sendMessage(miniMessage.deserialize(
                        "<dark_gray>   members: </dark_gray><gray>"
                                + network.summary() + "</gray>"));
            }
        }
    }

    private void debugList(CommandSender sender) {
        List<MachineInstance> all = plugin.machineManager().all();
        sender.sendMessage(prefix().append(message("messages.debug-list-header",
                "<gray>Placed machines: <white>%count%</white></gray>",
                "%count%", Integer.toString(all.size()))));

        int limit = Math.min(all.size(), 20);
        for (int i = 0; i < limit; i++) {
            MachineInstance instance = all.get(i);
            String type = plugin.machineManager().type(instance.typeId())
                    .map(MachineType::display)
                    .orElse(instance.typeId());
            sender.sendMessage(miniMessage.deserialize(
                    "<dark_gray> - </dark_gray><white>" + type + "</white> <gray>@ "
                            + instance.location().display() + "</gray>"));
        }
        if (all.size() > limit) {
            sender.sendMessage(miniMessage.deserialize("<dark_gray> ... and "
                    + (all.size() - limit) + " more</dark_gray>"));
        }
    }

    private void debugPlace(CommandSender sender, String[] args) {
        // /cc debug machine place <type> <x> <y> <z> [world]
        if (args.length < 7) {
            sender.sendMessage(prefix().append(message("messages.debug-place-usage",
                    "<gray>Usage: <white>/cc debug machine place <type> <x> <y> <z> [world]</white></gray>")));
            return;
        }

        MachineType type = plugin.machineManager().type(args[3]).orElse(null);
        if (type == null) {
            sender.sendMessage(prefix().append(message("messages.debug-unknown-machine",
                    "<red>Unknown machine: <white>%input%</white></red>", "%input%", args[3])));
            return;
        }

        Integer x = parseInt(args[4]);
        Integer y = parseInt(args[5]);
        Integer z = parseInt(args[6]);
        if (x == null || y == null || z == null) {
            sender.sendMessage(prefix().append(message("messages.debug-invalid-coordinates",
                    "<red>Coordinates must be whole numbers.</red>")));
            return;
        }

        World world = resolveWorld(sender, args, 7);
        if (world == null) {
            sender.sendMessage(prefix().append(message("messages.debug-unknown-world",
                    "<red>Unknown world.</red>")));
            return;
        }

        Location location = new Location(world, x, y, z);
        loadChunk(world, x, z);
        plugin.machineManager().remove(LocationKey.of(location));

        Block block = location.getBlock();
        block.setType(type.block(), false);
        plugin.machineManager().place(location, type,
                sender instanceof Player player ? player.getUniqueId() : null);
        plugin.energyManager().invalidate();

        sender.sendMessage(prefix().append(message("messages.debug-placed",
                "<green>Placed <white>%type%</white> at <white>%location%</white>.</green>",
                "%type%", type.display(), "%location%", LocationKey.of(location).display())));
    }

    private void debugBreak(CommandSender sender, String[] args) {        // /cc debug machine break <x> <y> <z> [world]
        if (args.length < 6) {
            sender.sendMessage(prefix().append(message("messages.debug-break-usage",
                    "<gray>Usage: <white>/cc debug machine break <x> <y> <z> [world]</white></gray>")));
            return;
        }

        Integer x = parseInt(args[3]);
        Integer y = parseInt(args[4]);
        Integer z = parseInt(args[5]);
        if (x == null || y == null || z == null) {
            sender.sendMessage(prefix().append(message("messages.debug-invalid-coordinates",
                    "<red>Coordinates must be whole numbers.</red>")));
            return;
        }

        World world = resolveWorld(sender, args, 6);
        if (world == null) {
            sender.sendMessage(prefix().append(message("messages.debug-unknown-world",
                    "<red>Unknown world.</red>")));
            return;
        }

        loadChunk(world, x, z);
        LocationKey key = new LocationKey(world.getName(), x, y, z);
        MachineInstance instance = plugin.machineManager().at(key).orElse(null);
        if (instance == null) {
            sender.sendMessage(prefix().append(message("messages.debug-no-machine",
                    "<red>No machine at that block.</red>")));
            return;
        }

        world.getBlockAt(x, y, z).setType(Material.AIR, false);
        plugin.machineManager().remove(key);
        plugin.energyManager().invalidate();

        Location center = new Location(world, x + 0.5, y + 0.5, z + 0.5);
        for (String encoded : instance.inventory().values()) {
            ItemStack stored = com.circuitcore.util.ItemSerializer.decode(encoded);
            if (stored != null) {
                world.dropItemNaturally(center, stored);
            }
        }

        ItemStack drop = plugin.machineManager().itemFor(instance);
        if (drop != null) {
            world.dropItemNaturally(center, drop);
        }

        sender.sendMessage(prefix().append(message("messages.debug-broken",
                "<green>Removed <white>%type%</white> at <white>%location%</white>.</green>",
                "%type%", instance.typeId(), "%location%", key.display())));
    }

    private void debugSet(CommandSender sender, String[] args, boolean energy) {
        // /cc debug machine energy|fuel <x> <y> <z> <amount> [world]
        String action = energy ? "energy" : "fuel";
        if (args.length < 7) {
            sender.sendMessage(prefix().append(message("messages.debug-set-usage",
                    "<gray>Usage: <white>/cc debug machine <energy|fuel> <x> <y> <z> <amount> [world]</white></gray>")));
            return;
        }

        Integer x = parseInt(args[3]);
        Integer y = parseInt(args[4]);
        Integer z = parseInt(args[5]);
        Double amount = parseDouble(args[6]);
        if (x == null || y == null || z == null || amount == null) {
            sender.sendMessage(prefix().append(message("messages.debug-invalid-coordinates",
                    "<red>Coordinates and amount must be numbers.</red>")));
            return;
        }

        World world = resolveWorld(sender, args, 7);
        if (world == null) {
            sender.sendMessage(prefix().append(message("messages.debug-unknown-world",
                    "<red>Unknown world.</red>")));
            return;
        }

        LocationKey key = new LocationKey(world.getName(), x, y, z);
        MachineInstance instance = plugin.machineManager().at(key).orElse(null);
        MachineType type = instance == null ? null
                : plugin.machineManager().type(instance.typeId()).orElse(null);
        if (instance == null || type == null) {
            sender.sendMessage(prefix().append(message("messages.debug-no-machine",
                    "<red>No machine at that block.</red>")));
            return;
        }

        double value = Math.max(0.0, amount);
        if (energy) {
            value = Math.min(value, type.maxEnergy());
            instance.energy(value);
            sender.sendMessage(prefix().append(message("messages.debug-set-energy",
                    "<green>Set energy of <white>%type%</white> to <white>%value% CE</white>.</green>",
                    "%type%", type.display(),
                    "%value%", String.format(Locale.ROOT, "%.1f", value))));
        } else {
            instance.fuel(value);
            sender.sendMessage(prefix().append(message("messages.debug-set-fuel",
                    "<green>Set fuel of <white>%type%</white> to <white>%value% CE</white>.</green>",
                    "%type%", type.display(),
                    "%value%", String.format(Locale.ROOT, "%.1f", value))));
        }

        if (plugin.configManager().debug()) {
            plugin.getLogger().info("Debug set " + action + "=" + value + " for "
                    + instance.typeId() + " at " + key.display());
        }
    }

    private void debugInsert(CommandSender sender, String[] args) {
        // /cc debug machine insert <x> <y> <z> <item> [amount] [world]
        if (args.length < 7) {
            sender.sendMessage(prefix().append(message("messages.debug-insert-usage",
                    "<gray>Usage: <white>/cc debug machine insert <x> <y> <z> <item> [amount] [world]</white></gray>")));
            return;
        }

        Integer x = parseInt(args[3]);
        Integer y = parseInt(args[4]);
        Integer z = parseInt(args[5]);
        if (x == null || y == null || z == null) {
            sender.sendMessage(prefix().append(message("messages.debug-invalid-coordinates",
                    "<red>Coordinates must be whole numbers.</red>")));
            return;
        }

        String id = args[6].toLowerCase(Locale.ROOT);
        int amount = 1;
        int worldIndex = 7;
        if (args.length > 7) {
            Integer parsed = parseInt(args[7]);
            if (parsed != null) {
                amount = Math.max(1, Math.min(64, parsed));
                worldIndex = 8;
            }
        }

        World world = resolveWorld(sender, args, worldIndex);
        if (world == null) {
            sender.sendMessage(prefix().append(message("messages.debug-unknown-world",
                    "<red>Unknown world.</red>")));
            return;
        }

        MachineInstance instance = plugin.machineManager()
                .at(new LocationKey(world.getName(), x, y, z)).orElse(null);
        MachineType type = instance == null ? null
                : plugin.machineManager().type(instance.typeId()).orElse(null);
        if (instance == null || type == null) {
            sender.sendMessage(prefix().append(message("messages.debug-no-machine",
                    "<red>No machine at that block.</red>")));
            return;
        }

        int stackAmount = amount;
        ItemStack stack;
        if (id.equals("water_bottle")) {
            ItemStack bottle = new ItemStack(Material.POTION, stackAmount);
            if (bottle.getItemMeta() instanceof org.bukkit.inventory.meta.PotionMeta meta) {
                meta.setBasePotionType(org.bukkit.potion.PotionType.WATER);
                bottle.setItemMeta(meta);
            }
            stack = bottle;
        } else {
            stack = plugin.itemRegistry().byId(id)
                    .map(key -> plugin.itemRegistry().create(key, stackAmount))
                    .orElseGet(() -> {
                        Material material = Material.matchMaterial(id);
                        return material == null ? null : new ItemStack(material, stackAmount);
                    });
        }
        if (stack == null) {
            sender.sendMessage(prefix().append(message("messages.debug-unknown-item",
                    "<red>Unknown item: <white>%input%</white></red>", "%input%", id)));
            return;
        }

        int inserted = insertIntoInputs(instance, type, stack);
        if (inserted <= 0) {
            sender.sendMessage(prefix().append(message("messages.debug-input-full",
                    "<red>No free input slot for <white>%item%</white>.</red>",
                    "%item%", id)));
            return;
        }

        sender.sendMessage(prefix().append(message("messages.debug-inserted",
                "<green>Inserted <white>%amount%x</white> <white>%item%</white> into <white>%type%</white>.</green>",
                "%amount%", Integer.toString(inserted), "%item%", id, "%type%", type.display())));
    }

    private int insertIntoInputs(MachineInstance instance, MachineType type, ItemStack stack) {
        int remaining = stack.getAmount();
        for (int slot = 0; slot < type.inputSlots() && remaining > 0; slot++) {
            ItemStack existing = com.circuitcore.util.ItemSerializer.decode(
                    instance.inventory().get(slot));
            if (existing == null) {
                int add = Math.min(remaining, stack.getMaxStackSize());
                ItemStack placed = stack.clone();
                placed.setAmount(add);
                instance.inventory().put(slot, com.circuitcore.util.ItemSerializer.encode(placed));
                remaining -= add;
            } else if (existing.isSimilar(stack)) {
                int add = Math.min(remaining, existing.getMaxStackSize() - existing.getAmount());
                if (add > 0) {
                    existing.setAmount(existing.getAmount() + add);
                    instance.inventory().put(slot,
                            com.circuitcore.util.ItemSerializer.encode(existing));
                    remaining -= add;
                }
            }
        }
        return stack.getAmount() - remaining;
    }

    private void debugItems(CommandSender sender, String[] args) {
        // /cc debug machine items <x> <y> <z> [world]
        if (args.length < 6) {
            sender.sendMessage(prefix().append(message("messages.debug-items-usage",
                    "<gray>Usage: <white>/cc debug machine items <x> <y> <z> [world]</white></gray>")));
            return;
        }

        Integer x = parseInt(args[3]);
        Integer y = parseInt(args[4]);
        Integer z = parseInt(args[5]);
        if (x == null || y == null || z == null) {
            sender.sendMessage(prefix().append(message("messages.debug-invalid-coordinates",
                    "<red>Coordinates must be whole numbers.</red>")));
            return;
        }

        World world = resolveWorld(sender, args, 6);
        if (world == null) {
            sender.sendMessage(prefix().append(message("messages.debug-unknown-world",
                    "<red>Unknown world.</red>")));
            return;
        }

        MachineInstance instance = plugin.machineManager()
                .at(new LocationKey(world.getName(), x, y, z)).orElse(null);
        MachineType type = instance == null ? null
                : plugin.machineManager().type(instance.typeId()).orElse(null);
        if (instance == null || type == null) {
            sender.sendMessage(prefix().append(message("messages.debug-no-machine",
                    "<red>No machine at that block.</red>")));
            return;
        }

        sender.sendMessage(prefix().append(message("messages.debug-items-header",
                "<gray>%type% <white>@ %location%</white> <dark_gray>-</dark_gray> "
                        + "<gray>energy <white>%energy%/%max%</white> CE, "
                        + "progress <white>%progress%%</white></gray>",
                "%type%", type.display(), "%location%", instance.location().display(),
                "%energy%", String.format(Locale.ROOT, "%,.0f", instance.energy()),
                "%max%", String.format(Locale.ROOT, "%,.0f", type.maxEnergy()),
                "%progress%", String.format(Locale.ROOT, "%.0f", instance.progress() * 100.0))));

        if (instance.recipeId() != null) {
            sender.sendMessage(miniMessage.deserialize("<dark_gray>   recipe: </dark_gray><white>"
                    + instance.recipeId() + "</white>"));
        }
        for (int slot = 0; slot < type.inputSlots() + type.outputSlots(); slot++) {
            String encoded = instance.inventory().get(slot);
            if (encoded == null) {
                continue;
            }
            ItemStack stack = com.circuitcore.util.ItemSerializer.decode(encoded);
            String label = com.circuitcore.util.ItemSerializer.describe(encoded);
            if (stack != null) {
                String custom = plugin.itemRegistry().idOf(stack);
                if (custom != null) {
                    label = custom + " x" + stack.getAmount();
                }
            }
            String role = slot < type.inputSlots() ? "in" : "out";
            sender.sendMessage(miniMessage.deserialize("<dark_gray>   " + role + "[" + slot + "] </dark_gray>"
                    + "<white>" + label + "</white>"));
        }
    }

    private @Nullable World resolveWorld(CommandSender sender, String[] args, int index) {
        if (args.length > index) {
            return Bukkit.getWorld(args[index]);
        }
        if (sender instanceof Player player) {
            return player.getWorld();
        }
        List<World> worlds = Bukkit.getWorlds();
        return worlds.isEmpty() ? null : worlds.get(0);
    }

    private static void loadChunk(World world, int x, int z) {
        if (!world.isChunkLoaded(x >> 4, z >> 4)) {
            world.getChunkAt(x >> 4, z >> 4).load();
        }
    }

    private static @Nullable Integer parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static @Nullable Double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void searchGuide(@NotNull Player player, @NotNull String query) {
        String needle = query.toLowerCase(Locale.ROOT).trim();
        Map<String, String> hits = new LinkedHashMap<>();
        int locked = 0;
        for (MachineType type : plugin.machineManager().types()) {
            if (plugin.research().isLocked(player, type.id())) {
                if (matchesQuery(type.display(), type.id(), needle)) {
                    locked++;
                }
                continue;
            }
            if (matchesQuery(type.display(), type.id(), needle)) {
                hits.put(type.id(), type.display());
            }
        }
        for (String itemId : plugin.itemRegistry().ids()) {
            if (hits.containsKey(itemId)) {
                continue;
            }
            if (plugin.research().isLocked(player, itemId)) {
                ItemKey lockedKey = plugin.itemRegistry().byId(itemId).orElse(null);
                if (lockedKey != null && matchesQuery(lockedKey.display(), itemId, needle)) {
                    locked++;
                }
                continue;
            }
            ItemKey key = plugin.itemRegistry().byId(itemId).orElse(null);
            if (key != null && matchesQuery(key.display(), itemId, needle)) {
                hits.put(itemId, key.display());
            }
        }

        if (hits.isEmpty()) {
            if (locked > 0) {
                player.sendMessage(prefix().append(message("messages.guide-search-locked",
                        "<gray>No unlocked entries match <white>%input%</white> — "
                                + "<white>%count%</white> locked. Research them at a "
                                + "Research Table.</gray>",
                        "%input%", query, "%count%", Integer.toString(locked))));
                return;
            }
            player.sendMessage(prefix().append(message("messages.guide-search-none",
                    "<gray>No guide entries match <white>%input%</white>.</gray>",
                    "%input%", query)));
            return;
        }

        player.sendMessage(prefix().append(message("messages.guide-search-header",
                "<gray>Guide matches for <white>%input%</white>: <white>%count%</white></gray>",
                "%input%", query, "%count%", Integer.toString(hits.size()))));
        int shown = 0;
        for (Map.Entry<String, String> hit : hits.entrySet()) {
            if (shown >= 12) {
                player.sendMessage(Component.text(" ... and " + (hits.size() - shown)
                        + " more; refine the search.", NamedTextColor.DARK_GRAY));
                break;
            }
            player.sendMessage(Component.text(" - ", NamedTextColor.DARK_GRAY)
                    .append(Component.text(hit.getValue(), NamedTextColor.WHITE)
                            .clickEvent(ClickEvent.runCommand("/cc guide " + hit.getKey()))
                            .hoverEvent(HoverEvent.showText(
                                    Component.text("Open " + hit.getValue(), NamedTextColor.GRAY))))
                    .append(Component.text("  " + hit.getKey(), NamedTextColor.DARK_GRAY)));
            shown++;
        }
    }

    private static boolean matchesQuery(@NotNull String display, @NotNull String id,
                                        @NotNull String query) {
        String haystack = (display + " " + id).toLowerCase(Locale.ROOT);
        for (String token : query.split("\\s+")) {
            if (!token.isEmpty() && !haystack.contains(token)) {
                return false;
            }
        }
        return true;
    }

    private void sendNoPermission(CommandSender sender) {
        sender.sendMessage(prefix().append(message("messages.no-permission",
                "<red>You don't have permission to do that.</red>")));
    }

    private Component prefix() {
        String raw = plugin.getConfig().getString("messages.prefix", "");
        return miniMessage.deserialize(raw == null ? "" : raw);
    }

    private Component message(String path, String fallback, String... placeholders) {
        String raw = plugin.getConfig().getString(path, fallback);
        if (raw == null) {
            raw = fallback;
        }

        raw = raw.replace("%version%", plugin.pluginVersion());
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            raw = raw.replace(placeholders[i], placeholders[i + 1]);
        }
        return miniMessage.deserialize(raw);
    }

    @Override
    public @NotNull List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                               @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return filter(sender, SUBCOMMANDS, args[0]);
        }

        String sub = args[0].toLowerCase(Locale.ROOT);

        if (args.length == 2) {
            if (sub.equals("give")) {
                if (!sender.hasPermission("circuitcore.give")) {
                    return List.of();
                }
                return filter(plugin.itemRegistry().ids(), args[1]);
            }
            if (sub.equals("guide") && sender.hasPermission("circuitcore.guide")) {
                List<String> entries = new ArrayList<>();
                entries.add("elements");
                entries.add("search");
                entries.add("settings");
                entries.addAll(plugin.itemRegistry().ids());
                for (MachineType type : plugin.machineManager().types()) {
                    entries.add(type.id());
                }
                return filter(entries, args[1]);
            }
            if (sub.equals("debug") && sender.hasPermission("circuitcore.admin")) {
                return filter(DEBUG_TARGETS, args[1]);
            }
        }

        if (sub.equals("debug") && sender.hasPermission("circuitcore.admin")) {
            if (args.length == 3 && args[1].equalsIgnoreCase("machine")) {
                return filter(DEBUG_ACTIONS, args[2]);
            }
            if (args.length == 3 && args[1].equalsIgnoreCase("item")) {
                List<String> items = new ArrayList<>();
                items.add("all");
                items.addAll(plugin.itemRegistry().ids());
                return filter(items, args[2]);
            }
            if (args.length == 4 && args[1].equalsIgnoreCase("machine")
                    && args[2].equalsIgnoreCase("place")) {
                List<String> machineIds = new ArrayList<>();
                for (MachineType type : plugin.machineManager().types()) {
                    machineIds.add(type.id());
                }
                return filter(machineIds, args[3]);
            }
            if (args.length == 7 && args[1].equalsIgnoreCase("machine")
                    && args[2].equalsIgnoreCase("insert")) {
                return filter(plugin.itemRegistry().ids(), args[6]);
            }
        }

        return List.of();
    }

    private List<String> filter(CommandSender sender, List<String> options, String current) {
        List<String> result = new ArrayList<>();
        String prefix = current.toLowerCase(Locale.ROOT);
        for (String option : options) {
            if (!option.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                continue;
            }
            if (option.equals("give") && !sender.hasPermission("circuitcore.give")) {
                continue;
            }
            if (option.equals("guide") && !sender.hasPermission("circuitcore.guide")) {
                continue;
            }
            if (option.equals("debug") && !sender.hasPermission("circuitcore.admin")) {
                continue;
            }
            if (option.equals("reload") && !sender.hasPermission("circuitcore.admin")) {
                continue;
            }
            result.add(option);
        }
        return result;
    }

    private static List<String> filter(List<String> options, String current) {
        List<String> result = new ArrayList<>();
        String prefix = current.toLowerCase(Locale.ROOT);
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                result.add(option);
            }
        }
        return result;
    }
}
