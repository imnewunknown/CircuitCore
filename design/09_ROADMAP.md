# CircuitCore roadmap: factory, robotics and endgame

Source: player/AI idea dump (`z.mohem/model.json` plus the priority table). Everything is
built stage by stage; each stage ships playable, documented and balanced before the next.

## Ground rules

- Every machine solves a real player problem (resources, farming, storage, energy, logistics).
- New content uses the existing systems: `MachineType`, `ItemKey`, workbench recipes, machine
  recipes, `MachineInstance` state, CE networks and guide pages with research locks.
- Server owners can tune or disable heavy features through `config.yml`.
- No feature moves player items without an explicit GUI action.

## Stage 1 - Machine Upgrades  ✅ shipped

- New item `machine_upgrade` (craftable, tier 3).
- Machine GUI gets an upgrade slot: right-click a machine with the item to apply, click the
  panel slot empty-handed to remove one level.
- Upgrades raise processing speed and internal buffer (Mk I-III, capped per machine).
- Persisted per machine, survives restarts; shown in the guide and machine lore.

## Stage 2 - Auto Input/Output  ✅ shipped

- Per-machine I/O mode: off / push / pull / both.
- Push moves finished outputs into adjacent containers; pull grabs matching inputs.
- Toggle in the machine GUI; respects cargo hubs and does not touch players' inventories.

## Stage 3 - Smart Storage  ✅ shipped

- Storage machine with a filter and 54 slots; merges and sorts item stacks.
- Cargo-compatible, so a factory can end in one sorted warehouse.

## Stage 4 - Energy chain  ✅ shipped

- Portable battery item (charge/discharge on right-click).
- Energy Monitor: live network stats on right-click (CE stored, flow, machine count).
- Wireless Energy: transmitter/receiver pair with range and loss, configurable.
- Portable Charger device for the inventory.

## Stage 5 - Auto Harvester  ✅ shipped

- Machine that harvests mature crops in a radius, replants and stores the yield.
- Consumes CE per harvest; respects protections and only touches its own farmland area.

## Stage 6 - Utility Robot and modules  ✅ shipped

- Robot item/entity in three marks; carries one module at a time.
- Modules: farming, woodcutting, mining, sorting. Crafted from data items that are hard to
  make and consumed by the module recipe.
- Robots work in a claimed area around their dock, consume CE and stop when the area is
  exhausted. Fully configurable radius and speed.

## Stage 7 - Signal System  ✅ shipped

- Signal Sender, Receiver and Signal Panel.
- Sender/receiver pairs form a channel; the panel sends stacks between linked points.
- Range, channel names and permissions are configurable.

## Stage 8 - Crypto and Converter  ✅ shipped

- Crypto Miner machine that produces `digital_coin` over time using CE.
- Converter turns coins into configured resource bundles (server-configurable table, no hard
  coded "get rich" defaults).
- Rates are intentionally slow; admins can disable the whole chain.

## Stage 9 - Mob Generator and DNA  ✅ shipped

- DNA items drop rarely from mobs, have 10 uses and encode the mob type.
- Mob Generator spawns the encoded mob inside its chamber, kills it and collects drops.
- Requires CE per spawn; no drops for bosses unless enabled.

## Stage 10 - Cosmetic tools  ✅ shipped

- Planned Block: a barrier-like block whose appearance can be changed with a block item.
- Flying Carpet: flight while holding it, fuelled by wool, disabled in configured worlds.

## Stage 11 - Supporting machines  ✅ shipped

- Industrial Crusher (ore doubling), Fluid Tank (fluids), Electric Furnace (fast smelting),
  Resource Scanner (nearby ore report), Industrial Backpack (portable storage), Machine
  Controller (link several machines), Waste Recycling (turn junk into scrap), Machine
  Security (owner-only access).
- Complete PDF wiki shipped in `docs/CircuitCore-Wiki.pdf` (77 pages, generated from the
  live item, machine, recipe and config catalogs).

## Acceptance per stage

1. `gradlew build` passes, tests added where practical.
2. Feature works on the test server and survives restart.
3. Guide entry + research lock entry, README EN/FA, CHANGELOG, release notes updated.
4. Commit is self-contained and pushed to `main`.
