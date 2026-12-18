# Design in the app

How `docs/family-look.md` ("precise and quiet") is carried out in Stagira. The family look is the
rule; this page says where each part of it lives in the code, and lists the places where Stagira
knowingly departs from it.

## Colour

- `ui/ToneTokens.kt` holds the neutral tokens: `white()` for day, `black()` for night (page,
  card, raised, high, ink, muted, line, hairline, off), exactly as in the family table.
- `ui/Theme.kt` holds the five accent themes in `Tone`: Mono (the default, the ink itself),
  Slate, Sage, Dusk and Tide, with the family's accent and tint for day and night. `Tone.of()`
  maps a saved name to its theme; any other name an older version saved (Stagira's wine and gold,
  the old accents) gives Mono. The choice is saved as `palette` in `data/Settings.kt` and made in
  Settings → Appearance → Accent.
- `colorsFor()` maps the tokens onto Material roles as the family sets them: primary and
  tertiary are the accent, secondary is the ink, the containers are the tint, and `error` is ink,
  so errors are said in words, never in red. Text on the accent is the page colour.
- `LocalOff` carries the `off` colour for the empty ticks of a tick bar.
- The year card is white on true black whatever the theme (`YearReviewScreen.kt`), so a shared
  image always looks the same.
- The window behind the first frame uses `res/values/colors.xml` (`page`, `ink`, `page_night`).
- Changing theme or accent fades the colours over 150 ms (`animated()` in `Theme.kt`).

## Type

- Fonts in `res/font`: Geist and Geist Mono, both variable, weights picked from their axis.
- Material roles in `LedgerTypography` (`Theme.kt`) follow the family table: display 36/36 600,
  headline 28/32 and 24/28 600, title 16/22 500, body 16/24 and 14/20, label 13/18 500, all with
  tabular figures.
- `LedgerType` holds the sizes used directly: `hero` (Geist Mono 64 sp), `count`
  and `figure` (Geist Mono 30 sp), `name`, `passage` (Geist Light 20/28), `title` (28/32),
  `meta` (Geist Mono 12/16, lower case) and `headerName`.
- `capped()` limits big display type to 1.25x the system font size; body text scales fully.

## Ticks, shapes and space

- `TickBar` in `ui/Components.kt` draws progress as 25 ticks in the accent and `off`;
  `ThinProgress` uses it in Overview. The list and goal page use `ui/LedgerTallies.kt`.
  Complete groups cross the first four with the fifth. In incomplete groups the fifth
  stays upright so a missing day remains visible. `QuoteBlock` keeps
  the 2 dp accent line beside a passage. There are no rules under titles or above section names.
- Shapes: `LedgerShapes` is `Shapes(4, 8, 10, 14, 20)`; buttons have 10 dp corners, `LedgerCard`
  14 dp in the card colour with no outline, chips and calendar days 4 dp.
- The navigation bar has no pill: the chosen item is ink with a 2 dp accent bar under its label.
- The + button is a 56 dp square with 14 dp corners, in the accent, flat.
- `Space` in `Theme.kt`: 4, 8, 12, 16, 24 and 32 dp; the goal list has 20 dp margins. Content is
  capped at 640 dp wide (`readableWidth()`) on tablets and in landscape.

## The header and the cover

`ui/Cover.kt` (the same in every family app apart from its package and `StagiraIdentity`):
`AppHeader` is the header row at the top of the goal list (the tally mark at 18 dp, the name, the
date in mono, Settings and Sort), and `CoverGate` shows the opening cover, true black with the mark
and name in white, when "Cover on opening" is on.

## Widgets

`widget/LedgerWidget.kt`: `palette()` (page colour at the chosen opacity, ink, muted, the `off`
track, the chosen accent) and `widgetRoot()`. The first line is the app's name, "Stagira", in plain
words. Counts are drawn in Geist Mono and the Aristotle passage in Geist Light, to bitmaps (see
below).

## Known departures

Decided on 15 December 2026 (see [reviews.md](reviews.md)); each is a choice, not an oversight.

- **Geist in widgets.** The family look says widgets use the system sans, because Glance can't
  load fonts. Stagira draws its counts and passages in Geist Mono and Geist as tinted bitmaps
  instead, so the widget matches the app. Text size follows the widget, not the system font size.
  Kept. To make it the family's rule rather than Stagira's exception, it would be changed in
  toolcrate-family's `family-look.md`, not here.
- **Emoji goal icons.** Goals carry an emoji icon, drawn in monochrome Noto Emoji so it stays
  black and white. The family look's "no emoji" is about decoration; these are the person's own
  marks for their goals, chosen by them. The ledger leaves them out of the list and goal heading.

Settled by the new look and no longer departures: the year card (now white on true black, with
no cloth) and Settings in cards (the family look allows a card that groups several rows; the one
single-row card, Appearance, is now a plain row).

### Compact and large-text headers

The goals header retains the date rather than hiding it at large font sizes. Measure the name and date, reserve space for Settings and Sort, and place the date on its own line when required. This applies the family interaction manual's rule that important state should remain available at large text sizes.
