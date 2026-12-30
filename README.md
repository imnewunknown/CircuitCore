# CircuitCore

**English** · [فارسی](README.fa.md)

> Technology machines, energy and progression for Paper servers.

CircuitCore is a **technology** plugin: process raw materials into
circuit boards, build electronic components, assemble devices (PC, laptop, phone,
server, AI robot) and power everything with a real energy network.

- **Minecraft:** Paper 1.21 – 26.4.1 (tested on 1.21.1, 1.21.11 and 26.4)
- **Java:** 21+ (Paper 26.x requires Java 25)
- **License:** GPL-3.0
- **Status:** v1.0.0

> Not affiliated with Mojang.

One jar runs on every Paper release from 1.21 through 26.4.1. Attribute and
material names that changed between those releases (for example the 1.21.3
attribute rename and the 26.x chain rename) are resolved at runtime.

**Wiki:** browse the full player and administrator guide online at
**<https://imnewunknown.github.io/CircuitCore/>** — installation, quick start,
energy, machines, chemistry, commands, configuration and FAQ.
A printable copy for v1.0.0 (Stages 1–11) is in
[`docs/CircuitCore-Wiki.pdf`](docs/CircuitCore-Wiki.pdf).

**Community:** join the CircuitCore Community Discord for support, builds, memes,
release pings and the ticket desk at **<https://discord.gg/pXudBhDt6n>**.

## Build

Requires JDK 21 (Gradle can auto-download it through the toolchain resolver).

```bash
./gradlew build
```

The plugin jar is written to `build/libs/CircuitCore-1.0.0.jar`.

## Install

1. Drop the jar into your server's `plugins/` folder.
2. Restart the server.
3. Run `/cc info`.

## Items and machines

Every CircuitCore item carries its id in the persistent data container under the
`cc:item` key, so items keep their identity across restarts, shulker boxes and
inventories. Item stacks are only created through the internal `ItemRegistry`.

Every item tooltip includes a short stat block: machines show their CE
draw or output, buffer, slot counts and usage hint, cables show throughput, and devices
show their remote range and function. The values come from the same definitions that
drive the machines, so the tooltip cannot drift away from the actual behaviour.

Placed machines are tracked per block and saved to
`plugins/CircuitCore/machines/<world>.json`:

```json
{"version":1,"machines":[{"id":"...","type":"compressor","x":10,"y":64,"z":-3,"energy":120.0,"progress":0.4,"fuel":0.0,"recipe":"copper_plate","inv":{}}]}
```

Saving runs every 5 minutes (configurable) and on shutdown; state is restored on the
next start. An in-progress job keeps its recipe id and progress, so it resumes after a
restart.

## Circuit Workbench

CircuitCore machines are **not** registered with the vanilla crafting table, so they never
mix with vanilla recipes or appear in the recipe book. Instead:

1. Every player receives a **Circuit Workbench** on their first join (and can get another
   with `/cc workbench`).
2. Place it like any block and right-click it to open a 3x3 recipe grid.
3. Arrange the ingredients, then click the result to craft one item or shift-click it to
   craft as many as the grid allows.

The nine grid slots are stored in the placed workbench, so ingredients survive closing the
panel, breaking the block and server restarts. Breaking the workbench drops everything in
its grid together with the workbench item. The guide shows the exact workbench layout for
every machine.

The workbench holds **127 recipes**: 64 machine types (every machine except the six
placeable devices built in the Assembler), all 43 gear pieces, the four robot modules,
eight tools/upgrades/utilities, the Signal Panel and manual copper wire, plus six vanilla
resource-conversion loops. `/cc give` is only needed for testing, never for progression.

If a player has no workbench at all, one can be crafted in a normal crafting table from
4 iron ingots, 4 copper ingots and a crafting table:

```text
I C I
C T C
I C I      I = iron ingot, C = copper ingot, T = crafting table
```

To bootstrap the first machine, two copper ingots can be combined into one copper wire
directly in the workbench; the Wire Drawer later turns one copper plate into four wires.

