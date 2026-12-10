# CircuitCore

**English** · [فارسی](README.fa.md)

> Technology machines, energy and progression for Paper servers.

CircuitCore is a SlimeFun-inspired **technology** plugin: process raw materials into
circuit boards, build electronic components, assemble devices (PC, laptop, phone,
server, AI robot) and power everything with a real energy network.

- **Minecraft:** Paper 1.21.4 (tested on 1.21.11)
- **Java:** 21
- **License:** MIT
- **Status:** v0.6 (in development)

> Not affiliated with Mojang or SlimeFun.

**Documentation:** <https://imnewunknown.github.io/CircuitCore/> · source in [`wiki/`](wiki/) · [فارسی](README.fa.md)

## Build

Requires JDK 21 (Gradle can auto-download it through the toolchain resolver).

```bash
./gradlew build
```

The plugin jar is written to `build/libs/CircuitCore-0.6.0.jar`.

## Install

1. Drop the jar into your server's `plugins/` folder.
2. Restart the server.
3. Run `/cc info`.

## Items and machines

Every CircuitCore item carries its id in the persistent data container under the
`cc:item` key, so items keep their identity across restarts, shulker boxes and
inventories. Item stacks are only created through the internal `ItemRegistry`.

Placed machines are tracked per block and saved to
`plugins/CircuitCore/machines/<world>.json`:

```json
{"version":1,"machines":[{"id":"...","type":"compressor","x":10,"y":64,"z":-3,"energy":120.0,"progress":0.4,"fuel":0.0,"recipe":"copper_plate","inv":{}}]}
```

Saving runs every 5 minutes (configurable) and on shutdown; state is restored on the
next start. An in-progress job keeps its recipe id and progress, so it resumes after a
restart.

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
keeps the chain running. Machine recipes for the Compressor, Smelter, Wire Drawer, PCB
Etcher, Solder Station and 3D Printer are registered in the crafting table; a manual
shapeless recipe (2 copper ingots → 1 wire) bootstraps the first machines.

## Components and devices

The **Solder Station** turns boards and raw materials into T3 electronics: resistors,
capacitors, transistors, ICs, CPU/GPU Mk I, RAM 4/16GB, SSD 256GB, PSU 300W, lithium
cells, motors, sensors, Wi-Fi modules, keyboards and mice.

The **Assembler** combines those parts into T4 hardware: LCD/OLED panels, cooling fans,
chassis, CPU MK II/III, GPU MK II, RAM 64GB, SSD 1TB/4TB, motherboards, PSU 750W and the
finished devices:

| Device | Type | What it does |
|---|---|---|
| Monitor / TV | Placeable | Live server, factory and energy overview |
| Desktop PC | Placeable | Factory overview and network status |
| Server / Router | Placeable | Network and infrastructure overview |
| Game Console | Placeable | Status panel |
| Laptop / Smartphone / Tablet / Smartwatch | Portable | Opens the same device panel from the hand |
| AI Core | Component | Endgame part for the robotics milestone |

Placeable devices need CE from a cable network and drain a small idle draw; right-click
opens the read-only **Device** panel. Portable devices open the same panel when
right-clicked. Device panels never accept items, so nothing can be lost in them.

## In-game guide

Every player receives a **CircuitCore Guide** book on their first join. Right-click it,
or run `/cc guide`, to open a read-only guide with chapters for the quick start, every
machine, the PCB chain, components, devices, energy and commands.

- Machine pages show the crafting-table layout, tier, energy draw and every recipe the
  machine can run.
- Item pages show the producing machine, inputs, CE cost, duration, output amount and
  which recipes consume the item.
- `/cc guide <item|machine>` jumps straight to one entry.

The guide reads the live recipe catalogue, so it always matches the recipes that are
actually registered on the server.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/cc help` | `circuitcore.use` | Show help |
| `/cc guide [item\|machine]` | `circuitcore.guide` | Open the in-game guide |
| `/cc info` | `circuitcore.use` | Plugin information and machine count |
| `/cc give <id> [amount]` | `circuitcore.give` | Give a CircuitCore item (op) |
| `/cc debug machine <list\|place\|break\|save\|energy\|fuel\|insert\|items>` | `circuitcore.admin` | Inspect and test machines |
| `/cc debug energy` | `circuitcore.admin` | List cable networks and stored CE |
| `/cc reload` | `circuitcore.admin` | Reload configuration |

## Energy (CE)

Every machine works with **Circuit Energy (CE)**. A single task ticks the energy network
every 10 game ticks (twice per second).

- **Generators** fill their own buffer: hand crank (right-click, +8 CE), coal generator
  (burns coal, charcoal and coal blocks), solar panels and wind turbines.
- **Cables** connect machines from any of their six faces. A network's throughput is the
  throughput of its weakest cable: copper 128, iron 512, gold 2048, diamond 8192 CE/t.
- **Battery banks** receive leftover energy and keep it for later.
- **Machine panel:** normal right-click opens the machine panel with the energy bar, input
  and output slots, job progress and network size. Shift-right-click a coal generator with
  fuel to insert it. Right-click a hand crank to generate CE.

Networks are cached and rebuilt lazily when a machine is placed/broken or a chunk
loads/unloads. Use `/cc debug energy` to inspect them.

## Roadmap

- **M1** Project scaffold, `/cc` command, CI — done
- **M2** Item registry, machine framework, place/break, JSON persistence — done
- **M3** Energy network, cables, batteries, generators, machine GUI — done
- **M4** PCB production chain, machine crafting, interactive machine panels — done
- **M5** Components, Assembler, monitors, PCs and portable devices — done
- **0.6** In-game guide with live recipe pages — done
- **M6** Automation, AI robot, research tree, release

Full design docs live in [`design/`](design/00_OVERVIEW.md).

## License

MIT — see [LICENSE](LICENSE).
