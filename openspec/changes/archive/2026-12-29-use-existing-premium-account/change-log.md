# change-log: use-existing-premium-account

Human decisions 2026-11-10: the Premium trial needs card data (the Settings trial opens a Stripe checkout); the PREM
suite uses ONE existing Premium account granted by the site owner (owner consent, sign-in by email + password);
"Already applied" / "Not relevant" only on a manual run. "Да, делай" for the tasks after the spec commit 68e591f.

## 1.1 AGENTS.md
Exception for the Premium account (env-only credentials, never printed; never clicked: Delete account,
Manage/Cancel subscription, plan/payment buttons, Update password, Save preferences, profile/CV); old trial rule
replaced by "Never start a Premium trial"; hook line lists -Dqa.feedActions, testng-premium.xml, testng-all.xml.

## 1.2 guard hook
```
{"hookSpecificOutput":{...,"permissionDecision":"ask","permissionDecisionReason":"Premium suite signs in to the real Premium account and saves / unsaves a job: it needs an explicit human \"да\"."}}
 <- [mvn -q test -Dsuite=testng-premium.xml]
 <- [mvn -q test -Dsuite=testng-public.xml]          (no output = no opinion)
{... "Premium suite signs in ...; -Dqa.feedActions marks a job as applied / not relevant on the Premium account (cannot be undone): ..."}
 <- [mvn test -Dsuite=testng-premium.xml -Dqa.feedActions=true]
```

## 1.3 / 2.3 compile and locator rules
```
mvn -q -B test-compile  -> exit 0
java scripts/CheckLocatorRules.java src/test/java  -> PASS: no forbidden patterns
```

## 2.1 PremiumSignInTest without credentials (no sign-in, nothing sent to the site)
```
env -u QA_PREMIUM_EMAIL -u QA_PREMIUM_PASSWORD mvn -B -Dsuite=testng-premium.xml -Dqa.attachments=false test
Tests run: 15, Failures: 1, Errors: 0, Skipped: 14
java.lang.AssertionError: environment variable QA_PREMIUM_EMAIL is not set (the Premium account's credentials; see AGENTS.md)
```
Disposable-email guard (dummy values, refused before any page is opened):
```
QA_PREMIUM_EMAIL=someone+hirion-qa-123@example.com ...
Tests run: 15, Failures: 1, Errors: 0, Skipped: 14
java.lang.AssertionError: QA_PREMIUM_EMAIL is a disposable +hirion-qa-N address; the Premium suite needs the permanent Premium account
```

## 2.2 suites
testng-premium.xml = PremiumSignInTest, PremiumDashboardTest, PremiumAiTest (15 tests); testng-journey.xml = Free
classes + JourneyCleanup (36); PremiumUpgradeTest deleted.

## 2.4 CI
premium job `if: github.event_name == 'schedule' || (github.event_name == 'workflow_dispatch' && (inputs.suite == 'all' || inputs.suite == 'premium'))`;
run `mvn ... -Dsuite=testng-premium.xml "-Dqa.ai=$QA_AI" "-Dqa.feedActions=$QA_FEED_ACTIONS" -Dqa.attachments=false test`;
inputs `['suite', 'ai', 'feed_actions']` (YAML parsed with python yaml).

## 2.5 docs
intent.md (PREM line, 2026-11-10 facts incl. candidate defect "no-card trial still in signup code", Not doing),
README (114 tests, Premium account row), current-state.md, premium-journey-plan.md marked SUPERSEDED.

## 3.2 gate (partial; repeated after 3.1)
```
pnpm exec openspec validate use-existing-premium-account --strict -> Change 'use-existing-premium-account' is valid
pnpm check -> PASS: no forbidden patterns; public tests="63" errors="0" skipped="0" failures="0";
              spec:check ok — specs: 11 · active changes: 1 · archived: 16
```

## 3.1 live premium run
First CI premium run 2026-11-10 (manual, human; finished 20:47:54 UTC, feed actions ticked):
```
Tests run: 15, Failures: 1, Errors: 0, Skipped: 1, Time elapsed: 451.8 s
PremiumDashboardTest.prem6_alreadyAppliedMovesJobToApplied:223 no "Applied <date>" line in the Applied tab after 3 tries
```
So PREM-15 sign-in, PREM-16 plan, PREM-5 save AND unsave (Saved count back), PREM-9 passed on the live account.
PREM-6: the card left the feed (n - 1 passed); the test still expected exactly ONE "Applied <date>" line, written
for a fresh account -- the permanent account already has applied jobs. Fix: count all lines and lines of today
before / after, reload before every try (D21 cache). Compile + CheckLocatorRules PASS. Re-run pending.
Note: this run marked one job "Already applied" and (if PREM-7 ran) one "Not relevant" on the account; irreversible.

