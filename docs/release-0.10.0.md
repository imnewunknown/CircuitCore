# CircuitCore 0.10.0 — Labels, Settings and a Slower Factory

Release channel: **Beta**
Game version: **1.21.4** (tested on 1.21.11)
Loaders: **Paper**, **Purpur**
Java: **21**

This release makes the factory readable at a glance and a little harder to run. Every
machine now carries a floating SlimeFun-style label, the guide has a Settings page, and
generator output was rebalanced so solar panels no longer fill a buffer in seconds.

## Highlights

- **Floating labels** above every placed machine and device: name, `used / capacity CE`
  and a live status (`Working 45%`, `Charging`, `Generating`, `Online`, `No power`).
  Labels are non-persistent, refresh once per second and vanish when the block breaks.
- **Settings page** in the guide: `/cc guide settings` or the bottom-bar button. It shows
  the live config values and lets admins toggle holograms and guide sounds.
- **Guide layout:** Commands moved to the bottom bar, Back moved one row up to slot 40,
  and Settings sits next to Commands.
- **Harder energy:** coal generator 8 CE/t, solar Mk I/II/III 1/3/8 CE/t, wind 2 CE/t,
  reactor 150 CE/t, and one coal now burns for 800 CE.
- **Craftable machines:** every energy machine, cable tier and battery bank now has a
  Circuit Workbench recipe, so nothing requires `/cc give` any more.
- **Gear:** copper, titanium and iridium tools and full armour sets with tiered combat
  stats and durability, all built in the workbench.
- **Resource farms:** renewable stone, gravel, sand, netherrack and nether quartz recipes,
  with a new Resource Farms guide chapter.
- **Locked-down admin:** the Settings page and the give/reload/debug commands are now
  permission-gated and hidden from players who cannot use them.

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
```

All values are clamped to safe ranges and reloaded by `/cc reload`.

- `generator-multiplier` scales the output of every generator.
- `consumption-multiplier` scales recipe energy costs and device idle draw.
- `holograms.enabled: false` removes every label immediately.
- `holograms.interval-ticks` controls how often labels refresh (20 = once per second).
- `holograms.height`, `holograms.scale` and `holograms.view-range` control placement,
  text size and visibility. The default scale of `0.5` keeps the label compact above
  the machine instead of dominating the screen.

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
  level — item pages return to their chapter, machine pages to the machine list — like the
  SlimeFun guide.
- **Close** stays in the bottom-left at slot 45.
- **Settings** is at slot 48 and **Commands** at slot 49 in the main menu.
- Paging still uses slots 48 and 50 on list pages.

## Crafting and permissions

The Circuit Workbench now has 60 recipes. In addition to the processing machines, the
quarry, the auto farm and the reactor, you can craft the research table, hand crank, coal
generator, solar Mk I/II/III, wind turbine, all four cable tiers, both battery banks, the
workbench itself, 28 gear pieces and 5 renewable resource recipes. The workbench is also
registered in the vanilla crafting table (4 iron ingots, 4 copper ingots and a crafting
table), so a player who lost every workbench can always start again; every new player still
receives one automatically.

## Gear and resource farms

Three gear tiers build on the existing metals:

| Tier | Base | Bonus | Durability |
|---|---|---|---|
| Copper | iron | +1.0 attack, +0.5 toughness | 700-800 |
| Titanium | diamond | +2.5 attack, +2.0 toughness, +2 HP chestplate | 2,600-2,900 |
| Iridium | netherite | +4.0 attack, +4.0 toughness, +4 HP chestplate | 4,200-4,600 |

Each tier includes a sword, pickaxe, axe, shovel, hoe and a full armour set. Swords get
the full damage bonus, pickaxes and axes 75%, and shovels and hoes 50%.

The new **Resource Farms** chapter documents five renewable recipes: 2 stone from
cobblestone + coal, 2 gravel from cobblestone, 2 sand from gravel, 2 netherrack from
cobblestone + redstone and 2 nether quartz from netherrack + redstone.

The **Python Sword** adds a T4 technology weapon: +6 attack damage, +0.5 attack speed and
5,200 durability, crafted from a master circuit board, iridium and a tungsten handle.

## Automatic quarry and farm

Two input-free machines turn energy into bulk resources. The **Quarry** costs 120 CE per
drop and produces cobblestone, gravel, sand, clay, coal, raw iron/copper/gold, redstone,
lapis, quartz and (rarely) diamonds over a 3-second cycle. The **Auto Farm** costs 60 CE
per drop and produces wheat, carrots, potatoes, beetroot, sugar cane, pumpkin, melon,
cocoa, sweet berries and bamboo over a 2-second cycle. Both write into the second row of
their panel and never modify real blocks.

Administrative surfaces are permission-gated:

- `circuitcore.give` — `/cc give`, hidden from help and tab completion otherwise.
- `circuitcore.admin` — `/cc reload` and `/cc debug`, also hidden from help and completion
  for unauthorised senders.
- `circuitcore.settings` — `/cc guide settings`, the Settings button and both toggles.
  Players without it do not see the page or its help entry.

## Cable fix

Cables used plain copper blocks, so random ticks could oxidise them; the plugin then saw a
different block at the machine position and removed the cable from the network. Cables are
now placed as waxed copper (visually identical, never oxidises), and any existing copper
cable is converted on chunk load.

## Upgrade notes

Existing worlds, machine files and items are compatible. The new config keys are optional;
servers that keep an old `config.yml` get the documented defaults. Machines keep their
stored CE, but the lower generator output means buffers will drain faster during long
jobs — add a battery bank or a second generator if a line stalls.

## Install

1. Stop the server.
2. Put `CircuitCore-0.10.0.jar` in `plugins/`.
3. Start the server and run `/cc info` (expect 138 items, 32 machine types).
4. Place a machine and look above it: the label should show the buffer and status.
5. Run `/cc guide settings` and toggle **Holograms** to confirm the config round-trip.
6. Craft a solar panel or cable in the Circuit Workbench to confirm the new recipes.
