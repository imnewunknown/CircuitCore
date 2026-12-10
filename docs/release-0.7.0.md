# CircuitCore 0.7.0 — Circuit Workbench & Useful Devices

Release channel: **Beta**
Game version: **1.21.4** (tested on 1.21.11)
Loaders: **Paper**, **Purpur**
Java: **21**

This release separates CircuitCore from vanilla crafting and turns devices into real
remote control terminals. Machines are now built in their own **Circuit Workbench**, every
tooltip explains its stats, and a Monitor, Laptop or Server can control the factory in
range.

## Highlights

- **Circuit Workbench** — a dedicated 3×3 block and GUI replaces every vanilla
  crafting-table recipe. Custom recipes never appear in the recipe book or mix with
  vanilla recipes.
- **Persistent grid** — the nine slots live in the placed block. Closing the panel,
  breaking the block and restarting the server never duplicate or delete ingredients.
- **Shape-anywhere matching** — shaped layouts can be placed anywhere in the grid;
  shapeless recipes accept any order. Shift-click crafts as many as the stacks allow.
- **Starter kit** — every player receives a guide book and a Circuit Workbench on their
  first join. `/cc guidebook` and `/cc workbench` replace lost items.
- **SlimeFun-style tooltips** — every item description now shows machine CE draw or
  output, buffer, slot counts, cable throughput, device range and usage hints.
- **Remote terminals** — click **Remote Access** on any device to list every machine in
  range and open its real panel. Ranges: smartwatch 16, monitor 24, TV/smartphone 32,
  desktop PC/tablet 48, router/laptop 64, server/console global.
- **Offline devices** — a placed device without power reports `Offline` until a powered
  cable reaches it. Idle draw was reduced so one generator can support a small control
  room.
- **Guide fix** — right-clicking the guide book works from either hand and from inside the
  inventory; the GUI opens on the next tick to avoid the inventory-close race.
- **Harder mid-game** — gold foil, boards, ICs, silicon, foil and high-tier parts need
  somewhat more input, so the progression lasts longer.
- **Reactor fuel** — the Reactor now burns furnace fuel like the Coal Generator.

## Workbench recipes

The workbench contains nine recipes at launch: the manual copper wire bootstrap and the
Compressor, Smelter, Wire Drawer, PCB Etcher, Solder Station, 3D Printer, Assembler and
Charger. Machine processing recipes (the PCB chain and components) are unchanged in
structure and still run inside the machines.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/cc guide [item\|machine]` | `circuitcore.guide` | Open the guide or jump to an entry |
| `/cc guidebook` | `circuitcore.guide` | Get another guide book |
| `/cc workbench` | `circuitcore.guide` | Get another Circuit Workbench |
| `/cc give <id> [amount]` | `circuitcore.give` | Give any CircuitCore item |

`circuitcore.guide` defaults to `true`.

## Requirements

- Paper 1.21.4 (Purpur expected to work; 1.21.11 verified)
- Java 21
- Server-side only; no client mod

## Upgrade notes

Existing `machines/<world>.json` files remain compatible. The release adds one machine
type (`workbench`) and one item (`workbench`); no configuration migration is required.

Because CircuitCore recipes are no longer registered with Bukkit, items crafted with an
older version are still valid, but new machines must be made in the Circuit Workbench. Run
`/cc workbench` to get one. Players who joined before this release receive the workbench
on their next join once.

## Known limitations

- Workbench recipes are matched from the live in-memory catalogue; there is no recipe-book
  integration by design.
- Research gating, automation and the AI robot remain scheduled for M6.

## Install

1. Stop the server.
2. Put `CircuitCore-0.7.0.jar` in `plugins/`.
3. Start the server and run `/cc info`.
4. Join, place the Circuit Workbench and right-click it; right-click the guide book for
   the recipe layouts.
