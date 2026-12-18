# Changelog

All notable changes to CircuitCore are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project
uses [Semantic Versioning](https://semver.org/).

## [1.0.0] - 2026-12-17

### Added

- **Paper 1.21 – 26.4.1 support:** one jar runs on every Paper release from 1.21 through
  26.4.1. The attribute constants renamed in 1.21.3 and the material constants renamed in
  26.x are resolved at runtime, so older and newer servers share the same build.
- **PDF wiki:** `docs/CircuitCore-Wiki.pdf` — a styled, bookmarked 77-page player and
  administrator wiki generated from the live plugin catalogs and config: all 70 machines,
  94 processing recipes, 127 Workbench recipes, 207 items, 52 settings, 60 message keys,
  commands, permissions and troubleshooting, with clickable chapters and master index.
- **Research Table picker:** the table panel now lists every researchable entry in a
  paginated picker so you can select an item and research it without holding it; a held
  item is still preselected, locked entries are listed first, and progress, preview and the
  Research/Open button remain.
- Guide recipe pages now list the required ingredients in a `Needs:` line for both machine
  and Workbench recipes, and locked entries use barrier icons consistently in chapter lists,
  recipe lists, locked pages and the Research Table picker.
- **Supporting machines:** Industrial Crusher (doubles raw ore), Electric Furnace (fast CE
  smelting), Waste Recycler (common junk into Scrap), Fluid Tank (bucket-filled single-fluid
  storage), Resource Scanner (CE-powered nearby ore report), Machine Controller (pause/resume
  nearby machines), Machine Security Card (owner-only machine locks) and the Industrial
  Backpack (27-slot storage inside the item). Tuning lives under `settings.supporting`;
  machine files move to version 5 and stay backward compatible.
- **Cosmetic tools:** a Planned Block that disguises a barrier as any block, and a Flying Carpet
  that grants wool-fuelled flight with per-world disabling.
- **Mob Generator and DNA:** player kills rarely leave a 10-use DNA sample; the generator spawns
  the encoded mob, kills it and stores the loot for CE, with bosses disabled by default.
- **Digital Coin chain:** a slow Crypto Miner turns CE into coins and a Coin Converter pays out an
  admin-configured bundle table; the whole chain can be disabled in config.
- **Signal network:** Signal Sender/Receiver pairs with channel names set by a renameable
  Signal Panel, configurable range and a CE cost per transferred stack.
- **Utility Robot:** a dock that takes one of four modules (farming, woodcutting, mining or
  sorting) and works a configurable area, with upgrade-driven radius and speed.
- **Auto Harvester:** a powered machine that harvests mature crops in a radius, replants them
  and stores the drops, with configurable radius, interval and CE cost.
- **Portable energy chain:** a Portable Battery with item-persistent charge, an Energy Monitor
  that reports live network stats, and a Portable Charger that fills every battery in the
  inventory.
- **Wireless energy:** transmitter/receiver pairs move CE between separate networks with a
  configurable range and loss.
- **Smart Storage:** a filtered 45-slot warehouse machine with eight filter slots and a sort
  button. Cargo hubs fill it directly, and only matching items are inserted automatically.
- **Auto input/output:** every machine panel has an Auto I/O button that cycles Off, Push,
  Pull and Push-and-pull. Outputs move into adjacent containers and matching recipe inputs
  are pulled from them, one stack per direction per tick; neighbouring machines are ignored.
- **Machine upgrades:** the new Machine Upgrade item adds up to 3 levels to a placed machine.
  Apply it by right-clicking the machine or through the panel slot; take levels back from the
  panel. Each level gives +25% processing speed and +50% CE buffer, and is saved with the
  machine.
- **Guide research:** advanced entries (tier 3 and above by default) are locked per player
  until the item is scanned at a **Research Table**. Scanning is permanent, does not consume
  the item, and opens the unlocked page immediately. Progress is stored on the player.
- **Research Table panel:** previews the held item, shows researched progress, explains the
  system and has a Research/Open button. `/cc research` opens the table's guide page.
- New `settings.guide.research-min-tier` (default `3`): lower it to lock more entries, raise
  it (for example `9`) to disable research gating. Every player has their own progress.
- Locked entries show a short locked card instead of recipes; machine and category lists mark
  them and `/cc guide search` hides them (reporting how many locked matches exist).
- **Guide search:** `/cc guide search <text>` lists matching items and machines in chat
  with clickable results, using display names and ids.
- **Sneak-inspect:** sneak + right-click with the guide book opens the page of the placed
  machine, device or workbench; on a cable it prints the live stored CE, capacity, cable
  count, throughput and member count.
- **Clickable ingredients:** custom-item ingredients on recipe pages now link to their own
  item pages, so a recipe can be followed from raw parts to the finished product.
- **Floating machine labels** above every placed machine and device, showing the machine
  name, live CE buffer and a live status such as `Working 45%`, `Charging`,
  `Generating`, `Online` or `No power`. Labels are non-persistent and refresh once per
  second.
- **Settings page** in the guide (bottom bar, or `/cc guide settings`), open to every
  player. Everyone sees the live energy rates, their own guide-sound preference and an
  About card; staff also see the server-wide hologram switch, storage details and config
  path. Guide sounds are stored per player.
- New `settings.energy`, `settings.holograms` and `settings.guide` configuration blocks:
  `generator-multiplier`, `consumption-multiplier`, hologram `enabled`, `interval-ticks`,
  `height`, `scale`, `view-range` and guide `sounds` (the default for new players).
- **Craftable energy machines:** 13 new Circuit Workbench recipes for the research table,
  hand crank, coal generator, solar Mk I/II/III, wind turbine, all four cable tiers and
  both battery banks, so every machine can be built without `/cc give`.
- The **Circuit Workbench itself** is now craftable both in a vanilla crafting table and
  inside the workbench (4 iron ingots, 4 copper ingots, 1 crafting table), so progression
  can restart even if a player loses every workbench.
- **Gear sets:** copper, titanium and iridium tools and armour (sword, pickaxe, axe,
  shovel, hoe, helmet, chestplate, leggings, boots) with tiered attack, toughness,
  durability and chestplate health bonuses, all crafted in the workbench.
- **Resource farms:** five renewable workbench recipes for stone, gravel, sand,
  netherrack and nether quartz. They are listed with the machines that run them.
- **Technology gear:** eight developer-themed tools — Python Sword, Java Blade, C# Saber,
  C++ Cleaver, Assembly Axe, Rust Pickaxe, JavaScript Shovel and Kotlin Hoe — each with
  its own attack, attack-speed and durability profile and a workbench recipe.
- **Technology armour:** Servo (T3) and Cyber (T4) helmet, chestplate, leggings and boots
  with toughness, knockback resistance and chestplate health bonuses.
- **Per-resource finders:** every ore has a Basic Finder (guaranteed resource) and an
  Advanced Finder (faster, two items per cycle, also rolls lower resources). All are
  input-free and use player-head models.
- **Cargo Hub:** joins the cable network and collects finished output from every machine on
  it into nine slots, so a factory has one pickup point.
- **Head cables:** copper, iron, gold and diamond cables are player heads wearing the real
  ore-block skin of their tier instead of plain copper blocks, plus custom model data
  `1001`-`1004` for resource packs.
- **Resource Generators Mk I/II/III:** three tiers of a single machine that produces every
  resource; higher tiers cycle faster, roll rarer drops more often and Mk III yields two
  items per cycle.
- **Device support fields:** powered devices now grant survival effects — Night Vision,
  Haste, Regeneration or Speed depending on the device — and portable devices apply their
  field while held.
- The **Auto Farm** was removed; finders and generators cover resource production.
- New `circuitcore.settings` permission (default `op`) for the server-wide switches on the
  Settings page. The page itself is visible to everyone.

### Changed

- The guide's **Commands** chapter moved to the bottom bar, and
  the **Back** button moved one row up to slot 40.
- Generator output is slower and fuel is worth less: coal generator 8 CE/t (was 20), solar
  Mk I/II/III 1/3/8 CE/t (was 10/25/60), wind turbine 2 CE/t (was 15), reactor 150 CE/t
  (was 500). One coal is now 800 CE (was 1600).
- Recipe energy costs and device idle draw are scaled by
  `settings.energy.consumption-multiplier`, so servers can tune difficulty without a
  rebuild.
- Guide navigation uses each player's own sound preference; `settings.guide.sounds` is
  only the default for players who have not chosen yet.
- The guide's **Resources** and **Energy** chapters were removed. Their recipes and rates
  now live on the machine pages, so the main menu only lists chapters that lead somewhere
  new.
- The guide's **Back** button now moves one level up (item → its chapter, machine →
  machine list) instead of replaying the visit history.