Second CI premium run 2026-11-10 (manual, human; finished 21:21:59 UTC, feed actions ticked):
```
Tests run: 15, Failures: 1, Errors: 0, Skipped: 9, Time elapsed: 220.8 s
PremiumDashboardTest.prem3_jobCardsInsteadOfTeaser:76 Locator expected to be visible ... "Tailor my CV" ... 60000ms
```
PREM-15, PREM-16, PREM-8 (x2), PREM-10 passed; the 9 card tests skipped ("no job card"). The permanent account's feed
was used up by the first run's PREM-6/7 (inferred; no screenshots in CI). PREM-6 fix ea3291e NOT yet exercised.
Human decision: "Skip on empty feed". MODIFIED PREM-3 in the delta spec (new scenario "Empty Premium feed": shows
"No new matches right now" from site code, no teaser, test skipped); test: wait for cards OR that text, teaser
checks, SkipException when no card. Compile + CheckLocatorRules PASS; `openspec validate --strict` valid.

## 4. New layout (2026-12-29)

- 4.1, 4.2, 4.3: `mvn -q -B test-compile` exit 0; `CheckLocatorRules`: `PASS: no forbidden patterns`.
- 4.4: suite `testng-premium.xml` with dummy credentials against a local imitation of the site (structure and names from
  the site code of 2026-12-29; scratch copy, nothing sent to hirion.ch):
  - feed with jobs, `-Dqa.ai=true -Dqa.feedActions=true`: `Tests run: 15, Failures: 0, Errors: 0, Skipped: 0`;
  - empty feed: `Tests run: 15, Failures: 0, Errors: 0, Skipped: 10` (3 AI and 2 feed actions without their flags, 5 without a job).
  This proves the tests agree with the site code as read, not with the live site: that is 3.1.
- Found on the way: PREM-6 built its date pattern with `Pattern.quote`; the browser does not know `\Q...\E`, so the date
  was never found. The fix ea3291e had this error too (never run live). Now without quoting.
- Test for an empty feed no longer waits 60 s per test: "No new matches right now" ends the wait.
- 4.5: README and docs/current-state.md updated.
- 3.2 before the live run (to be repeated after 3.1): `pnpm check` exit 0: `PASS: no forbidden patterns`; `Tests run: 73, Failures: 0, Errors: 0, Skipped: 0` (public suite);
  `spec:check ok — specs: 11 · active changes: 3 · archived: 16`; `Change 'use-existing-premium-account' is valid`.

## 3.1 First live run with the new layout (2026-12-29, started by the human, no AI, no feed actions)

- CI run 52619807126, commit e4074f3, Allure report: 15 tests, 9 passed (PREM-15, 16, 3, 4, 8, 8, 10, 5 save, 9),
  5 skipped (PREM-6, 7, 11, 12, 13), 1 failed: `PREM-5 Unsave a job`, `Saved does not have its count from before PREM-5
  again expected [0] but found [1]`.
- Cause (site code + reproduction, not seen in a trace): the text of the selected job is loaded by a POST too
  (`dashboard-DZ4kaqvX.js`, method POST). The test took that answer for the answer to "unsave" and reloaded at once. On a
  local imitation with such a slow call the old test fails the same way (`saved jobs after a reload expected [2] but
  found [1]`), the new one passes.
- Fix: PREM-5, 6 and 7 wait for the call with their own parameter; no assertion changed. Local imitation: feed with
  jobs, all flags `Tests run: 15, Failures: 0, Errors: 0, Skipped: 0`; empty feed `Failures: 0, Skipped: 10`.
- One job may be left in Saved of the Premium account; the checks are relative, so the next run works with it.
- 3.1 stays open until a green live run.
- `pnpm check` after the fix, exit 0: `PASS: no forbidden patterns`; `Tests run: 73, Failures: 0, Errors: 0, Skipped: 0` (public suite); `spec:check ok`.

## 3.1 Second live run (2026-12-29, started by the human, no AI, no feed actions): green

- CI run 52622629473, commit d507ff4, conclusion `success`; Allure report: 15 tests, 10 passed, 0 failed, 5 skipped
  (PREM-6, 7, 11, 12, 13). `PREM-5 Unsave a job` passed: Saved has its count from before the save again, also after a
  reload.
- 3.2: `Change 'use-existing-premium-account' is valid`; `pnpm check` exit 0 on the same test code (quoted above); the
  public suite of the same commit is green in CI too (run 52622146599).
- Not seen live in the new layout: PREM-6, PREM-7 (feed actions) and PREM-11 to PREM-13 (AI).

## 4.6 docs/intent.md, updated by the human (2026-12-29)

- The block "CONFIRMED live 2026-12-29" holds the new Premium facts, the block "ASSUMED (site code 2026-12-29, not seen
  live)" PREM-6, 7 and PREM-11 to 13; D25 is recorded as a candidate.

## 1.4 Premium credentials (2026-12-29)

- The GitHub secrets work: CI run 52622629473 signed in to the Premium account (10 passed, 5 skipped).
- Human decision 2026-12-29 ("Локально не нужен"): no variables on the human's computer; the Premium suite runs only in CI.
- Not seen live in the new layout when this change was archived: PREM-6, 7 (feed actions) and PREM-11 to 13 (AI dialogs).
