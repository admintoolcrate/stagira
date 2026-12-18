# Stagira: status

The state of the app, the Play launch and what comes next, kept up to date at the end of each
working chat so a new chat can pick up from here. Read `CLAUDE.md` and `docs/family-look.md`
first, and `documentation/` for how the app and website are built; update this file before you
finish.

Last updated: 18 December 2026.

## Recovery warning fix (pending verification)

- Initialize the damage-recovery flag before loading the ledger so a recovered or unreadable save is reported instead of silently resetting the warning. Added regression coverage for recovery without a previous copy and healthy startup.

## The app

- Private habit ledger for Android: count the days you keep. Free, no ads, no accounts, no
  analytics. Store name `Stagira – Habit Tracker`, category Productivity.
- Play package (applicationId) **`cc.toolcrate.stagira`**. The Kotlin code still lives under
  `com.stagirite.ledger`; that's only the namespace and stays as it is.
- Repo `admintoolcrate/Stagira`, branch `main` (the old name The-Stagirite-s-Ledger redirects).
- Website https://stagira.toolcrate.cc, from `docs/` (Jekyll on GitHub Pages).
- Play developer account "ToolCrate" (Google account apps.toolcrate@gmail.com;
  admin.toolcrate@gmail.com is an Admin). Public contact address: admin.toolcrate@gmail.com.

## Latest version

- **3.22, version code 1107** (build run 107, 15 Dec): on Internal testing. The new family look
  (PR 34), the hardening since 3.21 (PRs 27 to 31) and the settled design questions. Promote it
  to Closed testing. Upload the new-look store screenshots and paste the store listing changes
  (see Store listing).
- 3.21, version code 1090: the review against the old family look (wine and gold), now replaced.
- The design language is shared by Stagira, Lyceum, Telos, Kairos and Galene. Its shared files
  come from `admintoolcrate/toolcrate-family` (see CLAUDE.md).

## The new look (in 3.22)

The family's "precise and quiet" look, 14 December: black and white with an Accent choice
(Mono · Slate · Sage · Dusk · Tide) in Settings → Appearance, Geist and Geist Mono instead of
EB Garamond and Inter, a header row instead of the wine cover band, progress as tally ticks, small
corners, a black opening cover and year card, the store screenshots (dark first), Play icon and
feature graphic redrawn. The store listing text changed too (see Store listing).
`documentation/design.md` says where each part lives.

## Alongside Lyceum and Galene (16 December)

The app's tokens, type, header, cover and Settings already match Lyceum and Galene. The website
was brought in line: shared files synced from toolcrate-family (c981867), and the plainer home
page the owner asked for on Lyceum and Galene (no "Strike a day" demo, no passage section, each
thing said once). Left: redraw the store screenshots as bare screens like theirs (no caption, no
drawn phone), which needs a session in the "toolcrate Android" environment, then point the
site's phone and the Play listing at them. See `documentation/reviews.md`.

## Native ledger on main (#42)

- Based on the website opening in #40. The list, goal page and calendar day detail now show
  dated tallies alongside the existing run counts. Replaying today’s mark is optional.
- Debug build and lint passed with no errors. All 109 unit and Compose tests passed, including
  the count comparisons. Reviewed the list and goal at normal and double text size.
- Follow-up on `feature/ledger-replay-verification` fixes a hold gesture that could keep
  using the old Vibration setting. The regression test records a slip, note and reminder,
  reloads the goal, checks the displayed counts and exercises touch and accessibility replay.
  It checks the saved goal and reminder time again after replay. All 110 tests passed,
  as did the debug build and lint (zero errors).
- Before release, try the hold and TalkBack action on a phone with large text, check the
  vibration preference and confirm reminders still arrive on scheduled days.

## Sibling-intent hardening (pending verification)

- The goal and urge pickers apply the lock delay on returning to the foreground and the same
  screenshot/recents protection as the main ledger. The urge picker excludes Virtues, archived,
  deleted and not-yet-started goals; legacy untyped goals remain eligible. The tap rechecks the
  date and live goal before reporting success, and a successful urge updates automatic backup.
  The requested date is retained on rotation, shown explicitly and refused if it expires.
- Regression tests cover goal filtering, stale dates and deleted/archived goals, successful
  increments, storage round trips, lock on return and secure-window flags. Full Android CI and on-device lock/backup checks remain.

