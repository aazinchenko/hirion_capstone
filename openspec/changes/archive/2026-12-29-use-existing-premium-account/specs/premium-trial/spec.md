## ADDED Requirements

### Requirement: PREM-15 The suite signs in to the existing Premium account
The premium suite SHALL use one existing account whose Premium plan was granted by the site owner, never a new or
disposable account. It SHALL sign in on `/login` with the email and password from the environment variables
`QA_PREMIUM_EMAIL` and `QA_PREMIUM_PASSWORD` and SHALL reach `/dashboard`. It SHALL refuse an email matching
`+hirion-qa-<digits>@`, which is reserved for disposable users deleted by `JourneyCleanup`. The credentials SHALL NOT
be printed. (Human decision 2026-11-10.) When the site shows the notice "Welcome to your new dashboard!", the suite
SHALL close it with "Check it out" before the session is saved. (Human decision 2026-12-29.)

#### Scenario: Sign-in to the Premium account
- **WHEN** the suite runs with `QA_PREMIUM_EMAIL` and `QA_PREMIUM_PASSWORD` set and signs in on `/login`
- **THEN** the browser reaches `/dashboard` and the session is saved for the other Premium tests

### Requirement: PREM-16 Plan & Billing shows the Premium plan
For the Premium test account `/settings?section=plan` SHALL say "You're on the Premium plan." and SHALL NOT show the
button "Start 7-day free trial". Nothing on this page is clicked. Every other Premium test depends on it: when the
account is no longer Premium, they are skipped.

#### Scenario: Premium plan state
- **WHEN** the Premium test account opens `/settings?section=plan`
- **THEN** the page shows "You're on the Premium plan." and there is no button "Start 7-day free trial"

## MODIFIED Requirements

### Requirement: PREM-3 The Premium Job Feed shows job cards instead of the teaser
For the Premium test account the Job Feed SHALL show the heading "Your job matches", the text "<n> jobs found for you",
the list "Job matches" with n entries and, for the selected job, one button "Tailor my CV". It SHALL NOT show the Free
cards (no heading "Let Hirion scan the job market for you") nor a locked teaser (no heading starting with "We found").
The check waits up to 60 s for the first entry. The permanent account can run out of jobs (PREM-6/7 remove them for
good, new matches arrive daily): then the feed SHALL show "No new matches right now" instead of the list, and the list
checks are reported as skipped, not failed. (Layout from site code 2026-12-29, ASSUMED until the live run.)

#### Scenario: Job cards after the activation
- **WHEN** the Premium test account opens `/dashboard` and its feed has jobs
- **THEN** within 60 s the page shows the list "Job matches", "<n> jobs found for you" with n = the number of its
  entries, exactly one button "Tailor my CV", no heading "Let Hirion scan the job market for you" and no heading
  starting with "We found"

#### Scenario: Empty Premium feed
- **WHEN** the Premium test account opens `/dashboard` and its feed has no job left
- **THEN** within 60 s the page shows "No new matches right now", no heading "Let Hirion scan the job market for you"
  and no heading starting with "We found", and the test is reported as skipped

### Requirement: PREM-4 Every job card offers all Premium actions
On a desktop screen (1024 px or wider) each entry of the list "Job matches" SHALL have a button "Save", and each entry
that is not an external job SHALL show its match score as "<n>% match". The part next to the list SHALL show the
selected job with one button each: "View job", "Tailor my CV", "Write Cover Letter", "Help me stand out", "Applied" and
"Not relevant". There SHALL be no "Hide" menu. (Site code 2026-12-29, ASSUMED until the live run; the actions were on
every card and "Hide" was a menu before.)

#### Scenario: Card actions
- **WHEN** the Premium test account opens `/dashboard` with jobs shown
- **THEN** every entry of "Job matches" has one button "Save", every entry without the button "Remove this external job
  (does not affect your matches)" shows "<n>% match", the page shows exactly one button "View job", "Tailor my CV",
  "Write Cover Letter", "Help me stand out", "Applied" and "Not relevant" each, and no button "Hide"

