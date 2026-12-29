## 1. Rules and setup (human-reviewed files)

- [x] 1.1 AGENTS.md: exception for the one owner-granted Premium account (credentials only from `QA_PREMIUM_EMAIL` / `QA_PREMIUM_PASSWORD`, never printed; never clicked on it: Delete account, Manage/Cancel subscription, plan or payment buttons, Update password, Save preferences, profile/CV changes; PREM-6/7 only with `-Dqa.feedActions=true`); the old Premium-trial rule removed. Verify: `grep -n "Premium" AGENTS.md`.
- [x] 1.2 `scripts/guard-live-run.mjs` also asks for commands with `testng-premium.xml` or `-Dqa.feedActions`. Verify: pipe a sample command into the hook and quote the "ask" output.
- [x] 1.3 `support/PremiumAccountTest` (storage state `.auth/premium.json`). Verify: `mvn -q test-compile`.
- [x] 1.4 Human: GitHub secrets `QA_PREMIUM_EMAIL`, `QA_PREMIUM_PASSWORD`; no local variables (human decision 2026-12-29). Verify: human confirms (values never shown).

## 2. Tests

- [x] 2.1 New `PremiumSignInTest`: PREM-15 (email guard, sign-in, session file) and PREM-16 (Premium plan state), group `premium`. Verify: run without the variables and quote the clear failure / skips.
- [x] 2.2 `PremiumUpgradeTest` deleted; `testng-premium.xml` = `PremiumSignInTest`, `PremiumDashboardTest`, `PremiumAiTest` (no `reg9`, no `JourneyCleanup`). Verify: `git show --stat` and the suite file.
- [x] 2.3 `PremiumDashboardTest`, `PremiumAiTest` extend `PremiumAccountTest`, depend on group `premium` only; PREM-3 waits 60 s; PREM-5 save + unsave with before/after counts; PREM-9 relative formula; PREM-6/7 skip without `-Dqa.feedActions=true`. Verify: `mvn -q test-compile` and `java scripts/CheckLocatorRules.java src/test/java`.
- [x] 2.4 CI `tests.yml`: premium job active again (nightly + manual), env from the new secrets, checkbox `feed_actions` -> `-Dqa.feedActions`, no `QA_MAILBOX`, no leftover-user step, Allure masks the premium email. Verify: YAML parses; quote the job condition.
- [x] 2.5 docs: intent.md (Premium account, PREM-1 removed, candidate defect: no-card trial still in signup code), current-state.md, README counts, docs/premium-journey-plan.md marked superseded. Verify: `grep -n "PREM-1\b\|Premium account" docs/intent.md`.

## 4. New layout (2026-12-29)

- [x] 4.1 `PremiumSignInTest`: when the notice "Welcome to your new dashboard!" is shown, click "Check it out" before the session is saved. Verify: `mvn -q test-compile`.
- [x] 4.2 `PremiumDashboardTest`: sidebar links, list "Job matches", PREM-3 to PREM-10 as specified. Verify: `mvn -q test-compile`, `java scripts/CheckLocatorRules.java src/test/java`.
- [x] 4.3 `PremiumAiTest`: template names and the text for a job opened before. Verify: `mvn -q test-compile`.
- [x] 4.4 Run PREM-3 to PREM-8 against a local copy of the page built from the site code (no account, nothing sent to the site). Verify: quote the result line.
- [x] 4.5 README and docs/current-state.md: the Premium suite follows the new layout. Verify: `grep -n "PREM-4" docs/current-state.md`.
- [x] 4.6 Human: docs/intent.md gets the new Premium facts after the live run. Verify: human confirms.

## 3. Gate

- [x] 3.1 After section 4: live premium run in CI, started by the human (no AI, no feed actions); quote the result line and that the Saved count is back after PREM-5 in `change-log.md`.
- [x] 3.2 `pnpm exec openspec validate use-existing-premium-account --strict` and `pnpm check`; quote the summary lines in `change-log.md`.
