## RENAMED Requirements

- FROM: `### Requirement: SET-1 Settings sections and deep link`
- TO: `### Requirement: SET-1 Settings sections in the sidebar and deep link`

## MODIFIED Requirements

### Requirement: SET-1 Settings sections in the sidebar and deep link
The sections Profile, Security and Plan & Billing of `/settings` SHALL open from links in the navigation "Account
menu", each with its own heading level 1. The deep link `/settings?section=security` SHALL open the Security section.

#### Scenario: Section buttons
- **WHEN** the signed-in test user opens `/settings` and clicks the sidebar links "Security", "Plan & Billing" and
  "Profile" in turn
- **THEN** each time the page shows the heading level 1 with the name of the link

#### Scenario: Security deep link
- **WHEN** the signed-in test user opens `/settings?section=security`
- **THEN** the page shows the heading level 1 "Security", the field labelled exactly "Current password" and the button
  "Update password"

### Requirement: SET-2 Profile form
The Profile section SHALL show the button "Upload photo"; the required fields "First name", "Last name"
and "Email"; the fields "Phone", "Country" (combobox), "City", "LinkedIn URL", "Headline" and "Short bio"; a CV
block with the link "View" (styled as a button, opens the CV file), the buttons "Re-analyse" and "Replace"
and no button to remove the CV; "Skills"; and the button "Save changes", which stays disabled until a field
is changed.

#### Scenario: Profile is rendered
- **WHEN** the signed-in test user opens `/settings` with the Profile section shown
- **THEN** the page shows the button "Upload photo", the fields "First name", "Last name", "Email",
  "Phone", "City", "LinkedIn URL", "Headline" and "Short bio", the combobox "Country", the link "View", the buttons
  "Re-analyse", "Replace" and "Save changes", and the text "Skills"

#### Scenario: Required profile fields
- **WHEN** the signed-in test user opens `/settings` with the Profile section shown
- **THEN** the fields "First name", "Last name" and "Email" are marked required (`required` or
  `aria-required="true"`)

#### Scenario: CV cannot be removed
- **WHEN** the signed-in test user opens `/settings` with the Profile section shown
- **THEN** the CV block shows no button named "Remove" or "Delete"

### Requirement: SET-3 Profile shows no unsaved changes before an edit
Right after the Profile section loads, with no edit by the user, the page SHALL NOT show
"You have unsaved changes". Switching to another section without edits SHALL NOT open the prompt
"Unsaved changes -- Leave without saving?". (Known defect D9, not reproduced on a new Free user in three
live runs on 2026-09-30: it probably depends on the stored profile data, so both scenarios are regular
checks that turn red whenever the notice or the prompt appears.)

#### Scenario: Fresh profile has no unsaved-changes notice
- **WHEN** the signed-in test user opens `/settings` with the Profile section shown and makes no edit
- **THEN** the text "You have unsaved changes" is not visible

#### Scenario: Switching section without edits
- **WHEN** the signed-in test user opens `/settings` with the Profile section shown, makes no edit and
  clicks the sidebar link "Security"
- **THEN** no dialog with the text "Leave without saving?" is shown and the field labelled exactly
  "Current password" is visible