- `/cc give`, `/cc reload` and `/cc debug` are hidden from help, tab completion and the
  guide's **Commands** page for senders without `circuitcore.give` or
  `circuitcore.admin`; the Settings page is public, but its server-wide switches are
  staff-only.
- Guide **Commands** entries now send a click-to-use link in chat instead of expecting the
  player to retype them.

### Fixed

- Machine panels now treat the decorative "Empty slot" pane as empty, so items and deposits
  can be placed into empty input and output slots instead of being rejected as occupied.
- Right-clicking air with the guide book now opens the guide reliably; Paper reports the
  interaction as cancelled because the block result is denied even when the item use is
  allowed, which previously skipped the guide handler.
- The Flying Carpet no longer re-grants flight while the player has no wool: after the last
  wool is burned it stays grounded, warns once, and only resumes when wool is available
  again instead of toggling flight and repeating the warning every interval.
- Coal generators, solar panels and wind turbines now produce CE on their own without needing
  a cable attached; previously a standalone generator stayed at 0 CE until a network formed.
- Machine panels now map output slots past all of a machine's inputs, so Assembler results
  are visible and collectable instead of being written to the wrong slot; the Assembler panel
  also exposes all 12 input slots, making every 10-ingredient device recipe craftable by hand.
- Placing a CircuitCore item whose placeholder material is a block (batteries, upgrades,
  components and devices) is cancelled instead of consuming the custom item as a plain block.
