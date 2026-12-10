# CircuitCore wiki

The static documentation site for CircuitCore, published at
<https://imnewunknown.github.io/CircuitCore/>.

Everything is plain HTML, CSS and JavaScript. There is no framework, no build
server, no CDN and no external font. The site works from `file://`, from a local
HTTP server and from the GitHub Pages subpath.

## Build

Python 3.10+ is the only requirement (standard library only).

```bash
python wiki/tools/build.py
```

The script reads `wiki/tools/data.json`, renders every page into `wiki/`,
refreshes the icons in `wiki/assets/img/` and writes `wiki/.nojekyll`.
Paths are relative, so the output can be opened directly:

```bash
# just open wiki/index.html, or serve it:
python -m http.server 8000 --directory wiki
```

## Layout

```
wiki/
  index.html          home
  install.html        requirements and setup
  progression.html    T0-T6 progression chain
  machines.html       28 placeable machines + 4 portable devices
  items.html          all 79 catalog entries, searchable
  recipes.html        58 processing recipes + 9 crafting-table recipes
  energy.html         CE tick loop, cable tiers, fuels
  commands.html       commands and permissions
  faq.html            14 answers
  404.html
  assets/css/style.css
  assets/js/site.js
  assets/img/         icons copied from design/09_branding/
  tools/build.py      page generator
  tools/data.json     items, machines, recipes, tiers, fuels
```

## Editing

- **Catalogue data** (items, machines, recipes, tiers, fuels) lives in
  `wiki/tools/data.json`. Keep ids identical to the plugin registry.
- **Page copy and markup** lives in `wiki/tools/build.py`, one function per page.
- Run the build again after either file changes. The generated `.html` files are
  committed so the site also works without CI.

The content follows CircuitCore 0.5.0. Placeholders such as the Research Table,
Charger and Reactor are documented as unfinished on purpose.

## Deploy

`.github/workflows/pages.yml` rebuilds the site on every push to `main` that
touches `wiki/` and deploys the `wiki/` folder with GitHub Pages.

One-time setup in the repository:

1. **Settings → Pages**
2. **Build and deployment → Source: GitHub Actions**
3. Push to `main` (or run the `pages` workflow manually).

The site is served at `https://imnewunknown.github.io/CircuitCore/`.

No custom domain or paid hosting is involved. The icon is a hand-made SVG, not
AI-generated.
