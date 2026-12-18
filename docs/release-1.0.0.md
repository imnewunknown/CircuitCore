# CircuitCore 1.0.0 — Labels, Settings and a Slower Factory

Release channel: **Beta**
Game version: **1.21 – 26.4.1** (tested on 1.21.1, 1.21.11 and 26.4)
Loaders: **Paper**, **Purpur**
Java: **21+** (Paper 26.x requires Java 25)

This release makes the factory readable at a glance and a little harder to run. Every
machine now carries a floating label, the guide has a Settings page, and
generator output was rebalanced so solar panels no longer fill a buffer in seconds.

## Highlights

- **One jar for Paper 1.21 – 26.4.1:** the plugin now compiles against the 1.21 API and
  resolves the attribute names renamed in 1.21.3 and the material names renamed in 26.x at
  runtime, so the same build runs on every release from 1.21 through 26.4.1.
- **Supporting machines:** an Industrial Crusher doubles raw ore, an Electric Furnace smelts
  quickly, a Waste Recycler turns junk into Scrap, a Fluid Tank stores one fluid with buckets,
  a Resource Scanner reports nearby ores for CE, a Machine Controller pauses or resumes nearby
  machines, a Machine Security Card locks a machine to its owner, and an Industrial Backpack
  holds 27 stacks inside the item. All tuning lives under `settings.supporting`.
- **Cosmetic tools:** the Planned Block renders any block behind a solid barrier, and the Flying
  Carpet offers wool-fuelled flight that admins can disable per world.
- **Mob Generator and DNA:** rare DNA samples from player kills feed a generator that spawns,
  kills and loots the encoded mob for CE, with configurable drop chance and boss opt-in.
- **Digital Coin chain:** a configurable Crypto Miner and Coin Converter turn surplus CE into
  server-defined resource bundles, and the whole chain can be switched off.
- **Signal network:** senders and receivers link by channel names written with a renameable
  Signal Panel and move stacks across a configurable range for CE.
- **Utility Robot:** one dock plus swappable farming, woodcutting, mining and sorting modules
  automate a work area with upgrade-driven radius, speed and CE cost.
- **Auto Harvester:** an automatic farm machine that harvests and replants mature crops in a
  radius, costs CE per block and respects block-break protections.
- **Portable energy and wireless links:** carry CE in a Portable Battery, inspect networks with
  the Energy Monitor, refill batteries with the Portable Charger, and bridge separate networks
  with a configurable-range Wireless Transmitter/Receiver pair.
- **Smart Storage:** a filtered 45-slot warehouse machine with eight filter slots and a sort
  button that merges and orders the contents. Cargo hubs fill it directly.
- **Auto input/output:** machine panels now cycle Off, Push, Pull and Push-and-pull so a
  factory can feed itself from adjacent chests and unload into them automatically.
- **Machine upgrades:** the new Machine Upgrade item adds up to three levels to a placed
  machine (+25% speed, +50% CE buffer each), applied by right-click or from the machine panel
  and saved with the machine.
- **Guide research:** advanced guide pages start locked (marked with barrier icons) and
  unlock permanently per player from the Research Table. Its panel lists every researchable
  entry so you can pick what to research; a held item is preselected, progress is shown and
  nothing is consumed. Tune it with `settings.guide.research-min-tier` (default `3`).
- **Guide search and inspect:** `/cc guide search <text>` lists clickable item and machine
  results, and sneak + right-click with the guide book opens the page of any placed block
  (cables print live network stats). Custom ingredients in recipes are clickable too.
- **Floating labels** above every placed machine and device: name, `used / capacity CE`
  and a live status (`Working 45%`, `Charging`, `Generating`, `Online`, `No power`).
  Labels are non-persistent, refresh once per second and vanish when the block breaks.
- **Settings page** in the guide: `/cc guide settings` or the bottom-bar button. It is open
  to every player and shows live rates, the player's own guide-sound switch and an About
  card; staff also get the server-wide hologram switch, storage details and config path.
