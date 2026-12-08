# CircuitCore

**English** · [فارسی](README.fa.md)

> Technology machines, energy and progression for Paper servers.

CircuitCore is a SlimeFun-inspired **technology** plugin: process raw materials into
circuit boards, build electronic components, assemble devices (PC, laptop, phone,
server, AI robot) and power everything with a real energy network.

- **Minecraft:** Paper 1.21.4
- **Java:** 21
- **License:** MIT
- **Status:** v0.1 (in development)

> Not affiliated with Mojang or SlimeFun.

## Build

Requires JDK 21 (Gradle can auto-download it through the toolchain resolver).

```bash
./gradlew build
```

The plugin jar is written to `build/libs/CircuitCore-0.1.0.jar`.

## Install

1. Drop the jar into your server's `plugins/` folder.
2. Restart the server.
3. Run `/cc info`.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/cc help` | `circuitcore.use` | Show help |
| `/cc info` | `circuitcore.use` | Plugin information |
| `/cc reload` | `circuitcore.admin` | Reload configuration |

## Roadmap

- **M1** Project scaffold, `/cc` command, CI
- **M2** Item registry, machine framework, persistence
- **M3** Energy network, cables, batteries, generators
- **M4** PCB production chain
- **M5** Components and devices
- **M6** Automation, AI robot, research tree, release

Full design docs live in [`design/`](design/00_OVERVIEW.md).

## License

MIT — see [LICENSE](LICENSE).
