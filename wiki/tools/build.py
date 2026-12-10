#!/usr/bin/env python3
"""Build the static CircuitCore wiki.

The site is plain HTML/CSS/JS. This script only renders the shared layout and the
catalog pages from tools/data.json, then copies the branding assets into place.

Run from anywhere:
    python wiki/tools/build.py
"""

from __future__ import annotations

import html
import json
import shutil
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
WIKI = TOOLS.parent
PROJECT = WIKI.parent

DATA = json.loads((TOOLS / "data.json").read_text(encoding="utf-8"))
VERSION = DATA["VERSION"]
REPO = DATA["REPO"]
SITE_URL = "https://imnewunknown.github.io/CircuitCore"
YEAR = "2026"

TIERS = DATA["TIERS"]
CATEGORIES = DATA["CATEGORIES"]
ITEMS = [dict(zip(("id", "tier", "name", "category"), row)) for row in DATA["ITEMS"]]
MACHINES = DATA["MACHINES"]
RECIPES = DATA["RECIPES"]
CRAFTING = DATA["CRAFTING"]
FUELS = DATA["FUELS"]
VANILLA = DATA["VANILLA"]

ITEM_BY_ID = {item["id"]: item for item in ITEMS}
MACHINE_BY_ID = {machine["id"]: machine for machine in MACHINES}
CATEGORY_BY_ID = {category["id"]: category for category in CATEGORIES}
TIER_BY_NUMBER = {tier["t"]: tier for tier in TIERS}

PORTABLE = {"laptop", "smartphone", "tablet", "smartwatch"}
PLACEABLE = {"monitor", "tv", "desktop_pc", "server", "router", "console"}
PLACEABLE_COUNT = sum(1 for machine in MACHINES if machine["id"] not in PORTABLE)
MACHINE_TYPES = [machine for machine in MACHINES if machine["id"] not in PORTABLE]

KIND_LABELS = {
    "processor": "Processing machine",
    "generator": "Generator",
    "device": "Device",
    "cable": "Cable",
    "battery": "Energy storage",
    "other": "Placeholder",
}

TIER_CLASS = {tier["t"]: f"tier t{tier['t']}" for tier in TIERS}


# ---------------------------------------------------------------------------
# small helpers
# ---------------------------------------------------------------------------


def esc(value: object) -> str:
    return html.escape(str(value), quote=True)


def fmt(number: float) -> str:
    number = float(number)
    if number.is_integer():
        return f"{int(number):,}"
    return f"{number:,.2f}".rstrip("0").rstrip(".")


def seconds_label(ticks: int) -> str:
    seconds = ticks / 20
    if seconds.is_integer():
        return f"{int(seconds)} s"
    return f"{seconds:.2f}".rstrip("0").rstrip(".") + " s"


def slug(value: str) -> str:
    return value.replace("_", "-")


def tier_badge(tier: int) -> str:
    name = TIER_BY_NUMBER.get(tier, {}).get("name", "Unknown")
    return f'<span class="{TIER_CLASS.get(tier, "tier")}" title="Tier {tier} · {esc(name)}">T{tier}</span>'


def item_name(item_id: str) -> str:
    if item_id.startswith("mc:"):
        key = item_id[3:]
        return VANILLA.get(key, key.replace("_", " ").title())
    item = ITEM_BY_ID.get(item_id)
    return item["name"] if item else item_id.replace("_", " ").title()


def ingredient_chip(item_id: str, amount: int) -> str:
    return (
        f'<span class="ingredient"><span class="ingredient-name">{esc(item_name(item_id))}</span>'
        f'<span class="ingredient-amount">×{amount}</span></span>'
    )


def initials(name: str) -> str:
    words = [word for word in name.replace("-", " ").split() if word]
    letters = [word[0] for word in words if word[0].isalnum()]
    if len(letters) >= 2:
        return (letters[0] + letters[1]).upper()
    return name[:2].upper()


RECIPE_OUTPUTS: dict[str, list[list]] = {}
for recipe in RECIPES:
    RECIPE_OUTPUTS.setdefault(recipe[3][0], []).append(recipe)

CRAFT_OUTPUTS = {recipe["output"][0] for recipe in CRAFTING}


def source_label(item_id: str) -> str:
    machines = []
    for recipe in RECIPE_OUTPUTS.get(item_id, []):
        name = MACHINE_BY_ID.get(recipe[1], {}).get("name", recipe[1])
        if name not in machines:
            machines.append(name)
    if machines:
        return "Made in " + " / ".join(machines[:2])
    if item_id in CRAFT_OUTPUTS:
        return "Crafting table"
    item = ITEM_BY_ID[item_id]
    if item["category"] == "energy":
        return "Operator give in 0.5"
    if item["category"] == "machine":
        return "Operator give in 0.5"
    return "Operator give in 0.5"


def machine_recipes(machine_id: str) -> list[list]:
    return [recipe for recipe in RECIPES if recipe[1] == machine_id]


# ---------------------------------------------------------------------------
# layout
# ---------------------------------------------------------------------------

NAV = [
    ("index.html", "Home"),
    ("install.html", "Install"),
    ("progression.html", "Progression"),
    ("machines.html", "Machines"),
    ("items.html", "Items"),
    ("recipes.html", "Recipes"),
    ("energy.html", "Energy"),
    ("commands.html", "Commands"),
    ("faq.html", "FAQ"),
]

PAGE_META = {
    "index.html": ("CircuitCore · Technology machines for Paper",
                   "CircuitCore is a free, open-source technology plugin for Paper 1.21.4: refine ore, etch circuit boards, assemble PCs and power it all with a real energy network."),
    "install.html": ("Install · CircuitCore",
                     "Install CircuitCore on a Paper 1.21.4 server: requirements, first steps, configuration, data files and troubleshooting."),
    "progression.html": ("Progression · CircuitCore",
                         "The CircuitCore progression tree, from the first copper plate to the AI Core, tier by tier."),
    "machines.html": ("Machines · CircuitCore",
                      "Every CircuitCore machine and device: buffers, slots, generators, cables, batteries and idle power."),
    "items.html": ("Items · CircuitCore",
                   "Browse all 79 CircuitCore items and machines with tier, category and production source."),
    "recipes.html": ("Recipes · CircuitCore",
                     "All 58 processing recipes and 9 crafting-table recipes in CircuitCore 0.5, with CE costs and durations."),
    "energy.html": ("Energy · CircuitCore",
                    "How Circuit Energy works: generators, fuels, cable throughput, battery banks and device idle draw."),
    "commands.html": ("Commands · CircuitCore",
                      "CircuitCore commands, permissions and debug tools."),
    "faq.html": ("FAQ · CircuitCore",
                 "Frequently asked questions about CircuitCore: requirements, resource packs, machines, energy and limitations."),
    "404.html": ("Page not found · CircuitCore", "The page you were looking for does not exist."),
}


def head(page: str) -> str:
    title, description = PAGE_META[page]
    canonical = f"{SITE_URL}/{page}" if page != "index.html" else f"{SITE_URL}/"
    return f"""<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{esc(title)}</title>
<meta name="description" content="{esc(description)}">
<meta name="theme-color" content="#060a12">
<meta name="color-scheme" content="dark">
<meta property="og:type" content="website">
<meta property="og:site_name" content="CircuitCore">
<meta property="og:title" content="{esc(title)}">
<meta property="og:description" content="{esc(description)}">
<meta property="og:url" content="{esc(canonical)}">
<meta property="og:image" content="{SITE_URL}/assets/img/icon-512.png">
<meta name="twitter:card" content="summary_large_image">
<meta name="twitter:title" content="{esc(title)}">
<meta name="twitter:description" content="{esc(description)}">
<meta name="twitter:image" content="{SITE_URL}/assets/img/icon-512.png">
<link rel="icon" href="assets/img/icon.svg" type="image/svg+xml">
<link rel="icon" href="assets/img/icon-64.png" sizes="64x64" type="image/png">
<link rel="apple-touch-icon" href="assets/img/icon-512.png">
<link rel="stylesheet" href="assets/css/style.css">
</head>
<body>
<a class="skip-link" href="#content">Skip to content</a>
"""


def header(active: str) -> str:
    links = []
    for href, label in NAV:
        current = ' aria-current="page"' if href == active else ""
        links.append(f'<a class="nav-link" href="{href}"{current}>{label}</a>')
    nav_links = "\n        ".join(links)
    return f"""<header class="site-header">
  <div class="container header-inner">
    <a class="brand" href="index.html" aria-label="CircuitCore home">
      <img class="brand-icon" src="assets/img/icon-64.png" alt="" width="36" height="36">
      <span class="brand-name">Circuit<span>Core</span></span>
    </a>
    <button class="nav-toggle" type="button" aria-expanded="false" aria-controls="site-nav">
      <span class="sr-only">Toggle navigation</span>
      <span class="nav-toggle-bars" aria-hidden="true"><i></i><i></i><i></i></span>
    </button>
    <nav class="site-nav" id="site-nav" aria-label="Main navigation">
      <div class="nav-links">
        {nav_links}
      </div>
      <a class="btn btn-ghost btn-small nav-github" href="{REPO}" target="_blank" rel="noopener">
        <svg viewBox="0 0 24 24" width="16" height="16" aria-hidden="true" fill="currentColor"><path d="M12 .7a11.3 11.3 0 0 0-3.6 22c.6.1.8-.2.8-.6v-2.2c-3.2.7-3.9-1.4-3.9-1.4-.5-1.3-1.2-1.7-1.2-1.7-1-.7.1-.7.1-.7 1.1.1 1.7 1.1 1.7 1.1 1 1.7 2.6 1.2 3.2.9.1-.7.4-1.2.7-1.5-2.5-.3-5.2-1.3-5.2-5.7 0-1.3.5-2.3 1.1-3.1-.1-.3-.5-1.5.1-3 0 0 1-.3 3.1 1.2a10.8 10.8 0 0 1 5.7 0C15.7 4.5 16.7 4.8 16.7 4.8c.6 1.5.2 2.7.1 3 .7.8 1.1 1.8 1.1 3.1 0 4.4-2.7 5.4-5.2 5.7.4.4.8 1.1.8 2.2v3.3c0 .4.2.7.8.6A11.3 11.3 0 0 0 12 .7Z"/></svg>
        GitHub
      </a>
    </nav>
  </div>
</header>
"""