- **Guide layout:** Commands moved to the bottom bar, Back moved one row up to slot 40,
  and Settings sits next to Commands. The old Resources and Energy chapters were removed
  because their content now lives on the machine pages.
- **Harder energy:** coal generator 8 CE/t, solar Mk I/II/III 1/3/8 CE/t, wind 2 CE/t,
  reactor 150 CE/t, and one coal now burns for 800 CE.
- **Craftable machines:** every energy machine, cable tier and battery bank now has a
  Circuit Workbench recipe, so nothing requires `/cc give` any more.
- **Gear:** copper, titanium and iridium tools and full armour sets with tiered combat
  stats and durability, all built in the workbench.
- **Resource farms:** renewable stone, gravel, sand, netherrack and nether quartz recipes.
  Their details sit on the machine pages instead of a separate guide chapter.
- **Locked-down admin:** the give/reload/debug commands stay permission-gated and hidden
  from players who cannot use them. The Settings page is public, but its server-wide
  switches remain staff-only.

## New configuration

```yaml
settings:
  guide:
    sounds: true
  energy:
    generator-multiplier: 1.0
    consumption-multiplier: 1.0
  holograms:
    enabled: true
    interval-ticks: 20
    height: 1.35
    scale: 0.5
    view-range: 16.0
  supporting:
    crusher:
      energy: 40.0
      ticks: 80
    electric-furnace:
      energy: 25.0
      ticks: 40
    scanner:
      radius: 12
      cost: 100.0
    fluid-tank:
      capacity-mb: 16000
    controller:
      radius: 10
```

All values are clamped to safe ranges and reloaded by `/cc reload`.

- `generator-multiplier` scales the output of every generator.
- `consumption-multiplier` scales recipe energy costs and device idle draw.
- `holograms.enabled: false` removes every label immediately.
- `holograms.interval-ticks` controls how often labels refresh (20 = once per second).
- `holograms.height`, `holograms.scale` and `holograms.view-range` control placement,
  text size and visibility. The default scale of `0.5` keeps the label compact above
  the machine instead of dominating the screen.
- `supporting.*` tunes the Stage 11 machines: crusher/furnace CE cost and ticks, scanner
  radius and cost, tank capacity in millibuckets and the controller's block radius.

## Generator balance

| Generator | Before | Now |
|---|---|---|
| Coal Generator | 20 CE/t | 8 CE/t |
| Solar Mk I | 10 CE/t | 1 CE/t |
| Solar Mk II | 25 CE/t | 3 CE/t |
| Solar Mk III | 60 CE/t | 8 CE/t |
| Wind Turbine | 15 CE/t | 2 CE/t |
| Reactor | 500 CE/t | 150 CE/t |
| One coal | 1,600 CE | 800 CE |

Buffers were reduced to match: coal generator 2,000 CE, solar 500/1,200/3,000 CE, wind
1,200 CE and reactor 25,000 CE. The goal is a factory that needs several generators and a
battery bank instead of a single solar panel that fills everything instantly.

## Guide navigation

- **Back** moved from slot 49 to slot 40 (one row above the bottom) and now goes up one
  level — item pages return to their chapter, machine pages to the machine list.
- **Close** stays in the bottom-left at slot 45.
- **Settings** is at slot 48 and **Commands** at slot 49 in the main menu.
- Paging still uses slots 48 and 50 on list pages.

## Crafting and permissions

The Circuit Workbench now has 97 recipes. In addition to the processing machines, the twenty
per-resource finders (Basic and Advanced), the Cargo Hub, the three Resource Generator
tiers and the reactor, you can craft the research table, hand crank, coal generator, solar
Mk I/II/III, wind turbine, all four cable tiers, both battery banks, the workbench itself,
43 gear pieces and 5 renewable resource recipes. The workbench is also registered in the
vanilla crafting table (4 iron ingots, 4 copper ingots and a crafting table), so a player
who lost every workbench can always start again; every new player still receives one
automatically.

## Gear and resource farms

