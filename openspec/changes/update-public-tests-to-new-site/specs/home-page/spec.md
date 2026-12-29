## MODIFIED Requirements

### Requirement: PUB-1 Hero call to action opens signup
The hero of the home page `/` SHALL show the link "For job seekers" to the signup page `/signup` and the link
"For employers" to `/for-employers`. (Seen live 2026-12-29; replaces the single link "Get my personalized jobs".)

#### Scenario: Guest clicks the hero CTA
- **WHEN** a guest with no stored session opens `/` and clicks the first link "For job seekers"
- **THEN** the browser URL path is `/signup`

#### Scenario: Employer clicks the hero link
- **WHEN** a guest opens `/` and clicks the first link "For employers" in the main content
- **THEN** the browser URL path is `/for-employers`

## ADDED Requirements

### Requirement: PUB-6 Live job counter
The section `#job-count` on `/` SHALL let a guest type a job title or pick a suggested one, and SHALL show how many
open jobs exist in Switzerland, without an account. "Show results" SHALL be disabled while the field is empty.

#### Scenario: Suggested title shows a count
- **WHEN** a guest opens `/` and clicks the button "Accountant" in `#job-count`
- **THEN** `#job-count` shows a number greater than 0 followed by the text
  `open jobs for "Accountant" in Switzerland right now`, the text "Top cantons" and the link
  "Get the ones that fit your CV" with `href="/signup"`

#### Scenario: Unknown title shows no jobs
- **WHEN** a guest types "zzqxwv" into the field "e.g. Financial Controller" in `#job-count` and clicks "Show results"
- **THEN** `#job-count` shows text starting with `No jobs titled "zzqxwv" right now.`

#### Scenario: Empty title cannot be searched
- **WHEN** a guest opens `/` and types nothing in `#job-count`
- **THEN** the button "Show results" is disabled

### Requirement: PUB-7 Header links
On a desktop screen the header (landmark `banner`) of `/` SHALL link to the home page sections, the public pages,
login and signup.

#### Scenario: Header link targets
- **WHEN** a guest opens `/` on a 1280 px wide screen
- **THEN** the header links have these `href` values: "How it works" `/#how`, "Pricing" `/#pricing`, "FAQ" `/#faq`,
  "About" `/about`, "Contact" `/contact`, "For employers" `/for-employers`, "Sign in" `/login` and
  "Get started" `/signup`
