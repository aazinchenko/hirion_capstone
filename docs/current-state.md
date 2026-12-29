# Current state -- Capstone Hirion.ch (handoff 2026-11-10, pause of ~2 weeks)

## Update 2026-12-29 -- read this first
- No change is active: all three changes of the redesign are archived. Of the handoff steps below, step 2 is still open: one
  manual CI premium run with "feed_actions" (PREM-6, 7), only on a human decision; so are the defects of step 4.
- hirion.ch has a new home page, /about and /for-employers. Change `update-public-tests-to-new-site` (archived
  2026-12-29): new headings and metadata (PUB-1, I18N-1/2/3/5, QA-4, FOOT-1), new PUB-6, PUB-7, ABOUT-1, EMP-1..3.
  Suites after both changes: public 73, Free 37, Premium 15, all 125.
- The signed-in area is new too: change `update-signed-in-tests-to-new-site` (archived 2026-12-29). Sidebar "Account menu" instead of
  tabs, heading "Your job matches", no job teaser; Saved, Applied, Archive and Analytics are closed for Free. Second live
  run: 37 of 37 green.
- Account deletion is unreliable: 21 CI runs since 2026-11-12 could not confirm it (JourneyCleanup waits 15 s for
  "/"). Signup step 1 on 2026-12-29: 13 of the 21 accounts still exist (first one from the run of 2026-12-08), 8 are
  free. Cause unknown. JourneyCleanup (human-owned) was replaced on 2026-12-29: it logs the site's answer, waits
  45 s, retries and proves the deletion by a refused sign-in; three live runs deleted their account with one click. The
  human disabled the CI workflow and enabled it again on 2026-12-29 for the premium runs; whether the nightly run stays on is
  their decision.
- Premium suite: PREM-4, PREM-5, PREM-8, PREM-10 were red since the new layout. Change `use-existing-premium-account`
  (archived 2026-12-29), section 4: tests follow the list "Job matches" and the sidebar; green live in
  CI run 52622629473 (10 passed, 5 skipped). Not seen live in the new layout: PREM-6, 7 (feed actions), PREM-11..13 (AI). The Premium
  suite runs only in CI: no credentials on the human's computer (human decision 2026-12-29).
- D13 looks fixed on the dashboard: the Preferences pickers have accessible names (seen live 2026-12-29).
- For the site owner: is it intended that a Free user can no longer save jobs or track applications?
  Not answered yet; human decision 2026-12-29: the change is archived, the question stays OPEN in `docs/intent.md`.
- Candidates for a human decision: D23 (the title of "/" stays English in FR, DE and IT), D24 (sitemap.xml lacks
  /about and /for-employers). No tests for them yet.

## Handoff 2026-11-10
All work is committed and pushed (origin/master = e38c661). One change is ACTIVE: `use-existing-premium-account`.

What happened on 2026-11-10 (commits in order):
- `37e2cc9` DASH-3: Applied / Archive empty states wait 15 s (they load their own list behind skeleton cards; CI
  free run failed after 5 s; site text unchanged).
- `7a1c2fd` Premium CI paused: "Start 7-day free trial" in Settings > Plan & Billing now opens the Stripe checkout
  (CI premium 18:55 UTC, prem1 guard pressed Escape, nothing typed). Human decision: the Premium trial needs card
  data by design; a no-card trial anywhere would be a defect (candidate: the signup code still holds one, ASSUMED).
- `68e591f` spec + `f900107` tests/CI/docs: the PREM suite uses ONE owner-granted Premium account (owner consent,
  email + password from env QA_PREMIUM_EMAIL / QA_PREMIUM_PASSWORD = GitHub secrets, never printed). PREM-1/2/14
  removed, PREM-15 sign-in (untraced context, refuses +hirion-qa-N emails), PREM-16 plan state; PREM-5 save + unsave
  (by job title, counts before/after); PREM-9 relative save rate; PREM-6/7 only with -Dqa.feedActions=true (CI
  checkbox "feed_actions", never nightly). PremiumUpgradeTest removed; testng-premium.xml = SignIn + Dashboard + AI
  (15 tests, no account created or deleted); testng-journey.xml = Free only (36). AGENTS.md exception + hook asks
  for testng-premium/all.xml and -Dqa.feedActions. Premium CI job active again (nightly + manual).
