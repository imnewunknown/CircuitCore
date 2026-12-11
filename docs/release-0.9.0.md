# CircuitCore 0.9.0 — The Chemistry Chain

Release channel: **Beta**
Game version: **1.21.4** (tested on 1.21.11)
Loaders: **Paper**, **Purpur**
Java: **21**

This release turns the periodic table into a real production chain. The table is now
curated to the 25 most famous elements, and every one of them is made in the new
**Chemical Extractor** instead of being a decorative catalogue entry.

## Highlights

- **25 famous elements** — hydrogen, helium, carbon, nitrogen, oxygen, sodium, magnesium,
  aluminium, silicon, phosphorus, sulfur, chlorine, calcium, titanium, chromium, iron,
  nickel, copper, zinc, silver, tin, tungsten, iridium, gold and uranium.
- **Chemical Extractor** — a tier-2 machine built in the Circuit Workbench with three
  input and three output slots and 25 live recipes.
- **Air Canister** — the Compressor turns a glass bottle and an iron ingot into two
  canisters; the extractor splits them into oxygen and nitrogen.
- **Ore refining** — raw copper gives copper, zinc and tin; raw iron gives iron, chromium,
  nickel and titanium; raw gold gives gold and silver; water, air, charcoal, sand, bone
  meal, calcite, clay, diorite, glowstone, ancient debris and amethyst supply the rest.
- **Element upgrades** — one copper element makes two copper plates, one gold element
  makes two gold foil, and one silicon element plus coal makes two silicon chunks.
- **High-tier gates** — CPU Mk III needs iridium, the AI Core needs tungsten and iridium,
  and the Reactor is now craftable from uranium and tungsten.
- **Guide integration** — the Elements chapter shows each element's source machine and
  links to its item page; `/cc guide elements` opens it directly.

## Chemistry chain at a glance

```
Coal/charcoal ─┐
Sand ──────────┼─> Chemical Extractor ─> C, Si, O, N, H, Cl, S, ...
Raw ores ──────┤                              │
Air Canister ──┘                              ├─> 2x copper plate
                                              ├─> 2x gold foil
                                              └─> 2x silicon chunk
                                                     │
                                       CPU Mk III / AI Core / Reactor
```

## New machine

| Machine | Tier | Inputs | Outputs | Buffer | Draw |
|---|---|---|---|---|---|
| Chemical Extractor | 2 | 3 | 3 | 3,000 CE | 20 CE/t |

Craft it in the Circuit Workbench with iron ingots, copper plates, basic circuit boards
and a brewing stand.

## Catalogue

The item catalogue now holds **108 definitions**: the 81 previous items, 25 elements, the
Chemical Extractor and the Air Canister. There are 30 machine types and 11 Circuit
Workbench recipes. The new `ElementCatalogTest` and `RecipeRegistryTest` checks verify the
curated table, the source recipe for every element and the high-tier element gates.

## Upgrade notes

Existing worlds and `machines/<world>.json` files remain compatible. Items from the
previous 118-element build that are no longer in the curated table are simply unknown to
the new registry; no configuration migration is required. Re-run `/cc debug item all` to
verify the catalogue after installing.

## Install

1. Stop the server.
2. Put `CircuitCore-0.9.0.jar` in `plugins/`.
3. Start the server and run `/cc info` (expect 108 items).
4. Run `/cc debug item all` (expect 108/108).
5. Open the guide book, pick **Elements**, or run `/cc guide elements`.
