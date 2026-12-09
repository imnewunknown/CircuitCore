# CircuitCore 0.4.0 — PCB Production

Release channel: **Beta**
Game version: **1.21.4**
Loaders: **Paper**, **Purpur**
Java: **21**

This milestone turns the energy sandbox into a working factory: machines accept items,
consume CE and produce the whole chain up to the **Basic Circuit Board**.

## Highlights

- **Interactive machine panel** — drop inputs into the top row, take finished items from
  the second row, and watch the energy bar and job progress update live.
- **Six working machines** — Compressor, Wire Drawer, Smelter, 3D Printer, PCB Etcher and
  Solder Station, each with its documented recipes.
- **Full PCB chain** — copper → plate → wire; coal → plastic; sand → fiberglass → blank
  PCB; laminate, etch and solder into a Basic Circuit Board.
- **Restart-safe jobs** — the active recipe and progress are saved, so a half-finished
  craft continues after a server restart.
- **Crafting table recipes** — the M4 machines are craftable, with a manual wire recipe
  that bootstraps the first machine without a circular dependency.
- **Network-powered processing** — connected generators charge working machines before
  battery banks.
- **Safer handling** — output slots are take-only and breaking a machine drops its stored
  items.

## Requirements

- Paper 1.21.4 (Purpur expected to work)
- Java 21
- Server-side only; no client mod

## Upgrade notes

Existing `machines/<world>.json` files remain compatible. The new optional `recipe` field
is created when a machine starts a job; older entries load with idle machines. Placed
machines and stored CE are kept.

## Known limitations

- Machine panels are tested through the command-line tools; a manual in-game pass with a
  real player is recommended before a wide release.
- Recipes use vanilla placeholder materials until a resource pack exists.
- Research gating, components and devices arrive in the next milestones.

## Install

1. Stop the server.
2. Put `CircuitCore-0.4.0.jar` in `plugins/`.
3. Start the server and run `/cc info`.
