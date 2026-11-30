# Fix defects found in an exploratory QA review

**Approved on:** 2026-11-30
**Approved by:** Gerard Corral (requested in the AI session; pending team review in the PR)
**Used for:** Correcting a list of defects found while testing the running application, keeping coverage and quality gates green

## Prompt

Fix every defect listed in the exploratory QA report of ProTube that is a bug rather than a
new feature, following the hexagonal architecture and the conventions in `AGENTS.md`:

- Restore database tables that were skipped on PostgreSQL installations baselined by Flyway
  with a new idempotent migration; never modify an applied migration.
- Make Google OAuth return to the configured frontend origin the user came from.
- Keep registration and login validation consistent (no blank passwords).
- Validate uploaded media by its content (MP4 `ftyp`, image magic bytes) and store the MP4
  duration read from the `moov/mvhd` box.
- Validate profile URLs (http/https only) and reject fractional ratings instead of truncating.
- In the frontend, translate every visible text (including API messages), keep the document
  language in sync, fix misleading error messages, low-contrast text, unstyled controls,
  overflowing user text, the own-profile subscribe button, the anonymous `#profile` route and
  the registration footer link.

Add or update unit tests for every change so backend (JaCoCo) and frontend (Jest) coverage
stay at or above 90%, run build, tests, lint and Prettier, start the stack with
`docker compose up --build` and verify each fix in a browser before committing. Update
`AGENTS.md`, `DEVELOPMENT.md`, `docs/GUIA_ESTUDIO_EXAMEN.md` and its Word export.

## Notes

Features that the report suggested but that are not defects (deleting videos and comments,
login rate limiting, view de-duplication, word-based search, tags in the upload form and
correcting seed durations) are left for separate user stories.