- First CI premium run 20:47 UTC: sign-in, plan, save, UNSAVE (confirmed live), save rate PASS; PREM-6 failed on
  "exactly one Applied line" (the account already had applied jobs) -> `ea3291e` relative counts (all / today).
- `f9e6771` candidate defect D22: GET /contact sometimes answers 502 in CI public (10-28, 10-30, 2x 11-10); not
  reproduced locally; no retry in tests, re-run the failed job.
- Second CI premium run 21:21 UTC: the Premium feed was EMPTY (used up by PREM-6/7 of the first run); PREM-3 failed,
  9 card tests skipped -> `e38c661` (human decision) PREM-3 skips on "No new matches right now" (text from site
  code, not yet seen live), still fails on teaser or neither; delta spec scenario "Empty Premium feed".

Next steps when we continue:
1. Look at the nightly CI runs of the last weeks (Allure https://aazinchenko.github.io/hirion_capstone/): premium
   should be green with skips when the feed is empty; public may hit D22 (re-run).
2. When the Premium feed has jobs again: ONE manual CI run, suite `premium`, box "feed_actions" ticked (removes 2
   jobs for good) -> verifies the PREM-6 fix `ea3291e`. Also confirm the "No new matches right now" text once.
3. Then: tick task 3.1 with the quoted run in change-log.md, `pnpm check` (3.2), archive
   `use-existing-premium-account` (`pnpm exec openspec archive use-existing-premium-account -y`), verify the main
   spec (expected 71 requirements / 111 scenarios), rewrite the premium-trial Purpose, update README counts, push.
4. Open defects: D13, D17, D18, D21, D22 + unnumbered candidate (no-card trial in signup code). Optional: bug
   card for D22 for the site owner.


Read this first in a new session. Plan: `../конспекты/hirion-capstone-plan-v3-java-openspec.pdf` (30 steps).
Reports: `../capstone-summary-2026-09-25.pdf`, `-09-28.pdf`, `-09-29.pdf`; cheat sheet
`../capstone-cheatsheet-agentic-engineering.pdf`.

## Where we are
- Steps 1-26 DONE (2026-09-30 ~18:40). Change 4 `update-signup-steps` archived: MODIFIED REG-7 (?plan=free /
  ?plan=trial preselection, Back keeps the wizard data; 5 scenarios). Commits: 25cec2f (intent facts from a
  guest probe), bc91ab0 (propose), 895161a (tests, journey 40/40 live), archive commit after it.
- 2026-10-05: full live run `testng-all.xml` GREEN 98/98 in 4:12 min (public 58 + journey 40), test account
  deleted by JourneyCleanup. Then the human decided D3 is NOT a defect: change 5 `remove-qa2-mobile-nav`
  (REMOVED QA-2, KNOWN BUG D3 test deleted). Commits: b575491 (propose), 68e0283 (test; `pnpm check` green,
  public 57/57), 68c9fce (archive, run by the human; verified: only QA-2 removed).
- 2026-10-06: GitHub Actions CI added (`a01b420`, `.github/workflows/tests.yml`): public suite on push/PR,
  journey on manual run and nightly (cron 02:15 UTC), mailbox from the secret `QA_MAILBOX`, no artifacts for the
  journey job. CI run 37496066639 found that the site fixed D2, D4, D5, D6, D10, D14 (their KNOWN BUG tests
  failed with "should have thrown"): change 6 `close-fixed-defects-d2-d4-d5` and change 7
  `close-fixed-defects-d6-d10-d14` archived, the tests are regular checks now; only D1 is still KNOWN BUG.
  CI run 37501768600 all green: public 57, journey 40, test account deleted.
- 2026-10-15: change 8 `stabilize-dashboard-feed` archived (DASH-10/11 before DASH-4, settled feed, DASH-6 skip
  on a 2-job feed).
- 2026-10-19/20: the site changed its plans (CI public 51/57). Change 9 `update-plans-and-pricing`: `#pricing`
  Monthly / Yearly with Free / Basic / Premium, new FAQ answer, signup step 4 with three cards (`aria-pressed`,
  D12 fixed) and the submit button "Join for free"; new KNOWN BUG D16 (`?plan=basic` selects Premium).
  The Free Job Feed is now a locked teaser ("We found N jobs for you", "Unlock with Basic"): DASH-2 checks it,
  DASH-4/5/6/10/11 removed (they need the paid plan Basic).
- 2026-10-20: change 10 `fix-teaser-row-count`: the teaser shows min(N, 3) rows (CI run N = 10 -> 3 rows); journey
  36/36 live after the fix.
- 2026-10-21: change 11 `rename-analytics-gate-premium`: the Analytics gate says "Unlock Hirion Premium" /
  "Upgrade to Premium" (CI journey 35/36 before); journey 36/36 live after the fix; archived by the agent at the
  human's request ("сделай весь цикл сам").
- 2026-10-23: full site scan (human's request). Nightly CI 92/93: DASH-2 "Unlock with Basic" now points to
  `/settings?section=plan&buy=basic` (starts the Basic checkout). Change 12 `sync-specs-with-site-scan`:
  MODIFIED DASH-2, AUTH-1 (+ /onboarding, /employer/, /admin); ADDED AUTH-7 (Google / Apple buttons), AUTH-8
  (reset-password without a link); new capability `email-link-pages` LINK-1..3 (survey, unsubscribe, checkout
  return). Candidates D17-D19 in intent.md. Public 65/65 green; live journey 36/36 (2026-10-23 20:09, account deleted); archived by the agent at
  the human's request via `pnpm exec openspec archive` (verified: only AUTH-1 and DASH-2 changed, AUTH-7/8 and
  LINK-1..3 added verbatim).
- 2026-10-24: change 13 `remove-foot3-imprint-d1` (human: "убери FOOT-3 и KNOWN BUG тест D1, как с D3, весь цикл
  сам, потом push"): REMOVED FOOT-3, two KNOWN BUG D1 tests deleted; only KNOWN BUG test left: D16. Archived by the
  agent via `pnpm exec openspec archive` (verified: only FOOT-3 removed); public 63/63.
- 2026-10-24: third scenario Premium Trial (human decisions: variant A, owner consent, AI only with -Dqa.ai, nightly
  CI without AI). Rules `be76f20`, live probe `0983bcd` (account deleted), change 14 `add-premium-trial-journey`
  : spec premium-trial PREM-1..14 (D20 closed after the first live run); PremiumUpgradeTest, PremiumDashboardTest, PremiumAiTest
  after the Free tests; SET-5 priority 300. Journey without mailbox 50 tests (14 pass, 36 skip, nothing created).
  Live journey 47/50 green (3 AI skipped) 2026-10-24 13:19, account deleted; archived by the agent at the human's
  request (verified: new spec = delta). First -Dqa.ai run 2026-10-24 13:28: 48/50, account deleted;
  PREM-13 PASS, PREM-11 (no "Worth addressing") and PREM-12 (no "Tailored CV") FAIL on texts. Change 15
  `fix-premium-ai-dialogs` (MODIFIED PREM-11, PREM-12 to the live texts): 2nd -Dqa.ai run 49/50 (counter pattern),
  3rd -Dqa.ai run 13:59 50/50 green, accounts deleted; archived by the agent (verified: only PREM-11/12 changed).
- 2026-10-25: CI found two site changes: D16 fixed (`?plan=basic` keeps Basic) and a new LINK-1 survey text.
  Change 17 `close-d16-update-survey-text` (MODIFIED LINK-1, REG-7, PUB-5): guest tests only. No KNOWN BUG test left.
  Archived by the agent at the human's request (verified: only LINK-1, PUB-5, REG-7 changed); public 63/63.
- `pnpm spec:check` (2026-12-29): specs 13 · active changes 0 · archived 19; `openspec validate --specs --strict` 13/13.
  Specs: 78 requirements, 122 scenarios.
- Suites (TestNG counts): public 63 (change 13 removed the two FOOT-3 tests; 65 after change 12, 57 before);
  journey 50 (Registration 17, Dashboard 6, Settings 13, PremiumUpgrade 2, PremiumDashboard 9, PremiumAi 3 -- skipped
  without -Dqa.ai) + JourneyCleanup; full suite 113.
- 2026-11-10: CI premium run: "Start 7-day free trial" in Settings now opens the Stripe checkout (prem1 guard,
  nothing typed, account deleted). Premium CI paused (7a1c2fd). Human decisions: the trial needs card data; the PREM
  suite uses ONE owner-granted Premium account (email + password from env, owner consent); PREM-6/7 only manually.
  Change `use-existing-premium-account`: spec 68e591f; tests: PremiumUpgradeTest removed, new PremiumSignInTest
  (PREM-15/16), PremiumDashboardTest save + unsave + relative save rate, PREM-6/7 behind -Dqa.feedActions;
  testng-premium.xml without registration/cleanup, testng-journey.xml = Free only; CI premium job active again
  (secrets QA_PREMIUM_EMAIL / QA_PREMIUM_PASSWORD, checkbox feed_actions). Suites: public 63, free/journey 36,
  premium 15, all 114. Open: secrets by the human, first live premium run on "да", archive.
- Draft, not started: Pro-user journey plan `docs/pro-journey-plan-draft.md` (needs human decisions, section 7).
- Known flaky: `BaseTest.closeContext` once threw "Target page, context or browser has been closed" in
  `pnpm check` (public cont3/cont4 skipped); rerun green. Human-owned file, not fixed.
- Open: question 11 (D9 depends on profile data, ASSUMED); unknown `?plan` value -> Premium Trial (confirmed,
  not in a spec); D11 has no test (REG-1 not extended, human decision variant A).

## Next actions
1. Step 27 DONE (docs/autonomy-log.md). 2. Step 28 DONE (docs/decisions.md, budget actuals in docs/intent.md).
3. Step 29: video <= 2 min. 4. Step 30: Pull Request. Show a plan first, act on "старт".

## Rules of the workflow (agreed with the human)
- Show a plan first, act on "старт"; spec commit before test commit; every [x] in tasks.md needs evidence in
  change-log.md.
- Live journey runs create a real account on hirion.ch (owner consented): run only after an explicit "да".
  One account per run; `JourneyCleanup` deletes it (guard `\+hirion-qa-\d+@`, @BeforeSuite leftover cleanup,
  `submitted` flag). Never type a password into a form myself; never a valid foreign email.
- Tests are written by the agent via `/opsx:apply` in the human's session; I review against the site code
  (read-only JS bundles) and fix human-owned files (`support/**`, `JourneyCleanup`, resources).
- heal-loop for journey tests creates an account per iteration -- prefer targeted human fixes when the cause is
  known; heal RegistrationTest only without `-Dqa.mailbox`.

## Key facts / decisions (details in docs/intent.md and proposal.md of change 3)
- Test user is always Free; facts in intent.md about the dashboard/settings were recorded on a trial (Pro)
  account: Analytics is Pro-only (Free sees "Unlock Hirion Premium" since 2026-10-21, before "Unlock Hirion Pro"), AI buttons on job cards are Pro-only, the score
  badge is "87"+"match" (capitals by CSS).
- Defects, human decision 2026-10-24: D1, D2, D4, D5, D6, D8, D9, D10, D11, D12, D14, D19 are CLOSED (fixed or not
  relevant; D1 and D19 still visible live 2026-10-24, FOOT-3 and the D1 KNOWN BUG tests removed in change 13 `remove-foot3-imprint-d1`). Open: D13,
  D17, D18, D21 (candidate 2026-10-30, Applied tab cache), D22 (candidate 2026-11-10, /contact sometimes 502 in CI) (D16 FIXED 2026-10-25). D20 closed 2026-10-24 (badge only while loading). History: D1 and D16 KNOWN BUG tests; D2, D4, D5, D6, D10, D14 FIXED by the site (seen live 2026-10-06, changes
  `close-fixed-defects-d2-d4-d5` and `close-fixed-defects-d6-d10-d14`: regular tests now); D3 closed 2026-10-05 (mobile header without "Sign in" is the
  intended design, QA-2 removed); D7 closed (Phone free text by design); D8 not observable for Free since 2026-10-20 (DASH-10 removed), D9 regular check (data-dependent);
  D11 confirmed live (qa@ passes step 1); D12 FIXED (seen live 2026-10-19); D13 candidate (a11y); D14 FIXED (see above;
  the aria-hidden "*" in the label still breaks getByLabel exact -> use role TEXTBOX).
- DASH-8 (Save rate) and photo upload are out of change 3; plan AUTH-03 lives in change 3 as AUTH-6.
- A new user's CV is analysed in the background (AI fills Headline / Short bio) and the Profile form reloads when
  it finishes.
- Lesson logged: read the swallowed underlying error before fixing (a wrong diagnosis of the Profile precondition).
