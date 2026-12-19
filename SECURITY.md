# Security Policy

## Supported versions

CircuitCore ships a single jar that runs on Paper 1.21 through 26.4.1. Security
fixes are released for the latest `1.0.x` line.

| Version | Supported |
| ------- | --------- |
| 1.0.x   | ✅        |
| < 1.0   | ❌        |

## Reporting a vulnerability

Please **do not** open a public issue for security problems.

- Use GitHub's private reporting form:
  <https://github.com/imnewunknown/CircuitCore/security/advisories/new>
- Or email the maintainer listed on the GitHub profile.

Include:

- the affected version and server platform (Paper build),
- steps to reproduce,
- impact (what an attacker can do),
- any proof-of-concept or logs.

You can expect an acknowledgement within 72 hours. Confirmed issues are fixed in
a private branch, released as a patch version, and disclosed through a GitHub
Security Advisory with credit to the reporter (unless you prefer to stay
anonymous).

## Scope

In scope:

- the plugin jar and its source in this repository,
- permission checks and command handling,
- item/NBT (persistent data) handling and machine state files,
- anything that lets a player exceed their permissions, duplicate items or
  crash the server.

Out of scope:

- vulnerabilities in Paper, Minecraft or third-party plugins,
- issues that require operator/console access,
- social engineering and denial of service through intentionally huge configs.

## Hardening already enabled on this repository

- Dependabot alerts and security updates
- Secret scanning, push protection, non-provider patterns and validity checks
- Private vulnerability reporting
- CodeQL code scanning on every push and pull request
- Read-only default `GITHUB_TOKEN` permissions
- `main` protected against force pushes and branch deletion

## Safe server operation

- Run the latest Paper build for your Minecraft version.
- Give `circuitcore.admin` only to trusted staff; `circuitcore.use` is enough for
  normal play.
- Keep `plugins/CircuitCore/` backed up; machine state is plain JSON.
