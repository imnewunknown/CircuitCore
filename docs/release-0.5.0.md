# CircuitCore 0.5.0 — Components and Devices

Release channel: **Beta**
Game version: **1.21.4**
Loaders: **Paper**, **Purpur**
Java: **21**

This milestone closes the gap between a single circuit board and a working factory.
Components are produced in the Solder Station and Assembler, and the first devices can
be assembled, placed and powered from the cable network.

## Highlights

- **Electronics chain** — resistors, capacitors, transistors, ICs, advanced and master
  boards, CPU/GPU, RAM, SSD, motherboards, PSUs, panels, batteries, sensors, Wi-Fi and
  motors.
- **Assembler** — a 12-slot machine that builds T4 components and finished devices.
- **Placeable devices** — Monitor, TV, Desktop PC, Server, Router and Game Console.
  Right-click opens a live panel with server TPS, active factory jobs, machine count,
  cable networks, stored CE and throughput.
- **Portable devices** — Laptop, Smartphone, Tablet and Smartwatch open the same panel
  from the inventory.
- **Idle power** — devices draw CE from their buffer and show as offline when the
  network cannot keep up.
- **Safe panels** — device panels are read-only and cancel every click and drag.

## Requirements

- Paper 1.21.4 (Purpur expected to work)
- Java 21
- Server-side only; no client mod

## Upgrade notes

Existing `machines/<world>.json` files remain compatible. The new devices use the same
machine schema, so older files load unchanged. No migration is required.

## Known limitations

- Portable devices open the information panel but do not consume a battery pack yet.
- Drone, robot arm and AI robot are M6 entities; only the AI Core component exists now.
- Research gating and remote machine control are scheduled for M6.
- Device panels were verified through the machine/debug tooling; a manual in-game pass
  with a real player is recommended before a wide release.

## Install

1. Stop the server.
2. Put `CircuitCore-0.5.0.jar` in `plugins/`.
3. Start the server and run `/cc info`.
