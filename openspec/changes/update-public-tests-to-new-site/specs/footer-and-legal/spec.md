## MODIFIED Requirements

### Requirement: FOOT-1 Footer links to legal pages and contact
The footer (landmark `contentinfo`) of the home page `/` SHALL contain the links "Privacy" to `/privacy`,
"Terms" to `/terms`, "Imprint" to `/imprint`, "Contact" to `/contact` and "About" to `/about`, and each of `/`,
`/contact`, `/privacy`, `/terms`, `/imprint`, `/about` and `/for-employers` SHALL respond with HTTP status 200.

#### Scenario: Footer link targets
- **WHEN** a guest opens `/` and scrolls to the footer
- **THEN** the footer link "Privacy" has `href="/privacy"`, "Terms" has `href="/terms"`, "Imprint" has
  `href="/imprint"`, "Contact" has `href="/contact"` and "About" has `href="/about"`

#### Scenario: Footer link opens the privacy policy
- **WHEN** a guest opens `/` and clicks the footer link "Privacy"
- **THEN** the browser URL path is `/privacy` and the page shows the heading level 1 "Privacy Policy"

#### Scenario: Internal footer links respond
- **WHEN** a client requests `/`, `/contact`, `/privacy`, `/terms`, `/imprint`, `/about` and `/for-employers`
- **THEN** each response has status 200