def footer() -> str:
    return f"""<footer class="site-footer">
  <div class="container footer-grid">
    <div class="footer-brand">
      <a class="brand" href="index.html">
        <img class="brand-icon" src="assets/img/icon-64.png" alt="" width="32" height="32" loading="lazy">
        <span class="brand-name">Circuit<span>Core</span></span>
      </a>
      <p>Technology machines, energy and progression for Paper servers. Free and open source under the MIT license.</p>
      <div class="footer-badges">
        <span class="pill">v{VERSION}</span>
        <span class="pill">Paper 1.21.4</span>
        <span class="pill">Java 21</span>
      </div>
    </div>
    <div class="footer-col">
      <h2>Wiki</h2>
      <a href="install.html">Install</a>
      <a href="progression.html">Progression</a>
      <a href="machines.html">Machines</a>
      <a href="items.html">Items</a>
    </div>
    <div class="footer-col">
      <h2>Reference</h2>
      <a href="recipes.html">Recipes</a>
      <a href="energy.html">Energy</a>
      <a href="commands.html">Commands</a>
      <a href="faq.html">FAQ</a>
    </div>
    <div class="footer-col">
      <h2>Project</h2>
      <a href="{REPO}" target="_blank" rel="noopener">GitHub source</a>
      <a href="{REPO}/releases" target="_blank" rel="noopener">Releases</a>
      <a href="{REPO}/issues" target="_blank" rel="noopener">Issue tracker</a>
      <a href="{REPO}/blob/main/CHANGELOG.md" target="_blank" rel="noopener">Changelog</a>
    </div>
  </div>
  <div class="container footer-bottom">
    <p>© {YEAR} CircuitCore · MIT License</p>
    <p>Not affiliated with Mojang or SlimeFun.</p>
  </div>
</footer>
<script src="assets/js/site.js" defer></script>
</body>
</html>
"""


def page_shell(page: str, body: str) -> str:
    return head(page) + header(page) + f'<main id="content">\n{body}\n</main>\n' + footer()


def page_hero(eyebrow: str, title: str, lede: str, chips: list[str] | None = None) -> str:
    chip_html = ""
    if chips:
        chip_html = '<div class="hero-meta">' + "".join(
            f'<span class="pill">{esc(chip)}</span>' for chip in chips
        ) + "</div>"
    return f"""<section class="page-hero">
  <div class="container">
    <p class="eyebrow">{esc(eyebrow)}</p>
    <h1>{title}</h1>
    <p class="lede">{lede}</p>
    {chip_html}
  </div>
</section>
"""


def section_head(eyebrow: str, title: str, lede: str = "") -> str:
    lede_html = f'<p class="section-lede">{lede}</p>' if lede else ""
    return f"""<div class="section-head">
  <p class="eyebrow">{esc(eyebrow)}</p>
  <h2>{title}</h2>
  {lede_html}
</div>
"""


def icon(name: str) -> str:
    paths = {
        "bolt": '<path d="M13 2 4.8 13.3h5.7L10 22l8.2-11.3h-5.7L13 2Z"/>',
        "chip": '<rect x="7" y="7" width="10" height="10" rx="1.6"/><path d="M10 3v4M14 3v4M10 17v4M14 17v4M3 10h4M3 14h4M17 10h4M17 14h4"/>',
        "layers": '<path d="m12 3 9 5-9 5-9-5 9-5Z"/><path d="m3 12 9 5 9-5M3 16l9 5 9-5"/>',
        "monitor": '<rect x="3" y="4" width="18" height="12" rx="2"/><path d="M8 20h8M12 16v4"/>',
        "save": '<path d="M5 3h11l3 3v15H5V3Z"/><path d="M8 3v6h8V3M8 21v-7h8v7"/>',
        "box": '<path d="m12 3 8 4.5v9L12 21l-8-4.5v-9L12 3Z"/><path d="m4 7.5 8 4.5 8-4.5M12 12v9"/>',
        "arrow": '<path d="M5 12h14M13 6l6 6-6 6"/>',
        "check": '<path d="m5 12 4.5 4.5L19 7"/>',
        "warn": '<path d="M12 3 2.8 20h18.4L12 3Z"/><path d="M12 9v5M12 17.2v.1"/>',
        "cable": '<path d="M4 8h6a4 4 0 0 1 4 4v0a4 4 0 0 0 4 4h2"/><circle cx="4" cy="8" r="2"/><circle cx="20" cy="16" r="2"/>',
        "battery": '<rect x="3" y="7" width="16" height="10" rx="2"/><path d="M21 10v4M7 10v4M11 10v4M15 10v4"/>',
        "cpu": '<rect x="6" y="6" width="12" height="12" rx="2"/><path d="M9 9h6v6H9zM9 3v3M15 3v3M9 18v3M15 18v3M3 9h3M3 15h3M18 9h3M18 15h3"/>',
        "book": '<path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H20v18H6.5A2.5 2.5 0 0 0 4 23V5.5Z"/><path d="M8 7h8M8 11h8"/>',
    }
    return (
        f'<svg class="icon" viewBox="0 0 24 24" width="22" height="22" aria-hidden="true" '
        f'fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" '
        f'stroke-linejoin="round">{paths.get(name, paths["chip"])}</svg>'
    )


# ---------------------------------------------------------------------------
# home
# ---------------------------------------------------------------------------


def home_page() -> str:
    features = [
        ("bolt", "A real energy network", "Generators fill their own buffers, cables move CE at a limited throughput, and battery banks soak up the surplus."),
        ("layers", "58 processing recipes", "Refine copper, draw wire, laminate and etch boards, solder components, then assemble finished hardware."),
        ("arrow", "Seven-tier progression", "Start with iron and a hand-drawn wire, finish with T4 devices and the AI Core component."),
        ("monitor", "Devices that do something", "Monitors, TVs, PCs, servers, routers and consoles join the cable network and open a live information panel."),
        ("save", "Factories that persist", "Every placed machine is saved per world, including inventory, energy, fuel and in-progress job progress."),
        ("box", "No resource pack needed", "Items use vanilla materials and customModelData placeholders, so the server stays client-vanilla friendly."),
    ]
    feature_cards = "".join(f"""<article class="feature-card">
  <span class="feature-icon">{icon(icon_name)}</span>
  <h3>{esc(title)}</h3>
  <p>{esc(text)}</p>
</article>""" for icon_name, title, text in features)

    chain = [
        ("01", "Refine", "Compress copper and gold into plates and foil, smelt silicon, plastic and lithium."),
        ("02", "Etch", "Print fiberglass and blank boards, laminate copper, then etch the pattern."),
        ("03", "Solder", "Add passives, ICs, CPU/GPU, RAM, storage and peripherals at the Solder Station."),
        ("04", "Assemble", "Combine parts into panels, chassis, motherboards and finished devices."),
        ("05", "Power", "Cable everything together. Working machines are served before battery banks."),
    ]
    chain_cards = "".join(f"""<li class="chain-step">
  <span class="chain-number">{number}</span>
  <h3>{esc(title)}</h3>
  <p>{esc(text)}</p>
</li>""" for number, title, text in chain)

    explore = [
        ("install.html", "Install", "Requirements, first start, config and where the data lives.", "2 min read"),
        ("progression.html", "Progression", "Every tier from survival basics to the AI Core.", "7 tiers"),
        ("machines.html", "Machines", "Buffers, slots, generators, cables and idle power.", f"{PLACEABLE_COUNT} placeable"),
        ("items.html", "Items", "The full catalogue with tiers and production sources.", f"{len(ITEMS)} entries"),
        ("recipes.html", "Recipes", "Processing and crafting-table recipes, CE costs and times.", f"{len(RECIPES)} + {len(CRAFTING)}"),
        ("energy.html", "Energy", "CE, tick timing, throughput, fuels and sizing examples.", "Reference"),
        ("commands.html", "Commands", "Player commands, operator tools and permissions.", "Admin"),
        ("faq.html", "FAQ", "Short answers to the questions that come up first.", "12 answers"),
        ("progression.html#tier-6", "AI Core", "The endgame component and what is still planned for M6.", "T6"),
    ]
    explore_cards = "".join(f"""<a class="explore-card" href="{href}">
  <span class="explore-top"><span class="explore-title">{esc(title)}</span><span class="explore-tag">{esc(tag)}</span></span>
  <span class="explore-text">{esc(text)}</span>
  <span class="explore-arrow">{icon("arrow")}</span>
</a>""" for href, title, text, tag in explore)

    body = f"""<section class="hero">
  <div class="hero-grid-bg" aria-hidden="true"></div>
  <div class="container hero-inner">
    <div class="hero-copy">
      <p class="version-pill"><span class="live-dot" aria-hidden="true"></span> v{VERSION} · Paper 1.21.4 · MIT</p>
      <h1>Build the <span class="grad-cyan">machine age</span>, one circuit at a time.</h1>
      <p class="hero-lede">CircuitCore is a free, open-source technology plugin for Paper servers. Refine ore, etch circuit boards, solder electronics and assemble PCs, phones and servers — then power the whole factory with a real energy network.</p>
      <div class="hero-actions">
        <a class="btn btn-primary" href="install.html">Get started {icon("arrow")}</a>
        <a class="btn btn-secondary" href="progression.html">See the progression</a>
      </div>
      <dl class="hero-stats">
        <div><dt>Items</dt><dd>{len(ITEMS)}</dd></div>
        <div><dt>Machine types</dt><dd>{PLACEABLE_COUNT}</dd></div>
        <div><dt>Processing recipes</dt><dd>{len(RECIPES)}</dd></div>
        <div><dt>Cable tiers</dt><dd>4</dd></div>
      </dl>
    </div>
    <div class="hero-visual">
      <div class="console-card" role="img" aria-label="Example CircuitCore factory network panel">
        <div class="console-top">
          <span class="console-dots" aria-hidden="true"><i></i><i></i><i></i></span>
          <span class="console-title">cc network · overworld</span>
          <span class="console-live"><span class="live-dot" aria-hidden="true"></span> live</span>
        </div>
        <div class="console-body">
          <div class="console-head"><span>Source</span><span>Buffer</span><span>Rate</span></div>
          <div class="console-row">
            <span class="console-name">Coal Generator</span>
            <span class="meter"><i style="width:76%"></i></span>
            <span class="console-value positive">+20 CE/t</span>
          </div>
          <div class="console-row">
            <span class="console-name">Solar Mk III</span>
            <span class="meter"><i style="width:52%"></i></span>
            <span class="console-value positive">+60 CE/t</span>
          </div>
          <div class="console-row">
            <span class="console-name">Battery Bank</span>
            <span class="meter meter-copper"><i style="width:68%"></i></span>
            <span class="console-value">68,240 CE</span>
          </div>
          <div class="console-divider"></div>
          <div class="console-head"><span>Consumer</span><span>Status</span><span>Draw</span></div>
          <div class="console-row">
            <span class="console-name">Desktop PC</span>
            <span class="status-pill online">Online</span>
            <span class="console-value negative">−20 CE/t</span>
          </div>
          <div class="console-row">
            <span class="console-name">Server</span>
            <span class="status-pill online">Online</span>
            <span class="console-value negative">−100 CE/t</span>
          </div>
          <div class="console-row">
            <span class="console-name">Monitor</span>
            <span class="status-pill online">Online</span>
            <span class="console-value negative">−2 CE/t</span>
          </div>
        </div>
        <div class="console-foot">
          <div><span>Network</span><strong>1</strong></div>
          <div><span>Machines</span><strong>12</strong></div>
          <div><span>Throughput</span><strong>2,048 CE/t</strong></div>
        </div>
      </div>
      <p class="console-caption">Example layout, not a live server.</p>
    </div>
  </div>
</section>

<section class="section">
  <div class="container">
    {section_head("Why CircuitCore", "A factory game inside your survival world", "No client mod, no external services, no paywalled tiers. Just a production chain that respects the server's tick loop.")}
    <div class="feature-grid">
      {feature_cards}
    </div>
  </div>
</section>

<section class="section section-alt">
  <div class="container">
    {section_head("The production chain", "From raw ore to a working PC", "Each step has a machine, a recipe and an energy cost. The chain is intentionally readable, so players can plan a factory instead of guessing.")}
    <ol class="chain">
      {chain_cards}
    </ol>
    <div class="inline-cta">
      <p><strong>Want the exact numbers?</strong> Every recipe lists its inputs, total CE cost and duration.</p>
      <a class="btn btn-secondary" href="recipes.html">Open recipe browser {icon("arrow")}</a>
    </div>
  </div>
</section>

<section class="section">
  <div class="container">
    {section_head("Explore the wiki", "Pick a page", "Start with installation, or jump straight to the catalogue.")}
    <div class="explore-grid">
      {explore_cards}
    </div>
  </div>
</section>

<section class="section">
  <div class="container">
    <div class="cta-panel">
      <div class="cta-copy">
        <p class="eyebrow">Ready to build?</p>
        <h2>Drop the jar in <code>plugins/</code> and start with a Compressor.</h2>
        <p>The first machines only need iron, redstone and hand-drawn copper wire. Everything else follows from the chain.</p>
      </div>
      <div class="cta-actions">
        <a class="btn btn-primary" href="install.html">Installation guide {icon("arrow")}</a>
        <a class="btn btn-secondary" href="{REPO}" target="_blank" rel="noopener">View on GitHub</a>
      </div>
    </div>
  </div>
</section>
"""
    return page_shell("index.html", body)


