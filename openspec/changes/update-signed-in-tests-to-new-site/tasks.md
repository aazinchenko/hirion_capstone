## 1. Scenario tests

- [x] 1.1 Write one TestNG test per new or changed scenario: `RegistrationTest` (REG-9), `DashboardTest` (DASH-1, 7, 9, 12,
  13, 14, 15; the tests of DASH-2 and DASH-3 are removed), `SettingsTest` (SET-1 x2, SET-2, SET-3 x2). Verify without an
  account: `mvn -q test-compile` and `mvn -q test -Dtest=RegistrationTest` (guest part, no `-Dqa.mailbox`) have 0 failures.
- [x] 1.2 After an explicit human "да": one live run `mvn test -Dsuite=testng-free.xml -Dqa.mailbox=...
  -Dqa.attachments=false`. Quote the result line, the failing lines and the [JourneyCleanup] result (without the
  address) in `change-log.md`.
- [x] 1.3 For each failure read the trace, then correct the spec and the test without weakening an assertion. Verify: a
  live run (a new "да" if a second one is needed) with 37 tests and 0 failures.
- [x] 1.4 Replace "ASSUMED" in `proposal.md` with what the live run showed. Verify: `grep -n ASSUMED proposal.md`.

## 2. Docs

- [x] 2.1 `README.md` and `docs/current-state.md`: Free suite 37 tests, 125 in total, new signed-in area. Verify:
  `grep -n "125\|Free 37" README.md docs/current-state.md`.
- [ ] 2.2 Human: `docs/intent.md` gets the facts about the new signed-in area and the answer to open question 2. Verify:
  `git log -1 --format=%h -- docs/intent.md`.

## 3. Gate

- [x] 3.1 `java scripts/CheckLocatorRules.java src/test/java` prints "PASS: no forbidden patterns" and `pnpm exec openspec
  validate update-signed-in-tests-to-new-site --strict` says "is valid"; quote both in `change-log.md`.
- [x] 3.2 Run `pnpm check` and quote its summary line.
