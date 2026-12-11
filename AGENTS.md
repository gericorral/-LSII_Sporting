# ProTube - AI Agent Configuration

## 1. Project Overview and Architecture

ProTube is a web application where registered users can watch, upload, and comment on
videos.

This repository is a monorepo:

- `backend/` is a Spring Boot 3 REST API written in Java 21 and built with Maven. It
  exposes `/api/**` and serves file-based media under `/media/**`.
- `frontend/` is a React 19 and TypeScript single-page application built with Vite.
- `tooling/videoGrabber/` contains the Python tool that downloads sample videos and
  creates the `.mp4`, `.webp`, and `.json` files consumed by the backend.

The backend follows this flow:

```text
HTTP requests flow through the Controller, Service, and Persistence layers.
```

Keep business logic in services, keep controllers focused on HTTP concerns, and use
the existing persistence abstractions when adding or changing data access. The video
store is shared by the video grabber and backend; do not hardcode a store path.

## 2. Commands

### Backend

Run these commands from `backend/`. The Maven wrapper is not committed, so use Maven
3.9+ unless a wrapper is generated locally.

```powershell
# Required before starting the application
$env:ENV_PROTUBE_STORE_DIR = "C:\absolute\path\to\video-store\"

mvn spring-boot:run
mvn clean verify
mvn test -Dtest=ClassName
mvn test -Dtest=ClassName#methodName
mvn clean verify -Pcoverage
```

The default development profile runs on `http://localhost:8080`, uses an in-memory
H2 database, and loads initial data. H2 is suitable for development only; the MVP
requires persistent database storage. The production profile uses PostgreSQL
configuration and also requires the database environment variables documented in
`DEVELOPMENT.md`.

`ENV_PROTUBE_STORE_DIR` is optional for local development: when omitted, the backend
uses the repository-level `video-store/` directory. When set, it should point to the
directory containing the media files and end with a path separator.

### Frontend

Run these commands from `frontend/`:

```powershell
npm install
npm run dev
npm run build
npm run test
npm run lint
npm run format
```

The Vite development server runs on `http://localhost:5173`. API and media domains
are configured through `VITE_API_DOMAIN` and `VITE_MEDIA_DOMAIN`; local development
defaults are in `frontend/.env.development`.

### Video grabber

Run the tool from `tooling/videoGrabber/` after installing Python dependencies,
`yt-dlp`, and `ffmpeg`:

```powershell
pip install -r dependencies.txt
python main.py --store=C:\absolute\path\to\video-store --id=10 --videos=..\..\resources\video_list.txt
```

## 3. Definition of Done and Workflow

A change is done when:

- It implements an agreed issue or user story and follows the existing architecture
  and naming conventions.
- New or changed behavior has appropriate automated tests.
- After every code change, run the automated test suites and keep coverage at or above
  90%; do not consider the change complete if this threshold is not met.
- Backend and frontend checks relevant to the change pass, including build, tests,
  lint, and formatting where applicable.
- Overall application coverage remains above 90% for both backend and frontend.
- No secrets, credentials, generated media, or local environment files are committed.
- Relevant documentation is updated when commands, configuration, or behavior changes.
- For the next lab code change and future delivery updates, keep the SonarCloud project link in `docs/DELIVERY.md`; embed a quality-gate screenshot only after verifying that it renders in the delivery document.
- The pull request has at least one human team approval and all Copilot review
  comments have been resolved.
- All source-code comments must be written in English and should explain only
  non-obvious design decisions or complex logic.

Work on a feature branch; do not commit directly to `main`. Open a pull request and
wait for the GitHub Actions CI pipeline to pass before merging. Use Conventional
Commits and reference the related task or Kanban issue. Squash-merge approved pull
requests.

## 4. AI Policy

- Store every prompt used to generate code, architecture, or other project artifacts
  in the repository's `/prompts` directory.
- Reuse an existing approved prompt for the same task type. Propose and obtain team
  approval before introducing or changing a recurring prompt.
- For every AI-assisted change, automatically generate and include a Conventional
  Commits message in the task handoff without asking the user whether a commit
  message is wanted. The message must reference the related Kanban task or user
  story, identify the approved prompt, and state that the work was generated with AI
  and logged in `AGENTS.md`.
- Do not create or push a git commit unless the user explicitly requests that action;
  generating the commit message and including it in the handoff is mandatory.