## PCB production chain

The whole basic circuit board chain runs inside machines:

| Step | Machine | Recipe |
|---|---|---|
| Refine | Compressor | 1 copper ingot → 1 copper plate (10 CE) |
| Draw | Wire Drawer | 1 copper plate → 4 copper wire (5 CE) |
| Smelt | Smelter | 2 coal → 1 plastic pellet (10 CE) |
| Print | 3D Printer | 2 sand + 1 plastic pellet → 1 fiberglass sheet (25 CE) |
| Print | 3D Printer | 2 fiberglass + 1 plastic pellet → 1 blank PCB (40 CE) |
| Laminate | Compressor | 1 blank PCB + 2 copper plates → copper-clad board (40 CE) |
| Etch | PCB Etcher | copper-clad board + etchant → etched board (50 CE) |
| Solder | Solder Station | water bottle + redstone → etchant (5 CE) |
| Solder | Solder Station | etched board + 4 copper wire + redstone → **basic circuit board** (30 CE) |

Drop inputs into the top row of a machine panel and take finished items from the second
row. Working machines are served before battery banks, so a connected coal generator
keeps the chain running. Machine items themselves are built in the Circuit Workbench; the
processing recipes above run inside the machines.

## Components and devices

The **Solder Station** turns boards and raw materials into T3 electronics: resistors,
capacitors, transistors, ICs, CPU/GPU Mk I, RAM 4/16GB, SSD 256GB, PSU 300W, lithium
cells, motors, sensors, Wi-Fi modules, keyboards and mice.

The **Assembler** combines those parts into T4 hardware: LCD/OLED panels, cooling fans,
chassis, CPU MK II/III, GPU MK II, RAM 64GB, SSD 1TB/4TB, motherboards, PSU 750W and the
finished devices:

| Device | Type | Range | What it does |
|---|---|---|---|
| Monitor | Placeable | 24 | Remote terminal for nearby machines |
| TV | Placeable | 32 | Mid-range wall terminal |
| Desktop PC | Placeable | 48 | Factory control terminal |
| Router | Placeable | 64 | Long-range network terminal |
| Server | Placeable | global | Remote terminal for every machine |
| Game Console | Placeable | global | Global factory console |
| Laptop | Portable | 64 | Portable factory terminal |
| Tablet | Portable | 48 | Portable factory terminal |
| Smartphone | Portable | 32 | Pocket remote terminal |
| Smartwatch | Portable | 16 | Portable status terminal |
| AI Core | Component | — | Endgame part for the robotics milestone |

Placeable devices need CE from a cable network and drain a small idle draw. Right-click a
placed device to open its panel, then click **Remote Access** to list every machine in
range; clicking an entry opens that machine's real panel. Portable devices open the same
terminal from the hand, centred on the player, so a laptop or server becomes an actual
control room instead of a static screen. Without power a placed device reports
**Offline** until a powered cable reaches it.

Devices are not just terminals: a powered device projects a **support field** to keep it
worth building in survival and skyblock. Monitors and TVs grant Night Vision, Desktop PCs
and Tablets grant Haste, the Server grants Regeneration, the Router and Smartwatch grant
Speed, and the Console grants Haste II. Portable devices project their field while held in
either hand, so a laptop or tablet is a travelling mining boost.

Every device panel and terminal is read-only, so nothing can be lost in them.

## Gear

Three tiers of tools and armour are built in the Circuit Workbench. Each tier uses a
different metal and supplies both tools (sword, pickaxe, axe, shovel, hoe) and a full
armour set (helmet, chestplate, leggings, boots):

| Tier | Base material | Crafting metal | Bonus | Durability |
|---|---|---|---|---|
| Copper | iron | copper plate | +1.00 attack, +0.50 toughness | 700-800 |
| Titanium | diamond | titanium | +2.50 attack, +2.00 toughness, +2 HP chestplate | 2,600-2,900 |
| Iridium | netherite | iridium + tungsten handle | +4.00 attack, +4.00 toughness, +4 HP chestplate | 4,200-4,600 |