# ---------------------------------------------------------------------------
# install
# ---------------------------------------------------------------------------


def install_page() -> str:
    body = page_hero(
        "Wiki / Install",
        "Install CircuitCore",
        "A single server-side jar, no client mod and no database. You can be running the first machine in about two minutes.",
        ["Paper 1.21.4", "Java 21", "Server-side only", "~2 min"],
    ) + f"""
<section class="section">
  <div class="container content-grid">
    <div class="prose">
      <h2>Before you start</h2>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Requirement</th><th>Details</th></tr></thead>
          <tbody>
            <tr><td>Server</td><td>Paper 1.21.4. Purpur is expected to work. Folia is not supported.</td></tr>
            <tr><td>Java</td><td>Java 21. The server will not start the plugin on older runtimes.</td></tr>
            <tr><td>Client</td><td>Vanilla client. CircuitCore is server-side only and ships no resource pack.</td></tr>
            <tr><td>Storage</td><td>One JSON file per world under <code>plugins/CircuitCore/machines/</code>.</td></tr>
            <tr><td>Optional</td><td>A permissions plugin such as LuckPerms if you want to restrict <code>/cc give</code> or admin tools.</td></tr>
          </tbody>
        </table>
      </div>

      <h2>Install in four steps</h2>
      <ol class="steps">
        <li>
          <div class="step-body">
            <h3>Download the jar</h3>
            <p>Grab <code>CircuitCore-{VERSION}.jar</code> from the latest GitHub release.</p>
          </div>
        </li>
        <li>
          <div class="step-body">
            <h3>Drop it into <code>plugins/</code></h3>
            <p>Stop the server first if it is running. No other files are required.</p>
          </div>
        </li>
        <li>
          <div class="step-body">
            <h3>Restart the server</h3>
            <p>Do not use <code>/reload</code>. A normal restart lets Paper load the plugin and its recipes correctly.</p>
          </div>
        </li>
        <li>
          <div class="step-body">
            <h3>Run <code>/cc info</code></h3>
            <p>You should see the version, item count, placed machines and energy network count. Then try <code>/cc guide</code>.</p>
          </div>
        </li>
      </ol>

      <div class="callout callout-info">
        <span class="callout-icon">{icon("book")}</span>
        <div>
          <h3>First join gets a guide book</h3>
          <p>Every player receives a CircuitCore Guide on their first join. Right-click it or run <code>/cc guide</code> for the in-game version of this wiki.</p>
        </div>
      </div>

      <h2>Configuration</h2>
      <p>The generated <code>config.yml</code> is deliberately small. Change a value and run <code>/cc reload</code>.</p>
      <div class="code-block">
        <div class="code-head"><span>plugins/CircuitCore/config.yml</span><button class="copy-btn" type="button" data-copy="settings:&#10;  debug: false&#10;  tick-period: 10&#10;  save-interval-minutes: 5">Copy</button></div>
        <pre><code>settings:
  # Extra console output used while developing.
  debug: false
  # How often machines are ticked, in ticks. 10 = twice per second.
  tick-period: 10
  # How often machine state is written to disk, in minutes. 0 disables auto-save.
  save-interval-minutes: 5</code></pre>
      </div>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Key</th><th>Default</th><th>What it does</th></tr></thead>
          <tbody>
            <tr><td><code>debug</code></td><td><code>false</code></td><td>Prints extra machine, network and placement details to the console.</td></tr>
            <tr><td><code>tick-period</code></td><td><code>10</code></td><td>Game ticks between machine/energy runs. Lower is smoother but more expensive. Must be at least 1.</td></tr>
            <tr><td><code>save-interval-minutes</code></td><td><code>5</code></td><td>How often machine state is written to disk. <code>0</code> disables auto-save.</td></tr>
          </tbody>
        </table>
      </div>
      <p class="muted">Messages are MiniMessage strings under <code>messages:</code>. They can be translated without touching code, but a restart is the safest way to apply message edits.</p>

      <h2>Your first ten minutes</h2>
      <ul class="checklist">
        <li>{icon("check")}<span>Run <code>/cc guide</code> and read the quick-start chapter.</span></li>
        <li>{icon("check")}<span>Craft a Compressor: iron ingots, two pistons and four copper wire.</span></li>
        <li>{icon("check")}<span>Make the bootstrap wire shapeless recipe: two copper ingots → one copper wire.</span></li>
        <li>{icon("check")}<span>Place the Compressor, right-click it and put copper ingots in the input row.</span></li>
        <li>{icon("check")}<span>Build a Smelter and a Wire Drawer, then follow the PCB chain.</span></li>
        <li>{icon("check")}<span>Add a Coal Generator, place a copper cable touching it and the machine, and watch the buffers fill.</span></li>
      </ul>

      <div class="callout callout-warn">
        <span class="callout-icon">{icon("warn")}</span>
        <div>
          <h3>Some 0.5 items are operator-only</h3>
          <p>Crafting-table recipes cover the eight bootstrap machines and manual wire. Generators, cables, battery banks, the Research Table and a few other parts still need <code>/cc give &lt;id&gt;</code> from an operator. Survival recipes for the rest of the catalogue are planned for a later milestone.</p>
        </div>
      </div>

      <h2>Data and backups</h2>
      <p>Placed machines are stored per world in <code>plugins/CircuitCore/machines/&lt;world&gt;.json</code>. Each entry keeps its type, coordinates, stored CE, fuel, current recipe, progress and inventory.</p>
      <ul class="bullets">
        <li>Auto-save runs every five minutes by default, and again on shutdown.</li>
        <li><code>/cc debug machine save</code> forces a save before you stop the server.</li>
        <li>Breaking a machine drops the machine item and everything stored inside it.</li>
        <li>Back up the whole <code>plugins/CircuitCore/</code> folder before updating or editing JSON by hand.</li>
      </ul>

      <h2>Troubleshooting</h2>
      <div class="faq-list compact">
        <details>
          <summary><code>/cc</code> is not recognised</summary>
          <p>Check the jar is in <code>plugins/</code>, the server is Paper 1.21.4 on Java 21, and the console shows no enable error. Restart instead of using a plugin reload command.</p>
        </details>
        <details>
          <summary>The plugin loads but there are no recipes</summary>
          <p>Confirm the server version. CircuitCore targets Paper 1.21.4; other versions may load the jar but fail to register recipes. Check the startup log for "Registered 9 crafting recipe(s)".</p>
        </details>
        <details>
          <summary>A machine is placed but does nothing</summary>
          <p>It needs a matching recipe, the correct ingredients, free output space and CE in its buffer. A processor does not pull power by itself; a cable network must touch it. Use <code>/cc debug machine items &lt;x&gt; &lt;y&gt; &lt;z&gt;</code> to inspect it.</p>
        </details>
        <details>
          <summary>A device panel says offline</summary>
          <p>The device has run out of CE. Connect it to a network with a working generator, or add a battery bank. Devices only draw idle power while their chunk is loaded.</p>
        </details>
        <details>
          <summary>Solar or wind output is zero</summary>
          <p>Solar needs daytime and open sky. Wind needs open sky and works at night. "Open sky" in 0.5 means the block directly above the machine is air, cave air or void air.</p>
        </details>
      </div>

      <h2>Updating and removing</h2>
      <p>Replace the old jar with the new one and restart. Machine JSON files remain compatible within 0.5.x. To remove the plugin, stop the server, delete the jar and optionally delete <code>plugins/CircuitCore/</code>. Back up that folder first if you may return to the world later.</p>
    </div>

    <aside class="side-panel">
      <div class="side-card">
        <h2>On this page</h2>
        <nav class="toc" aria-label="On this page">
          <a href="#content">Before you start</a>
          <a href="#content">Install in four steps</a>
          <a href="#content">Configuration</a>
          <a href="#content">Your first ten minutes</a>
          <a href="#content">Data and backups</a>
          <a href="#content">Troubleshooting</a>
          <a href="#content">Updating and removing</a>
        </nav>
      </div>
      <div class="side-card side-card-accent">
        <h2>Quick check</h2>
        <p>After a restart, this should work:</p>
        <div class="mini-code"><code>/cc info</code></div>
        <p class="muted">The output shows the version, item count, placed machines and network count.</p>
        <a class="btn btn-secondary btn-small" href="commands.html">Command reference</a>
      </div>
    </aside>
  </div>
</section>
"""
    return page_shell("install.html", body)