- Review AI-generated output as carefully as a teammate's pull request. Do not
  include secrets, tokens, passwords, or private configuration in prompts,
  instructions, source code, or MCP configuration.
- Keep this file as the single source of truth for repository-wide AI guidance.
  Provider-specific files should reference it rather than duplicate its rules.

## 5. References

- [Development guide](DEVELOPMENT.md)
- [MVP requirements](REQUIREMENT.md)
- [Project rules](README.md)
- [Approved prompts](prompts/README.md)
- [Exam study guide](docs/GUIA_ESTUDIO_EXAMEN.md)

## 6. Exam study guide

After every code change, update both `docs/GUIA_ESTUDIO_EXAMEN.md` and its Word export
`docs/GUIA_ESTUDIO_EXAMEN.docx` with the relevant explanation of what was implemented,
which application behavior or project area it affects, and what should be understood
for the exam. Do not copy code into the guide; describe the functionality, the
components or layers involved, the reason for the change, and any important testing,
configuration, or pending-work implications.

## Approved AI Prompts

Approved prompts are stored as individual files in `/prompts`, following the naming
and review rules in [prompts/README.md](prompts/README.md). Do not duplicate prompt
content in this file.

## AI change log

- 2026-11-13: Implemented frontend accessibility improvements using
  `prompts/39-implement-frontend-accessibility.md`; the React interface now provides
  semantic main content, a skip link, translated accessible names, form error
  associations, announced async states, visible keyboard focus and reduced-motion
  support. The change is documented in the Catalan study guide and Word export.

- 2026-11-11: Implemented frontend internationalization using
  `i18next` and `react-i18next`; English is the default language, Spanish is
  selectable through an accessible persisted language control, and user-facing
  catalog, authentication, profile, video, comments, favorites, subscriptions,
  analytics and upload text now uses translation resources. Jest initializes the
  same i18n configuration and the change is documented in the Catalan study guide
  and Word export.

- 2026-11-09: Implemented persisted dark mode using
  `prompts/37-implement-dark-mode.md`; authenticated users can toggle the
  `user_preferences.dark_mode` setting through hexagonal backend ports and the
  frontend theme control. The change is documented in the Catalan study guide and
  Word export.

- 2026-11-09: Implemented Favorite Videos using
  `prompts/36-implement-favorite-videos.md`; authenticated users can add, remove and
  list favorites through hexagonal backend ports and a responsive frontend detail
  control and favorites page. The change is documented in the Catalan study guide
  and Word export.

- 2026-10-17: Implemented the US-04 video catalog using
  `prompts/06-implement-video-catalog.md`. The change was generated with AI and documented in
  `docs/GUIA_ESTUDIO_EXAMEN.md` and `docs/GUIA_ESTUDIO_EXAMEN.docx`.
- 2026-10-17: Fixed the frontend Jest configuration using
  `prompts/07-fix-frontend-jest-configuration.md` and `babel-jest` through
  `frontend/jest.config.cjs`; the change is documented in the Catalan study guide.
- 2026-10-17: Fixed the Docker backend image build by skipping JaCoCo checks when
  packaging without tests using `prompts/08-fix-docker-production-build.md`; the
  change is documented in the Catalan study guide.
- 2026-10-18: Implemented video detail and playback for US-05 using
  `prompts/09-implement-video-detail-playback.md`; the change is documented in the
  Catalan study guide.
- 2026-10-18: Enforced global 90% test coverage using
  `prompts/10-enforce-global-coverage.md`; the change is documented in the Catalan
  study guide.
- 2026-10-18: Implemented US-01 user registration using
  `prompts/11-implement-user-registration.md`; the change is documented in the Catalan
  study guide.
- 2026-10-19: Implemented US-02 user login using
  `prompts/12-implement-user-login.md`; the change was generated with AI and documented
  in the Catalan study guide.
- 2026-10-19: Implemented US-03 user profile using
  `prompts/13-implement-user-profile.md`; the change was generated with AI and documented
  in the Catalan study guide.
- 2026-10-19: Fixed the H2 user schema mismatch that prevented profile loading; the
  `User` model and development initializer now keep the `status` column aligned with
  profile queries, and the change is documented in the Catalan study guide.
- 2026-10-19: Fixed hash navigation and profile save error visibility in the frontend;
  route changes now re-render without a browser reload, and backend error messages are
  shown when profile persistence fails.