Swords get the full damage bonus, pickaxes and axes 75%, shovels and hoes 50%. Every piece
also shows its bonus and durability in the tooltip.

Eight developer-themed tools add a stronger, faster alternative for each role:

| Item | Type | Attack | Speed | Durability |
|---|---|---|---|---|
| Python Sword | sword | +6.00 | +0.50 | 5,200 |
| Java Blade | sword | +5.50 | +0.70 | 4,800 |
| C# Saber | sword | +5.00 | +1.00 | 4,600 |
| C++ Cleaver | axe | +5.50 | +0.30 | 5,000 |
| Assembly Axe | axe | +3.50 | +0.20 | 3,200 |
| Rust Pickaxe | pickaxe | +4.00 | +0.40 | 3,600 |
| JavaScript Shovel | shovel | +2.50 | +0.30 | 3,000 |
| Kotlin Hoe | hoe | +3.00 | +0.50 | 2,800 |

The T4 tools use a master circuit board and iridium (with a tungsten handle); the T3 tools
use an advanced or basic board and titanium or copper.

Two developer-themed armour sets complete the technology kit:

| Set | Pieces | Toughness | Knockback resist | Max health | Durability |
|---|---|---|---|---|---|
| Servo (T3) | helmet, chestplate, leggings, boots | +2.50 | +0.05 | +2 (chestplate) | 2,300-3,000 |
| Cyber (T4) | helmet, chestplate, leggings, boots | +4.50 | +0.10 | +4 (chestplate) | 3,800-4,800 |

Servo armour uses titanium and an advanced board; Cyber armour uses iridium and a master
board.

## Resource farms

The workbench closes the resource loop with renewable crafting recipes, so a factory never
needs to strip-mine for bulk blocks:

| Output | Recipe |
|---|---|
| 2 Stone | 2 cobblestone + 1 coal |
| 2 Gravel | 2 cobblestone |
| 2 Sand | 2 gravel |
| 2 Netherrack | 2 cobblestone + 1 redstone |
| 2 Nether Quartz | 2 netherrack + 1 redstone |

Redstone is the catalyst for the nether side of the chain. The same recipes are listed on
the machine pages that run them.

## Automatic finders and generators

Every ore has a **Basic** finder that guarantees its own resource and an **Advanced** finder
that cycles faster, yields two items per cycle and also rolls every lower resource. All
finders are input-free and only need CE from a cable network:

| Resource | Basic cycle | Advanced cycle | Advanced bonus |
|---|---|---|---|
| Stone | 2 s | 1.6 s | 2 cobblestone |
| Coal | 2.5 s | 2 s | coal + cobblestone |
| Copper | 3 s | 2.5 s | copper + lower ores |
| Iron | 4 s | 3.25 s | iron + lower ores |
| Quartz | 3.5 s | 3 s | quartz + lower ores |
| Redstone | 4.5 s | 3.75 s | redstone + lower ores |
| Lapis | 5.5 s | 4.5 s | lapis + lower ores |
| Gold | 6 s | 5 s | gold + lower ores |
| Diamond | 10 s | 8.5 s | diamond + lower ores |
| Emerald | 11 s | 9.5 s | emerald + lower ores |

The **Resource Generator Mk I/II/III** produces every resource from a single machine. Higher
tiers are faster and have better rare-drop odds; Mk III yields two items per cycle:

| Machine | Tier | Cost | Cycle |
|---|---|---|---|
| Resource Generator Mk I | 2 | 100 CE | 5 s |
| Resource Generator Mk II | 3 | 150 CE | 4 s |
| Resource Generator Mk III | 4 | 220 CE | 3 s |

Every automatic machine has no input slots: connect it to the energy network and take the
finished items from the second row of the panel. Nothing breaks real blocks, so terrain is
never damaged.

## Cargo network

The **Cargo Hub** is the item side of the cable network. Place it next to a cable and it
joins the same network as the machines around it. Every tick it pulls finished output out
of every machine on that network and pushes it into any chest, barrel or hopper touching
the hub, falling back to its own nine slots. Each moved stack costs 4 CE, so a factory
becomes one pickup point instead of a walk between machines. Without a cable connection the
hub has no network to drain.

