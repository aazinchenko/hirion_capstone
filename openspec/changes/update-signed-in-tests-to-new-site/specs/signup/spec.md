## MODIFIED Requirements

### Requirement: REG-9 Signup finishes on the dashboard without email confirmation
Clicking "Join for free" on step 4 with Free selected SHALL create the account and sign the user in
without an email confirmation step: the browser SHALL land on `/dashboard` with the heading level 1
"Your job matches".

#### Scenario: Free signup lands on the dashboard
- **WHEN** a guest completes steps 1-3 of `/signup` with the disposable test user, selects Free on step 4
  and clicks "Join for free"
- **THEN** the browser URL path is `/dashboard` and the page shows the heading level 1 "Your job matches"