- 2026-10-19: Fixed local CORS configuration for profile updates by explicitly allowing
  PUT preflight requests, credentials, and frontend headers.
- 2026-10-19: Adjusted the frontend header so the ProTube logo appears small in the
  upper-left corner while the main content remains centered.
- 2026-10-19: Aligned the authenticated user's profile link and logout action with
  the compact logo header in the video catalog.
- 2026-10-19: Tuned the profile and logout action sizes so the username link has
  slightly more emphasis while the logout control remains compact.
- 2026-10-19: Adjusted registration form typography so field labels are more prominent
  and placeholder/help text is smaller.
- 2026-10-19: Raised frontend and backend test coverage to the required 90% minimum
  by covering navigation, form failures, profile authorization, validation, H2
  persistence, and credential branches.
- 2026-10-19: Fixed relative media URLs so video thumbnails and playback resolve
  through the configured media domain in both Vite development and Docker deployments.
- 2026-10-19: Kept video descriptions out of the catalog cards and displayed them
  only in the individual video detail view.
- 2026-10-19: Adjusted the video catalog to three cards per row on large screens,
  with larger thumbnails and compact titles while preserving responsive breakpoints.
- 2026-10-19: Reduced the duration text size in video catalog cards without changing
  the metadata sizing on the video detail page.
- 2026-10-20: Completed the hexagonal refactoring of authentication and profiles;
  controllers now depend on input ports, application services on output ports, and
  persistence/session adapters provide the infrastructure implementations. The
  backend test suite passes with the required 90% global coverage.
- 2026-10-19: Completed US-04 pagination using the approved
  `prompts/06-implement-video-catalog.md`; the backend now returns bounded pages and
  the frontend loads additional catalog pages on demand, documented in the Catalan
  study guide.
- 2026-10-19: Implemented US-06 video upload using
  `prompts/14-implement-video-upload.md`; authenticated MP4 uploads are validated and
  atomically published to the shared store with frontend error handling, documented in
  the Catalan study guide.
- 2026-10-19: Improved the video catalog and detail view responsive design using
  `prompts/15-improve-responsive-video-ui.md`; the frontend now uses a fluid,
  video-platform-style layout that adapts the navigation, cards and player to small
  screens, documented in the Catalan study guide.
- 2026-10-19: Polished the responsive frontend controls and form styling using
  `prompts/16-polish-responsive-frontend-design.md`; pagination, focus states,
  hover states and form fields now have a more consistent visual treatment.
- 2026-10-19: Implemented US-07 video metadata editing using
  `prompts/17-implement-video-metadata-editing.md`; owners can update title,
  description, tags and category through an authorized backend endpoint and the
  responsive video detail editor.
- 2026-10-19: Synchronized the catalog after metadata edits using
  `prompts/18-refresh-catalog-after-metadata-edit.md`; returning to the catalog now
  reloads the first page so changed titles are immediately visible.
- 2026-10-20: Completed the hexagonal refactoring of EPIC 4 (US-06 and US-07) using
  `prompts/05-hexagonal-vertical-slicing-backend.md`; upload and metadata editing now
  use input/output ports while filesystem, Jackson and multipart details remain in
  infrastructure adapters. The change is documented in the Catalan study guide.
- 2026-10-21: Fixed Docker video uploads by configuring the frontend Nginx proxy with
  the same 100 MB request limit as the backend; the change is documented in the
  Catalan study guide and Word export.
- 2026-10-21: Changed the video catalog ordering so newly published videos appear
  first, based on the uploaded MP4 modification time.
- 2026-10-29: Added hexagonal video view tracking for US-11; playback now records
  one persisted view per opened video through input and output ports, documented
  in the Catalan study guide.
- 2026-10-29: Implemented US-11 video analytics with
  `prompts/19-implement-video-analytics.md`; the analytics slice uses input and
  output ports, reads owner-scoped counters from the shared video metadata, and
  exposes an authenticated frontend analytics page documented in the Catalan study
  guide and Word export.
- 2026-10-29: Preserved the US-11 analytics block when owners edit video metadata,
  with backend coverage for retaining views, comments and likes.
- 2026-10-29: Implemented US-09 video comments using
  `prompts/22-implement-video-comments.md`; comments now use hexagonal ports, JDBC
  persistence, session-derived authorship, public retrieval and authenticated
  creation with frontend pagination and validation, documented in the Catalan study
  guide and Word export.
