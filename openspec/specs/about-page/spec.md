# about-page Specification

## Purpose
Public page `/about` of hirion.ch (test group ABOUT): a visitor learns what Hirion is and can start signup.

## Requirements

### Requirement: ABOUT-1 About page
The page `/about` SHALL have the document title "About Hirion, your personal AI career agent" and one heading level 1,
"Built in Switzerland. Made for the world.", and its main content SHALL link "Get started" to `/signup`.

#### Scenario: About page is rendered
- **WHEN** a guest opens `/about`
- **THEN** the document title is "About Hirion, your personal AI career agent", the heading level 1 is
  "Built in Switzerland. Made for the world." and the first link "Get started" in the main content has `href="/signup"`