- Hand-held item changes now write back to the main-hand slot: Portable Battery charge, tank
  buckets, fuel/upgrade stacks and Planned Block textures stay in sync and cannot duplicate
  on partial stacks; the Planned Block message no longer reports "air" after the last block.
- Two-item resource finders charge proportionally when only part of their yield fits instead
  of charging full energy and dropping the remaining item.
- Cargo Hubs now charge energy and keep the remainder when a stack is only partly moved out of
  their own output slots, instead of silently keeping the leftover stack for free.
- Crypto Miners charge proportionally when only part of a multi-coin mint fits in the output
  slots instead of charging the full cycle cost and losing the overflow coins.
- Guide command buttons copy the command without a trailing space.
- Corrected the stale Workbench recipe count in `README.md` and `README.fa.md` (97 → 127)
  and refreshed the recipe summary to match the shipped Stage 11 catalog.

- The guide no longer plays click sounds when sounds are disabled.
- Cables are placed as waxed copper, so they no longer oxidise and vanish from the
  energy network; existing copper cable blocks are converted automatically when their
  chunk loads.

## [0.9.0] - 2026-12-11

### Added

- **Chemical Extractor**, a tier-2 machine built in the Circuit Workbench, with 25
  chemistry recipes that turn vanilla ore, water, air and minerals into elements.
- **Air Canister** intermediate: the Compressor turns a glass bottle and an iron ingot
  into two canisters, which the Chemical Extractor splits into oxygen and nitrogen.
