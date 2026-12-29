## 1. Scenario tests

- [x] 1.1 Write one TestNG test per new or changed scenario: `SmokeTest` (PUB-1 x2, PUB-6 x3, PUB-7), `AboutPageTest` (ABOUT-1), `EmployersPageTest` (EMP-1, EMP-2 x2, EMP-3). Verify: `mvn -q test "-Dtest=SmokeTest,AboutPageTest,EmployersPageTest"`; quote the failing lines, or the result line if green, in `change-log.md`.
- [x] 1.2 `LocalizationTest`: new constants `H1_EN`, `H1_DE`, `H1_FR`, `H1_IT`. Verify: `mvn -q test -Dtest=LocalizationTest` has 0 failures.
- [x] 1.3 `QualityTest` QA-4 (title, description) and `FooterLegalTest` FOOT-1 ("About", two more paths). Verify: `mvn -q test "-Dtest=QualityTest,FooterLegalTest"` has 0 failures.
- [x] 1.4 Fix what 1.1 showed without weakening an assertion. Verify: the command of 1.1 has 0 failures.

## 2. Docs

- [x] 2.1 `README.md` and `docs/current-state.md`: public suite 73 tests, new groups, candidates D23 and D24. Verify: `grep -n "73\|D23\|D24" README.md docs/current-state.md`.
- [ ] 2.2 Human: `docs/intent.md` gets the groups ABOUT and EMP and the facts of 2026-12-29. Verify: `grep -n "ABOUT\|EMP " docs/intent.md`.

## 3. Gate

- [x] 3.1 `java scripts/CheckLocatorRules.java src/test/java` prints "PASS: no forbidden patterns" and `pnpm exec openspec validate update-public-tests-to-new-site --strict` says "is valid"; quote both in `change-log.md`.
- [x] 3.2 Run `pnpm check` and quote its summary line (public suite 73 tests, 0 failures).
