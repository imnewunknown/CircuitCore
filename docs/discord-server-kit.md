# CircuitCore Community — Discord Server Kit

The **CircuitCore Community** server is live at **https://discord.gg/pXudBhDt6n** (permanent invite). This kit documents the layout, roles and posted content so the server can be rebuilt or extended at any time. Everything except the optional bots can be managed from the Discord app or REST API.

## 1. Categories and channels

| Category | Channel | Type | Purpose | Read-only? |
| --- | --- | --- | --- | --- |
| INFORMATION | `#welcome` | Text | Intro and useful links | Yes |
| INFORMATION | `#rules` | Text | Server rules | Yes |
| INFORMATION | `#announcements` | Text | Release and project news | Yes |
| INFORMATION | `#downloads` | Text | Download links and checksums | Yes |
| INFORMATION | `#wiki` | Text | Online wiki and PDF edition links | Yes |
| INFORMATION | `#roles` | Text | Role list, colors and how to get roles | Yes |
| COMMUNITY | `#general` | Text | General chat | No |
| COMMUNITY | `#screenshots` | Text | Builds, factories and setups | No |
| COMMUNITY | `#suggestions` | Text | Feature ideas | No |
| COMMUNITY | `#bug-reports` | Text | Public bug reports | No |
| SUPPORT | `#support` | Text | Help with installing or using CircuitCore | No |
| SUPPORT | `#faq` | Text | Common answers | Yes |
| SUPPORT | `#open-a-ticket` | Text | Ticket panels (support + staff applications) and instructions | No |
| DEVELOPMENT | `#changelog` | Text | Version changes | Yes |
| DEVELOPMENT | `#dev-log` | Text | Progress notes | No |
| FUN | `#memes` | Text | CircuitCore, Minecraft and tech memes | No |
| FUN | `#off-topic` | Text | Anything goes within the rules | No |
| FUN | `#pets` | Text | Pet photos | No |
| FUN | `#music` | Text | Tracks and playlists | No |
| FUN | `#bot-commands` | Text | Bot commands and leveling | No |
| VOICE | General / Music Lounge / Game Night | Voice | Voice chat, listening parties, game nights | — |

Channel names are lowercase and use `-` instead of spaces. Each channel has a short topic describing its purpose.

## 2. Read-only information channels

For `#welcome`, `#rules`, `#announcements`, `#downloads`, `#wiki`, `#roles`, `#faq` and `#changelog`, `@everyone` has **Send Messages** and **Send Messages in Threads** denied while keeping **View Channel** and **Read Message History**. The server owner and staff with bypass/Manage Messages can still post. Pinned messages are set in every information channel and in `#support`, `#bug-reports`, `#memes`, `#off-topic`, `#pets`, `#music` and `#bot-commands`.

## 3. Roles

| Role | Color | Hoist | Mentionable | Key permissions / purpose |
| --- | --- | --- | --- | --- |
| Manager | `#454292` | No | No | Administrator; manages staff and server |
| Admin | Red `#e74c3c` | Yes | No | Administrator (trusted maintainers only) |
| Moderator | Orange `#e67e22` | Yes | No | Kick Members, Manage Messages, Timeout Members |
| Helper | Green `#2ecc71` | Yes | Yes | None; answers in `#support`. Earned through the Staff Applications ticket |
| Contributor | Blue `#3498db` | Yes | No | None; cosmetic for good bug reports or help |
| Tinkerer | Purple `#9b59b6` | No | No | None; CircuitCore players and builders (self-selectable) |
| Builder | Yellow `#f1c40f` | No | No | None; shares factories and screenshots (self-selectable) |
| Bug Hunter | Pink `#e91e63` | No | No | None; found and reported a bug |
| Release Ping | Teal `#1abc9c` | No | Yes | None; notified when a version drops (self-selectable) |
| Suggestor | `#9c388d` | No | No | None; reward for the MEE6 `Idea Machine` achievement |
| Special | `#607d8a` | No | No | None; reward for the MEE6 `Special User` achievement |
| Signal Cadet | Blue `#3498db` | No | No | None; Tatsu level role at 500 score |
| Circuit Engineer | Purple `#9b59b6` | No | No | None; Tatsu level role at 2,500 score |
| Circuit Architect | Yellow `#f1c40f` | No | No | None; Tatsu level role at 7,500 score |
| Volt | Teal `#1abc9c` | No | No | None; Tatsu server item, bright teal name color |
| Overclocked | Red `#e74c3c` | No | No | None; Tatsu server item, crimson red name color |
| Founder | Pink `#e91e63` | No | No | None; special/team role, assigned manually |
| Developer | Purple `#71368a` | No | No | None; special/team role, assigned manually |
| VIP | Orange `#e67e22` | No | No | None; special supporter role, assigned manually |