- Element upgrades for the existing chain: copper elements make two copper plates, gold
  elements make two gold foil, and silicon elements make two silicon chunks. CPU Mk III
  now needs iridium, the AI Core needs tungsten and iridium, and the Reactor is craftable
  from uranium and tungsten.
- The guide lists each element's source machine on the Elements page.

### Changed

- The periodic table is curated to the **25 most famous elements** instead of all 118:
  hydrogen, helium, carbon, nitrogen, oxygen, sodium, magnesium, aluminium, silicon,
  phosphorus, sulfur, chlorine, calcium, titanium, chromium, iron, nickel, copper, zinc,
  silver, tin, tungsten, iridium, gold and uranium.
- The catalogue now holds 108 item definitions, 30 machine types and 11 Circuit Workbench
  recipes.
- Element item pages now show their live Chemical Extractor recipe.

## [0.8.0] - 2026-12-11

### Added

- All **118 chemical elements** as tier-0 items, from hydrogen to oganesson. Every
  element has a stable id, custom model data and can be obtained with
  `/cc give <element>` (for example `/cc give uranium`).
- Element tooltips show the atomic symbol, atomic number, periodic-table category and a
  gameplay hint for important elements such as silicon, uranium and iridium.
- **Elements** chapter in the guide lists the table by atomic number; clicking an element
  opens its item page.
- `/cc guide elements` opens the periodic table directly, with tab completion.

### Changed

- The item catalogue now registers 199 definitions: the 81 previous items plus 118
  elements.

## [0.7.0] - 2026-12-10

### Added

- **Circuit Workbench** block and GUI. Every CircuitCore recipe now lives in its own 3x3
  workbench instead of the vanilla crafting table, so custom recipes no longer mix with
  vanilla recipes or the recipe book.
- The workbench keeps its grid in the placed block: closing the panel, breaking the block
  and restarting the server never duplicate or delete ingredients.
- Workbench recipes match shaped layouts anywhere in the grid and shapeless recipes in any
  order, with shift-click crafting up to the available stack sizes.
- Every player receives a Circuit Workbench on their first join; `/cc workbench` and
  `/cc guidebook` replace lost starter items.
- Compact stat lines on every tooltip: machine draw/output, buffer, slots, cable
  throughput, device range and usage hints.
- Devices are now **remote terminals**: select **Remote Access** to list every machine in
  range and open its real panel. Ranges: smartwatch 16, monitor 24, TV/smartphone 32,
  desktop PC/tablet 48, router/laptop 64, server/console global.
- Devices report **Offline** without power, and their idle draw is reduced so one generator
  can support a small control room.
- The Reactor now burns furnace fuel like the Coal Generator.

### Changed

- Guide right-click now reads the item from the interacted hand, supports right-clicking
  the book inside the inventory, and opens the GUI on the next tick so the guide reliably
  opens.
- Guide machine and item pages render the workbench layout and mention the workbench.
- Processing recipes are somewhat more expensive: gold foil needs two ingots, boards and
  higher-tier components need more wire, ICs, silicon and foil.
- The workbench is a Tier 0 machine and appears in the guide's machine list.

## [0.6.0] - 2026-12-09

### Added

- In-game CircuitCore Guide with chapters for the quick start, machines, the PCB
  chain, components, devices, energy and commands.
- Machine pages show the crafting-table layout, tier, energy role and every recipe the
  machine can run; item pages show inputs, CE cost, duration, output and consumers.
- `/cc guide [item|machine]` opens the guide, or jumps directly to one entry.
- Every player receives a CircuitCore Guide book on their first join, with a clickable
  welcome message.
- Read-only guide inventory: clicks and drags are cancelled, so the guide cannot store
  or duplicate items.
- `GuideCatalogTest` verifies that every item referenced by the guide still exists.

### Changed

- Player guide permission `circuitcore.guide` (default: true).

## [0.5.0] - 2026-12-09

### Added