# ---------------------------------------------------------------------------
# progression
# ---------------------------------------------------------------------------


def tier_items(tier: int) -> list[dict]:
    return [item for item in ITEMS if item["tier"] == tier]


def tier_machines(tier: int) -> list[dict]:
    return [machine for machine in MACHINES if machine["tier"] == tier]


def progression_page() -> str:
    tier_notes = {
        0: "The Research Table exists as a registered placeholder; research gating and the tech tree are scheduled for M6. For now, the in-game guide book is the starting point.",
        1: "Survival basics become a small factory: compress copper, smelt silicon and plastic, burn coal, and run the first solar panel or hand crank.",
        2: "The circuit-board chain comes online. Boards, etchant, passive components and the Solder Station unlock the electronics tier.",
        3: "Advanced boards, CPUs, GPUs, RAM, storage and the Assembler. This is where a factory starts producing finished hardware.",
        4: "Devices, master boards, large storage and the declared reactor. Placeable devices join the network; portable devices open the same read-only panel.",
        5: "No T5 items ship in 0.5. Automation, remote control and larger-scale logistics are planned for a future milestone.",
        6: "Only the AI Core component exists in 0.5. Drones, robot arms and the AI robot are M6 entities; there is no robotics gameplay yet.",
    }
    tier_detail = {
        1: ["Copper Plate", "Gold Foil", "Copper Wire", "Silicon Chunk", "Plastic Pellet", "Fiberglass Sheet", "Lithium Crystal", "Etchant"],
        2: ["Blank PCB", "Copper-Clad Board", "Etched Board", "Basic Circuit Board"],
        3: ["Resistor", "Capacitor", "Transistor", "Integrated Circuit", "CPU Mk I", "GPU Mk I", "RAM", "SSD", "PSU", "Panels", "Battery Pack"],
        4: ["Advanced / Master boards", "CPU Mk II–III", "GPU Mk II", "RAM 64GB", "SSD 1TB–4TB", "Motherboard", "PSU 750W", "Devices"],
    }

    tier_sections = []
    for tier in TIERS:
        number = tier["t"]
        items = tier_items(number)
        machines = tier_machines(number)
        chips = "".join(
            f'<a class="tier-item" href="items.html?tier={number}">{esc(item["name"])}</a>'
            for item in items
        )
        machine_chips = "".join(
            f'<a class="tier-item tier-item-machine" href="machines.html#machine-{esc(machine["id"])}">{esc(machine["name"])}</a>'
            for machine in machines
        )
        empty_note = ""
        if not items:
            empty_note = '<p class="muted">No items in this tier yet.</p>'
        section = f"""<article class="tier-section" id="tier-{number}">
  <div class="tier-head">
    <span class="tier-big t{number}">T{number}</span>
    <div>
      <h3>{esc(tier["name"])}</h3>
      <p>{esc(tier["blurb"])}</p>
    </div>
    <span class="tier-count">{len(items)} item{"s" if len(items) != 1 else ""}</span>
  </div>
  <p class="tier-note">{esc(tier_notes.get(number, ""))}</p>
  <div class="tier-chips">
    {chips if chips else empty_note}
  </div>
  <div class="tier-machines">
    <span class="small-label">Machines &amp; parts</span>
    <div class="tier-chips">{machine_chips if machine_chips else '<span class="muted">None registered.</span>'}</div>
  </div>
</article>"""
        tier_sections.append(section)

    tier_nav = "".join(
        f'<a href="#tier-{tier["t"]}"><span>T{tier["t"]}</span>{esc(tier["name"])}</a>'
        for tier in TIERS
    )

    total_item_count = len([item for item in ITEMS if item["tier"] <= 4])
    body = page_hero(
        "Wiki / Progression",
        "From copper plate to AI Core",
        "CircuitCore is built as a chain, not a vending machine. Each tier adds a machine, a material or a component that the next tier needs.",
        [f"{len(ITEMS)} catalog items", "7 tiers", "T5–T6 partially planned"],
    ) + f"""
<section class="section">
  <div class="container">
    <nav class="tier-nav" aria-label="Jump to tier">
      {tier_nav}
    </nav>
    <div class="callout callout-info">
      <span class="callout-icon">{icon("layers")}</span>
      <div>
        <h3>Read this first</h3>
        <p>Tier numbers describe progression, not item quality. A T1 compressor is still the backbone of a T4 factory. In 0.5, {total_item_count} catalog entries belong to T0–T4; T5 and T6 are intentionally thin because their gameplay milestones have not shipped.</p>
      </div>
    </div>
    <div class="tier-list">
      {"" .join(tier_sections)}
    </div>
  </div>
</section>

<section class="section section-alt">
  <div class="container">
    {section_head("The shortcut", "What actually gates progress", "The chain is gated by machines and boards, not by an XP level or a research timer. If a recipe is not available, a machine or ingredient is missing.")}
    <div class="grid-3">
      <article class="info-card">
        <span class="info-icon">{icon("chip")}</span>
        <h3>Boards are the bottleneck</h3>
        <p>Basic boards need etchant, copper wire and an etched board. Advanced and master boards multiply that demand, so board production is the first thing to scale.</p>
      </article>
      <article class="info-card">
        <span class="info-icon">{icon("bolt")}</span>
        <h3>CE is the second bottleneck</h3>
        <p>Every processing job has a total CE cost. A machine with an empty buffer pauses mid-recipe; it does not lose the job. Add generation or storage before adding more machines.</p>
      </article>
      <article class="info-card">
        <span class="info-icon">{icon("cable")}</span>
        <h3>Cables cap the whole network</h3>
        <p>A network runs at the throughput of its weakest cable. One copper segment in a diamond network still limits everything to 128 CE/t.</p>
      </article>
    </div>
  </div>
</section>

<section class="section">
  <div class="container">
    <div class="cta-panel">
      <div class="cta-copy">
        <p class="eyebrow">Next step</p>
        <h2>See the machines behind each tier.</h2>
        <p>Buffers, slot counts, output and special rules are all listed on the machines page.</p>
      </div>
      <div class="cta-actions">
        <a class="btn btn-primary" href="machines.html">Browse machines {icon("arrow")}</a>
        <a class="btn btn-secondary" href="recipes.html">Browse recipes</a>
      </div>
    </div>
  </div>
</section>
"""
    return page_shell("progression.html", body)


# ---------------------------------------------------------------------------
# machines
# ---------------------------------------------------------------------------


def machine_specs(machine: dict) -> list[tuple[str, str]]:
    kind = machine["kind"]
    specs: list[tuple[str, str]] = []
    if machine["id"] == "research_table":
        return [("Buffer", "None"), ("Status", "M6 placeholder")]
    if machine["id"] == "charger":
        return [("Buffer", f'{fmt(machine["buffer"])} CE'), ("Slots", "1 in / 1 out"), ("Status", "Logic in M6")]
    if machine["id"] == "reactor":
        return [("Buffer", f'{fmt(machine["buffer"])} CE'), ("Production", "Not enabled in 0.5")]
    if machine["id"] == "hand_crank":
        return [("Buffer", f'{fmt(machine["buffer"])} CE'), ("Manual", "+8 CE per right-click")]
    if kind == "processor":
        specs = [
            ("Buffer", f'{fmt(machine["buffer"])} CE'),
            ("Slots", f'{machine["slotsIn"]} in / {machine["slotsOut"]} out'),
            ("Recipes", str(len(machine_recipes(machine["id"])))),
        ]
    elif kind == "generator":
        specs = [
            ("Buffer", f'{fmt(machine["buffer"])} CE'),
            ("Output", f'{fmt(machine["output"])} CE/t'),
            ("Condition", "Day + open sky" if machine["id"].startswith("solar") else ("Open sky" if machine["id"] == "wind_turbine" else "Fuel in slot")),
        ]
    elif kind == "device":
        if machine["id"] in PORTABLE:
            specs = [("Type", "Portable item"), ("Panel", "Read-only"), ("Idle draw", "None")]
        else:
            specs = [
                ("Buffer", f'{fmt(machine["buffer"])} CE'),
                ("Idle draw", f'{fmt(machine["draw"])} CE/t'),
                ("Type", "Placeable"),
            ]
    elif kind == "cable":
        specs = [
            ("Throughput", f'{fmt(machine["throughput"])} CE/t'),
            ("Per energy tick", f'{fmt(machine["throughput"] * 10)} CE'),
            ("Limit", "Weakest cable wins"),
        ]
    elif kind == "battery":
        specs = [("Capacity", f'{fmt(machine["buffer"])} CE'), ("Role", "Storage"), ("Draw", "None")]
    return specs