Human-role order (highest first): Manager → Admin → Moderator → Helper → Contributor → Tinkerer → Builder → Bug Hunter → Release Ping → Suggestor → Special → Signal Cadet → Circuit Engineer → Circuit Architect → Volt → Overclocked → Founder → Developer → VIP → `@everyone`.
Bot-managed roles (`Ticket Tool`, `MEE6`, `carl-bot`, `Tatsu`) sit where Discord placed them in the role list and grant no extra human permissions. Staff roles (Manager, Admin, Moderator, Helper) are never self-selectable.
`@everyone` keeps only normal community permissions (View Channels, Send Messages, Read History, Reactions, etc.).

## 4. Channel content (copy-paste)

### `#welcome`

```markdown
# Welcome to CircuitCore

CircuitCore is a server-side Paper technology plugin: **70 machines**, energy networks, automation, research, gear and an in-game guide.

**Download:** https://github.com/imnewunknown/CircuitCore/releases/tag/v1.0.0
**Source & issues:** https://github.com/imnewunknown/CircuitCore

**Version 1.0.0**
- One universal jar for Paper **1.21 through 26.4.1**
- Requires **Java 21+** (Paper 26.x servers require Java 25)
- Modrinth page is awaiting review approval; use the GitHub release until then

Say hi in #general, share your builds in #screenshots, and check #faq before asking for help in #support.
```

### `#rules`

```markdown
1. Be respectful. No harassment, hate speech, discrimination or personal attacks.
2. Keep discussion on topic and in the right channel; take support issues to #support.
3. Do not spam, post unsolicited ads, or DM members with advertising.
4. Do not share pirated software, cracked accounts, leaked configs or other illegal content.
5. Never share passwords, tokens, webhook URLs or other private credentials.
6. Search #faq and existing messages before opening a new support question.
7. Follow Discord's Community Guidelines and Terms of Service.

Moderators may warn, mute, timeout or remove members who break these rules.
```

### `#announcements` (pinned)

```markdown
# CircuitCore 1.0.0 is out

The first stable release ships as **one universal jar** that runs on Paper 1.21 through 26.4.1.

- 70 machines, energy networks, automation, research and gear
- In-game guide and full wiki included
- Fixed compatibility with 1.21.3+ attribute names and 26.x Material names

Download and checksums: #downloads
Support: #support
```

### `#downloads` (pinned)

```markdown
# Downloads

**CircuitCore 1.0.0 — Universal (Paper 1.21 – 26.4.1)**
- GitHub release: https://github.com/imnewunknown/CircuitCore/releases/tag/v1.0.0
- File: `CircuitCore-1.0.0.jar` (378,907 bytes)
- SHA-256: `E759B07F8A6F86B10E28A0897585B22031892A04E2F2C79B7B9A6FD2CAD92FA0`
- Requires Java 21+; Paper 26.x servers require Java 25.

**Install**
1. Stop the server.
2. Put `CircuitCore-1.0.0.jar` in the server's `plugins/` folder.
3. Start the server and run `/cc guide` in-game.

Source code, older versions and issue tracker: https://github.com/imnewunknown/CircuitCore
```