### Requirement: PREM-5 Save moves a job to Saved
Clicking "Save" on an entry of the Job Feed SHALL remove it from the feed and SHALL show it in the section "Saved" of
the sidebar with the button "Saved". Clicking "Saved" there SHALL remove it from Saved again, so the permanent account
keeps its state after the run. Counts are compared before and after, because the account may already have saved jobs.
(Save and unsave seen live 2026-11-10 in the old layout; new layout ASSUMED from site code 2026-12-29.)

#### Scenario: Save a job
- **WHEN** the Premium test account notes the number of entries in "Saved", clicks "Save" on the first entry of the Job
  Feed and then opens "Saved" in the sidebar
- **THEN** the Job Feed has one entry less than before and "Saved" has one entry more than before, also after a reload

#### Scenario: Unsave a job
- **WHEN** after "Save a job" the Premium test account clicks "Saved" on the entry with the job title saved before
- **THEN** "Saved" has as many entries as before "Save a job", also after a reload

### Requirement: PREM-6 Already applied moves a job to Applied
The button "Applied" of the selected job SHALL remove the job from the Job Feed and SHALL show it in the section
"Applied" of the sidebar; there the selected job SHALL show "Applied <Mon d, yyyy>" of the current day. It cannot be
undone on the site, so it runs only with `-Dqa.feedActions=true` (manual run, never nightly). (Date format seen live
2026-10-24; human decision 2026-11-10; the button replaces "Hide" > "Already applied", site code 2026-12-29, ASSUMED.)

#### Scenario: Mark a job as applied
- **WHEN** the Premium test account runs the suite with `-Dqa.feedActions=true`, clicks "Applied" for the first job of
  the feed, opens "Applied" in the sidebar and selects that job
- **THEN** the Job Feed has one entry less than before, "Applied" has one entry more than before, and the selected job
  shows the text "Applied <today as Mon d, yyyy>"

### Requirement: PREM-7 Not relevant removes a job from the feed
The button "Not relevant" of the selected job SHALL remove the job from the Job Feed. It cannot be undone on the site,
so it runs only with `-Dqa.feedActions=true` (manual run, never nightly). (Human decision 2026-11-10; the button
replaces "Hide" > "Not relevant", site code 2026-12-29, ASSUMED.)

#### Scenario: Dismiss a job
- **WHEN** the Premium test account runs the suite with `-Dqa.feedActions=true` and clicks "Not relevant" for the first
  job of the feed
- **THEN** the Job Feed has one entry less than before