def machine_card(machine: dict) -> str:
    machine_id = machine["id"]
    kind = machine["kind"]
    specs_html = "".join(
        f'<div><dt>{esc(label)}</dt><dd>{esc(value)}</dd></div>' for label, value in machine_specs(machine)
    )
    if machine_id in PORTABLE:
        kind_label = "Portable device"
    elif machine_id in PLACEABLE:
        kind_label = "Placeable device"
    else:
        kind_label = KIND_LABELS.get(kind, kind.title())
    recipe_link = ""
    if machine_recipes(machine_id):
        recipe_link = f'<a class="card-link" href="recipes.html?machine={esc(machine_id)}">{len(machine_recipes(machine_id))} recipes {icon("arrow")}</a>'
    elif machine_id in CRAFT_OUTPUTS:
        recipe_link = '<a class="card-link" href="recipes.html#crafting">Crafting recipe ' + icon("arrow") + "</a>"
    status = ""
    if machine_id == "reactor":
        status = '<p class="machine-warning">Production for the reactor is not wired in 0.5.</p>'
    elif machine_id == "research_table":
        status = '<p class="machine-warning">Reserved for the M6 research tree.</p>'
    elif machine_id == "charger":
        status = '<p class="machine-warning">Registered, but charging logic arrives with M6.</p>'
    elif machine_id in PORTABLE:
        status = '<p class="machine-note">Right-click from the inventory to open the panel.</p>'
    search_blob = " ".join([machine["name"], machine_id, kind, machine["role"]]).lower()
    return f"""<article class="machine-card" id="machine-{esc(machine_id)}" data-kind="{esc(kind)}" data-search="{esc(search_blob)}">
  <div class="machine-top">
    <span class="machine-icon k-{esc(kind)}">{icon("monitor" if kind == "device" else "bolt" if kind == "generator" else "cable" if kind == "cable" else "battery" if kind == "battery" else "chip")}</span>
    <div class="machine-title">
      <h3>{esc(machine["name"])}</h3>
      <code>{esc(machine_id)}</code>
    </div>
    {tier_badge(machine["tier"])}
  </div>
  <p class="machine-role">{esc(machine["role"])}</p>
  {status}
  <dl class="specs">
    {specs_html}
  </dl>
  <div class="machine-foot">
    <span class="kind-label">{esc(kind_label)}</span>
    {recipe_link}
  </div>
</article>"""


def machines_page() -> str:
    kinds = [
        ("all", "All", len(MACHINES)),
        ("processor", "Processing", sum(1 for m in MACHINES if m["kind"] == "processor")),
        ("generator", "Generators", sum(1 for m in MACHINES if m["kind"] == "generator")),
        ("device", "Devices", sum(1 for m in MACHINES if m["kind"] == "device")),
        ("cable", "Cables", sum(1 for m in MACHINES if m["kind"] == "cable")),
        ("battery", "Storage", sum(1 for m in MACHINES if m["kind"] == "battery")),
        ("other", "Other", sum(1 for m in MACHINES if m["kind"] == "other")),
    ]
    kind_buttons = "".join(
        f'<button class="filter-chip{" is-active" if key == "all" else ""}" type="button" data-kind="{key}" aria-pressed="{"true" if key == "all" else "false"}">{label} <span>{count}</span></button>'
        for key, label, count in kinds
    )
    cards = "".join(machine_card(machine) for machine in MACHINES)
    body = page_hero(
        "Wiki / Machines",
        "The machine catalogue",
        "Processors, generators, cables, storage and devices. Numbers below are the values compiled into 0.5.0, not guesses.",
        [f"{PLACEABLE_COUNT} placeable machines", "4 portable devices", "28 machine types"],
    ) + f"""
<section class="section">
  <div class="container">
    <div class="toolbar" data-machine-toolbar>
      <div class="toolbar-row">
        <label class="search-field">
          <span class="sr-only">Search machines</span>
          <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="11" cy="11" r="7"/><path d="m16.5 16.5 4 4"/></svg>
          <input type="search" id="machine-search" placeholder="Search machines, ids, roles…" autocomplete="off">
        </label>
        <p class="result-count" id="machine-count" aria-live="polite">Showing {len(MACHINES)} machines</p>
      </div>
      <div class="filter-row" role="group" aria-label="Filter by machine kind">
        {kind_buttons}
      </div>
    </div>
    <div class="machine-grid" id="machine-grid">
      {cards}
    </div>
    <p class="empty-state" id="machine-empty" hidden>No machines match those filters. Try clearing the search.</p>

    <div class="callout callout-warn">
      <span class="callout-icon">{icon("warn")}</span>
      <div>
        <h3>Three registrations are placeholders</h3>
        <p>The Research Table, Charger and Reactor are registered so worlds and recipes stay stable, but their unique gameplay is not enabled in 0.5. The Reactor declares a 500 CE/t output, yet the generator logic does not produce for it; treat it as a T4 placeholder.</p>
      </div>
    </div>
  </div>
</section>
"""
    return page_shell("machines.html", body)


# ---------------------------------------------------------------------------
# items
# ---------------------------------------------------------------------------


def item_card(item: dict) -> str:
    item_id = item["id"]
    category = item["category"]
    category_name = CATEGORY_BY_ID.get(category, {}).get("name", category.title())
    search_blob = f'{item["name"]} {item_id} {category_name} tier {item["tier"]}'.lower()
    return f"""<article class="item-card" data-id="{esc(item_id)}" data-category="{esc(category)}" data-tier="{item["tier"]}" data-search="{esc(search_blob)}">
  <div class="item-top">
    <span class="item-tile cat-{esc(category)}" aria-hidden="true">{esc(initials(item["name"]))}</span>
    {tier_badge(item["tier"])}
  </div>
  <h3>{esc(item["name"])}</h3>
  <code class="item-id">{esc(item_id)}</code>
  <p class="item-source">{esc(source_label(item_id))}</p>
  <div class="item-foot">
    <span class="cat-label">{esc(category_name)}</span>
    <button class="copy-btn copy-id" type="button" data-copy="{esc(item_id)}" aria-label="Copy id {esc(item_id)}">Copy ID</button>
  </div>
</article>"""


def items_page() -> str:
    category_options = "".join(
        f'<option value="{esc(category["id"])}">{esc(category["name"])} ({sum(1 for item in ITEMS if item["category"] == category["id"])})</option>'
        for category in CATEGORIES
    )
    tier_options = "".join(
        f'<option value="{tier["t"]}">Tier {tier["t"]} · {esc(tier["name"])} ({sum(1 for item in ITEMS if item["tier"] == tier["t"])})</option>'
        for tier in TIERS
    )
    cards = "".join(item_card(item) for item in ITEMS)
    body = page_hero(
        "Wiki / Items",
        "Every item in the catalogue",
        "All 79 catalog entries with their tier, category and where they come from. Search by name or id, or narrow by tier and category.",
        [f"{len(ITEMS)} entries", f"{len(CATEGORIES)} categories", "7 tiers"],
    ) + f"""
<section class="section">
  <div class="container">
    <div class="callout callout-info">
      <span class="callout-icon">{icon("box")}</span>
      <div>
        <h3>Not everything is craftable yet</h3>
        <p>Processing machines cover most materials, components and devices. The crafting table adds the eight bootstrap machines and manual wire. Generators, cables, batteries, the Research Table and the Reactor still require <code>/cc give &lt;id&gt;</code> in 0.5.</p>
      </div>
    </div>

    <div class="toolbar" data-item-toolbar>
      <div class="toolbar-row">
        <label class="search-field">
          <span class="sr-only">Search items</span>
          <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="11" cy="11" r="7"/><path d="m16.5 16.5 4 4"/></svg>
          <input type="search" id="item-search" placeholder="Search items, ids, categories…" autocomplete="off">
        </label>
        <div class="selects">
          <label class="select-field">
            <span class="sr-only">Filter by category</span>
            <select id="item-category">
              <option value="all">All categories</option>
              {category_options}
            </select>
          </label>
          <label class="select-field">
            <span class="sr-only">Filter by tier</span>
            <select id="item-tier">
              <option value="all">All tiers</option>
              {tier_options}
            </select>
          </label>
          <button class="btn btn-ghost btn-small" type="button" id="item-reset">Reset</button>
        </div>
        <p class="result-count" id="item-count" aria-live="polite">Showing {len(ITEMS)} of {len(ITEMS)} items</p>
      </div>
    </div>

    <div class="item-grid" id="item-grid">
      {cards}
    </div>
    <p class="empty-state" id="item-empty" hidden>No items match those filters. Try a different search or reset the filters.</p>
  </div>
</section>
"""
    return page_shell("items.html", body)


# ---------------------------------------------------------------------------
# recipes
# ---------------------------------------------------------------------------


def recipe_card(recipe: list) -> str:
    recipe_id, machine_id, inputs, output, energy, ticks = recipe
    output_name = item_name(output[0])
    machine_name = MACHINE_BY_ID.get(machine_id, {}).get("name", machine_id)
    ingredients = "".join(ingredient_chip(item, amount) for item, amount in inputs)
    search_blob = " ".join(
        [recipe_id, output_name, machine_name] + [item_name(item) for item, _ in inputs]
    ).lower()
    return f"""<article class="recipe-card" data-machine="{esc(machine_id)}" data-search="{esc(search_blob)}">
  <div class="recipe-top">
    <span class="recipe-tile" aria-hidden="true">{esc(initials(output_name))}</span>
    <div class="recipe-title">
      <h3>{esc(output_name)} <span class="output-amount">×{output[1]}</span></h3>
      <span class="recipe-machine">{esc(machine_name)}</span>
    </div>
    {tier_badge(ITEM_BY_ID.get(output[0], {}).get("tier", 0))}
  </div>
  <div class="recipe-ingredients">
    {ingredients}
  </div>
  <div class="recipe-foot">
    <span class="stat"><span class="stat-label">Energy</span><strong>{fmt(energy)} CE</strong></span>
    <span class="stat"><span class="stat-label">Time</span><strong>{seconds_label(ticks)}</strong></span>
    <code>{esc(recipe_id)}</code>
  </div>
</article>"""