## Since 3.22 (on main, not released yet)

- The cover on opening is off by default, so Stagira opens straight to the goals; anyone who
  turned it on keeps it. A new outline grey (`#8E8E8E` by day, `#636363` at night) is the Material
  outline role, so buttons, fields, chips, the kind choice and unmarked calendar days reach 3:1
  contrast (`PaletteContrastTest`). Follows the family guide (toolcrate-family#17).
- Widgets, reminders and widget setup no longer crash in the background if the app failed to
  start; widgets say "Needs opening" (PR 37).
- Tests for the ledger on the phone: restarts, a damaged save, deletes, five years of history.
  CI caches Robolectric's runtime after its download failed once (PR 38).
- Sync and import merge entry by entry (ledger format 3, with `stamps`): a slip on one phone and
  an urge or rename on another both survive. Older versions still read the format and merge as
  before. Left as is: two urges for the same day on two phones count as one, and a phone with a
  wrong clock can win an entry.

## Since 3.21 (in 3.22)

Hardening for the production release, 14 December (PRs 27 to 31). No visual design changes: the
family look is being reworked in toolcrate-family, so colours, fonts and layout wait for that.

- The quote checker enforces whole sentences (PR 27).
- Counts: a slip on what is now a rest day (after a schedule change) no longer comes off days
  kept, so no figure goes below zero. Import says "Nothing new in that file" when the merge
  changed nothing (PR 28).
- Reminders are one alarm at a time, set for the wall-clock hour in the phone's time zone, so they
  no longer drift an hour at the clock changes; widgets redraw on a clock or time-zone change
  (PR 29).
- TalkBack reads each goal row as one sentence; the + button and today in the calendar read
  cleanly (PR 30).
- CI runs Android lint and fails on errors; two lint errors fixed; unused widget drawables gone;
  README and RELEASE.md corrected (PR 31).
- These were merged with `[skip ci]`; 3.22 carries them.

Only a phone can confirm (Stagira hasn't been tested on one yet):

- reminders arriving day after day, including across a clock change, with battery saver on;
- the whole app with TalkBack on, and at the largest font size;
- the automatic backup file on Google Drive's file picker (some providers handle overwrite
  differently);
- moving to a new phone with Android's phone-to-phone transfer: `allowBackup="false"` stops cloud
  backup, but Android 12+ still copies app data between phones. The ledger should come across;
  sync then asks for the passphrase again, since its key is tied to the old phone's keystore.

Stale branches to tidy (nothing deleted): `claude/whole-sentence-quotes`,
`claude/rest-day-counts-and-imports`, `claude/reminders-keep-clock-time`,
`claude/talkback-today-and-new-goal`, `claude/repo-health`, `claude/admiring-tesla-cjy5sl`,
`claude/awesome-keller-2ax1go`, `claude/intelligent-bohr-hgyu1x`,
`claude/kairos-android-architecture-ap2l0b`, `claude/optimistic-maxwell-a9x53u` (all merged);
`ccr-5bfd2ecb-e792rb`, `ccr-b8a48d60-dtjtr9`, `claude/exciting-euler-mjnfev`,
`claude/lyceum-android-journal-rwvg9x`, `claude/zen-goodall-2wl491` (unmerged, old: family-look
drafts and history merges since superseded by toolcrate-family; check before deleting).

## 3.21 (on Internal testing)

- Review of 3.20 against the family look (`documentation/reviews.md`): one accent colour (the
  bronze third colour is gone), the + button flat in the accent, no spaced capitals on the year
  card or widgets, no turning headline on the empty list, no giant quotation marks or gradients,
  an accent line under screen titles, Settings in the family's order with The family under
  About, the family's row type and privacy wording.
- Store screenshots redrawn on 9 Dec for 3.21 (the + button and title lines). **Upload all 7 to
  Play**, replacing the old ones. The website's first slide caption no longer promises a passage.
- The four design questions were decided on 15 Dec (`documentation/reviews.md`): Geist bitmaps
  in widgets and emoji goal icons kept as deliberate departures; the year card and Settings cards
  settled by the new look (Appearance's lone card became a plain row).
- `documentation/` started: app, screens, design, website, building, reviews. Keep it current.
- Next ideas: check the screens on a tablet and at the largest font size; answer the open
  questions (done 15 Dec); a widget review screenshot (widgets aren't drawn by the screenshot tests yet).

## Building and releasing

- Commit with `[skip ci]` while working, then run **build.yml** by hand with `release = true`
  at the end of a batch. It runs the tests, the quote check, the release check, and uploads
  the signed bundle to Play **Internal testing**. versionCode = 1000 + run number; bump
  `versionName` in `app/build.gradle.kts` for each release.
- From a chat: `gh api -X POST repos/admintoolcrate/Stagira/actions/workflows/build.yml/dispatches -f ref=main -F 'inputs[release]=true'`.
- Then in Play Console: Internal testing → check it → **Promote release → Closed testing**
  (later Production).
- Never commit the upload keystore or `keystore.properties`.
- The Play upload key's SHA-1 is registered for Google sign-in (Drive sync) in the Google Cloud
  project's OAuth client.

## Store listing

- Text: `docs/play-store/store-listing.md`. Play Console keeps its own copy: after
  changing the file, paste the change into Grow users → Store presence → Main store listing.
  - Still to paste: remove "all nine palettes," from the "Every feature is free" line;
    "Quiet colours, light and dark" becomes "Black and white, light and dark"; and the Light or
    dark line becomes "black on white, or true black, with a quiet accent if you want one" (once
    the new look is merged).
- Screenshots: run **screenshots.yml** (from `StoreScreenshots.kt`). It commits the 7 PNGs to
  `docs/play-store/screenshots/`. The current set (9 Dec) is in the family look, with the
  phone's top no longer clipped under two-line captions. **Upload them to Play, replacing all 7.**
  1. Count the days you keep.
  2. Every day you hold to it adds to the count.
  3. How it's all going, at a glance.
  4. A weekly review, without the guilt.
  5. Your year, in one card.
  6. A quiet accent, if you want one. (dark, Sage)
  7. Black and white, by day and at night. (light and dark side by side)
  With the new look, 1 and 2 are dark too (dark first).
- Play icon and feature graphic: `tools/family_graphics.py` (see `docs/family-look.md`).
- Data safety: only "Other user-generated content" (not health info). Tags: Self-help,
  Productivity, Lifestyle, Notebook.

## Launch steps

No dates: quality comes before timing. Production launches when the app is ready and the owner
decides to deploy; until then, work goes into making it better. The steps, in order:

- [x] Testers found; closed test set up and approved; testers opted in.
- [ ] Closed test: 12+ testers opted in for 14 days in a row (check the count in Play Console).
- [ ] Dashboard → Apply for production access, when the owner chooses. Answers need: who
      tested, what feedback came in, what changed, why it's ready. **Draft answers are in
      `docs/play-store/production-access.md`**: fill in the [bracketed] parts and keep the
      "what changed" answer in step with the latest version. Google's review can take about a week.
- [ ] When approved and the owner says so: Production → Create release → latest version →
      rollout. Then add a "Get it on Google Play" button to the website.
- [ ] After launch: thank the testers and ask for a Play review.
- [ ] Ask Play support to close the old developer account (ID 5402489378001804312; the $25
      registration transaction ID is needed). Its app, `com.stagirite.ledger`, was already
      deleted. The earlier plan noted it had to be closed before February 2027.

## Things to keep in mind

- Quotes: 71 passages from the Nicomachean Ethics (Rackham) in `data/Quotes.kt`; run
  `tools/verify_quotes.py` after any change to them. They are whole sentences in inverted commas,
  and the checker enforces that.
- Safe mode: `CrashLog` catches a startup crash and shows `CrashScreen` with the trace instead
  of closing (after the 3.16 startup crash from Tone's load order; see `ui/ToneTokens.kt`).
  Release builds keep line numbers (`-dontobfuscate`) so traces are readable.
- Don't put personal email addresses in code, and no model names in commits or docs.

## Ideas for later

- Play badge and link on the website once live.
- Ask testers' feedback for small fixes after launch.

### 18 Dec — Responsive header follow-up

Use the newly merged responsive header in the goals screen rather than dropping the date above 130% text scale. Compact 320 dp / 200% test now checks the date, Settings and Sort. Preserve the existing shared header implementation; revalidate on current base.
