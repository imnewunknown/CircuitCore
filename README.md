# CircuitCore

**English** · [فارسی](README.fa.md)

> Technology machines, energy and progression for Paper servers.

CircuitCore is a SlimeFun-inspired **technology** plugin: process raw materials into
circuit boards, build electronic components, assemble devices (PC, laptop, phone,
server, AI robot) and power everything with a real energy network.

- **Minecraft:** Paper 1.21.4
- **Java:** 21
- **License:** MIT
- **Status:** v0.3 (in development)

> Not affiliated with Mojang or SlimeFun.

## Build

Requires JDK 21 (Gradle can auto-download it through the toolchain resolver).

```bash
./gradlew build
```

The plugin jar is written to `build/libs/CircuitCore-0.3.0.jar`.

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
{"version":1,"machines":[{"id":"...","type":"compressor","x":10,"y":64,"z":-3,"energy":120.0,"progress":0.4,"fuel":0.0,"inv":{}}]}
```

Saving runs every 5 minutes (configurable) and on shutdown; state is restored on the
next start.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/cc help` | `circuitcore.use` | Show help |
| `/cc info` | `circuitcore.use` | Plugin information and machine count |
| `/cc give <id> [amount]` | `circuitcore.give` | Give a CircuitCore item (op) |
| `/cc debug machine <list\|place\|break\|save>` | `circuitcore.admin` | Inspect and test machines |
| `/cc debug energy` | `circuitcore.admin` | List cable networks and stored CE |
| `/cc reload` | `circuitcore.admin` | Reload configuration |

## Energy (CE)

Every machine works with **Circuit Energy (CE)**. A single task ticks the energy network
every 10 game ticks (twice per second).

- **Generators** fill their own buffer: hand crank (right-click, +8 CE), coal generator
  (burns coal, charcoal and coal blocks), solar panels and wind turbines.
- **Cables** connect machines from any of their six faces. A network's throughput is the
  throughput of its weakest cable: copper 128, iron 512, gold 2048, diamond 8192 CE/t.
- **Battery banks** receive the generated energy first and keep it for later.
- **Machine panel:** normal right-click opens a read-only GUI with the energy bar, fuel
  status, progress and network size. Shift-right-click a coal generator with fuel to insert
  it. Right-click a hand crank to generate CE.

Networks are cached and rebuilt lazily when a machine is placed/broken or a chunk
loads/unloads. Use `/cc debug energy` to inspect them.

## Roadmap

- **M1** Project scaffold, `/cc` command, CI — done
- **M2** Item registry, machine framework, place/break, JSON persistence — done
- **M3** Energy network, cables, batteries, generators, machine GUI — in progress
- **M4** PCB production chain
- **M5** Components and devices
- **M6** Automation, AI robot, research tree, release

Full design docs live in [`design/`](design/00_OVERVIEW.md).

## License

MIT — see [LICENSE](LICENSE).