- 2026-10-29: Fixed the US-09 PostgreSQL compatibility issue using
  `prompts/23-migrate-legacy-comments-schema.md`; the comment schema initializer now
  migrates a legacy `text` column to `content` in place, preserves existing rows,
  detects conflicting dual-column schemas and applies constraints and indexes
  idempotently.
- 2026-10-29: Fixed US-09 comment timestamp rendering using
  `prompts/24-fix-comment-timestamp-format.md`; the frontend now parses the
  LocalDateTime array emitted by the REST API, remains compatible with ISO strings and
  displays a safe fallback for invalid or missing timestamps.
- 2026-10-29: Implemented US-08 video search using
  `prompts/21-implement-video-search.md`; the file-backed catalog now supports
  ranked, case-insensitive title, description and tag queries with paginated frontend
  results, documented in the Catalan study guide and Word export.
- 2026-10-30: Implemented US-10 comment replies and likes using
  `prompts/25-implement-comment-replies-likes.md`; replies now use parent comment
  relationships and likes are persisted per user through the hexagonal comment
  slice, documented in the Catalan study guide and Word export.
- 2026-10-30: Connected US-10 comment creation and replies to the video analytics
  counter through a dedicated hexagonal `VideoCommentPort`; replies are visibly
  indented below their parent comment in the frontend.
- 2026-11-01: Migrated video metadata, asset references, views and analytics to
  PostgreSQL using `prompts/27-migrate-video-persistence-to-postgresql.md`;
  Flyway now manages the schema, JDBC adapters implement the existing hexagonal
  output ports, development uses PostgreSQL, and an E2E integration test verifies
  metadata survives a backend restart. The change was generated with AI and
  documented in the Catalan study guide and Word export.
- 2026-11-01: Added Playwright E2E coverage using `prompts/26-add-e2e-tests.md`;
  the browser suite exercises registration, upload, search, playback navigation and
  comments through the Docker Compose stack while preserving the backend's hexagonal
  ports and adapters.
- 2026-11-01: Fixed the post-registration frontend session state so the E2E upload
  flow and authenticated analytics navigation use the same derived user state; the
  Playwright test now asserts that the upload form is rendered before filling it.
- 2026-11-01: Made the E2E video-detail title assertion exact so Playwright does not
  confuse the search-results heading with the selected video heading.
- 2026-11-01: Fixed Docker persistence by storing PostgreSQL in the ignored
  repository-level `postgres-data/` bind mount, so database records survive
  `docker compose down` followed by `docker compose up --build`.
- 2026-11-01: Fixed PostgreSQL comment persistence by binding UUID video
  identifiers as `UUID` values in `JdbcCommentRepository`; listing and creating
  comments now work with the migrated schema and the analytics view counts the
  persisted rows.
- 2026-11-02: Selected the video catalog adapter by environment; development uses
  `FileVideoCatalogAdapter` for the shared `video-store`, while production uses
  `JdbcVideoCatalogAdapter` for PostgreSQL persistence.
- 2026-11-02: Limited profile display names to 50 characters in both frontend
  and backend validation to prevent excessively long names from breaking the UI.
- 2026-11-02: Updated the authenticated frontend state after profile saves so the
  header greeting uses the saved display name while the username remains the
  public account identifier.
- 2026-11-02: Displayed the saved profile avatar beside the authenticated header
  greeting, with an initial-based fallback when no avatar URL is configured.
- 2026-11-02: Synchronized the existing own-profile avatar into the authenticated
  frontend state when the profile page loads, not only after saving changes.
- 2026-11-02: Made the Flyway video persistence migration compatible with databases
  created by older application versions; it now creates the comments table before
  creating the analytics view, so Docker startup no longer requires deleting the
  persistent PostgreSQL data directory.
- 2026-11-02: Configured Docker Compose to import the shared `video-store` metadata
  into PostgreSQL at startup; the production catalog now queries PostgreSQL while
  the `.mp4` and thumbnail binaries remain in the mounted file store.
- 2026-11-02: Documented the catalog repair in
  `prompts/30-import-video-store-catalog-to-postgresql.md`; the approved prompt
  records the idempotent metadata importer, PostgreSQL-backed catalog and separate
  physical media store.
- 2026-11-04: Raised backend coverage above 90% using the approved
  `prompts/10-enforce-global-coverage.md`; JDBC video adapters and the PostgreSQL
  video-store importer now have focused tests, with the AI-assisted change
  documented in this file and the Catalan study guide.