def crafting_card(recipe: dict) -> str:
    output_id, output_amount = recipe["output"]
    output_name = item_name(output_id)
    if "shape" in recipe:
        grid = []
        for row in recipe["shape"]:
            for char in row:
                if char == ".":
                    grid.append('<span class="craft-slot empty" aria-hidden="true"></span>')
                else:
                    ing = recipe["keys"][char]
                    grid.append(
                        f'<span class="craft-slot" title="{esc(item_name(ing))}"><span>{esc(char)}</span></span>'
                    )
        legend = "".join(
            f'<span class="legend-item"><b>{esc(char)}</b> {esc(item_name(ing))}</span>'
            for char, ing in recipe["keys"].items()
        )
        grid_html = f'<div class="craft-grid" aria-label="3 by 3 crafting grid">{"".join(grid)}</div>'
        legend_html = f'<div class="craft-legend">{legend}</div>'
    else:
        slots = "".join(
            f'<span class="craft-slot shapeless" title="{esc(item_name(ing))}">{esc(item_name(ing))}</span>'
            for ing, _ in recipe["shapeless"]
        )
        grid_html = f'<div class="craft-grid shapeless-grid" aria-label="Shapeless recipe">{"".join(slots)}</div>'
        legend_html = f'<p class="craft-note">{esc(recipe.get("note", "Shapeless recipe."))}</p>'
    return f"""<article class="craft-card" id="craft-{esc(recipe["id"])}">
  <div class="craft-head">
    <div>
      <h3>{esc(recipe["name"])} <span class="output-amount">×{output_amount}</span></h3>
      <code>{esc(recipe["id"])}</code>
    </div>
    {tier_badge(recipe["tier"])}
  </div>
  <div class="craft-body">
    {grid_html}
    <div class="craft-result">
      <span class="result-arrow" aria-hidden="true">{icon("arrow")}</span>
      <span class="craft-result-tile" aria-hidden="true">{esc(initials(output_name))}</span>
      <span>{esc(output_name)}</span>
    </div>
  </div>
  {legend_html}
</article>"""


def recipes_page() -> str:
    machine_ids = []
    for recipe in RECIPES:
        if recipe[1] not in machine_ids:
            machine_ids.append(recipe[1])
    machine_options = "".join(
        f'<option value="{esc(machine_id)}">{esc(MACHINE_BY_ID.get(machine_id, {}).get("name", machine_id))} ({len(machine_recipes(machine_id))})</option>'
        for machine_id in machine_ids
    )
    recipe_cards = "".join(recipe_card(recipe) for recipe in RECIPES)
    crafting_cards = "".join(crafting_card(recipe) for recipe in CRAFTING)
    body = page_hero(
        "Wiki / Recipes",
        "Recipes and costs",
        "Every processor recipe in 0.5.0, plus the nine crafting-table recipes that bootstrap the chain. CE is the total cost of one craft; time is the recipe duration.",
        [f"{len(RECIPES)} processing", f"{len(CRAFTING)} crafting-table", "Total CE per craft"],
    ) + f"""
<section class="section">
  <div class="container">
    <div class="callout callout-info">
      <span class="callout-icon">{icon("bolt")}</span>
      <div>
        <h3>How to read the numbers</h3>
        <p>A processor consumes its recipe's total CE from its own buffer as the job progresses. If the buffer runs dry, progress pauses. Duration is in game ticks converted to seconds (20 ticks = 1 second). A machine must have the ingredients in input slots and room for the output before a job starts.</p>
      </div>
    </div>

    <div class="section-head section-head-row">
      <div>
        <p class="eyebrow">Machine processing</p>
        <h2>Production recipes</h2>
      </div>
      <p class="section-lede">{len(RECIPES)} recipes across {len(machine_ids)} machines.</p>
    </div>

    <div class="toolbar" data-recipe-toolbar>
      <div class="toolbar-row">
        <label class="search-field">
          <span class="sr-only">Search recipes</span>
          <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="11" cy="11" r="7"/><path d="m16.5 16.5 4 4"/></svg>
          <input type="search" id="recipe-search" placeholder="Search outputs or ingredients…" autocomplete="off">
        </label>
        <div class="selects">
          <label class="select-field">
            <span class="sr-only">Filter by machine</span>
            <select id="recipe-machine">
              <option value="all">All machines</option>
              {machine_options}
            </select>
          </label>
          <button class="btn btn-ghost btn-small" type="button" id="recipe-reset">Reset</button>
        </div>
        <p class="result-count" id="recipe-count" aria-live="polite">Showing {len(RECIPES)} of {len(RECIPES)} recipes</p>
      </div>
    </div>

    <div class="recipe-grid" id="recipe-grid">
      {recipe_cards}
    </div>
    <p class="empty-state" id="recipe-empty" hidden>No recipes match those filters.</p>

    <div class="section-head section-head-row" id="crafting">
      <div>
        <p class="eyebrow">Crafting table</p>
        <h2>Bootstrap recipes</h2>
      </div>
      <p class="section-lede">No CE required. These make the first machines reachable in survival.</p>
    </div>
    <div class="craft-grid-wrap">
      {crafting_cards}
    </div>
    <div class="callout callout-warn">
      <span class="callout-icon">{icon("warn")}</span>
      <div>
        <h3>Only nine crafting-table recipes exist in 0.5</h3>
        <p>Generators, cables, battery banks, the Research Table and the Reactor do not have crafting-table recipes yet. Use <code>/cc give &lt;id&gt;</code> while testing; survival recipes for the rest of the catalogue are planned.</p>
      </div>
    </div>
  </div>
</section>
"""
    return page_shell("recipes.html", body)


# ---------------------------------------------------------------------------
# energy
# ---------------------------------------------------------------------------


