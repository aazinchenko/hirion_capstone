## RENAMED Requirements

- FROM: `### Requirement: DASH-1 Dashboard heading and tab buttons`
- TO: `### Requirement: DASH-1 Dashboard heading and sidebar`

## MODIFIED Requirements

### Requirement: DASH-1 Dashboard heading and sidebar
`/dashboard` SHALL show the heading level 1 "Your job matches" and, on a desktop screen, the navigation "Account
menu" with links to every part of the signed-in area.

#### Scenario: Dashboard is rendered
- **WHEN** the signed-in test user opens `/dashboard` in a 1280 px wide window
- **THEN** the page shows the heading level 1 "Your job matches", and the navigation "Account menu" has the links
  "Job Feed" (`/dashboard?tab=feed`), "Saved" (`/dashboard?tab=saved`), "Applied" (`/dashboard?tab=applied`),
  "Archive" (`/dashboard?tab=archive`), "Introductions" (`/introductions`), "Messages" (`/messages`), "Analytics"
  (`/dashboard?tab=analytics`), "My CVs" (`/documents/cvs`), "Cover Letters" (`/documents/letters`), "Profile"
  (`/settings?section=profile`), "Refer & Earn" (`/refer`), "Preferences" (`/dashboard?tab=preferences`), "Security"
  (`/settings?section=security`) and "Plan & Billing" (`/settings?section=plan`)

### Requirement: DASH-7 Analytics is Pro-only for a Free user
For a user on the Free plan the Analytics section SHALL show the plan gate instead of data: the text "This feature is
not available for free plans." and one link to the Premium plan, "Start free trial" or "Upgrade to Premium",
depending on whether the account can still have a trial. The placeholder rows behind the gate SHALL be hidden from
assistive technology. The tests SHALL NOT click the link, because `buy=premium` leads to the checkout.

#### Scenario: Free user sees the Pro gate on Analytics
- **WHEN** the signed-in Free test user opens `/dashboard` and clicks the sidebar link "Analytics"
- **THEN** the page shows the heading level 1 "Analytics", the text "This feature is not available for free plans." and
  a link whose name contains "Start free trial" or "Upgrade to Premium" with `href="/settings?section=plan&buy=premium"`

### Requirement: DASH-9 Preferences form
The Preferences section SHALL show the heading level 1 "Preferences", the sections with the headings "Roles", "Work
mode", "Employment type", "Locations", "Industries", "Company type", "Employment eligibility", "Where are you currently
based?", "When you can start", "Seniority" and "Languages", and the button "Save preferences".

#### Scenario: Preferences is rendered
- **WHEN** the signed-in test user opens `/dashboard` and clicks the sidebar link "Preferences"
- **THEN** the page shows the heading level 1 "Preferences", the headings "Roles", "Work mode", "Employment type",
  "Locations", "Industries", "Company type", "Employment eligibility", "Where are you currently based?", "When you can
  start", "Seniority" and "Languages" and the button "Save preferences"

### Requirement: DASH-12 Preferences are saved
Adding a value to a preference and clicking "Save preferences" SHALL show the notification
"Preferences saved", and the value SHALL still be selected after the page is reloaded.

#### Scenario: Work mode survives a reload
- **WHEN** the signed-in test user clicks the sidebar link "Preferences", adds "Remote" in the combobox "Work mode: Add
  work mode", clicks "Save preferences", reloads the page and opens Preferences again
- **THEN** the notification "Preferences saved" was shown and "Work mode" still shows "Remote"

## REMOVED Requirements

### Requirement: DASH-2 Free Job Feed is a locked teaser
**Reason**: the site replaced the locked teaser of the Free plan with two information cards (seen live 2026-12-29).
**Migration**: DASH-13 describes the new Free dashboard.

### Requirement: DASH-3 Empty lists of a new user
**Reason**: Saved, Applied and Archive are closed for the Free plan, so a Free user no longer sees the empty lists.
**Migration**: DASH-14 describes the plan gate. The empty lists may return as Premium tests.

## ADDED Requirements

### Requirement: DASH-13 Free dashboard shows the Talent Pool and the market scan
For a user on the Free plan `/dashboard` SHALL show, instead of jobs, the cards "You're part of the Hirion Talent Pool"
and "Let Hirion scan the job market for you". It SHALL NOT show job actions. The tests SHALL NOT click "View plans".

#### Scenario: Free dashboard cards
- **WHEN** the signed-in Free test user opens `/dashboard`
- **THEN** the page shows the headings "You're part of the Hirion Talent Pool" and "Let Hirion scan the job market for
  you", the texts "Active" and "Available with paid plans", the link "View plans" with `href="/settings?section=plan"`,
  and no button "View job", "Save" or "Hide"

### Requirement: DASH-14 Saved, Applied and Archive are locked for a Free user
For a user on the Free plan the sections Saved, Applied and Archive SHALL show the same plan gate as Analytics
(DASH-7). The tests SHALL NOT click its link.

#### Scenario: Plan gate on Saved, Applied and Archive
- **WHEN** the signed-in Free test user opens `/dashboard` and clicks the sidebar links "Saved", "Applied" and "Archive"
  in turn
- **THEN** each time the page shows the heading level 1 with the name of the link, the text "This feature is not
  available for free plans." and a link whose name contains "Start free trial" or "Upgrade to Premium" with
  `href="/settings?section=plan&buy=premium"`

### Requirement: DASH-15 Profile progress
While the profile is incomplete `/dashboard` SHALL show how many of the seven profile steps are done and a button that
opens Preferences.

#### Scenario: Complete my profile opens Preferences
- **WHEN** the freshly registered test user opens `/dashboard` and clicks the button "Complete my profile"
- **THEN** before the click the page showed the heading "Your profile: <N> of 7 done" and the steps "CV", "Target roles",
  "Regions", "Languages", "Work permit", "Where you're based" and "Start date", and after it the page shows the heading
  level 1 "Preferences"
