# Change log -- update-public-tests-to-new-site

## 2026-12-29: evidence before the change (guest only, no account)

- Local `mvn -q test`: `Tests run: 63, Failures: 7, Errors: 0, Skipped: 0` -- `i18n1_defaultIsEnglish`,
  `i18n2_switchToGerman`, `i18n3_germanSurvivesReload`, `i18n5_switchToFrench`, `i18n5_switchToItalian`,
  `qa4_homeMetadata`, `pub1_heroCtaOpensSignup`. The Allure report of CI run 52492538590 lists the same seven.
- Browser, `/`: title, description, headings in four languages, header, hero and footer links as in the delta specs.
  The title stayed English in FR, DE and IT (D23 candidate).
- Browser, `#job-count`: "Accountant" -> `353 open jobs for "Accountant" in Switzerland right now`, five cantons;
  "zzqxwv" -> `No jobs titled "zzqxwv" right now. ...`; empty field -> "Show results" disabled.
- Browser, `/about` and `/for-employers`: titles, headings, links and labels as in the delta specs.
- Browser, demo form with a stubbed `fetch` (nothing left the browser): empty -> `valueMissing`, "not-an-email" ->
  `typeMismatch`, no request for either; valid -> one POST `/api/public/contact` with `"kind":"employer-demo"` and
  "Thank you! We'll be in touch soon."
- `GET /sitemap.xml`: `/`, `/login`, `/signup`, `/contact` only (D24 candidate).

## 2026-12-29: apply (guest only, demo form always mocked)

- 1.1 / 1.4: `mvn test "-Dtest=SmokeTest,AboutPageTest,EmployersPageTest"` -> `Tests run: 22, Failures: 0, Errors: 0,
  Skipped: 0`, green on the first run, so 1.4 needed no fix.
- 1.2 / 1.3: `mvn test "-Dtest=LocalizationTest,QualityTest,FooterLegalTest"` (same sources, scratch copy, run in
  parallel with 1.1) -> `Tests run: 27, Failures: 0, Errors: 0, Skipped: 0`.
- 2.1: README.md lines 9 and 19 say 73 public tests (124 in total); docs/current-state.md has the section
  "Update 2026-12-29" with D23 and D24.
- 3.1: `PASS: no forbidden patterns`; `Change 'update-public-tests-to-new-site' is valid`.
- 3.2: `pnpm check` exit 0: `PASS: no forbidden patterns`; `Tests run: 73, Failures: 0, Errors: 0, Skipped: 0`;
  `spec:check ok — specs: 11 · active changes: 2 · archived: 16`.
- 2.2 stays open: `docs/intent.md` is human-owned.

## 2.2 docs/intent.md, updated by the human (2026-12-29)

- `grep -n "ABOUT\|EMP " docs/intent.md` -> `20:ABOUT public page /about ...`, `21:EMP   public page /for-employers, demo form
  only with a mocked network ...`; D23 and D24 are recorded there as candidates.
