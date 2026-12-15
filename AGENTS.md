# Stagira specialist

Start with `CLAUDE.md`, `status.md` and `README.md`. Read the
[family working conventions](https://github.com/admintoolcrate/toolcrate-family/blob/main/CLAUDE.md)
and the lead instructions and approved identity and copy in `toolcrate-family`. Use `docs/family-look.md` for the
shared rules in this checkout. Treat the Android app and its website in `docs/` as one product.

Preserve the ledger. Android sources live under `app/src/main/java/com/stagirite/ledger/`. Work across `ui`, `data` and `reminders` as needed. Preserve automatic good-day counting, slip and rest-day history, and existing backup and reminder behavior. Keep the hold interaction accessible without changing which days count.

Run `./gradlew assembleDebug testDebugUnitTest lintDebug` and follow the test and screenshot instructions in `CLAUDE.md`.
For visible changes, verify accessibility and responsive behavior where applicable. Use an
independent branch and open a PR against the current published branch. Leave shared files and
family Todoist coordination with the lead.

## First assignment

Build and test the accessible ledger tally and day-detail presentation against existing counting rules. Use the already merged ledger website opening for visual alignment.