**Smart Storage** sits next to a hub as a filtered warehouse: 45 storage slots, eight filter
slots (leave them empty to accept everything) and a sort button that merges and orders the
contents. Cargo only inserts items matching a filter, while players can move anything by
hand. It has no energy buffer of its own.

Cables are player heads rather than plain blocks. Each tier wears a real skin of the ore
block it carries — copper, iron, gold and diamond — and the item name, hologram and display
colour match it, so a network is readable at a glance. The texture is embedded in the item,
so it renders even if Mojang name lookup is slow. Cables also carry custom model data
`1001`-`1004`, so a resource pack can give the inventory icon a true cable shape; the
placed block keeps its ore face.

## Floating labels and settings

Placed machines and devices show a floating label above the block with
their name, current CE buffer and a live status such as **Working 45%**, **Charging**,
**Generating**, **Online** or **No power**. Labels are non-persistent, refresh once per
second and disappear automatically when the machine is broken or its chunk unloads. The
text is rendered at half size (`settings.holograms.scale`, default `0.5`) so it stays
readable without covering the machine. They can be turned off in
`settings.holograms.enabled`, or by staff from the guide's **Settings** page.

The **Settings** page (bottom bar of the guide, or `/cc guide settings`) is open to every
player. It shows the live server rates, an About card and a personal **Guide sounds**
switch. Staff also see the hologram switch, storage details and config path; changes are
applied without editing the file.

## In-game guide

Every player receives a **CircuitCore Guide** book and a **Circuit Workbench** on their
first join. Right-click the book, or run `/cc guide`, to open a read-only guide with
chapters for the quick start, every machine, the PCB chain, components, the chemistry
chain, devices and gear. The **Settings** and **Commands** chapters sit in the bottom bar;
the **Back** button is one row above the bottom and goes up one level (item → chapter,
machine → machine list). There is no separate Resources or Energy
chapter: those recipes and rates appear on the machine pages.

- Machine pages show the Circuit Workbench layout, tier, energy role and every recipe the
  machine can run.
- Item pages show the producing machine, inputs, CE cost, duration, output amount and
  which recipes consume the item. Every recipe page also lists the required ingredients
  in a `Needs:` line (for both machine and Workbench recipes).
- `/cc guide <item|machine>` jumps straight to one entry.
- `/cc guide search <text>` lists matching items and machines in chat; click a result to
  open its page. Matching looks at both display names and ids.
- Advanced entries (tier `settings.guide.research-min-tier` and above, default 3) start
  locked. Locked entries appear as **barrier** icons in chapter lists and pages. Open a
  **Research Table**, pick any entry from its list and research it to unlock that page for
  your player permanently; nothing in your inventory is consumed.
- Sneak + right-click a placed machine, device or workbench with the guide book to open
  its page; sneak + right-click a cable prints the live network stats.
- Custom-item ingredients on recipe pages are clickable, so a recipe can be followed from
  raw part to finished product without typing ids.
- `/cc guide elements` opens the periodic table.
- `/cc guide settings` opens the settings page.
- `/cc guidebook` and `/cc workbench` replace a lost starter item.

The guide reads the live recipe catalogue, so it always matches the recipes that are
actually available in the Circuit Workbench.

## Periodic table and chemistry

CircuitCore registers the **25 most familiar chemical elements** as tier-0 items:

| | | | | |
|---|---|---|---|---|
| H Hydrogen | He Helium | C Carbon | N Nitrogen | O Oxygen |
| Na Sodium | Mg Magnesium | Al Aluminium | Si Silicon | P Phosphorus |
| S Sulfur | Cl Chlorine | Ca Calcium | Ti Titanium | Cr Chromium |
| Fe Iron | Ni Nickel | Cu Copper | Zn Zinc | Ag Silver |
| Sn Tin | W Tungsten | Ir Iridium | Au Gold | U Uranium |

