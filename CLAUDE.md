# Stagira: working conventions

Stagira is a private habit ledger for Android: count the days you keep. Free, no ads, no accounts,
no analytics. The app is `com.stagirite.ledger`; the website (stagira.toolcrate.cc) is `docs/`.

## Status
- `status.md` holds where the app and the Play launch stand and what comes next. Read it at the start of a chat and update it before you finish.

## Documentation
- `documentation/` describes the app and the website part by part (start at
  `documentation/README.md`). Keep it current: a change to a screen, setting, stored field,
  widget or website page updates the matching page in the same commit, and every design review
  adds an entry to `documentation/reviews.md`.

## Design language (ToolCrate family)
- Galene is the current reference implementation for design and interaction quality. Apply its
  hierarchy, accessible controls and progressive disclosure where they serve the ledger; retain
  Stagira's own tally identity and Mono default. Shared standards still belong in toolcrate-family.
- One design language covers this app **and its website**: `docs/family-look.md`, the same file in
  Stagira, Lyceum, Telos, Kairos and Galene. Read it before any UI, widget, store graphic or website
  change.
- **Shared files have one source: `admintoolcrate/toolcrate-family`.** `docs/family-look.md`,
  `docs/assets/site.css`, `site.js`, `docs/_layouts/default.html`, the fonts and family marks under
  `docs/assets/`, and `tools/family_graphics.py` are copied from its `files/`. Change them there and
  run its `tools/sync.py pr`, which opens a pull request in each app; never edit them here.
- In short ("precise and quiet"): black on white, or white on true black, with neutral greys and
  one quiet accent the person chooses (Mono, the ink itself, until they do; Slate, Sage, Dusk,
  Tide). The old wine and gold are no longer used. Geist for everything, Geist Mono for counts,
  figures and short lower-case metadata. Small corners, progress as tally ticks (`TickBar`), a 2 dp
  accent line beside a passage, no rules under titles. No spaced capitals, gradients, glows, red or
  exclamation marks. Where each part lives: `documentation/design.md`.
- Settings and widgets are the same in every app: Theme `Light · Dark` (follows the phone until
  chosen), Accent `Mono · Slate · Sage · Dusk · Tide`, a widget transparency slider (0–100 %), no
  motion switch, the shared
  section order (Appearance, the app's own, Reminders, Privacy, Your data, About).
- Website: `docs/assets/site.css`, `site.js` and `_layouts/default.html` are shared (from toolcrate-family);
  the sites are black and white; `cloth` and `foil` in `docs/_config.yml` no longer colour them.

## Build and test
- Before every commit: `./gradlew assembleDebug testDebugUnitTest lintDebug` must pass (CI runs all three).
- After visual changes, draw and look at the screens:
  `./gradlew testDebugUnitTest -Pscreenshots=true` (review screens in `app/build/review-screenshots/`,
  store screenshots via `StoreScreenshots`).
- Quotations: `tools/verify_quotes.py` checks every passage in `data/Quotes.kt` word for word against
  Rackham's text; run it after touching them. Quotes are whole sentences in inverted commas.
- Never put model names or identifiers in commits, code or docs.

## Website (stagira.toolcrate.cc)
- `docs/` is Jekyll on GitHub Pages: `index.html`, `support.html`, `404.html`, privacy and
  delete-your-data pages, all in `_layouts/default.html`; names, links, colours and the family list
  live in `docs/_config.yml`.
- Keep it true to the app: when something a person would notice changes, update the home page,
  README, store listing and privacy policy in the same change. When you redraw the store
  screenshots, check each slide's alt text and caption still fit.