def energy_page() -> str:
    cable_rows = "".join(
        f'<tr><td><a href="machines.html#machine-{esc(machine["id"])}">{esc(machine["name"])}</a></td>'
        f'<td><code>{esc(machine["id"])}</code></td>'
        f'<td>{fmt(machine["throughput"])} CE/t</td>'
        f'<td>{fmt(machine["throughput"] * 10)} CE</td></tr>'
        for machine in MACHINES if machine["kind"] == "cable"
    )
    generator_rows = ""
    for machine in MACHINES:
        if machine["kind"] != "generator":
            continue
        if machine["id"] == "hand_crank":
            output = "+8 CE / click"
            condition = "Player interaction"
        elif machine["id"] == "reactor":
            output = "Not enabled"
            condition = "Placeholder in 0.5"
        else:
            output = f'{fmt(machine["output"])} CE/t'
            if machine["id"] == "coal_generator":
                condition = "Coal, charcoal or coal block in slot 0"
            elif machine["id"].startswith("solar"):
                condition = "Daytime + open sky; storm ×0.5"
            else:
                condition = "Open sky; night OK; storm ×2"
        generator_rows += (
            f'<tr><td><a href="machines.html#machine-{esc(machine["id"])}">{esc(machine["name"])}</a></td>'
            f'<td>{output}</td><td>{fmt(machine["buffer"])} CE</td><td>{esc(condition)}</td></tr>'
        )
    fuel_rows = "".join(
        f"<tr><td>{esc(name)}</td><td>{fmt(value)} CE</td><td>{fmt(value / 1600)} coal equivalent</td></tr>"
        for name, value in FUELS
    )
    device_rows = "".join(
        f'<tr><td><a href="machines.html#machine-{esc(machine["id"])}">{esc(machine["name"])}</a></td>'
        f'<td>{fmt(machine["draw"])} CE/t</td><td>{fmt(machine["buffer"])} CE</td>'
        f'<td>{fmt(machine["buffer"] / machine["draw"] / 20)} s</td></tr>'
        for machine in MACHINES
        if machine["id"] in PLACEABLE and machine.get("draw", 0) > 0
    )
    battery_rows = "".join(
        f'<tr><td><a href="machines.html#machine-{esc(machine["id"])}">{esc(machine["name"])}</a></td>'
        f'<td>{fmt(machine["buffer"])} CE</td><td>{fmt(machine["buffer"] / 100 / 20)} s at 100 CE/t</td></tr>'
        for machine in MACHINES if machine["kind"] == "battery"
    )

    body = page_hero(
        "Wiki / Energy",
        "Circuit Energy, end to end",
        "CE is a simple buffer-based energy system. The interesting part is how the network moves it: weakest cable wins, working machines first, batteries for the surplus.",
        ["CE per game tick", "10-tick loop", "4 cable tiers"],
    ) + f"""
<section class="section">
  <div class="container content-grid">
    <div class="prose">
      <h2>What a CE is</h2>
      <p><strong>Circuit Energy (CE)</strong> is the plugin's energy unit. It is not Forge Energy, not Redstone Flux and not a vanilla mechanic. Every machine that uses power has its own CE buffer. Generators fill their buffer; the cable network moves CE from generators to whatever needs it.</p>
      <div class="stat-strip">
        <div><strong>10</strong><span>game ticks per energy run</span></div>
        <div><strong>2×</strong><span>per second by default</span></div>
        <div><strong>128–8192</strong><span>CE/t cable throughput</span></div>
        <div><strong>100k–500k</strong><span>CE battery capacity</span></div>
      </div>

      <h2>The tick loop</h2>
      <p>One global task runs every <code>settings.tick-period</code> ticks — 10 by default, so twice per second. Each run does the same things in order:</p>
      <ol class="steps compact">
        <li><div class="step-body"><h3>Generate</h3><p>Every generator adds its output to its own buffer, capped by the buffer and (for coal) available fuel.</p></div></li>
        <li><div class="step-body"><h3>Move</h3><p>The network drains generator buffers and moves CE through the cables, limited by the weakest cable's throughput multiplied by the elapsed ticks.</p></div></li>
        <li><div class="step-body"><h3>Fill</h3><p>Working machine buffers are served before battery banks. Surplus energy ends up in storage.</p></div></li>
        <li><div class="step-body"><h3>Spend</h3><p>Processors spend CE on their active recipe. Placeable devices spend their idle draw from their own buffer.</p></div></li>
      </ol>

      <h2>Network rules</h2>
      <ul class="bullets">
        <li><strong>Cables connect on all six faces.</strong> A cable touching a machine joins that machine to the network.</li>
        <li><strong>One connected cable component = one network.</strong> Networks are rebuilt when a machine is placed, broken, or a chunk loads or unloads.</li>
        <li><strong>Throughput is the weakest cable.</strong> Copper 128, iron 512, gold 2,048, diamond 8,192 CE per game tick. Mixing tiers never exceeds the slowest segment.</li>
        <li><strong>A network is capped at 4,096 cable blocks.</strong> Split extremely large builds into separate networks.</li>
        <li><strong>Generators do not push directly into machines.</strong> They fill their own buffer first, then the network moves energy out.</li>
        <li><strong>Energy is not lost when sinks are full.</strong> Unaccepted CE is pushed back into the source's buffer.</li>
      </ul>

      <h2>Cable throughput</h2>
      <p>The per-energy-tick column assumes the default 10-tick loop. If you lower <code>tick-period</code>, the per-run amount scales with the elapsed ticks while the CE/t rating stays the same.</p>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Cable</th><th>Id</th><th>Throughput</th><th>Per energy run</th></tr></thead>
          <tbody>{cable_rows}</tbody>
        </table>
      </div>

      <h2>Generators</h2>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Generator</th><th>Output</th><th>Buffer</th><th>Condition</th></tr></thead>
          <tbody>{generator_rows}</tbody>
        </table>
      </div>
      <div class="callout callout-warn">
        <span class="callout-icon">{icon("warn")}</span>
        <div>
          <h3>Reactor output is declarative only</h3>
          <p>The Reactor machine definition carries a 500 CE/t output and a 50,000 CE buffer, but <code>GeneratorLogic</code> does not produce for it in 0.5. Do not build a power plan around it yet.</p>
        </div>
      </div>

      <h2>Fuels</h2>
      <p>The Coal Generator accepts three vanilla fuels. Fuel is loaded from slot 0 and burned into the generator's internal fuel buffer.</p>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Fuel</th><th>Energy</th><th>Compared to coal</th></tr></thead>
          <tbody>{fuel_rows}</tbody>
        </table>
      </div>

      <h2>Device idle draw</h2>
      <p>Placeable devices spend CE every energy run while their chunk is loaded. If the buffer empties, the device panel shows offline. Portable devices do not draw power in 0.5.</p>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Device</th><th>Idle draw</th><th>Buffer</th><th>Buffer lasts</th></tr></thead>
          <tbody>{device_rows}</tbody>
        </table>
      </div>
      <p class="muted">"Buffer lasts" ignores network refills and assumes a full buffer with no generation — useful for sizing storage, not a guarantee.</p>

      <h2>Battery banks</h2>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Storage</th><th>Capacity</th><th>Runtime example</th></tr></thead>
          <tbody>{battery_rows}</tbody>
        </table>
      </div>

      <h2>Sizing examples</h2>
      <div class="grid-2">
        <article class="info-card">
          <h3>One Desktop PC</h3>
          <p>Draws 20 CE/t. A single Coal Generator also produces 20 CE/t, so one generator can keep one PC running while it burns fuel. Add a battery bank to cover the gap while the generator is between fuel items.</p>
        </article>
        <article class="info-card">
          <h3>One Server</h3>
          <p>Draws 100 CE/t. That is five Coal Generators, or two Solar Mk III panels during the day (120 CE/t). Copper cable at 128 CE/t is enough; you do not need a higher cable tier for a single server.</p>
        </article>
        <article class="info-card">
          <h3>A Server on a Battery Bank</h3>
          <p>100,000 CE ÷ 100 CE/t = 1,000 game ticks, or 50 seconds of runtime. A Large Battery Bank lasts five minutes. Neither is long-term generation; treat storage as a buffer, not a source.</p>
        </article>
        <article class="info-card">
          <h3>Board production</h3>
          <p>A basic board costs 30 CE over 4 seconds. Ten boards per minute is 300 CE, well within one coal generator. The limiting factor is usually etchant and board machine throughput, not raw CE.</p>
        </article>
      </div>

      <h2>Power checklist</h2>
      <ul class="checklist">
        <li>{icon("check")}<span>Generator buffer is filling — right-click it and check the energy bar.</span></li>
        <li>{icon("check")}<span>A cable touches the generator and the consumer (any face).</span></li>
        <li>{icon("check")}<span>The consumer's buffer has CE; processors pause when it reaches zero.</span></li>
        <li>{icon("check")}<span>Throughput is enough: weakest cable ≥ total simultaneous draw.</span></li>
        <li>{icon("check")}<span>Solar has open sky and daytime; wind has open sky.</span></li>
        <li>{icon("check")}<span>Coal Generator has fuel in slot 0; shift-right-click inserts it.</span></li>
        <li>{icon("check")}<span>For a stubborn network, run <code>/cc debug energy</code> and check the reported throughput.</span></li>
      </ul>
    </div>

    <aside class="side-panel">
      <div class="side-card">
        <h2>Quick numbers</h2>
        <dl class="side-stats">
          <div><dt>Coal</dt><dd>1,600 CE</dd></div>
          <div><dt>Coal block</dt><dd>16,000 CE</dd></div>
          <div><dt>Copper cable</dt><dd>128 CE/t</dd></div>
          <div><dt>Diamond cable</dt><dd>8,192 CE/t</dd></div>
          <div><dt>Battery Bank</dt><dd>100,000 CE</dd></div>
          <div><dt>Large Bank</dt><dd>500,000 CE</dd></div>
        </dl>
      </div>
      <div class="side-card side-card-accent">
        <h2>Debug a network</h2>
        <p>List every network, its members, stored CE and throughput:</p>
        <div class="mini-code"><code>/cc debug energy</code></div>
        <p class="muted">Inspect one machine with <code>/cc debug machine items &lt;x&gt; &lt;y&gt; &lt;z&gt;</code>.</p>
        <a class="btn btn-secondary btn-small" href="commands.html">All commands</a>
      </div>
    </aside>
  </div>
</section>
"""
    return page_shell("energy.html", body)


# ---------------------------------------------------------------------------
# commands
# ---------------------------------------------------------------------------


def commands_page() -> str:
    body = page_hero(
        "Wiki / Commands",
        "Commands and permissions",
        "Players need very little. Operators get the debug tools used to inspect machines, energy networks and test builds.",
        ["/cc alias", "5 permissions", "Player + console"],
    ) + f"""
<section class="section">
  <div class="container content-grid">
    <div class="prose">
      <h2>Player commands</h2>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Command</th><th>Permission</th><th>What it does</th></tr></thead>
          <tbody>
            <tr><td><code>/cc help</code></td><td><code>circuitcore.use</code></td><td>Show the configured command list.</td></tr>
            <tr><td><code>/cc info</code></td><td><code>circuitcore.use</code></td><td>Version, item count, placed machines and network count.</td></tr>
            <tr><td><code>/cc guide</code></td><td><code>circuitcore.guide</code></td><td>Open the in-game guide. Player only.</td></tr>
            <tr><td><code>/cc guide &lt;item|machine&gt;</code></td><td><code>circuitcore.guide</code></td><td>Jump straight to an entry by id. Player only.</td></tr>
            <tr><td><code>/cc give &lt;id&gt; [amount]</code></td><td><code>circuitcore.give</code></td><td>Give any registered item. Amount is clamped to 1–64. Player only.</td></tr>
            <tr><td><code>/cc reload</code></td><td><code>circuitcore.admin</code></td><td>Reload configuration values, including the tick period.</td></tr>
          </tbody>
        </table>
      </div>
      <p>The command root is <code>/circuitcore</code>, with <code>/cc</code> as the alias. Tab completion is provided for subcommands, items, machines, worlds and debug actions.</p>

      <h2>Permissions</h2>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Permission</th><th>Default</th><th>Grants</th></tr></thead>
          <tbody>
            <tr><td><code>circuitcore.use</code></td><td><span class="badge-true">true</span></td><td>Base command: <code>/cc help</code>, <code>/cc info</code>.</td></tr>
            <tr><td><code>circuitcore.guide</code></td><td><span class="badge-true">true</span></td><td><code>/cc guide</code> and the guide book.</td></tr>
            <tr><td><code>circuitcore.give</code></td><td><span class="badge-op">op</span></td><td><code>/cc give</code>.</td></tr>
            <tr><td><code>circuitcore.research</code></td><td><span class="badge-true">true</span></td><td>Reserved for the research GUI; not active in 0.5.</td></tr>
            <tr><td><code>circuitcore.admin</code></td><td><span class="badge-op">op</span></td><td><code>/cc reload</code> and every <code>/cc debug</code> action.</td></tr>
          </tbody>
        </table>
      </div>

      <h2>Operator and debug tools</h2>
      <p>These commands exist for testing and inspection. They bypass normal survival progression and should be restricted to staff.</p>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Command</th><th>Purpose</th></tr></thead>
          <tbody>
            <tr><td><code>/cc debug energy</code></td><td>List every cable network with members, stored CE and throughput.</td></tr>
            <tr><td><code>/cc debug machine list</code></td><td>List all placed machines and their locations.</td></tr>
            <tr><td><code>/cc debug machine save</code></td><td>Force an immediate save of machine state to disk.</td></tr>
            <tr><td><code>/cc debug machine place &lt;type&gt; &lt;x&gt; &lt;y&gt; &lt;z&gt; [world]</code></td><td>Place a machine at exact coordinates.</td></tr>
            <tr><td><code>/cc debug machine break &lt;x&gt; &lt;y&gt; &lt;z&gt; [world]</code></td><td>Remove a machine at exact coordinates.</td></tr>
            <tr><td><code>/cc debug machine energy &lt;x&gt; &lt;y&gt; &lt;z&gt; &lt;amount&gt; [world]</code></td><td>Set a machine's stored CE.</td></tr>
            <tr><td><code>/cc debug machine fuel &lt;x&gt; &lt;y&gt; &lt;z&gt; &lt;amount&gt; [world]</code></td><td>Set a generator's fuel buffer.</td></tr>
            <tr><td><code>/cc debug machine insert &lt;x&gt; &lt;y&gt; &lt;z&gt; &lt;item&gt; [amount] [world]</code></td><td>Insert an item into the first free input slot.</td></tr>
            <tr><td><code>/cc debug machine items &lt;x&gt; &lt;y&gt; &lt;z&gt; [world]</code></td><td>Print a machine's slots, energy, progress and active recipe.</td></tr>
          </tbody>
        </table>
      </div>

      <h2>Common permission setups</h2>
      <div class="code-block">
        <div class="code-head"><span>LuckPerms examples</span><button class="copy-btn" type="button" data-copy="/lp group default permission set circuitcore.use true&#10;/lp group default permission set circuitcore.guide true&#10;/lp group admin permission set circuitcore.give true&#10;/lp group admin permission set circuitcore.admin true">Copy</button></div>
        <pre><code>/lp group default permission set circuitcore.use true
/lp group default permission set circuitcore.guide true
/lp group admin permission set circuitcore.give true
/lp group admin permission set circuitcore.admin true</code></pre>
      </div>
      <p class="muted">The base <code>circuitcore.use</code> permission is attached to the command in <code>plugin.yml</code>; denying it blocks every subcommand, including ones with their own permission.</p>

      <div class="callout callout-info">
        <span class="callout-icon">{icon("book")}</span>
        <div>
          <h3>Guide ids match this wiki</h3>
          <p><code>/cc guide compressor</code> and <code>/cc give compressor</code> use the same stable ids shown on the items and machines pages. Every item card has a Copy ID button.</p>
        </div>
      </div>
    </div>

    <aside class="side-panel">
      <div class="side-card">
        <h2>Most used</h2>
        <div class="mini-code"><code>/cc guide</code></div>
        <div class="mini-code"><code>/cc info</code></div>
        <div class="mini-code"><code>/cc debug energy</code></div>
        <p class="muted">Right-click a machine for its panel. Shift-right-click a Coal Generator with fuel to insert it.</p>
      </div>
      <div class="side-card side-card-accent">
        <h2>Need an item id?</h2>
        <p>Browse the catalogue and copy the exact id from any card.</p>
        <a class="btn btn-secondary btn-small" href="items.html">Open item browser</a>
      </div>
    </aside>
  </div>
</section>
"""
    return page_shell("commands.html", body)