Every element has its own id, custom model data, tooltip and guide entry. The chemistry
chain runs through the **Chemical Extractor**, a tier-2 machine built in the Circuit
Workbench:

1. The **Compressor** turns a glass bottle and an iron ingot into **2 Air Canisters**.
2. The **Chemical Extractor** splits air canisters into oxygen and nitrogen, electrolyses
   water into hydrogen, chlorine and sulfur, and refines raw ore into metals:
   raw copper gives copper, zinc and tin; raw iron gives iron, chromium, nickel and
   titanium; raw gold gives gold and silver. Carbon comes from charcoal, silicon from
   sand and carbon, and the rare elements come from glowstone, calcite, clay, diorite,
   bone meal, ancient debris and amethyst.
3. Elements feed back into the existing chain: one copper element makes **2 copper
   plates**, one gold element makes **2 gold foil**, and one silicon element plus coal
   makes **2 silicon chunks**. CPU Mk III needs iridium, the AI Core needs tungsten and
   iridium, and the Reactor needs uranium and tungsten.

Tooltips show the atomic symbol, atomic number, periodic-table category and a gameplay
hint. The guide's **Elements** chapter lists the curated table by atomic number and every
entry links to its item page.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/cc help` | `circuitcore.use` | Show help |
| `/cc guide [item\|machine\|elements\|settings]` | `circuitcore.guide` | Open the in-game guide |
| `/cc guide search <text>` | `circuitcore.guide` | Find items and machines with clickable results |
| `/cc research` | `circuitcore.research` | Open the Research Table guide page |
| `/cc guidebook` | `circuitcore.guide` | Get another guide book |
| `/cc workbench` | `circuitcore.guide` | Get another Circuit Workbench |
| `/cc info` | `circuitcore.use` | Plugin information and machine count |
| `/cc give <id> [amount]` | `circuitcore.give` | Give a CircuitCore item (op) |
| `/cc debug machine <list\|place\|break\|save\|energy\|fuel\|insert\|items>` | `circuitcore.admin` | Inspect and test machines |
| `/cc debug item <id\|all>` | `circuitcore.admin` | Build one or every registered item |
| `/cc debug energy` | `circuitcore.admin` | List cable networks and stored CE |
| `/cc reload` | `circuitcore.admin` | Reload configuration |

Help, tab completion and the guide's **Commands** page hide `give`, `reload` and `debug`
from senders who lack the matching permission. Commands in the guide can be clicked to get
a click-to-use link in chat. The guide's Settings page is public; its server-wide switches
require `circuitcore.settings` (default `op`).

## Guide research

Advanced guide pages start locked. The threshold is `settings.guide.research-min-tier`
(default `3`): items and machines at that tier or above show a short "locked" card instead
of their recipe details.

- Right-click a **Research Table** to open its panel. Every researchable entry is listed in
  the paginated picker with locked entries first; selecting one previews it, shows your
  progress and offers a **Research this item** button. A held CircuitCore item is preselected
  automatically.
- Research is permanent for that player and stored in the player data; nothing in the
  inventory is **consumed**.
- A successful scan unlocks exactly that entry and opens its guide page immediately.
- `/cc research` opens the Research Table page. `/cc guide search` only lists entries you
  have unlocked; when a search matches only locked entries it says how many are locked.
- Every player, staff included, has their own research progress. Set
  `research-min-tier: 0` to lock every non-default entry, or a high value such as `9` to
  turn research gating off.

## Machine upgrades

- Craft a **Machine Upgrade** in the Circuit Workbench (advanced board, motors, copper
  plates and a redstone block).
- Right-click a placed machine with the upgrade to add one level, or click the upgrade slot
  in the machine panel with it. Click the slot empty-handed to take one level back.
- Each level gives **+25% processing speed** and **+50% CE buffer**, up to level 3.
  Generators and batteries only gain buffer capacity; cables and the workbench/research
  table cannot be upgraded.
- Levels are saved with the machine and survive restarts.

## Auto input/output

- Every machine with item slots has an **Auto I/O** button in its panel. Click it to cycle
  **Off → Push → Pull → Push and pull**.
- **Push** sends finished outputs into adjacent chests, barrels or hoppers. **Pull** grabs
  matching recipe inputs from them. Neighbouring CircuitCore machines are ignored, so items
  never disappear into a machine block.
- At most one stack moves per direction per energy tick; no input items are pulled into a
  machine that has no matching recipe.

## Automatic harvesting

- **Auto Harvester:** scans a small cube around itself on a timer, harvests only mature crops
  (wheat, carrots, potatoes, beetroot, nether wart, sweet berries, cocoa), replants them and
  stores the drops in its output row.
- It costs CE per harvested block and fires a block-break event for the owner, so protection
  plugins can veto a crop. Radius, interval, blocks per cycle and cost live under
  `settings.farming`.

## Utility Robot

- **Utility Robot Dock** carries one module in its first slot and works a cube around itself.
  Modules cover **farming** (harvest and replant), **woodcutting** (fell logs), **mining**
  (extract ores with a diamond pickaxe) and **sorting** (vacuum nearby dropped items).
- Every action costs CE. Machine Upgrade levels add one block of radius and 25% speed each,
  up to three levels. Owner block-break events are fired for protection plugins.
- Radius, interval, actions per cycle and cost live under `settings.robotics`.

## Cosmetic tools

- **Planned Block:** places a solid barrier that renders any block you right-click it with; the
  texture block is consumed and breaking the barrier returns the Planned Block item.
- **Flying Carpet:** hold it to fly. It burns one wool from your inventory every
  `settings.cosmetics.flying-carpet.fuel-interval-ticks` ticks, stays grounded when no wool
  is left and can be disabled entirely or per world.

## Supporting machines

- **Industrial Crusher** (T2): put raw iron, gold or copper in the top row to double it into
  ingots. CE cost and ticks live under `settings.supporting.crusher`.
- **Electric Furnace** (T2): fast CE smelting for ores, deepslate ores, sand, cobblestone,
  netherrack, clay, food and logs. Inputs go in the top row, results in the second; tuning is
  under `settings.supporting.electric-furnace`.
- **Waste Recycler** (T2): turns rotten flesh, bones, string, spider eyes, poisonous potatoes,
  wheat seeds and gravel into **Scrap**; nine Scrap craft an iron nugget.
- **Fluid Tank:** right-click with a filled bucket (water, lava, milk, powder snow) to store
  1,000 mB, and with an empty bucket to fill it again. It holds only one fluid type at a time;
  capacity is `settings.supporting.fluid-tank.capacity-mb`.
- **Resource Scanner** (T3): right-click to spend CE from its buffer and list nearby ore blocks
  in chat. Radius and cost are under `settings.supporting.scanner`.
- **Machine Controller** (T3): right-click to pause or resume every working machine within
  `settings.supporting.controller.radius`. Paused machines keep buffers, inventories and
  progress, stop processing, auto I/O and generator output, and stay paused across restarts.
- **Machine Security Card** (T3): right-click a machine to lock it to its owner, or unlock it
  again. Other players cannot use or break a locked machine; `circuitcore.admin` bypasses it.
- **Industrial Backpack** (T3): a stack-size-one item holding 27 slots in its own persistent
  data. Right-click to open it, sneak-right-click near a container to open the backpack instead,
  and its contents travel with the item across restarts.

## Mob Generator and DNA

- Mobs killed by a player rarely drop a **DNA Sample** (2% by default). A sample encodes that
  mob and holds 10 uses.
- **Mob Generator:** put a sample in its input slot. Each cycle it spawns the encoded mob,
  kills it and stores the loot in its output row, spending CE and one DNA use per spawn.
- Bosses (Ender Dragon, Wither, Warden, Elder Guardian) stay excluded unless
  `settings.dna.allow-bosses` is on. Drop chance, uses, interval and cost are configurable.

## Digital Coin chain

- **Crypto Miner:** slowly converts CE into **Digital Coins**. It is intentionally slow and can be
  switched off with `settings.crypto.enabled: false`.
- **Coin Converter:** consumes one coin per cycle and pays out the bundles in
  `settings.crypto.bundles` (written as `minecraft:material:amount`, cycled in order), so the
  server owner owns the economy.
- Interval, cost and payout table all live under `settings.crypto`.

## Signal network

- **Signal Sender** and **Signal Receiver** move item stacks between distant points. A sender
  holds 9 input slots and pushes one stack per cycle into a matching receiver's 9 output slots.
- **Signal Panel:** rename it in an anvil to choose a channel (unrenamed = `default`), then
  right-click a sender and a receiver to write that channel into both. Only equal channels and
  blocks inside the configured range link.
- Each transferred stack costs CE. Range, interval and cost live under `settings.signals`.

## Portable energy and wireless links

- **Portable Battery:** right-click a machine or cable to charge from its network; sneak-right-click
  to release CE back. The charge lives in the item and survives restarts.
- **Energy Monitor:** right-click a cable or machine to print stored CE, capacity, members and
  cable throughput.
- **Portable Charger:** right-click a powered machine to fill every Portable Battery in your
  inventory at once; right-click air to open its device panel.
- **Wireless Transmitter / Receiver:** separate cable networks can exchange CE over a configured
  range with a configured loss. Cable links stay more efficient.

All rates live under `settings.energy` (`portable-battery-*`, `portable-charger-rate`,
`wireless-*`) and apply after `/cc reload`.

## Energy (CE)

Every machine works with **Circuit Energy (CE)**. A single task ticks the energy network
every 10 game ticks (twice per second).

- **Generators** fill their own buffer: hand crank (right-click, +8 CE), coal generator
  (8 CE/t, burns coal, charcoal and coal blocks — one coal is 800 CE), solar panels
  (1 / 3 / 8 CE/t for Mk I / II / III) and wind turbines (2 CE/t, doubled in storms).
- **Cables** connect machines from any of their six faces. A network's throughput is the
  throughput of its weakest cable: copper 128, iron 512, gold 2048, diamond 8192 CE/t.
- **Battery banks** receive leftover energy and keep it for later.
- **Machine panel:** normal right-click opens the machine panel with the energy bar, input
  and output slots, job progress and network size. Shift-right-click a coal generator with
  fuel to insert it. Right-click a hand crank to generate CE.

The difficulty can be tuned without rebuilding: `settings.energy.generator-multiplier`
scales every generator, and `settings.energy.consumption-multiplier` scales recipe costs
and device draw. The defaults are deliberately slower than the first beta.

Networks are cached and rebuilt lazily when a machine is placed/broken or a chunk
loads/unloads. Use `/cc debug energy` to inspect them.

## Roadmap

- **M1** Project scaffold, `/cc` command, CI — done
- **M2** Item registry, machine framework, place/break, JSON persistence — done
- **M3** Energy network, cables, batteries, generators, machine GUI — done
- **M4** PCB production chain, machine crafting, interactive machine panels — done
- **M5** Components, Assembler, monitors, PCs and portable devices — done
- **0.6** In-game guide with live recipe pages — done
- **0.7** Circuit Workbench, item stat tooltips, device remote terminals — done
- **0.8** Full periodic table as items, guide chapter, element tooltips — done
- **0.9** Curated 25-element table, Chemical Extractor chain, element upgrades — done
- **0.10** Floating machine labels, guide settings, config-tuned energy and harder generators — done
- **0.11** Supporting machines: crusher, furnace, recycler, fluid tank, scanner, controller, security, backpack — done
- **1.0.0** PDF wiki, documentation refresh and release build — done
- **M6** Automation, AI robot, research tree

Full design docs live in [`design/`](design/00_OVERVIEW.md).

## License

GPL-3.0 — see [LICENSE](LICENSE).

When you copy, modify or redistribute CircuitCore, keep the copyright notice and
credit the original source: [CircuitCore](https://github.com/imnewunknown/CircuitCore).
