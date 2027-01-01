# Food Recovery Platform

A full-stack food recovery platform designed to reduce food waste by connecting businesses with local food banks, shelters, and other charitable organizations.

Developed for the 2027 Klaviyo Winter Hackathon.

## Overview
The platform aims to streamline surplus food redistribution through geographic matching, organization-specific demand, and automated communications powered by Klaviyo.

## Available now
- Registration and shared sign-in for businesses and recipient organizations
- Organization onboarding, dashboards, and profile editing
- Read-only approval status

## Planned Features
- Administrator review and approval
- Surplus food listing management
- Intelligent geographic and demand-based matching
- Food reservation and pickup coordination
- Automated notifications through Klaviyo
- Food recovery impact analytics

## Technology Stack
- Java 25
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- PostgreSQL
- Thymeleaf
- HTML, CSS, and JavaScript
- Maven
- Klaviyo API

## Run locally

Use Java 25, PostgreSQL 18 and the included Maven wrapper. Start PostgreSQL with a
local database named `foodrecovery` and set `DB_PASSWORD` in the application
environment. The default connection uses port 5432. The profile workflow does
not call Klaviyo. Keep credentials out of source control.

Run `.\mvnw.cmd spring-boot:run` or start `FoodrecoveryApplication` in IntelliJ.
Open [the homepage](http://localhost:8080/). Hibernate uses `ddl-auto=update`
for local development. Back up any existing database before applying schema
changes. No changes to the existing profile entity mappings are required.

## Organization profiles

| Action | Business | Recipient |
| --- | --- | --- |
| Set up a profile (GET and POST) | `/business/onboarding` | `/recipient/onboarding` |
| View the dashboard (GET) | `/business/dashboard` | `/recipient/dashboard` |
| Edit a profile (GET and POST) | `/business/profile/edit` | `/recipient/profile/edit` |

### Workflow and ownership

- After registration the user signs in. `/account` uses the authenticated role to
  select a dashboard. A missing profile redirects to onboarding. Administrators
  retain their existing account page.
- Spring Security restricts each route by role. The transactional services resolve
  the signed-in account from the security context and check its stored role and
  enabled state. All profile lookups use that account. No route takes an owner ID.
- MVC binds only the request records. Views receive editable fields and the
  approval flag separately. Ownership, timestamps, coordinates and approval are
  never read from submitted fields. POST forms retain CSRF protection.
- Creation locks the account row before checking for an existing profile.
  The unique foreign key on each profile table provides a second safeguard.
  Editing updates a managed entity and never creates a missing profile.
- A change to any trimmed address component clears both coordinates. Other
  edits preserve them. Geocoding is deferred.
- Pending organizations can create and edit profiles. The legacy listing
  prototype and all API endpoints remain closed even after approval. A future
  listing milestone must enforce approval and listing ownership before enabling them.

### Validation

Names, categories, street, city, state or province, postal code and phone are
required. Phone numbers accept 7–15 digits with common separators and an optional
leading plus. Postal codes accept 3–16 characters with at least one digit.
Instructions are optional and limited to 255 characters.

Recipients enter a radius of 0.01–12,500 miles (up to two decimal places),
positive whole numbers for daily demand and storage in servings, and optional
refrigerator and freezer availability. The radius ceiling is a geographic sanity
check, not a matching policy. These limits are initial product choices.

### Manual checks

1. Register a Business using a synthetic address such as `bakery@example.org`.
   Sign in and confirm the business setup page appears.
2. Try an invalid phone number. Correct it, save a profile and check the
   confirmation and pending status. Use `12 Maple Street`, `Portland`, `ME`,
   `04101` and `(207) 555-0143` for sample contact details.
3. Edit the profile and save. Sign out and back in to verify the updated
   dashboard. Opening onboarding again should return to the dashboard.
4. Repeat as a Recipient using `pantry@example.org`. Try 12.75 miles, 75 daily
   servings and 200 servings of storage. Toggle refrigeration, save and reopen.
5. Verify that each account is denied access to the other role’s dashboard.
   A second account of the same role should start with an empty profile.

### Automated checks

Run `.\mvnw.cmd verify` with no datasource overrides for isolated H2 tests.
The suite exercises Spring MVC, security, validation, database persistence,
concurrent creation, owner isolation, approval status and coordinate invalidation.

For PostgreSQL verification, point `SPRING_DATASOURCE_URL`,
`SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` at a **disposable
test database** in a separate shell. Set `SPRING_JPA_HIBERNATE_DDL_AUTO=update`
and run the same command. Repeat with `SPRING_JPA_HIBERNATE_DDL_AUTO=validate`
to check the existing schema. Tests use synthetic accounts and include a
concurrency test that commits temporary records. Never point them at live data.

## AI Assistance
AI-assisted development tools, including ChatGPT and Codex, are used for architectural guidance, development assistance, debugging, and code review. Implementation and technical decisions are reviewed and validated throughout development.