### `#wiki` (pinned)

```markdown
# CircuitCore Wiki

Everything you need to install, configure and play CircuitCore 1.0.0.

**Online wiki:** https://imnewunknown.github.io/CircuitCore/
**PDF edition:** https://github.com/imnewunknown/CircuitCore/blob/main/docs/CircuitCore-Wiki.pdf

**Popular pages**
- Installation — https://imnewunknown.github.io/CircuitCore/installation.html
- Quick Start — https://imnewunknown.github.io/CircuitCore/quick-start.html
- Compatibility (1.21 – 26.4.1) — https://imnewunknown.github.io/CircuitCore/compatibility.html
- Energy — https://imnewunknown.github.io/CircuitCore/energy.html
- Machines & Automation — https://imnewunknown.github.io/CircuitCore/machines.html
- Components & Devices — https://imnewunknown.github.io/CircuitCore/components-devices.html
- Chemistry — https://imnewunknown.github.io/CircuitCore/chemistry.html
- Commands & Permissions — https://imnewunknown.github.io/CircuitCore/commands-permissions.html
- Configuration — https://imnewunknown.github.io/CircuitCore/configuration.html
- FAQ — https://imnewunknown.github.io/CircuitCore/faq.html

This channel is read-only and kept up to date by the CircuitCore team.
```

### `#roles` (pinned)

```markdown
# Roles

**Reaction roles (Carl-bot)** — react to the **Roles** message below:
⚙️ Tinkerer — CircuitCore players and builders
🛠️ Builder — shares factories and screenshots in #screenshots
📣 Release Ping — notified when a new version drops
Remove your reaction to drop a role. The Onboarding picker (Channels & Roles) offers the same community roles.

**Staff (assigned manually)**
Ⓜ️ Manager — manages staff and server
🔴 Admin — server management
🟠 Moderator — keeps chat friendly
🟢 Helper — answers questions in #support. Want to join the team? Open the **Staff Applications** panel in #open-a-ticket; staff review every application manually.

**Community & special roles (earned / assigned manually)**
🔵 Contributor — helped with bug reports, suggestions or support
🐞 Bug Hunter — found and reported a bug
💡 Suggestor — shared ideas that improved CircuitCore
✨ Special — outstanding community members
👑 Founder / 🛠️ Developer / 💎 VIP — project team and special supporters

**Tatsu levels (earn score in #bot-commands)**
Chatting earns Tatsu score. Level roles advance automatically:
Signal Cadet — 500 score
Circuit Engineer — 2,500 score
Circuit Architect — 7,500 score
Your previous level role is removed when you advance.

**Tatsu server shop**
Spend server points with `t@userguilditems` on name-color roles:
⚡ Volt — bright teal name color
🔥 Overclocked — crimson red name color

MEE6 achievements unlock automatically for chatting, reactions, voice, threads and helpful community actions. Use bot commands in #bot-commands.
```

### `#faq` (pinned)

```markdown
**What is CircuitCore?**
A server-side Paper technology plugin with 70 machines, energy networks, automation, research, gear and an in-game guide.

**Which Minecraft versions are supported?**
One jar supports Paper 1.21 through 26.4.1. It is compiled against the 1.21 API and resolves renamed runtime names automatically. Tested on 1.21.1, 1.21.4, 1.21.11, 26.2, 26.4 and 26.4.1.

**Which server software is supported?**
Paper and Purpur. Spigot and Vanilla are not supported.

**Which Java version do I need?**
Java 21 or newer. Paper 26.x servers themselves require Java 25.

**Why can't I find CircuitCore on Modrinth yet?**
The Modrinth project is pending manual review. Until it is approved, download from the GitHub release in #downloads.

**The plugin is not loading. What should I check?**
Confirm you are on Paper/Purpur, use Java 21+, and share your server startup log in #support.

**How do I report a bug?**
Post in #bug-reports using the template pinned there, or open an issue on GitHub: https://github.com/imnewunknown/CircuitCore/issues
```

