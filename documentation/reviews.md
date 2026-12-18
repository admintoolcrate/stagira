# Reviews

Design and quality reviews of the app and website, newest first. Each says what was checked,
what was found, and what changed; open questions stay open here until decided.

## 18 December 2026: Galene interaction reference (proposed)

Source review against Galene's home and the shared family interaction hierarchy: frequent
actions should not require a hidden gesture. The ledger now exposes Quick log as a labelled
48 dp text action above active goals, keeping + as the primary add action and its hold shortcut.
No change to the tally identity or shared tokens. Screen review at compact width, light/dark
and 2x font, and store screenshot refresh remain required before merge.

## 17 December 2026: cover off by default, outlines at 3:1

Checked the palette against WCAG: text passes 4.5:1, but the outline grey (`#D0D0D0` by day,
`#363636` at night) gave fields, chips, outlined buttons and the kind choice only about 1.5:1, and
unmarked calendar numerals were drawn in it. The family guide (toolcrate-family#17) now has an
`outline` grey, `#8E8E8E` by day and `#636363` at night, at 3:1 or more against page and card; it
is the Material outline role here, so those edges and the calendar numerals reach it. Cards and
dividers keep the soft greys. `PaletteContrastTest` holds it. The cover on opening is now off by
default, as in every family app, so Stagira opens straight to the goals; anyone who turned it on
keeps it.

## 15 December 2026: ledger tallies

Compared the 360 dp list and goal screenshots in light and dark with the website's
five-stroke groups. The run is a count of whole days, while a tally shows a kept date.
The goal page labels both. The hold replays today's stroke so a good day still needs no input.

At double text size the name wrapped, the urge label was cut short and calendar dates
lost their second digit. The header now makes room by hiding the date at large scales,
the actions stack and calendar numerals fit their cells. The large-text review images
cover both screens. The store list uses three goals so the floating button clears the counts.
TalkBack speech and vibration still need a phone check.

## 15 December 2026: the open design questions, decided

The four questions from 9 December, answered with the suggestions made then:

- **Geist in widgets** (was Garamond): kept. Counts and passages stay drawn as tinted bitmaps so
  the widgets match the app. Recorded as a deliberate departure in design.md; making it the
  family's rule would be a change in toolcrate-family.
- **Emoji goal icons:** kept. They are the person's own marks for their goals, in monochrome,
  not decoration.
- **The year card:** no longer a question. The new look made it white on true black, with no cloth.
- **Settings in cards:** the new family look allows a card that groups several rows, so the
  groups stay. The Appearance section was a card holding one row; it is now a plain row with a
  hairline under it.

No open design questions remain.

## 14 December 2026: the new family look, "precise and quiet"

Checked: every screen in the review and store screenshots (light, dark, the Sage and Slate
accents), the year card and the Appearance page, against the new `docs/family-look.md`.

Changed:

- **Colour:** neutral black and white, and the five accent themes as `Tone` (Mono by default),
  chosen in Settings → Appearance → Accent. Wine and gold are gone, from the cover, the header and
  the year card (now white on true black).
- **Type:** Geist and Geist Mono replace EB Garamond and Inter; counts are in Geist Mono.
- **Header:** `AppHeader` (mark, name, the date in mono, Settings, Sort) replaces the cover band;
  the goal list has the title "Goals" under it.
- **Ticks:** every progress line is now a 25-tick bar; the accent rules under titles and above
  section names are gone; passages keep their accent line.
- **Shapes:** 10 dp buttons (no pills), 14 dp cards with no outline, a 56 dp square + button,
  4 dp chips and calendar days; the navigation bar's pill became an accent bar under the label.

Open questions, from the four design questions in this file: "Garamond in widgets" is now
"Geist in widgets" (drawn as bitmaps, see design.md); emoji icons, the year card and Settings in
cards are still open.

## 14 December 2026: TalkBack on the goal list and calendar

Checked: what TalkBack reads on the goal list, the + button and the calendar, from the code's
semantics (not yet on a phone). Icon buttons were all named; three places read badly.

Fixed:

- **Goal rows** were read piece by piece in layout order ("Mon · Wed · Fri, Read, 5 days to
  1 week, 9, days, 40 percent"). Each row now reads as one sentence, title first: "Read: 9 days
  kept. 5 days to 1 week. Due on Monday, Wednesday, Friday." The progress line is left out, since
  the sentence already says how far there is to go. Nothing on screen changed.
- **The + button** was named "New goal. Hold for quick log" on top of its two action labels, so
  TalkBack said it twice, and had no button role. It is now "New goal", a button, with "Quick
  log" as its long-press action.
- **Today in the calendar** wasn't announced; its day now reads "…, today: kept".

Still to check on a phone: the whole app with TalkBack on, and at the largest font size.

## 9 December 2026: 3.20 against the family look

Checked: the app's code, the review screens, a new full-length drawing of Settings and the
store screenshots, against every section of `docs/family-look.md` (colour, the cover, accent
lines, type, shape and space, plain-not-a-template, Settings, widgets, voice).

Fixed:

- **A third colour.** Material's `tertiary` was a bronze (`#A8834E`) by day, used for milestone
  figures, "tomorrow" in Coming up and the empty page's headline. It is now the accent itself:
  wine by day, gold at night.
- **The floating + button** was the soft tint with a shadow and an outline. It is now the
  accent, flat: the cloth with gold on it by day, gold with the cloth at night.
- **Spaced capitals.** The year card's "STAGIRA · 2026 SO FAR" is now "Stagira, 2026 so far";
  the widgets' header "● STAGIRA" is now "Stagira"; the Aristotle widget's "ARISTOTLE" is now
  "Aristotle".
- **A headline that turned halfway.** The empty goal list's "Day one starts / when you name it."
  turned gold and italic on its second line; it is now one sentence in one colour.
- **Giant quotation marks** in the Aristotle widget (34 sp, in the accent) are gone; the passage
  already sits in plain inverted commas. The unused `LedgerType.mark` style is removed.
- **Gradients.** The year card drew its cloth through a gradient brush (of one colour) and the
  widget-transparency preview stood on a gradient wallpaper; both are flat now.
- **No line under screen titles.** Settings, Appearance, Overview, the weekly review and a goal's
  page now have the accent line under the title (`TitleRule`, 0.75 dp, the accent at 60 %).
- **Settings order.** It was Look & feel, Personalise, Privacy & security, Reminders, Your data,
  Support Stagira, Help & about. It is now the family's: Appearance, Your ledger (Personalise),
  Reminders, Privacy, Your data, About (Stagira, Help & feedback, Free with no ads, The family).
- **The family** was missing from About: it now lists Lyceum, Telos, Kairos and Galene, each with
  its mark and one line, opening its website.
- **Setting rows** now use `titleMedium` for the title and `bodyMedium` muted for the detail.
- **Privacy in the family's words.** The note under Privacy now opens "No ads, no accounts, no
  analytics. Everything stays on your phone…", as `docs/family-look.md` ("Voice") asks.
- **Small colours:** the window's ink in `colors.xml` (`#121214`) is now the family's
  `#111111`; the safe-mode screen's grey trace box uses the card colour.

Open questions:

- **Emoji goal icons.** Monochrome Noto Emoji, chosen by the person for each goal. The family
  look's "no emoji" reads as being about decoration. Keep, or draw a small set of marks instead?
- **Garamond in widgets** via bitmaps, where the family look says Inter only. Kept for now: it
  keeps the widgets looking like the app. Should `docs/family-look.md` allow it, or should the
  widgets go to Inter?
- **The year card** is a rounded card on the cloth; the family look keeps the cloth to
  edge-to-edge bands. It is a picture made to share. Keep, and note the exception in
  `docs/family-look.md`?
- **Settings in cards** rather than rows divided by hairlines.

Checked and fine: the colour tokens; errors in ink, never red; true-black dark mode with the
softened gold; the cover and the cover band; Theme `Light · Dark` following the phone until
chosen; Cover on opening; the transparency slider (0–100 % in steps of 10, with a preview); the
section headings (a short rule over plain words); the accent line beside passages; Inter and
Garamond roles; 24 dp cards; no exclamation marks in the app's text; reminders off by default.