# ---------------------------------------------------------------------------
# faq
# ---------------------------------------------------------------------------


def faq_page() -> str:
    faqs = [
        ("Is CircuitCore free?", "Yes. The plugin is MIT licensed. There is no paid tier, no premium build and no external service. The source is on GitHub."),
        ("Which server software does it need?", "Paper 1.21.4 on Java 21. Purpur is expected to work. Folia is explicitly not supported; Spigot and older Paper versions are not targets."),
        ("Do players need a resource pack or mod?", "No. CircuitCore is server-side only. Custom items use vanilla materials with customModelData placeholders, so a vanilla client can join and use everything."),
        ("Is this SlimeFun?", "No. CircuitCore is SlimeFun-inspired but independent. It has its own items, recipes, energy network and persistence. It is not affiliated with SlimeFun or Mojang."),
        ("How do I get items in survival?", "Craft a Compressor and Smelter from the bootstrap recipes, then follow the processing chain. Eight machines and manual wire are craftable at a table; processing recipes cover materials, components and devices. Some 0.5 parts (generators, cables, batteries) still require an operator to run /cc give."),
        ("Why is my machine not running?", "Check four things: a matching recipe, the ingredients in input slots, free output space, and CE in the machine buffer. A processor never pulls power by itself — a cable network must touch it. Use /cc debug machine items <x> <y> <z> to see the actual state."),
        ("Why do solar panels produce nothing?", "Solar needs daytime and open sky. In 0.5, open sky means the block directly above the panel is air, cave air or void air. Storms halve output. Wind turbines work at night but still need open sky."),
        ("Do machines work in unloaded chunks?", "No. Only loaded chunks are ticked. Machine state is persisted, so nothing is lost, but production pauses while the chunk is unloaded. Devices also skip idle drain in unloaded chunks."),
        ("How often is state saved?", "Every five minutes by default (save-interval-minutes), plus on shutdown. /cc debug machine save forces a save. Back up plugins/CircuitCore/ before updating."),
        ("Can I move a machine?", "Yes. Break the block: the machine item and everything in its inventory drop at the block. It keeps its identity as a CircuitCore item, so you can place it again."),
        ("Why are the Research Table, Charger and Reactor idle?", "They are registered placeholders. Research gating and charging logic are scheduled for M6. The Reactor has a declared 500 CE/t output but no production wiring in 0.5. Do not build a power plan around them."),
        ("What is missing from 0.5?", "Portable devices open the panel but do not consume battery packs yet. Drones, robot arms and the AI robot are M6. Research gating, remote control and survival recipes for the remaining machines are also future work."),
        ("Can I use it on a public server?", "Yes. There is no external connection, no telemetry and no license fee. Review the MIT license, test on a staging server first, and keep /cc give and /cc debug behind circuitcore.admin."),
        ("How can I support the project?", "Donations are not set up yet. For now the most useful support is testing, reporting issues with logs and reproduction steps, and sharing the plugin with server owners. A support page will be added when a payment method is available."),
    ]
    faq_html = "".join(f"""<details class="faq-item">
  <summary>{esc(question)}<span class="faq-plus" aria-hidden="true"></span></summary>
  <div class="faq-answer"><p>{esc(answer)}</p></div>
</details>""" for question, answer in faqs)

    body = page_hero(
        "Wiki / FAQ",
        "Questions, answered",
        "The short version of the things players and server owners ask first.",
        [f"{len(faqs)} answers", "0.5.0", "Paper 1.21.4"],
    ) + f"""
<section class="section">
  <div class="container narrow">
    <div class="faq-list">
      {faq_html}
    </div>

    <div class="cta-panel">
      <div class="cta-copy">
        <p class="eyebrow">Still stuck?</p>
        <h2>Open an issue with the details.</h2>
        <p>Include the CircuitCore version, Paper version, Java version, relevant console errors and the steps that reproduce the problem. That is usually enough to diagnose it.</p>
      </div>
      <div class="cta-actions">
        <a class="btn btn-primary" href="{REPO}/issues" target="_blank" rel="noopener">Open an issue {icon("arrow")}</a>
        <a class="btn btn-secondary" href="{REPO}" target="_blank" rel="noopener">Browse the source</a>
      </div>
    </div>

    <div class="callout callout-info">
      <span class="callout-icon">{icon("book")}</span>
      <div>
        <h3>In-game guide</h3>
        <p><code>/cc guide</code> reads the live recipe catalogue, so it always matches what is registered on your server. Use it when the wiki and your config disagree.</p>
      </div>
    </div>
  </div>
</section>
"""
    return page_shell("faq.html", body)


# ---------------------------------------------------------------------------
# 404
# ---------------------------------------------------------------------------


def not_found_page() -> str:
    body = """<section class="section not-found">
  <div class="container narrow">
    <p class="eyebrow">Error 404</p>
    <h1>That circuit is open.</h1>
    <p class="lede">The page you asked for does not exist. It may have been renamed, or the link may be missing a segment.</p>
    <div class="hero-actions">
      <a class="btn btn-primary" href="index.html">Back to home</a>
      <a class="btn btn-secondary" href="items.html">Browse items</a>
    </div>
    <div class="not-found-grid">
      <a href="install.html">Install</a>
      <a href="progression.html">Progression</a>
      <a href="machines.html">Machines</a>
      <a href="recipes.html">Recipes</a>
      <a href="energy.html">Energy</a>
      <a href="faq.html">FAQ</a>
    </div>
  </div>
</section>
"""
    return page_shell("404.html", body)


# ---------------------------------------------------------------------------
# build
# ---------------------------------------------------------------------------


def copy_assets() -> None:
    image_dir = WIKI / "assets" / "img"
    image_dir.mkdir(parents=True, exist_ok=True)
    branding = PROJECT / "design" / "09_branding"
    copies = {
        "circuitcore-icon.svg": "icon.svg",
        "circuitcore-icon-512.png": "icon-512.png",
        "circuitcore-icon-64.png": "icon-64.png",
    }
    missing = []
    for source_name, target_name in copies.items():
        source = branding / source_name
        target = image_dir / target_name
        if source.exists():
            shutil.copyfile(source, target)
        elif not target.exists():
            missing.append(str(source))
    if missing:
        raise SystemExit("Missing branding assets: " + ", ".join(missing))


def write_page(filename: str, content: str) -> None:
    (WIKI / filename).write_text(content, encoding="utf-8", newline="\n")


def main() -> None:
    copy_assets()
    pages = {
        "index.html": home_page(),
        "install.html": install_page(),
        "progression.html": progression_page(),
        "machines.html": machines_page(),
        "items.html": items_page(),
        "recipes.html": recipes_page(),
        "energy.html": energy_page(),
        "commands.html": commands_page(),
        "faq.html": faq_page(),
        "404.html": not_found_page(),
    }
    for filename, content in pages.items():
        write_page(filename, content)
    write_page(".nojekyll", "")
    print(f"Built {len(pages)} pages for CircuitCore {VERSION} into {WIKI}")


if __name__ == "__main__":
    main()
