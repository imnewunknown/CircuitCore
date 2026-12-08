# CircuitCore 0.3.0 — Energy

Release channel: **Beta**
Game version: **1.21.4**
Loaders: **Paper**, **Purpur**
Java: **21**

This milestone introduces the energy layer: generate CE, move it through tiered cables,
store it in battery banks and inspect every machine from an in-game panel.

## Highlights

- **CE energy network** — cables form connected components and machines attach from any
  of their six faces.
- **Four cable tiers** — copper, iron, gold and diamond, with the weakest cable limiting
  the whole network.
- **Generators** — hand crank, coal generator, three solar panel tiers and wind turbine.
- **Battery banks** — 100,000 CE and 500,000 CE storage tiers.
- **Machine panel** — right-click a machine to see stored CE, capacity, fuel, progress and
  network size.
- **Fuel handling** — shift-right-click a coal generator with coal, charcoal or a coal
  block to insert it.
- **Debug tools** — `/cc debug energy` lists networks; `/cc debug machine energy|fuel`
  sets buffers for testing.

## Requirements

- Paper 1.21.4 (Purpur expected to work)
- Java 21
- Server-side only; no client mod

## Upgrade notes

Existing `machines/<world>.json` files remain compatible. The new `fuel` field defaults
to `0` for machines saved by older versions. Placed machines are kept across the upgrade.

## Known limitations

- Machine recipes and item processing arrive in M4; machines currently provide the energy
  framework and their buffers.
- Reactor fuel, coolant and explosion behavior are planned for a later milestone.
- Blocks use vanilla placeholder materials until a resource pack is available.

## Install

1. Stop the server.
2. Put `CircuitCore-0.3.0.jar` in `plugins/`.
3. Start the server and run `/cc info`.
