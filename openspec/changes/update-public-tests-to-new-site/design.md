## Context

See proposal.md for the motivation. Every text in the delta specs was read on the live site as a guest on 2026-12-29
(evidence: change-log.md). Test classes extend `PublicPageTest`; `support/**` stays unchanged.

## Goals / Non-Goals

**Goals:** the public suite is green against the current site and covers its new public pages.

**Non-Goals:** no signed-in tests, no exact job numbers, no list of synonyms or named cantons, no marketing copy beyond
headings, no real submit of the demo form.

## Decisions

1. **Hero links by role and `.first()`.** "For job seekers" exists twice in `<main>` (hero and closing section); the
   header also has "For employers". The hero is first inside `<main>`. A CSS class would break AGENTS.md.
2. **Job counter by pattern.** Numbers change daily, so the test matches
   `^([\d,.'’\s]+) open jobs? for "Accountant" in Switzerland right now$`, reads the digits and requires > 0. "Top
   cantons" is matched without case, because capitals may come from CSS. The result needs a server call: 15 s timeout.
   A mocked answer was rejected: it would not notice a broken counter. The two counter searches are read-only.
3. **`#job-count` anchor** needs the comment `// locator-exception: section anchor #job-count`.
4. **`EmployersPageTest` mocks like `ContactFormTest`.** The form posts to the same endpoint `/api/public/contact`, so
   the route handler answers every non-GET request before `open()`. The helper is copied: `support/**` is human-owned.
5. **Header test sets its own width** (1280 px), because the links are hidden on phones.

## Risks / Trade-offs

- [The job database is empty or slow] -> PUB-6 fails; that is a real problem for visitors.
- [A mock is registered too late and a real demo request leaves] -> register the route before opening the page and
  check the recorded request count.
- [Site copy changes again] -> tests fail on the exact text, not silently.