Three gear tiers build on the existing metals:

| Tier | Base | Bonus | Durability |
|---|---|---|---|
| Copper | iron | +1.0 attack, +0.5 toughness | 700-800 |
| Titanium | diamond | +2.5 attack, +2.0 toughness, +2 HP chestplate | 2,600-2,900 |
| Iridium | netherite | +4.0 attack, +4.0 toughness, +4 HP chestplate | 4,200-4,600 |

Each tier includes a sword, pickaxe, axe, shovel, hoe and a full armour set. Swords get
the full damage bonus, pickaxes and axes 75%, and shovels and hoes 50%.

Five renewable recipes cover the basics: 2 stone from cobblestone + coal, 2 gravel from
cobblestone, 2 sand from gravel, 2 netherrack from cobblestone + redstone and 2 nether
quartz from netherrack + redstone. The guide no longer gives them a separate chapter; the
machine pages show the same recipes in context.

The **Python Sword** and seven more developer-themed tools add a T3/T4 alternative for
every role: Java Blade and C# Saber (swords), C++ Cleaver and Assembly Axe (axes), Rust
Pickaxe, JavaScript Shovel and Kotlin Hoe. Attack bonuses range from +2.5 to +6.0, attack
speed from +0.2 to +1.0, and durability from 2,800 to 5,200. Two matching armour sets
follow: **Servo** (T3, +2.5 toughness, +2 HP chestplate) and **Cyber** (T4, +4.5
toughness, +0.1 knockback resistance, +4 HP chestplate).

## Automatic finders, generators and cargo

Each resource has two input-free finders. The **Basic** finder guarantees its own resource;
the **Advanced** finder cycles faster, produces two items per cycle and also rolls every
lower resource, so an Advanced Diamond Finder still supplies iron, copper, quartz and lapis.
The pair costs 1 and 2 motors respectively and uses a basic or advanced circuit board.

The **Cargo Hub** joins the cable network and pulls finished output out of every machine on
that network into nine slots, giving each factory a single pickup point. Cables are now
player heads wearing the real copper, iron, gold or diamond ore-block skin instead of
plain copper blocks.

## Device support fields

Devices now do more than open panels. While powered, a placed device projects a support
field: Monitors and TVs grant Night Vision, Desktop PCs and Tablets Haste, the Server
Regeneration, the Router and Smartwatch Speed, and the Console Haste II. Portable devices
apply their field while held, so a laptop is a travelling Haste boost. This keeps devices
useful in survival and skyblock instead of being decorative terminals.

The **Resource Generator Mk I/II/III** produces every resource from one machine. Mk I costs
100 CE per drop on a 5-second cycle, Mk II 150 CE on 4 seconds, and Mk III 220 CE on
3 seconds with the best rare-drop odds. All tiers write into the second row of their panel
and never modify real blocks.

The **Auto Farm** has been removed. Crops stay ordinary farming: finders and generators now
cover the resource loop, so a machine no longer plays the game for you.

Administrative surfaces are permission-gated:

- `circuitcore.give` — `/cc give`, hidden from help and tab completion otherwise.
- `circuitcore.admin` — `/cc reload` and `/cc debug`, also hidden from help and completion
  for unauthorised senders.
- `circuitcore.settings` — the server-wide switches on the Settings page. The page itself
  is visible to everyone, and the guide-sound switch is personal.

## Cables are heads now

Cables used to be waxed copper blocks, and before that plain copper blocks that random ticks
could oxidise. Both are replaced by player heads: each tier wears a real skin of its ore
block (copper, iron, gold, diamond) while still being an ordinary block in the world, so
networks are readable at a glance and never oxidise. The texture is embedded in the item,
so it does not depend on a name lookup. Cables also carry custom model data
`1001`-`1004`, so a resource pack can give the inventory icon a true cable shape; the
placed block itself still shows the ore face. Machines and items placed before the update
are converted in place on chunk load or placement.

## Supporting machines

