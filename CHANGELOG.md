# Changelog

All notable changes to CircuitCore are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project
uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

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