- 2026-11-09: Corrected the profile visibility checkbox layout using the existing
  frontend styling prompt; checkbox sizing is now independent from full-width text
  fields, with the AI-assisted change documented in the Catalan study guide.
- 2026-11-09: Prevented the production video-store importer from re-importing
  user-uploaded metadata as `VIDEO_GRABBER` records; the change is documented in
  the Catalan study guide.
- 2026-11-09: Required user video uploads to include a JPEG, PNG, WebP or GIF thumbnail
  using `prompts/32-require-upload-thumbnails.md`; the frontend validates and submits
  the image, while the hexagonal backend stores it atomically and persists its actual
  MIME type in PostgreSQL. The change was generated with AI and documented in the
  Catalan study guide and Word export.
- 2026-11-09: Restored the missing `auth_accounts` table for existing PostgreSQL
  installations with `V4__restore_auth_accounts.sql`; Google OAuth provisioning
  now has the schema required by `JdbcGoogleAccountAdapter`, documented in the
  Catalan study guide. This AI-generated fix uses the approved
  `prompts/31-implement-google-oauth-login.md` and is logged here.
- 2026-11-09: Google OAuth provisioning now calls `UserRepository.saveAndFlush()`
  before inserting the external account through JDBC, preventing PostgreSQL
  foreign-key failures caused by an unflushed JPA insert and avoiding aborted
  transaction lookups. The focused adapter test verifies this ordering.
- 2026-11-09: Implemented Google OAuth2/OIDC login and registration using
  `prompts/31-implement-google-oauth-login.md`; Spring Security now handles the
  authorization-code flow, provisions Google identities without unsafe email
  auto-linking, restores sessions through `/api/auth/me`, and the frontend exposes
  Google sign-in buttons. This change was generated with AI and documented in the
  Catalan study guide and Word export.
- 2026-11-09: Reviewed the Google OAuth implementation using the same approved
  prompt; Docker now redirects to the port-80 frontend by default and focused
  backend tests cover provisioning, conflicts, redirects and session restoration.
- 2026-11-09: Raised backend JaCoCo branch coverage above the required 90% for
  Google OAuth using the approved `prompts/10-enforce-global-coverage.md`; tests
  now cover null and blank identity inputs, OAuth provisioning fallbacks and
  authentication redirect failures.
- 2026-11-09: Fixed OAuth session creation after Google authentication by resolving
  the request-scoped session adapter lazily inside the callback; the security
  handler no longer tries to access request scope while Spring creates singleton
  beans.
- 2026-11-09: Stabilized OAuth session access by making `HttpSessionAdapter` a
  singleton backed by Spring's request-proxied `HttpServletRequest`; this avoids
  request-scope resolution errors in the Spring Security callback.
- 2026-11-09: Fixed OAuth callback session persistence by using the request
  supplied directly by Spring Security; this avoids relying on DispatcherServlet
  request attributes, which are not thread-bound during the security filter flow.
- 2026-11-09: Fixed the authenticated catalog header rendering the profile
  initial as literal text; the fallback initial is now evaluated as a React
  expression.
- 2026-11-09: Improved the Google OAuth buttons with a clear branded icon,
  white contrast styling, hover feedback and consistent sizing in login and
  registration forms.
- 2026-11-09: Fixed video rating persistence for PostgreSQL `SMALLINT` values by
  converting numeric JDBC results safely, and redesigned the rating control as
  an accessible star selector with clearer score and feedback states.
- 2026-11-09: Made rating persistence compatible with numeric file-catalog video
  identifiers as well as PostgreSQL UUID identifiers, and exposed actionable
  session, not-found and server errors in the frontend.
- 2026-11-09: Fixed the Flyway checksum mismatch caused by modifying the applied
  `V2__video_persistence.sql`; the original migration is restored and the comments
  schema normalization now runs through the new `V5__normalize_comments_schema.sql`
  migration without requiring database reset or `flyway repair`.
- 2026-11-09: Kept Google OAuth configured in the default `dev` profile while using
  harmless placeholder credentials when environment variables are empty, allowing
  local startup without disabling the OAuth integration.
- 2026-11-09: Implemented video ratings with the approved
  `prompts/35-implement-video-rating.md`; authenticated users can submit or update
  one rating from 1 to 5 per video, while the detail view displays the persisted
  average and count through the hexagonal video slice.
