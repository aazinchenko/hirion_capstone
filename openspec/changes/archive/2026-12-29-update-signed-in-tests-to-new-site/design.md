## Context

See proposal.md for the motivation. Two sources: the trace of the failed REG-9 (live, 2026-12-29) shows the Free dashboard
and its sidebar; the public site code of the same day (`dashboard-DZ4kaqvX.js`, `AppHeader-BWMc-BBV.js`,
`settings-m0w-lxfJ.js`, `ExternalJobDialog-C_jmhxrI.js`) shows the rest. The live run after the implementation confirmed them (change-log.md).

## Goals / Non-Goals

**Goals:** the Free suite is green against the new signed-in area, and the new Free limits are written down.

**Non-Goals:** no Premium tests, no content of the five new pages, no click on any plan, upgrade or trial link, no change
in `support/**` or `JourneyCleanup`.

## Decisions

1. **Sidebar by landmark.** `page.getByRole(NAVIGATION, "Account menu").getByRole(LINK, name)`, exact. Outside the
   landmark some names repeat: the feed header has a second link "Plan & Billing". The accessible name comes from
   `aria-label`, so the counters ("Saved 0") do not change it.
2. **Heading as the proof of navigation.** Each dashboard section and each settings section has its own heading level 1,
   so a click is checked by the heading, then by the content.
3. **DASH-2 and DASH-3 are removed, not rewritten.** They describe features a Free user no longer has. New numbers keep
   the history readable. The empty lists could come back as Premium tests.
4. **Gate link by target, not by text.** The text depends on trial eligibility, so the test accepts
   "Start free trial" or "Upgrade to Premium" and checks `href`. It appears after a server call: 15 s timeout.
5. **Profile progress as a pattern** `^Your profile: \d+ of 7 done$`: the number depends on what the CV analysis finds.
   "Complete my profile" only opens Preferences, so DASH-15 clicks it.
6. **Work mode picker by name.** Its accessible name is the title plus the current choice: "Work mode: Add work mode"
   while nothing is chosen (seen live), so the workaround by visible text can go.
7. **One live run for everything.** All tests are written first and compiled. `RegistrationTest` without
   `-Dqa.mailbox` checks the guest part for free. Then one live run covers the rest; the trace of each failure is read
   before anything is changed. A second run needs a new "да".

## Risks / Trade-offs

- [An ASSUMED fact is wrong] -> its test fails in the live run; fix the spec and the test from the trace, never weaken it.
- [REG-9 fails again and 21 tests are skipped] -> its heading was seen live in the trace, so this is unlikely.
- [A test clicks a payment link] -> no helper clicks inside the gate or the plan cards; the reviewer checks the diff.
- [The account is not deleted] -> the new `JourneyCleanup` logs the site's answer and keeps the state file.
