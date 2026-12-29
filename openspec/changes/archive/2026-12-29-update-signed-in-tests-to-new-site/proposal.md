## Why

hirion.ch rebuilt its signed-in area. The live Free run of 2026-12-29 gives `Tests run: 36, Failures: 1, Skipped: 21`:
REG-9 waits for the old heading "Welcome back, Qa", and every test of the dashboard and settings depends on it. The nightly
CI job "Free user" has been red for the same reason. Several Free features also changed for real: the locked job teaser
is gone, and Saved, Applied and Archive are now closed for the Free plan.

## What Changes

- MODIFIED `REG-9`: the dashboard heading is "Your job matches".
- RENAMED and MODIFIED `DASH-1`, `SET-1`: a sidebar with links replaces the tab and section buttons.
- REMOVED `DASH-2` (locked teaser) and `DASH-3` (empty lists): a Free user cannot see either any more.
- ADDED `DASH-13` (Talent Pool and market scan cards), `DASH-14` (Saved, Applied and Archive are locked for Free) and
  `DASH-15` (profile progress).
- MODIFIED `DASH-7`: new gate text on Analytics, the same gate as in DASH-14.
- MODIFIED `DASH-9` (three new sections), `DASH-12`, `SET-3` (opened from the sidebar), `SET-2` (new field "City").

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `dashboard`: DASH-1, 7, 9, 12 modified; DASH-2, 3 removed; DASH-13, 14, 15 added.
- `signup`: REG-9 modified.
- `account-settings`: SET-1, 2, 3 modified.

## Impact

- Tests: `RegistrationTest` (one line), `DashboardTest`, `SettingsTest` in `src/test/java/ch/hirion/journey/`. Free suite
  36 -> 37 tests, all suites 124 -> 125.
- Verification needs one live Free run. It creates one real account, so it starts only after an explicit human "да".
- `support/**` and `JourneyCleanup` stay unchanged.
- Human-owned: `docs/intent.md` needs the new facts about the signed-in area.
- Out of scope, separate change: PREM-4, 5, 8 and 10 (they belong to the active change `use-existing-premium-account`) and
  the content of the new pages Introductions, Messages, My CVs, Cover Letters and Refer & Earn.

## Open Questions

1. Answered by the live run of 2026-12-29: the plan gate on Saved, Applied, Archive and Analytics, the sections of
   Preferences, the sidebar on `/settings` and the field "City" are as specified.
2. For the site owner: is it intended that a Free user can no longer save jobs or track applications? Not answered yet;
   human decision 2026-12-29: archive this change and keep the question OPEN in `docs/intent.md`.
3. The gate link says "Start free trial" or "Upgrade to Premium", depending on the account. Its target carries
   `buy=premium`, which probably opens the checkout at once. The tests read it and never click it.
