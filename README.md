# CircuitCore

**English** · [فارسی](README.fa.md)

> Technology machines, energy and progression for Paper servers.

CircuitCore is a SlimeFun-inspired **technology** plugin: process raw materials into
circuit boards, build electronic components, assemble devices (PC, laptop, phone,
server, AI robot) and power everything with a real energy network.

- **Minecraft:** Paper 1.21.4
- **Java:** 21
- **License:** MIT
- **Status:** v0.2 (in development)

> Not affiliated with Mojang or SlimeFun.

## Build

Requires JDK 21 (Gradle can auto-download it through the toolchain resolver).

```bash
./gradlew build
```

The plugin jar is written to `build/libs/CircuitCore-0.2.0.jar`.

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
{"version":1,"machines":[{"id":"...","type":"compressor","x":10,"y":64,"z":-3,"energy":120.0,"progress":0.4,"inv":{}}]}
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
| `/cc reload` | `circuitcore.admin` | Reload configuration |

## Roadmap

- **M1** Project scaffold, `/cc` command, CI — done
- **M2** Item registry, machine framework, place/break, JSON persistence — done
- **M3** Energy network, cables, batteries, generators
- **M4** PCB production chain
- **M5** Components and devices
- **M6** Automation, AI robot, research tree, release

Full design docs live in [`design/`](design/00_OVERVIEW.md).

## License

MIT — see [LICENSE](LICENSE).