- T3/T4 component catalog: CPU, GPU, RAM, SSD, motherboard, PSU, display panels,
  lithium cells, battery packs, cooling, chassis, input devices, sensors, Wi-Fi
  modules, motors and the AI Core.
- Full component chain across the Solder Station and Assembler, including advanced and
  master circuit boards.
- Crafting recipes for the Assembler and Charger.
- Placeable devices: Monitor, TV, Desktop PC, Server, Router and Game Console. They
  join the cable network, draw idle CE and open a live Device panel with server TPS,
  factory jobs and energy statistics.
- Portable devices: Laptop, Smartphone, Tablet and Smartwatch open the same read-only
  panel when right-clicked from the inventory.
- Device panels are click-locked so items cannot be stored or lost in them.

### Changed

- The Assembler now has a complete production role instead of being a registered but
  idle machine.
- Device buffers fill from the same consumer-first energy network as processing
  machines.

### Notes

- Portable battery charging and the robotics entities (drone, robot arm, AI robot)
  remain scheduled for M6.
- Existing machine files stay compatible; devices are saved through the same schema.

## [0.4.0] - 2026-12-09

### Added

- PCB production chain recipes for the Compressor, Wire Drawer, Smelter, 3D Printer,
  PCB Etcher and Solder Station.
- Interactive machine panel: input row, output row, energy bar, job progress and status.
  Output slots are take-only and every click is applied manually.
- Processing engine with recipe matching across input slots, per-recipe energy cost and
  duration, and output-overflow protection.
- Active recipe id persisted in the world JSON, so jobs resume after a restart.
- Working machines are charged by the cable network before battery banks.
- Crafting-table recipes for the six M4 machines plus a manual bootstrap wire recipe.
- `/cc debug machine insert|items` for testing production lines.
- Machine inventories drop their contents when the block is broken.

### Changed

- Machine panels are no longer read-only; generators still accept fuel by shift-right-click.
- Machine energy drain now uses the recipe's total CE cost instead of a fixed per-tick
  value, keeping the documented 10–50 CE recipes honest.

### Notes

- Existing machine files stay compatible; the `recipe` field is optional.
- M5 components and devices are next.

## [0.3.0] - 2026-12-09

### Added

- CE energy system with a single global energy tick (every 10 game ticks).
- Connected cable networks built with BFS, capped at 4096 cables per component.
- Cable tiers with throughput limits: copper 128, iron 512, gold 2048, diamond 8192 CE/t.
- Generators: hand crank (manual +8 CE per right-click), coal generator (coal, charcoal
  and coal blocks), solar panels Mk I–III and wind turbine.
- Battery banks (100,000 CE) and large battery banks (500,000 CE).
- Read-only machine panel showing stored CE, capacity, fuel buffer, progress and the
  number of cables in the machine's network.
- Fuel insertion by shift-right-clicking a coal generator with coal in hand.
- `/cc debug energy` to list networks and `/cc info` network statistics.
- `/cc debug machine energy|fuel` to set a machine's buffer for testing and balancing.
- Machine fuel is persisted in the world JSON file.
- Item serialization for machine inventories using Bukkit's object stream.

### Changed

- Only batteries receive generated energy; consumer demand will arrive with the M4 recipe
  chain.
- Machine and chunk events invalidate the network cache lazily instead of rebuilding each
  tick.

## [0.2.0] - 2026-12-09

### Added

- Item registry with 40 items and persistent `cc:item` / `cc:tier` tags.
- Machine framework: 22 machine types, placed instances, owner tracking.
- Place/break listeners that create and remove machines and drop the machine item.
- Per-world JSON persistence with async autosave and stale-machine cleanup.
- `/cc give` and `/cc debug machine list|place|break|save`.
- MiniMessage configuration for every user-facing message.

## [0.1.0] - 2026-12-09

### Added

- Gradle build targeting Paper 1.21.4 and Java 21.
- Plugin bootstrap, `/cc help|info|reload`, GitHub Actions CI.
