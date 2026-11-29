# What was checked

Checked on 27 November 2026 (Europe/Vienna).

## Build and tests

After the wording changes the project was built again with `mvn -B clean verify`.
The build used JDK 25.0.4.1 and Maven 3.10.2. All 24 tests passed, with no
failures, errors or skipped tests:

- CatalogueServiceTest: 11 tests.
- ClassificationTest: 9 tests, including scores at the cutoff and unknown genres.
- CatalogueWebTest: 3 tests for the pages, controllers and JPA.
- MockGenreClassifierTest: 1 test for the offline rules.

The unit tests use Mockito. The MVC/JPA tests have their own H2 database, so
there is no need for PostgreSQL to run these tests.

## Checks with PostgreSQL

Earlier on the same day, the runnable JAR was checked with PostgreSQL 18.
This used a separate temporary schema, app port 8081 and database port 55432.
The existing catalogue was not used for the checks. These ports are just the
local test setup; the README shows how to set another connection.

The checks below were done before the wording edits. The executable Java has
not changed in this edit. Only comments and some help text in the forms changed
along with the documentation, so the PostgreSQL checks were not repeated.

- All three lists and add forms render on PostgreSQL.
- Required-field validation returns a readable 400 page.
- Create operations and optional genre display work.
- A known high-confidence suggestion is applied.
- Genre rename updates references; an unknown suggestion preserves the genre.
- Publisher and book edits persist; low-confidence output leaves the genre unchanged.
- Referenced genres and publishers cannot be deleted.
- Clearing relationships permits deletion of unused entries.
- The book survives an application process restart.
- Book deletion persists.

## Diagrams, report and ZIP

The project was compared with the three-page local worksheet for PDP2,
Lectures 4-5. The report explains the domain model, relationships, MVC roles,
ports and adapters, and the two checks for genre suggestions.

Both PlantUML files were rendered again as PNG and SVG. The final report was
also rendered and all four pages were visually checked. The setup commands
in README are unchanged.

The ZIP has the source, tests, Maven file, README, diagrams, report and this
record. The SHA-256 manifest lists the hash for each file except itself.
Every file in ZIP is compared with the current project copy, and the hashes
are checked too. Compiled files, review backups, local databases, passwords
and editor settings are left out.

## Submission

This is the local submission package. The worksheet says to use GitLab and
follow Moodle's instructions. The current Moodle instructions and the assigned
GitLab destination were not checked here. Nothing has been uploaded.

The required offline classifier is included and does not need an API key.
The optional adapter for a real model over HTTP is not included.