- 2026-11-09: Restored comment compatibility with numeric file-catalog video IDs;
  `V8__normalize_comment_video_ids.sql` converts legacy UUID comment references to
  text and the JDBC adapter binds all video IDs consistently, preventing PostgreSQL
  `uuid = character varying` errors.
- 2026-11-09: Fixed comment creation in the `dev` profile by selecting
  `FileVideoCommentAdapter` for file-catalog IDs and reserving
  `JdbcVideoCommentAdapter` for PostgreSQL UUID IDs; this prevents a false `404`
  after a comment was saved.
- 2026-11-11: Repaired the persistent Flyway checksum for `V2__video_persistence.sql`
  and added `V10__normalize_favorites_video_ids_safely.sql` for legacy databases
  where the `favorites` table is absent; previously applied migrations remain
  immutable and the Docker backend completes migrations without deleting data.
- 2026-11-11: Implemented user subscriptions using
  `prompts/38-implement-user-subscriptions.md`; authenticated users can subscribe
  to public profiles, unsubscribe, and view their subscribed users through the
  hexagonal backend slice and frontend subscriptions page. The change is documented
  in the Catalan study guide and Word export.
- 2026-11-11: Added the video-detail author subscription control; the author avatar
  and name now appear below the player with a profile link and Subscribe/Unsubscribe
  action using the existing subscription endpoints.
- 2026-11-11: Exposed the PostgreSQL video owner's public username in `VideoSummary`
  and used it as the video-detail fallback, so the author is shown by name rather
  than the generic `Author` label when profile loading is unavailable.
- 2026-11-23: Added Swagger/OpenAPI documentation using
  `prompts/40-document-swagger-openapi.md`; the backend now exposes a ProTube API
  title, version, contact, server URLs and a JSESSIONID session-cookie security
  scheme, with operation summaries on authentication, profile, video, comment and
  analytics endpoints. Swagger UI is enabled in development and disabled in the
  production profile used by Docker Compose. The change is documented in the Catalan
  study guide and Word export.
- 2026-11-23: Added process-local Caffeine caching using
  `prompts/41-add-caffeine-video-cache.md`; catalog pages, searches and video details
  are reused for up to five minutes, while successful uploads and metadata edits
  invalidate catalog and detail entries. PostgreSQL remains the source of truth.
- 2026-11-23: Configured SonarCloud static analysis using
  `prompts/42-configure-sonarcloud-quality.md`; CI declares source, test, Java binary
  and coverage paths, and the frontend now generates LCOV alongside JSON and HTML
  coverage reports. The scan runs only when the `SONAR_TOKEN` secret is available,
  preserving builds for contributors who have not configured SonarCloud.
- 2026-11-26: Refined SonarCloud source/test classification and coverage exclusions
  using the approved `prompts/42-configure-sonarcloud-quality.md`; E2E specs are now
  classified as tests, while tooling, configuration, bootstrap and generated support
  files are excluded from coverage without excluding application source.
- 2026-11-26: Hardened the SonarCloud workflow and runtime paths using the approved
  `prompts/42-configure-sonarcloud-quality.md` and the SonarCloud quality task;
  workflow actions are SHA-pinned, npm lifecycle scripts are controlled, dynamic
  frontend IDs are allowlist-validated, email validation resists excessive
  backtracking, and both Docker images use non-root runtime users.
- 2026-11-26: Improved password-salt generation and asynchronous frontend behavior
  for the SonarCloud quality task; `SecureRandom` is reused, email validation uses
  bounded-backtracking patterns, fire-and-forget promises are explicit, and test
  setup awaits language reset with Axios promise mocks.
- 2026-11-26: Renamed the registration email and username patterns to
  `EMAIL_PATTERN` and `USERNAME_PATTERN` for unambiguous record-field validation;
  the change is part of the SonarCloud quality task and documented in the study guide.
- 2026-11-26: Expanded backend and frontend regression coverage using the approved
  `prompts/10-enforce-global-coverage.md`; tests cover file-publication cleanup and
  thumbnail variants, metadata update and JDBC profile mapping, password-hash
  failures, stale asynchronous responses, upload validation, comments, profiles and
  language selection. The AI-assisted test changes are documented in the Catalan
  study guide and Word export.
