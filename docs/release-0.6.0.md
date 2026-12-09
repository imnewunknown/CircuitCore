# CircuitCore 0.6.0 — In-Game Guide

Release channel: **Beta**
Game version: **1.21.4** (tested on 1.21.11)
Loaders: **Paper**, **Purpur**
Java: **21**

This release makes CircuitCore self-documenting. Players no longer need the README or a
wiki tab to find out what to build next: the guide explains every machine, the PCB
chain, components, devices and energy, and renders the live recipe catalogue.

## Highlights

- **Guide book** — every player receives a CircuitCore Guide on their first join. A
  clickable welcome message opens it, and `/cc guide` works at any time.
- **Chapters** — Quick Start, Machines, PCB Chain, Components, Devices, Energy and
  Commands.
- **Machine pages** — crafting-table layout, tier, energy role, slot counts and every
  processing recipe with inputs, CE cost and duration.
- **Item pages** — producing machine, exact inputs, CE cost, duration, output amount,
  alternate recipes and which recipes consume the item.
- **Direct links** — `/cc guide copper_plate` or `/cc guide compressor` opens one entry.
- **Safe by construction** — the guide inventory is read-only; every click and drag is
  cancelled, so items cannot be stored or duplicated.
- **Always current** — pages are built from the live recipe and machine catalogues, and
  a unit test fails if a guided item id disappears.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/cc guide` | `circuitcore.guide` | Open the guide |
| `/cc guide <item\|machine>` | `circuitcore.guide` | Jump to one entry |
| `/cc give guide_book` | `circuitcore.give` | Get another guide book |

`circuitcore.guide` defaults to `true`.

## Requirements

- Paper 1.21.4 (Purpur expected to work; 1.21.11 verified)
- Java 21
- Server-side only; no client mod

## Upgrade notes

Existing `machines/<world>.json` files remain compatible. The guide adds one item
(`guide_book`) and one permission; no configuration migration is required.

Players who joined before this release receive the guide book on their next join once,
because the "already received" marker is new. Server owners can disable the welcome
message by editing `messages.guide-welcome` in `config.yml`.

## Known limitations

- The item page shows the first processing recipe when an item has several; alternate
  recipes are listed on the page and can be opened through the producing machine.
- Research gating, automation and the AI robot remain scheduled for M6.

## Install

1. Stop the server.
2. Put `CircuitCore-0.6.0.jar` in `plugins/`.
3. Start the server and run `/cc info`.
4. Join and right-click the guide book, or run `/cc guide`.