### `#bug-reports` (pinned template)

```markdown
**Server software and build:** (e.g. Paper 1.21.4 build 123)
**Java version:**
**CircuitCore version:** 1.0.0
**Other plugins:**
**What happened:**
**What you expected:**
**Steps to reproduce:**
1.
2.
3.
**Console errors / log:** (upload to https://mclo.gs)
**Screenshots or video:**
```

### `#support` (pinned intro)

```markdown
Need help? Post:
1. Server software and version (Paper/Purpur + build)
2. Java version
3. What you tried
4. Full error or latest.log (https://mclo.gs)

Please do not DM staff for support unless asked.
```

### `#open-a-ticket` (pinned)

```markdown
# Open a Ticket

Need help from the CircuitCore team? Here is how it works:

1. Click the **Create ticket** button on the **CircuitCore Support** panel below to open a private ticket channel.
2. Describe your issue: server version (Paper/Purpur + build), Java version, CircuitCore version and what happened.
3. Attach logs or screenshots if you have them.
4. When you are done, press **Close** in your ticket. Staff can reopen or delete it from the controls message.

**Apply for the team**
Want to become a Helper? Click **Apply for Helper** on the **Staff Applications** panel below and fill in the short form. Staff will review your answers, may send you a few questions or tasks, and when the review is finished they will either grant **Helper**, offer a lower role, or close the application.

**Read first:** #faq and #support. Please do not DM staff directly.
```

### FUN channels

```markdown
# #memes
Welcome to #memes 😄
Keep it friendly: no slurs, hate, NSFW or spam. CircuitCore, Minecraft and tech memes are the house specialty.
```

```markdown
# #off-topic
This is #off-topic — talk about anything: games, movies, music, tech or your day.
Server rules still apply; take CircuitCore support questions to #support.
```

```markdown
# #pets
Show us your pets! 🐾
Photos of cats, dogs, birds, fish, reptiles and every other friend are welcome. Cat tax applies.
```

```markdown
# #music
What are you listening to? 🎧
Share tracks and playlists here, and join the Music Lounge voice channel for listening parties.
```

```markdown
# #bot-commands
Use this channel for bot commands and leveling: MEE6 achievements and the Tatsu economy.
Tatsu: `t!help` for commands, and `t@userguilditems` to spend server points on name-color roles.
Keep other channels clean of command spam. 🎮
```

## 5. Bots, reaction roles, achievements and economy

The server uses free third-party bots only: **Carl-bot**, **MEE6**, **Tatsu** and **Ticket Tool**. No custom bot is required; the optional custom bot is kept on hold. **MEE6 Economy is not used** because it requires Premium.

