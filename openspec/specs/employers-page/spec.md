# employers-page Specification

## Purpose
Public page `/for-employers` of hirion.ch (test group EMP): a company reads about Instant Match and requests a demo.
Tests never send a real request.

## Requirements

### Requirement: EMP-1 Employers page
The page `/for-employers` SHALL have the document title "For employers · Hirion", the heading level 1
"Stop searching the old way. Hiring is changing." and a form with the required fields "Name", "Company" and
"Work email" and the button "Request a demo".

#### Scenario: Employers page is rendered
- **WHEN** a guest opens `/for-employers`
- **THEN** the title and the heading level 1 are shown as above, the fields "Name", "Company" and "Work email" have
  the attribute `required` and the button "Request a demo" is visible

### Requirement: EMP-2 Invalid demo request is not sent
Clicking "Request a demo" with a missing field or an invalid email SHALL NOT send a request to `/api/public/contact`.

#### Scenario: Empty demo form is blocked
- **WHEN** a guest opens `/for-employers` and clicks "Request a demo" without typing anything
- **THEN** the field "Name" reports `validity.valueMissing` and no request goes to `/api/public/contact`

#### Scenario: Invalid work email is blocked
- **WHEN** a guest fills "Name" and "Company", types "not-an-email" into "Work email" and clicks "Request a demo"
- **THEN** the field "Work email" reports `validity.typeMismatch` and no request goes to `/api/public/contact`

### Requirement: EMP-3 Valid demo request is sent once
A valid form SHALL send exactly one POST to `/api/public/contact` with `kind` `"employer-demo"` and SHALL replace the
form with a confirmation.

#### Scenario: Valid demo request with a mocked network
- **WHEN** a guest fills "Name", "Company" and "Work email" with valid values and clicks "Request a demo" while the
  network is mocked
- **THEN** exactly one POST goes to `/api/public/contact`, its body contains the email and `"kind":"employer-demo"`,
  and the page shows the text "Thank you! We'll be in touch soon."
