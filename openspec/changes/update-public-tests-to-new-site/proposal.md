## Why

hirion.ch redesigned its public home page. The local public suite on 2026-12-29 gives `Tests run: 63, Failures: 7`
(PUB-1, I18N-1, I18N-2, I18N-3, I18N-5 x2, QA-4), the same seven as the nightly CI run of that day. The site also has
public content that no test covers: a live job counter, `/about` and `/for-employers` with a demo-request form.

## What Changes

- MODIFIED `PUB-1`: the hero link "Get my personalized jobs" is gone; the hero now has "For job seekers" -> `/signup`
  and "For employers" -> `/for-employers`.
- MODIFIED `I18N-1`, `I18N-2`, `I18N-3`, `I18N-5`: new heading level 1 in EN, DE, FR and IT.
- MODIFIED `QA-4`: new document title and meta description.
- MODIFIED `FOOT-1`: footer link "About"; `/about` and `/for-employers` answer 200.
- ADDED `PUB-6` (live job counter) and `PUB-7` (header links).
- ADDED `ABOUT-1` (about page) and `EMP-1`..`EMP-3` (employers page and its form, network always mocked).

## Capabilities

### New Capabilities

- `about-page`: the public page `/about` (group ABOUT).
- `employers-page`: the public page `/for-employers` and its "Request a demo" form (group EMP).

### Modified Capabilities

- `home-page`: PUB-1 modified; PUB-6 and PUB-7 added.
- `localization`: I18N-1, I18N-2, I18N-3 and I18N-5 modified.
- `access-and-quality`: QA-4 modified.
- `footer-and-legal`: FOOT-1 modified.

## Impact

- Tests: `SmokeTest`, `LocalizationTest`, `QualityTest`, `FooterLegalTest`; new `AboutPageTest`, `EmployersPageTest`.
  All in `src/test/java/ch/hirion/pub/`. Public suite 63 -> 73 tests.
- Guest only: no account, no payment, no real form submit.
- Human-owned: `docs/intent.md` needs the groups ABOUT and EMP and the new facts (the agent may not edit it).
- Out of scope, separate change: the signed-in area (REG-9, DASH, SET, PREM) and `JourneyCleanup`. The nightly
  "Free user" job stays red after this change.

## Open Questions

Candidate defects seen live 2026-12-29. They are not in the specs until a human decides:

- D23 (candidate): after switching to FR, DE or IT the document title of `/` stays English.
- D24 (candidate): `/sitemap.xml` lists `/`, `/login`, `/signup` and `/contact`, but not `/about` or `/for-employers`.