- **Reaction roles (Carl-bot):** live in `#roles`. The **Roles** message posted by Carl-bot has ⚙️ Tinkerer, 🛠️ Builder and 📣 Release Ping; reacting grants the role and removing the reaction drops it. Staff roles are never self-selectable.
- **Ticket Tool — CircuitCore Support:** live in `#open-a-ticket` (button **Create ticket**). Opens a private ticket channel, adds the Moderator/Admin support roles, and offers **Close** → confirmation → Transcript / Open / Delete controls. The `TICKETS` category (`#ticket-transcripts` inside) holds closed-ticket transcripts.
- **Ticket Tool — Staff Applications:** live in `#open-a-ticket` (button **Apply for Helper**). The panel opens a private application ticket (`helper-app-{count}`) under `SUPPORT`; closed applications move to `TICKETS`. The form asks for Minecraft IGN, why they want to be Helper, experience with servers/plugins/moderation, weekly time + timezone, and anything else. Answers are posted in the ticket automatically. Support team roles Manager, Admin, Moderator and Ticket Tool can see application tickets; Helper is not a support role so Helpers cannot read other applications. Staff review each application manually, send extra questions or tasks in the ticket, then grant Helper, a lower role, or nothing — no role is awarded automatically.
- **Onboarding** also offers Tinkerer, Builder and Release Ping via **Channels & Roles**.
- **MEE6 Achievements:** 12 achievements configured for free (no Premium):
  - `First Signal`
  - `Chatterbox` — Bronze/Silver/Gold/Platinum at 20 / 100 / 500 / 1,000 messages
  - `Signal Booster` — 10 / 50 / 250 / 1,000 reactions
  - `Voice Circuit` — 10 / 60 / 300 / 600 minutes in voice
  - `Thread Weaver` — 5 / 25 / 100 / 200 threads
  - `Thread Regular` — 10 / 50 / 250 / 500 thread messages
  - `Power Surge`
  - Role-trigger achievements: `Community Helper`, `Bug Hunter`, `Idea Machine` (grants the Suggestor role), `Contributor`, and `Special User` (grants the Special role)
  - Unlock announcements are posted in `#bot-commands`; `Chatterbox (Bronze)` was verified unlocking live.
- **Tatsu Economy:** configured through in-Discord commands (no dashboard required):
  - Leveled roles enabled, with removal of the previous leveled role on rank-up: `Signal Cadet` at 500 score, `Circuit Engineer` at 2,500 score, `Circuit Architect` at 7,500 score.
  - Persistence defaults left unchanged: Server Points per message `3–5`, Server Score per message `10–20`.
  - Guild items created: `Volt` (role Volt, ⚡, “Bright teal name color - show your spark.”) and `Overclocked` (role Overclocked, 🔥, “Crimson red name color - run hotter than the rest.”). They are bought with server points using `t@userguilditems` in `#bot-commands`.
  - The Tatsu server shop is still empty because adding items to the shop requires dashboard access; use `t@userguilditems` directly until the items are added to the shop.
  - Tatsu prefix is `t!` (for example `t!help`); mention commands such as `t@userguilditems`, `t@guilditems` and `t@leveledroles` are also available.
- **Special / manual roles:** `Founder`, `Developer` and `VIP` were created and saved in Server Settings → Roles; `Special` is managed by MEE6 achievements. The special-role achievement trigger is configured, but granting `Special` to a member for a live unlock test has not yet been done.

To add optional bots:

1. Open **Server Settings → Apps → App Directory** (or the App Directory in the server menu).
2. Search for the bot you want (for example music, games or meme bots).
3. Click **Add to Server**, choose **CircuitCore Community** and authorize the requested permissions.

Current status: Carl-bot reaction roles (Tinkerer, Builder, Release Ping) are live in `#roles`; the pinned `#roles` and `#bot-commands` messages are updated and live; Ticket Tool Support and Staff Applications panels are live in `#open-a-ticket`; MEE6 Achievements and 12 achievements are configured; Tatsu Economy, leveled roles and guild items are configured; staff evaluate Helper applications manually.

## 6. Release announcements without a bot

The `#announcements` channel can be updated through a **Webhook**:

1. Edit `#announcements` → **Integrations** → **Webhooks** → **New Webhook**.
2. Name it `CircuitCore Releases` and copy the Webhook URL.
3. Keep the URL private (anyone with it can post). A small script or CI step can post each new release.

## 7. Invite

Permanent invite: **https://discord.gg/pXudBhDt6n** (created for `#welcome` with no expiry and no use limit).

## 8. Project publishing status

- **GitHub release (live):** https://github.com/imnewunknown/CircuitCore/releases/tag/v1.0.0 — `CircuitCore-1.0.0.jar`, use this as the primary download.
- **Modrinth:** project submitted and awaiting manual review; the public project page is not live yet.
- **CurseForge:** intentionally skipped by the owner; no CurseForge project was created or uploaded.