### Requirement: PREM-8 Analytics is unlocked for the Premium trial
For the Premium test account the section "Analytics" of the sidebar SHALL show the analytics without a plan gate (no
text "This feature is not available for free plans." or "This feature is available on Premium.", no heading "Unlock
Hirion Premium"): the parts "Your performance", "Swiss market intelligence" and "Positioning & opportunity" and the
figures "Total active jobs", "Avg match score", "Save rate" and "Jobs in feed". The sidebar link "Analytics" SHALL NOT
carry a badge "Pro". (D20 closed 2026-10-24; sidebar from site code 2026-12-29.)

#### Scenario: Analytics without the gate
- **WHEN** the Premium test account opens `/dashboard` and clicks "Analytics" in the sidebar
- **THEN** the page shows the heading "Analytics", "Your performance", "Swiss market intelligence", "Positioning &
  opportunity", "Total active jobs", "Avg match score", "Save rate" and "Jobs in feed" and none of the gate texts

#### Scenario: Analytics tab has no Pro badge
- **WHEN** the Premium test account opens `/dashboard`
- **THEN** within 30 s the sidebar link "Analytics" shows the text "Analytics" and nothing else

### Requirement: PREM-9 Save rate counts saved jobs
Analytics SHALL show "Save rate" = round(S / (S + F) x 100) % with S = the number of saved jobs and F = "Jobs in
feed" as shown on the same page (0 % when S + F = 0). (Formula from site code, docs/intent.md; relative to the
account's current state since 2026-11-10.)

#### Scenario: Save rate after one save
- **WHEN** after "Save a job" (PREM-5) the Premium test account counts S = the entries in "Saved" and opens
  "Analytics" in the sidebar
- **THEN** with F = the number shown next to "Jobs in feed", "Save rate" shows round(100 x S / (S + F)) %

### Requirement: PREM-10 The home page hides the pricing for a Premium user
For the signed-in Premium test account the home page `/` SHALL NOT render the pricing section `#pricing`, and its
header SHALL show the link "Home" to `/dashboard`. (The link was called "Dashboard" before; site code 2026-12-29.)

#### Scenario: Home page of a Premium user
- **WHEN** the Premium test account opens `/`
- **THEN** there is no element with the id `pricing` and the header link "Home" has `href="/dashboard"`

### Requirement: PREM-11 Help me stand out shows a review of the job
"Help me stand out" on a card SHALL open a dialog titled "Help me stand out" that, after loading, shows the parts
"What to highlight" and "Keywords to use", the button "Copy" and either the monthly counter "<n> tailored applications
left this month." or, for a job opened before, "Showing what we generated for this job earlier.". The part "Worth
addressing" is shown only when the AI finds gaps and is not required. The text written by the AI is not checked. Runs
only with `-Dqa.ai=true`, at most once per run. (Seen live 2026-10-24 in the first `-Dqa.ai` run: no "Worth addressing", counter "29 tailored applications left this month.")

#### Scenario: Stand-out review
- **WHEN** the Premium test account runs the suite with `-Dqa.ai=true` and clicks "Help me stand out" on the first
  card
- **THEN** within 90 s a dialog shows "Help me stand out", "What to highlight", "Keywords to use", the button "Copy"
  and a text matching "<n> tailored applications left this month." or starting with "Showing what we generated for this
  job earlier."

### Requirement: PREM-12 Tailor my CV writes a tailored CV
"Tailor my CV" on a card SHALL open a dialog that, after loading, shows the badge "ATS-friendly", the label "Closely
tailored", the templates "Professional" and "Modern" and the buttons "Copy", ".txt" and "PDF"; "Copy" SHALL show the
notification "Copied". The text written by the AI is not checked. Runs only with `-Dqa.ai=true`, at most once per
run. (Seen live 2026-10-24 in the `-Dqa.ai` runs.)

#### Scenario: Tailored CV
- **WHEN** the Premium test account runs the suite with `-Dqa.ai=true`, clicks "Tailor my CV" on the first card and,
  once loaded, clicks "Copy"
- **THEN** within 90 s a dialog shows "ATS-friendly", "Closely tailored", "Professional", "Modern" and the buttons
  "Copy", ".txt" and "PDF", and after "Copy" the notification "Copied" is shown

### Requirement: PREM-13 Write Cover Letter writes a cover letter
"Write Cover Letter" on a card SHALL open a dialog "Cover letter" that, after loading, shows the templates
"Professional" and "Modern" and the button "Copy". The text written by the AI is not checked. Runs only with
`-Dqa.ai=true`, at most once per run. (Seen live 2026-10-24 in the `-Dqa.ai` runs.)

#### Scenario: Cover letter
- **WHEN** the Premium test account runs the suite with `-Dqa.ai=true` and clicks "Write Cover Letter" on the first
  card
- **THEN** within 90 s a dialog shows "Cover letter", "Professional", "Modern" and the button "Copy"

## REMOVED Requirements

### Requirement: PREM-1 A Free user starts the Premium trial in Plan & Billing
**Reason**: Since 2026-11-10 the button "Start 7-day free trial" in Plan & Billing opens a Stripe checkout (CI premium
run 2026-11-10, `settings-K0ouh2tF.js`); the Premium trial needs card data by design (human decision) and AGENTS.md
forbids any checkout.
**Migration**: The suite uses an existing Premium account (PREM-15, PREM-16).

### Requirement: PREM-2 Plan & Billing shows the active trial
**Reason**: No trial is started any more; the trial-only texts ("Free trial ends on", "No card on file") do not apply
to the owner-granted Premium account.
**Migration**: PREM-16 checks the Premium plan state.

### Requirement: PREM-14 An account with an active trial can be deleted
**Reason**: The permanent Premium account is never deleted; the premium suite no longer runs `JourneyCleanup`.
**Migration**: Deletion stays covered for the Free user by DEL-1 (`account-deletion`).