- **Industrial Crusher** (T2, 3 in / 3 out): consumes 40 CE and 80 ticks per raw iron, gold
  or copper and outputs 2 ingots. **Electric Furnace** (T2, 3 in / 3 out): 25 CE and 40 ticks
  per vanilla smelt (ores, deepslate variants, sand, cobblestone, netherrack, clay, food, logs).
- **Waste Recycler** (T2, 3 in / 3 out): turns rotten flesh, bones, string, spider eyes,
  poisonous potatoes, wheat seeds and gravel into Scrap; nine Scrap craft an iron nugget.
- **Fluid Tank:** stores one fluid type up to `capacity-mb`; right-click with a filled bucket
  to pour 1,000 mB and with an empty bucket to fill it. **Resource Scanner:** pays CE from its
  buffer and lists nearby ore blocks in chat.
- **Machine Controller:** right-click toggles every working machine within `radius` between
  paused and running; buffers, inventories and progress stay untouched and the paused state
  survives restarts. **Machine Security Card:** right-click locks a machine to its owner;
  other players cannot use or break it (`circuitcore.admin` bypasses).
- **Industrial Backpack:** 27-slot portable storage kept in the item's persistent data; use
  right-click to open, sneak-right-click next to a container, and it cannot be stacked or
  nested.

## Guide and reliability updates

- **PDF wiki:** `docs/CircuitCore-Wiki.pdf` is a styled, bookmarked player and
  administrator wiki rebuilt for 1.0.0 from the live plugin catalogs and config, with every
  machine, recipe, item, element, command, permission and config key.
- **Research Table picker:** the table panel lists every researchable entry in a paginated
  picker, so you can select and research entries without holding the item. A held item is
  still preselected, locked entries are listed first, and progress, preview and the
  Research/Open button remain.
- **Guide recipe pages** now show a `Needs:` line with the required ingredients for both
  machine and Workbench recipes. Locked entries use barrier icons consistently in chapter
  lists, recipe lists, locked pages and the Research Table picker.
- **Machine panels** treat the decorative Empty slot pane as empty, map output slots past
  all inputs so Assembler results are visible and collectable, and expose all 12 Assembler
  input slots so every device recipe can be crafted by hand.
- **Standalone generators** (coal generator, solar panels and wind turbine) now produce CE
  into their own buffer without needing a cable attached.
- **Flying Carpet** stops granting flight when wool runs out, warns once, and resumes only
  when wool is available again instead of toggling flight every interval.
- The guide book reliably opens on right-clicking air, and guide command buttons copy the
  command without a trailing space.
- Placing a CircuitCore item whose placeholder material is a block is cancelled instead of
  consuming the custom item as a plain block. Hand-held item changes write back to the
  main-hand slot so batteries, tanks, upgrades and Planned Block textures stay in sync.
- Partial-yield resource finders, Cargo Hub flushes and partial Crypto Miner mints now
  charge proportionally to what actually moves or fits instead of charging full cost and
  losing the remainder.

## Upgrade notes

Existing worlds, machine files and items are compatible. Machine files move to version 5;
older files load with paused off, unlocked machines and empty tanks. The new config keys are
optional; servers that keep an old `config.yml` get the documented defaults. Machines keep
their stored CE, but the lower generator output means buffers will drain faster during long
jobs — add a battery bank or a second generator if a line stalls.

## Documentation

- Complete player and administrator PDF wiki: [`CircuitCore-Wiki.pdf`](CircuitCore-Wiki.pdf)
  (77 pages covering all 70 machines, 94 processing recipes, 127 Workbench recipes,
  207 items, configuration reference, administration and master index).

## Install

1. Stop the server.
2. Put `CircuitCore-1.0.0.jar` in `plugins/`.
3. Start the server and run `/cc info` (expect 207 items, 70 machine types).
4. Place a machine and look above it: the label should show the buffer and status.
5. Run `/cc guide settings` and toggle **Holograms** to confirm the config round-trip.
6. Craft a solar panel or cable in the Circuit Workbench to confirm the new recipes.
