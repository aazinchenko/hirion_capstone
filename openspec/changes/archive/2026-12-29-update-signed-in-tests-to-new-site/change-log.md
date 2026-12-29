# Change log -- update-signed-in-tests-to-new-site

## 2026-12-29: evidence before the change

- Live Free run (human "да", one account): `Tests run: 36, Failures: 1, Errors: 0, Skipped: 21`. The failure is
  `RegistrationTest.reg9_freeSignupLandsOnDashboard:252`, waiting for the heading "Welcome back, Qa".
- Cleanup of that run: `delete 1/3: the site says "Your account has been deleted."`, `sign-in refused: Invalid login
  credentials`, `no longer signs in (Delete clicked 1x)`.
- Trace of REG-9 (`/dashboard`, seen live): heading level 1 "Your job matches"; navigation "Account menu" with 14 links and
  the targets of DASH-1; "Your profile: 3 of 7 done" with seven steps and "Complete my profile"; the cards of DASH-13.
- Site code only (ASSUMED): the plan gate (`gate_free_msg`, `buy: "premium"`), the sections of Preferences, the headings and
  the sidebar of `/settings`, the field "City".

## 2026-12-29: apply, part without an account

- 1.1: `mvn -q test-compile` without errors. `mvn test -Dtest=RegistrationTest` (no `-Dqa.mailbox`) -> `Tests run: 17,
  Failures: 0, Errors: 0, Skipped: 3` (REG-9, REG-4 and AUTH-6 need the account).
- Extra check in a scratch copy: DASH-1, DASH-13 and DASH-15 against the dashboard page restored from the live REG-9
  trace -> `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`. In DASH-15 the result of the click was simulated.
- Not run yet: everything that needs the account (1.2). The facts marked ASSUMED are still ASSUMED.

## 2026-12-29: live Free run (human "да", one account)

- 1.2: `mvn test -Dsuite=testng-free.xml ... -Dqa.attachments=false` -> `Tests run: 37, Failures: 1, Errors: 0,
  Skipped: 0`. Failing: `dash12_workModeSurvivesReload`, `Timeout 10000ms exceeded`, waiting for the combobox
  "Work mode". Cleanup: `delete 1/3: the site says "Your account has been deleted."`, `sign-in refused: Invalid login
  credentials`, `no longer signs in (Delete clicked 1x)`.
- 1.3, cause from the trace: the accessible name is "Work mode: Add work mode". Spec, design and test corrected, no
  assertion changed. Still open: the live confirmation.
- 1.4: green in this run, so no longer ASSUMED: DASH-7, 9, 13, 14, 15, SET-1, 2, 3.
- Seen in the trace: every Preferences picker has an accessible name (candidate defect D13 looks fixed there).
- 3.1: `PASS: no forbidden patterns`; `Change 'update-signed-in-tests-to-new-site' is valid`.
- 3.2: `pnpm check` exit 0: `PASS: no forbidden patterns`; `Tests run: 73, Failures: 0, Errors: 0, Skipped: 0` (public suite);
  `spec:check ok — specs: 11 · active changes: 3 · archived: 16`.
- DASH-12 with the corrected locator against the Preferences page restored from the trace (picker behaviour imitated,
  scratch copy): `Tests run: 2, Failures: 0` (DASH-9, DASH-12).

## 2026-12-29: second live Free run (human "да", one account)

- 1.3: `Tests run: 37, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`; `dash12_workModeSurvivesReload` passed in 5.2 s.
  Cleanup: `delete 1/3: the site says "Your account has been deleted."`, `no longer signs in (Delete clicked 1x)`.

## 2.2 docs/intent.md, updated by the human (2026-12-29)

- The facts about the new signed-in area are in. The task stays open: open question 2 (is it intended that Saved, Applied
  and Archive are closed for Free) has no answer yet and is marked OPEN in docs/intent.md.
- `git log -1 --format=%h -- docs/intent.md` -> `a9ab49f`.
- Human decision 2026-12-29 ("Да, закрывай"): the task is closed and open question 2 stays OPEN in docs/intent.md for the
  site owner. The specs describe the site as it is now; if the owner calls it a defect, a new change corrects DASH-14.