- 2026-11-26: Made the SonarCloud scan depend on a job-level token-presence flag while
  keeping the token itself scoped to the scan step; this preserves optional scans
  while ensuring configured CI secrets can enable analysis. Uses the approved
  `prompts/42-configure-sonarcloud-quality.md`.
- 2026-11-30: Fixed the CI failures after the QA review with the approved
  `prompts/43-fix-qa-review-defects.md`: E2E uploads now send a minimal valid MP4 and PNG
  generated by `e2e/tests/media.ts`, the OAuth redirect only uses configured origins
  matched by port and fixed error messages, and the translation catalog is excluded from
  SonarCloud duplication detection. Documented in the study guide.
- 2026-11-30: Made the ProTube header logo a link back to the catalog home page with
  hover and keyboard-focus states, covered by an App route test. Documented in the study guide.
- 2026-11-30: Reorganized the authenticated catalog header with the approved
  `prompts/43-fix-qa-review-defects.md`; menu items no longer wrap their labels and the
  whole menu moves to its own row when space runs out. Documented in the study guide.
- 2026-11-30: Fixed the defects of the exploratory QA review using
  `prompts/43-fix-qa-review-defects.md`; `V11__restore_missing_v1_tables.sql` restores
  favorites, subscriptions and preferences on Flyway-baselined databases, OAuth returns
  to the configured frontend origin of the callback, blank passwords, non-http profile
  URLs and fractional ratings are rejected, uploads are validated by their magic bytes
  and store the MP4 duration, and the frontend translates API messages, syncs
  `<html lang>`, fixes misleading subscription errors, contrast, control styles, text
  overflow, the own-profile subscribe button and the anonymous profile route. The
  AI-generated change is documented in the Catalan study guide and Word export.
- 2026-11-28: Fixed CI E2E video uploads on fresh checkouts using the approved
  `prompts/26-add-e2e-tests.md`; the backend container now prepares the mounted
  media directory before starting Java as the non-root `app` user. The change is
  documented in the Catalan study guide and Word export.
- 2026-11-30: Prepared `docs/DELIVERY.md` from the approved
  `prompts/44-prepare-delivery-checklist.md`; implementation and coverage claims
  cite repository evidence, while team details and Agile activities are left for
  confirmation. This AI-generated documentation change is logged here.
- 2026-11-30: Updated the team member names and TecnoCampus email addresses in
  `docs/DELIVERY.md` using the approved `prompts/44-prepare-delivery-checklist.md`;
  pending member emails were removed and Marc Lopez was included. This
  AI-generated documentation change is logged here.
- 2026-12-01: Improved frontend color contrast using the approved
  `prompts/39-implement-frontend-accessibility.md`; light-theme secondary text,
  links and keyboard focus are more legible from the initial render, while dark
  mode keeps its own accessible colors and form buttons retain readable contrast.
  The change is documented in the Catalan study guide and Word export.
- 2026-12-01: Fixed unreadable profile text on the dark profile panel using the
  approved `prompts/39-implement-frontend-accessibility.md`; profile headings,
  form labels, username text and avatar initials now use light colors scoped to
  that panel, including when the overall site is in light mode. Documented in
  the Catalan study guide and Word export.
- 2026-12-03: Refined the catalog header, theme toggle and video cards using the
  approved `prompts/16-polish-responsive-frontend-design.md`; the desktop catalog
  starts closer to the language selector, the theme button shows a moon or sun
  icon while retaining its accessible label and pressed state, and video cards
  gain a clearer surface and hover treatment. Added the SonarCloud project link
  and quality-gate screenshot to `docs/DELIVERY.md`. Documented in the Catalan
  study guide and Word export.
- 2026-12-03: Refined the catalog controls using the approved
  `prompts/16-polish-responsive-frontend-design.md`; the theme toggle now shows
  only its accessible moon/sun icon, and the language selector and search control
  use a coordinated pill and primary-button style. Documented in the Catalan
  study guide and Word export.
- 2026-12-03: Removed the SonarCloud screenshot from `docs/DELIVERY.md` after it
  failed to render; the project link and reported quality metrics remain, and
  future screenshots must be checked in the delivery document before embedding.
- 2026-12-11: Fixed the final E2E CI failure using the approved
  `prompts/43-fix-qa-review-defects.md`; the header now reserves enough height for
  the absolutely positioned logo, so it no longer overlaps the video-detail
  return link. The existing Playwright flow covers the navigation and the fix is
  documented in the Catalan study guide and Word export.
