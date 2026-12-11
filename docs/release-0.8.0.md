# CircuitCore 0.8.0 — The Periodic Table

Release channel: **Beta**
Game version: **1.21.4** (tested on 1.21.11)
Loaders: **Paper**, **Purpur**
Java: **21**

This release adds the full periodic table to CircuitCore. All 118 chemical elements are
real items with stable ids, tooltips and guide pages, ready for the chemistry and
processing chains that follow.

## Highlights

- **118 elements** — hydrogen through oganesson, each with a stable id, custom model data
  and a tier-0 item definition.
- **Element tooltips** — atomic symbol, atomic number, periodic-table category and a
  gameplay hint for important elements such as silicon, uranium and iridium.
- **Guide chapter** — the **Elements** page lists the table by atomic number; clicking an
  element opens its item page.
- **Shortcut** — `/cc guide elements` opens the table directly; tab completion includes it.
- **Catalogue guard** — `ElementCatalogTest` verifies 118 elements, atomic-number order and
  unique ids, symbols and model data.

## Element ids

Element ids are the lowercase English names, so they work directly with the existing
commands:

```
/cc give hydrogen
/cc give carbon
/cc give oxygen
/cc give silicon
/cc give uranium
/cc give iridium
```

All 118 definitions are registered in the normal item catalogue, which now holds 199
items. They behave like every other CircuitCore item: persistent data container id,
tooltip, guide entry and `/cc give` support.

## Guide

The main guide menu now has an **Elements** chapter between Components and Devices. It is
paged, sorted by atomic number, and every icon opens the full item page with symbol,
number, category and hint.

## Notes

Elements are raw materials in this release. Chemistry machines (electrolysis, centrifuge,
fuel cells) and element-based recipes are planned as the next step, so the table is ready
before the processing chain lands.

## Requirements

- Paper 1.21.4 (Purpur expected to work; 1.21.11 verified)
- Java 21
- Server-side only; no client mod

## Upgrade notes

Existing worlds and `machines/<world>.json` files remain compatible. The release only adds
items and guide pages; no configuration migration is required.

## Install

1. Stop the server.
2. Put `CircuitCore-0.8.0.jar` in `plugins/`.
3. Start the server and run `/cc info`.
4. Run `/cc guide elements` or open the guide book and pick **Elements**.
