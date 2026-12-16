# AI usage log

How AI was used on the Steelsight ERP. The full conversations are in the transcripts for [4 November](../transcript/4-11-2026.md), [5 November, including the session that ran past midnight](../transcript/5-11-2026.md) [6 November](../transcript/6-11-2026.md), [9 November](../transcript/9-11-2026.md), [16 November](../transcript/16-11-2026.md), [17 November](../transcript/17-11-2026.md), [21 November](../transcript/21-11-2026.md), [23 November](../transcript/23-11-2026.md), [24 November](../transcript/24-11-2026.md), [25 November](../transcript/25-11-2026.md), [30 November](../transcript/30-11-2026.md), [1 December](../transcript/1-12-2026.md), [2 December](../transcript/2-12-2026.md), [8 December](../transcript/8-12-2026.md), [10 December](../transcript/10-12-2026.md), [11 December](../transcript/11-12-2026.md), [14 December](../transcript/14-12-2026.md) and [15 December](../transcript/15-12-2026.md). The 17 November session was opened in the detection app's folder, and the 21 and 23 November sessions in the ERP's; all three changed both programs, as did the first 30 November session and the second 1 December session. Only their ERP work is logged here, and the detection work is in that repository's `chatlog/detection-ai-log.md`.

| | |
|---|---|
| Tool | Claude Code (Opus 5.5) |
| Dates | 2026-11-04 to 2026-12-15 (three sessions ran past midnight) |
| Branch | `feature/erp-backend` |

## Summary by request

Times are UTC+7.

### 2026-11-04

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 13:57 | Add models and repositories for the new database design | Flyway schema, check-in and face embedding models, integrity rules, integration tests | `06cf814` |
| 14:52 | Commit, then build the services | Service layer with permission and scope checks | `5588b25` |
| 16:49 | Add login, ticket zone and photo, and the database design document | Login, first admin bootstrap, ticket zone and photo, design document | `aa33c4c` |
| 17:15 | Add pages and redo the database design document in a set format | Worker pages, plus `docs/database-design.md` | `43a03df` |
| 20:23 | Build the HSE and manager pages, and refactor using Generic OOP | HSE and manager pages, generic repository lookups, status rules on entities, shared controller base class | `9d5f3d2` |
| 21:13 | Add paging, a check-in version column, and late and early tags | Paged lists, version column, attendance tags, a late threshold per team | `9ffc888` |
| 21:37 | Cap make-up time and close unfinished visits after the day ends | 17:15 limit, replaced automatic check-out function | `14e030d` |
| 22:02 | Decide on DTOs and create these logs | Advice to skip full output DTOs for now, this log and the transcript | `0ce8d08` |
| 22:07 | Fix the database password error when starting the app | Local `steelsight-db` Docker database on port 55433, and `.env` pointed at it | Not in git |
| 22:33 | Add sample data, keep the logs up to date, and commit | `scripts/dev-sample-data.sql`, loaded locally and checked for each role | `0ce8d08` |
| 22:39 | Build a schedule grid | Shifts page shows people by day, with weekly hours and add-shift cells; screenshots checked on desktop and phone | `3fa57be` |

### 2026-11-05

The developer committed all of this day's work together at 23:47.

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 13:30 | Add console logging, and look into the missing REST API | Request, error and sign-in logging with a shared request ID; advice to skip REST until something needs it | `0f3611f` |
| 13:50 | Consider moving to Next.js, React and Tailwind on Vercel | Advice against it for now, with the costs and when it would be worth doing | None |
| 14:05 | Make the pages less basic, using Odoo as the reference: sidebar, informative dashboard, dark and light mode, Vietnamese and English | Sidebar layout, new dashboard, both themes, both languages, Tailwind styles, pages that update without a full reload through `htmx` | `0f3611f` |
| 15:47 | Worker timetable grid, safety scores with notifications, wider manager and HSE access, and a REST API for detection alerts | Weekly worker grid, calculated safety score, warning, danger and HSE notifications, `/workers`, `/safety/shifts`, own-team ticket limits for managers, `POST /api/v1/detection/alerts` | `0f3611f` |
| 00:09 (6 Nov) | Update this log and write the transcript | This log update and `transcript/5-11-2026.md` | `bc53de5` |
| 00:19 (6 Nov) | Remove the password default and commit the logs; asked whether to deploy, build CI/CD and move to Supabase | Password default removed, and an approved plan: fix deployment gaps, move to Supabase, add a small GitHub to Render pipeline | `bc53de5` for the password and logs |
| 00:21 (6 Nov) | Carry out the deployment plan | `Dockerfile`, `prod` profile, health check, sign-in limit, Supabase photo storage, GitHub Actions pipeline, `docs/deployment.md` | `d4f978f` |
| 00:31 (6 Nov) | Update the log and transcript for the night | This update | `d4f978f` |
| 09:29 (6 Nov) | Update the database design document, check for a notification dropdown and the diagram, and write a tech stack matrix | `docs/database-design.md` section 1.6 for the 3 new tables; no dropdown found, since the bell links to a page; diagram updated; `docs/tech-stack.md` | `d4f978f` |
| 09:36 (6 Nov) | Change the tech stack's connections into a protocol and port table, and show GitLab CI/CD as the pipeline with GitHub only testing for now | Protocol and port table; GitLab CI/CD rows, with GitHub Actions as testing for now | `d4f978f` |
| 11:24 (6 Nov) | Check why an admin can't upload a face photo when creating or editing an account | Found that no page creates accounts at all, and only name, email and phone could be edited | None |
| 11:29 to 11:44 (6 Nov) | Plan admin account management, and then stop managers editing anyone | Approved plan, then built: create account, role, team, active status, password reset, face photo upload with enrolment status, delete, own password change, forced change after an admin sets a password, admin-only editing | `94a2c3c` |
| 15:09 (6 Nov) | New rules: one leader per team, leaders plan only their team's shifts, only admin changes workers, leaders export a monthly Excel report for accounting, and tickets go to HSE for safety or to admin for everything else | Ticket routing to HSE or admin with a new leave request category, team setup for admins with one team per leader, and a monthly `.xlsx` report of safety scores, violations, attendance and no-shows | `94a2c3c` |
| 15:37 (6 Nov) | Set up a Docker registry, to get an image URL to give Render | The workflow builds and pushes `ghcr.io/owochiii/steelsight_erp` and deploys that commit's tag through Render's deploy hook; image built and started locally | `94a2c3c` |
| 15:47 (6 Nov) | Commit and push | Commit `94a2c3c` with the day's work; the push failed because WSL has no GitHub sign-in | `94a2c3c`, pushed later from Windows and merged in PR #1 |
| 15:50 (6 Nov) | Write today's log and transcript | This update and `transcript/6-11-2026.md` | `f005861` |
| 16:09 (6 Nov) | List the environment the app and Supabase need | The required and optional variables for Render and local use, the Supabase setup, and what the detection service needs | None |
| 16:11 (6 Nov) | Make a `.env.example` with those | `.env.example` with local defaults, Render values as comments, and the detection service's settings | `f005861` |
| 16:29 (6 Nov) | Fix a start-up error: `Driver org.postgresql.Driver claims to not accept jdbcUrl` | The Supabase URI had the username and password inside it, which the JDBC driver refuses, and still held the `[YOUR-PASSWORD]` placeholder; split it into `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` | Not in git |
| 16:37 (6 Nov) | Write the docs and transcript | The database URL format and `.env.example` added to `docs/deployment.md`, this log and `transcript/6-11-2026.md` brought up to date | `f005861` |
| 16:59 (6 Nov) | Write a tutorial for using the app: signing in as admin, creating accounts and so on | `docs/user-guide.md`, by role, using the app's own labels and routes | `f005861` |
| 17:08 (6 Nov) | Didn't understand the detection service part of `.env.example` | Explained that those lines are comments for the separate Python service, and offered to move them into `docs/deployment.md`; no answer yet | None |
| 21:01 (6 Nov) | Read the whole codebase, split it by module, and write the ADR, TDS and Test-Spec from the templates in `00_policy/` | 9 modules; `02_design/MODULE-MAP.md` with the module split, business rules, user stories and 12 gaps; 24 ADRs in `02_design/adr/`; a TDS per module in `03_implement/`; a Test-Spec per module in `04_testing/`, mapping all 244 existing tests | `8611bf3`, committed by the developer |
| 22:16 (6 Nov) | Write today's log and transcript | This update and the rest of `transcript/6-11-2026.md` | Not committed |

### 2026-11-09

The developer committed this day's work, with their own attendance and report changes, as `23e5929` on 12 November, then added `8f9d2f1` (sign-ins that race a password change are refused) without Claude.

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 16:34 | Find the API the detection server calls for violation alerts, and suggest how to secure it | Located `DetectionAlertController`, found it was already guarded by an API key, and listed the remaining ways to abuse it | None |
| 16:39 | Add rate limiting and stop fake alerts silencing real ones; suggest JWT and other security | `ApiLimiter`, a quiet period per registered camera, delayed or future alerts kept without notifying, upper limits on counts; advice against JWT | `23e5929` |
| 16:46 | Run a full security review of the pages and permissions | Review of every route and its service checks, plus a temporary test of routes as a worker: no critical or high findings, 2 medium, 5 low | None |
| 16:51 | Fix the three top findings | Password changes end other sessions, `check_in_correction` history table (`V12`), Swagger library removed | `23e5929` |
| 16:59 | Add the history section, and write the log and today's transcript | Change history on the visit edit page in both languages, this update and `transcript/9-11-2026.md` | `23e5929` |

### 2026-11-16

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 21:12 | An oversized photo upload opens a JSON page instead of showing the error; check every error a user can make by breaking a rule | Found the cause (Tomcat refused the upload, the CSRF check then failed, and Spring Boot's `/error` answered JSON to htmx). The 5 MB rule moved into the app with a browser check first; `PageErrorController`, `MultipartLimitFilter`, `SamePage`; failed POSTs go back to their page; stale edits keep the form; report refusals go back to the Team page; line breaks counted once; `ErrorPagesTest`, `MultipartLimitFilterTest`, `TextTest` | Not committed |
| 21:38 | Docker is running, check it | Full suite run: 2 test expectations corrected, then 282 tests passed | Not committed |
| 21:48 | Write the log, today's transcript, and the design, implementation and testing documents for anything new | `ADR-025`, ADR-006 amended, `MODULE-MAP.md` (BR-PLT-009 and updated rules), 8 TDS and 4 Test-Specs updated with changelog entries, this update and `transcript/16-11-2026.md` | Not committed |

### 2026-11-17

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 09:56 | Asked whether Claude could change the ERP so a worker has more face photos for better recognition, and whether that needs another column | No new embedding column: migration `V14` adds `face_embedding.pose` (FRONT, LEFT, RIGHT) with one row per angle; `FacePose`, repository and `UserService` angle methods, `/team/{id}/face/{left\|right}` routes, an "Extra angles" section on the account edit page in both languages, photo clean-up on delete; 5 new tests | Not committed |
| 10:16 | `TranslationsTest` failed: 4 new messages had no Vietnamese translation | The 4 `msg.*` keys added to `messages_vi.properties` | Not committed |
| 10:21 | Pasted a CodeRabbit review; check each finding against the code before fixing | Two real races fixed with a `SELECT … FOR UPDATE` lock on the worker (`requireForUpdate`) in `changeFaceAngle`, `removeFaceAngle` and `softDelete`; the report page's flash message now saved under the same path as its redirect; the translations finding was already fixed | Not committed |
| 10:27 | Docker is running, run the full suite | 284 tests passed | Not committed |
| 13:46 | Write the logs, transcript and documents, in step with the ERP documents | `ADR-026`; ADR-011, `MODULE-MAP.md` (BR-ATT-009, new BR-ATT-011), the ATT and IAM TDS and Test-Specs, `docs/database-design.md` and `docs/user-guide.md` updated; this update and `transcript/17-11-2026.md` | Not committed |

### 2026-11-21

This day's ERP work was committed in `b6bbb9a` on 23 November, together with that day's work.

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 12:58 | The ERP and detection app added tables, so update `docs/database-design.md` | Checked V1–V14 column by column against the document: already up to date. The detection app's new tables are in its local SQLite file, not the shared database | None |
| 13:07 | Read the SRS (Report 3, `.docx`) and say what both programs have, miss, or have extra | Review of the 78 use cases and BR-01 to BR-46: done, missing, built differently (10 rows), extra, and a suggested order | None |
| 13:21 | Make auto-close and the ticket categories match the SRS, merge both category lists, skip recorded video, add Telegram for check-ins and monthly schedules | `V15` (open visits close 2 h after the shift ends), `V16` (Attendance correction, Personal information update, Other, handled by Admin), ADR-013 amendment, ATT TDS and Test-Spec, `docs/database-design.md`; a view on the zone-to-team idea | Not committed |
| 13:35 | Docker Desktop is on, run whatever tests are needed | Full suite: 285 passed; a V16 test added to `TeamsTicketsAndReportTest` | Not committed |
| 13:49 | Build Telegram, leave the zone fallback out, and make sure the gate workflow works: account and face, vector in the detection app, face scan with PPE, the name or missing PPE spoken | `V17` (`app_user.telegram_chat_id`, `telegram_link_code`, `schedule_notice`, read grant for detection); `TelegramBot`, `TelegramStore`, `TelegramNotices`, `TelegramLinks`, `ScheduleNoticeService`; webhook, link and unlink, a Telegram card on the home page, "Send … schedule on Telegram" on the Shifts page; messages for visits entered or corrected by hand and for shift changes; 10 tests. The gate workflow and gate Telegram messages are in the detection log | Not committed |
| 15:36 | Update the chat log and transcript | This update and `transcript/21-11-2026.md`, in both repositories | Not committed |

### 2026-11-23

The developer committed the work up to 22:15 as `b6bbb9a` at 22:23, and the QR code as `a6b9302` at 22:44. That commit also took in the 21 November work (V15 to V17) and the SRS `.docx`.

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 12:47 | Compare the ERP with the SRS (23/11 revision) and check the requirements and workflows | Review: what matches, 11 areas where the code contradicts the SRS, what isn't built (no scheduled jobs at all, month lock, overtime, ticket workflows, Zones and Settings pages), the 14 workflows end to end, and old SRS rule numbers cited in uncommitted migrations | None |
| 13:03 | Remove Telegram, and match the SRS for ticket handling | `V19` drops `telegram_link_code` and `app_user.telegram_chat_id`; the Telegram package, controller, panel and settings removed; the schedule button moved to `/shifts/schedule` on Zalo. `V20` sends every ticket to the Admin, lets the Admin decide disputes, stops anyone handling their own ticket, and lets team leaders read and comment on their team's tickets | `b6bbb9a` |
| 13:25 | Test every SRS requirement and workflow, match the SRS as closely as possible, change zones to several cameras owned by a team, and check how the report handles violations | `V21` (violation review lifecycle, suggestions, zones with a kind and owning team, 5-point score with levels 0–3, `monthly_score`, `month_lock`, notification deliveries, company settings, export log, `job_run`) and `V22` (shift kind and reason, Incomplete flag, `pending_overtime`, the five SRS ticket categories, ticket participants). New and rewritten services, controllers and pages: Review Queue, My and Team Attendance, Pending Overtime, Zones, Company Settings, Monthly Report; `JobScheduler` and `SiteJobs`; the Zalo dispatcher with retries; translations, with SRS message texts in Vietnamese. The report now lists every confirmed violation, reminder and stranger | `b6bbb9a` |
| 19:23 | Continue after the usage limit | `SrsViolationReviewTest`, `SrsTicketRulesTest`, `SrsShiftsAndJobsTest`, `SrsWorkflowTest`, `srs/ShiftAttendanceTest`; `04_testing/SRS-TRACEABILITY.md`; `docs/detection-app-contract.md`; 380 tests pass | `b6bbb9a` |
| 20:15 | Can Claude reach the detection app's folder | Found at `/mnt/d/SteelSight_Demo/steelsight-demo`; nothing breaks against V19–V22, with a list of what it still does the old way | None |
| 20:32 | Update the desktop app to match the SRS | Done in the detection app; see its log. On the ERP side, the contract and traceability docs record it | `b6bbb9a` for the ERP docs |
| 21:18 | Claude's opinion of the SRS | Review: testable rules and IDs are its strengths. Problems: the zone model is out of date, BR-46 and BR-47 will rarely give a suggestion, BR-42 can't be expressed with two camera roles, tracking assumptions aren't stated, ticket ownership is easy to misread, facts are repeated | None |
| 21:31 | How Zalo works, what happens to someone with no shift who walks on site, and how a worker's shift gets marked done | Zalo was tested only against a fake bot, with a 15-minute test plan. A check-in with no shift is recorded with no pay and no alert. Shift `COMPLETED` was set only by hand and nothing read it | None |
| 21:34 | Make shift completion automatic; manual steps only where the Admin has to decide | The hourly job, and the 23:00 job as a backstop, mark ended shifts `COMPLETED`, skipping cancelled shifts and locked months. The "Mark completed" button, endpoint and `ShiftService.complete()` removed. Home page counts fixed; 381 tests pass | `b6bbb9a` |
| 21:55 | Add the Zalo bot to `.env.example` | `ZALO_BOT_TOKEN`, `ZALO_BOT_LINK`, `ZALO_WEBHOOK_SECRET`, `ZALO_WEBHOOK_URL`, `APP_BASE_URL`, `SUPABASE_EVIDENCE_BUCKET`; the same in `docs/deployment.md`; a wrong variable name fixed in a `ZaloBot` comment | `b6bbb9a` |
| 21:59 | Is the webhook secret Zalo's secret token | Yes: you make it up, the ERP registers it, and Zalo sends it back in a header the ERP checks | None |
| 22:02 | Which webhook URL goes in the Zalo bot settings | `https://<service>.onrender.com/zalo/webhook`; the ERP registers it on start-up if the variables are set; a tunnel is needed for local testing | None |
| 22:05 | Update the docs again, and the tech stack now that OCR is gone | `docs/tech-stack.md` (EasyOCR gone; Flyway V1–V22, 30 tables; jobs, Zalo, evidence bucket, uptime monitor added), user guide sections for Zalo and the SRS worker rules, a note at the top of the PPE TDS; the detection repo's docs and copies (in its log) | `b6bbb9a` |
| 22:15 | Is the branch ready to merge to `master` | Mostly: `mvn verify` passes 381 tests and no secrets are in the changes. The stale stylesheet was rebuilt. Commit first, back up Supabase and check its Flyway history before merging, and deploy the ERP before the new desktop app | `b6bbb9a`, committed by the developer |
| 22:30 | Send Zalo messages by phone number instead of a link code, with the phone required | Not possible with the Zalo Bot Platform; phone-number sending needs a verified Official Account and paid ZBS templates. Suggested keeping the code and adding the QR | None |
| 22:32 | Do both: phone required and the QR | Phone was already required on the forms and in the service; a hint added. Inline SVG QR of the bot link on the Admin's account page and the worker's Dashboard, using `io.nayuki:qrcodegen:1.8.0`; `QrCodesTest` and two page tests; 385 tests pass | `a6b9302` |
| 22:54 | Explain the workflow for registering a worker and linking Zalo | The steps from the code: account, first link code and QR, face photo queue, scanning and sending the code, the bot's reply, and what can go wrong | None |
| 23:01 | What the Zalo bot sends; the base requirement is check-in and check-out | Found that check-in and check-out notices were never created. `V23` adds triggers on the detection app's check-in writes; `CheckOutHours` fills in paid hours before each Zalo send; 3 tests, 388 pass. A full list of what the bot sends | Not committed |
| 23:13 | Write the transcript and chat log | Not done: the usage limit was reached. Written on 24 November as this update and `transcript/23-11-2026.md` | Not committed |

### 2026-11-24

Nothing from this day is committed yet.

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 10:15 | Write the chat log and the previous session's transcript | `transcript/23-11-2026.md` and the 23 November entries in this log. The 23 November session hit the usage limit before writing them. Copied to the detection repo, with that day's desktop work in its own log | Not committed |
| 10:28 | How Zalo notices work; scanning the QR showed a string instead of opening the bot | The QR encodes `ZALO_BOT_LINK` unchanged, so the server's value isn't the bot's full `https://` link. Copy the link from Bot Creator's own QR, and regenerate the token if it was put in that variable | None |
| 10:34 | Render fails to start: `missing column [score] in table [notification]` | The database has V21, which dropped that column, but Render started an image from before the merge. CI for `febb2bf` passed and called the deploy hook. Fix: set the image URL to `:latest` and deploy, and don't roll back to an older image | None |
| 10:41 | How to link the bot | The 5 server variables, automatic webhook registration on start-up, the linking steps, and what each failure looks like | None |
| 10:42 | How to test the webhook | Three layers: `getMe` and `getWebhookInfo` against Zalo, a `curl` that pretends to be Zalo calling `/zalo/webhook`, and the real link while watching the log | None |
| 11:02 | Can one Zalo account be relinked to test other roles | Yes, after `/stop` or Stop Zalo notices. A notice is marked "not linked" at creation, so link first. Fake chat IDs via `curl` let other accounts count as linked | None |
| 11:04 | Does the bot have help, schedule and monthly check-in commands | Only the link code and `/stop`. Proposed `/help`, `/lich` and `/chamcong`, one line per shift, because Zalo shows plain text | None |
| 11:06 | Build all three, one line per day | `ZaloCommands`: `/lich [tuantoi]`, `/chamcong [thangtruoc]`, and the command list for `/help` or anything else; capitals, spaces and Vietnamese marks ignored; own data only, nothing for an unlinked chat. `SafetyScoreService.inMonth`; bot texts in both languages; 6 tests; user guide 6.6 (and the detection repo's copy); a "Team decisions" row in the traceability table | Not committed |
| 11:40 | Apply two CodeRabbit review comments | Both still valid. Check-out notices wait for their hours: `ZaloDispatcher` holds a CHECK_OUT back until `CheckOutHours.fill` has run, `fill` covers older waiting notices, handles each notice on its own, and gives "-" with a log warning when the hours can't be worked out. Long `/chamcong` replies are split at line ends into messages of at most 2,000 characters, totals first. 3 integration tests and `ZaloCommandsTest` (4) | Not committed |
| 13:43 | Docker is on, run the tests | `ZaloNoticesTest` 26 of 26; full suite 402 of 402 after fixing one test | Not committed |
| 13:53 | Write today's chat log and transcript | This update and `transcript/24-11-2026.md` | Not committed |
| 23:52 | The Zalo check-in and check-out messages should name the shift they start and finish, with its date and time, then write the logs | V24 (`shift_label()`, check-in and check-out triggers rewritten, older notices relabelled): "Chấm công vào lúc 07:52, bắt đầu ca T3 24/11 08:00–17:00." and "Chấm công ra lúc 17:05, kết thúc ca T3 24/11 08:00–17:00, số giờ làm N.NN.", with "(không có ca)" for a visit with no shift. Texts in both languages, `NoticeText` picks the no-shift wording, 2 new tests plus 2 updated, user guide 6.6, detection-app contract. The code was already in the working tree; this session checked and tested it | Not committed |
| 00:05 (25 Nov) | Make check-out complete the shift too | V25: a trigger on `check_in` marks the visit's SCHEDULED shift COMPLETED on any real check-out (gate, typed-in visit, correction, approved missing check-out), with the version raised; not for the system's close of a stale visit, a cancelled shift or a locked month. Shifts already checked out of are completed by the migration. The hourly job stays for shifts nobody checked out of. Coming back during the shift still attaches to it. 2 tests; shift page wording, user guide, traceability, database design | Not committed |

### 2026-11-25

Nothing from this day is committed yet.

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 11:02 | Check Report 4 (the Software Design Document) and its diagrams against the code and the detection app | Report 4 stops at the 4 November design (V1–V9): its package diagram, about 20 class names, the data dictionary (19 tables, where the schema has about 30), triggers, routes, authorization matrix and report sheets are out of date, and its detection app is the old Docker, EasyOCR and burst-alert design. The diagrams are draw.io drawings, not PlantUML from `03_implement`. Still right: the stack table, deployment and authentication | None |
| 11:21 | Check the new Report 3 against the code, title by title; the licensing is out of the detection app | Licensing confirmed gone. Diffed against the previous Report 3 from git: only 3.1.5 (the ERD, now 24 tables with columns), CR-23, the site-wide 5-minute late tolerance and two wordings changed, so every other title is as traced in `04_testing/SRS-TRACEABILITY.md`. The ERD doesn't match the schema: tables the SRS removes still existed, `zone.code` and the bonus percentages were missing, and many names and shapes differ. The new file's cover says September and its Record of Changes lost the 23/11 row | None |
| 11:30 | Write V26 and test it, then rewrite `docs/database-design.md` | V26: drops `ppe_vest`, `ppe_linking`, both `ppe_linking_id` columns, `safety_alert` and `team.late_after_minutes`; a fixed `zone.code` (GATE-IN, GATE-PPE, AREA-A …) given by a trigger and never changed. The alert endpoint and the vest and alert classes removed; the Zones page shows the code. Schema checks, a new zone-code test, the detection app's integration check updated. `docs/database-design.md` rewritten from the migrated schema (27 tables, 7 domains, a section on differences from the SRS); contract, deployment and traceability docs updated | Not committed |
| 11:51 | Write today's transcript and chat log, and one design document per title | `transcript/25-11-2026.md` (generated from the session file) and this update. New `docs/system-design.md`, `docs/detailed-design.md`, `docs/integration-design.md` and `docs/security-and-report-design.md`, following Report 4's titles and the code; `docs/database-design.md` was already rewritten. The detailed design points to the `03_implement` diagrams and says which are out of date (ATT, SCH, PPE, TKT, NTF, RPT). `docs/tech-stack.md` corrected (V26, 27 tables, no alert API). Found that team leaders can't see their own violations | Not committed |
| 12:34 | Make the design documents into Report 4 as Markdown, and check the `02_design`, `03_implement` and `04_testing` files brought from the detection repo | `Report4_Software_Design_Document.md`, assembled from the design documents in the docx's structure (Record of Changes, sections 1 to 5, renumbered, with a deployment diagram, the local outbox and file storage sections). The 38 detection files are identical to the detection repo's and no ERP file was replaced. The detection ADRs are current (vest decisions superseded by ADR-123), but the `STEELSIGHT-DET-*` TDS and Test-Specs date from 9 to 17 November and still describe vest numbers, the Telegram notifier and burst alerts; the Test-Specs name files that no longer exist (`steelsight/gate.py`, `records/notify.py`, `tests/test_vest_fix.py`, `tests/test_config.py`) | Not committed |
| 12:50 | Write the test documentation from the Report 5 template, using another project's Report 5 as reference, and keep it as close to the codebase as possible | `Report5_Test_Documentation.md` with every figure from today's runs: the ERP suite with JaCoCo attached from the command line (402 of 402: 80 unit, 315 integration, 7 automated SRS workflows; 89.2% of lines, 70.6% of branches) and the detection app's pytest suite twice (166 of 167, then 167 of 167; the failure is a flaky test in the unused vest OCR code). `04_testing/Report5_Unit_Test.xlsx` and `04_testing/Report5_Test_Report.xlsx` generated from the results by the new `scripts/report5_test_cases.py`, with 15 manual system scenarios marked not run. Seven defects listed, two open: team leaders can't see their own violations (a test asserts the old behaviour) and the clock-dependent workflow test | Not committed |
| 13:35 | Fix the team leader permission | V27 gives the MANAGER role `VIOLATION_READ_OWN`, so team leaders see their own violations and score and can appeal (SRS 3.1.3); reads stay own-only. `WorkerAccessPagesTest.managerStillCannotOpenViolationPages` replaced by a test of the SRS behaviour, including refusal of someone else's violation and the review pages. Full suite 402 of 402. Report 5 (DEF-01 closed, M11), the case sheets, the authorization matrix, database and system design, tech stack, traceability, Report 4 and the user guide updated; the user guide's late check-in rule (still the old per-team 15 minutes with make-up time) corrected to the fixed 5 minutes | Not committed |
| 14:07 | A step-by-step tutorial of every SRS workflow, with edge cases; and a button that generates a free employee code, drawing again if it's taken | **Generate** on New account (htmx, Admin only): `EmployeeCodes` gives the role's prefix and five random digits (WRK-48213), checks every account including deleted ones, draws again up to 50 times, then asks for a code by hand. `EmployeeCodesTest` (4, with scripted draws to force collisions) and a page test; full suite 407 of 407. `docs/workflow-tutorial.md`: setup, the 14 workflows with exact buttons, fields and messages, a "Try this" table of edge cases per workflow, and a rules reference. The user guide's account section rewritten (it allowed dots and underscores, an optional phone and WebP, and had no consent tick), and three unused late-rule labels removed | Not committed |
| 14:17 | A version to test run locally | `compose.local.yaml` (PostgreSQL 17 + pgvector on 55434 and the ERP built from the folder, local profile and storage, containers named `steelsight-local-*` so the developer's stopped `steelsight-db` on 55433 is left alone), `scripts/local.sh` (up, seed, logs, psql, stop, reset) and `docs/local-run.md`. `scripts/dev-sample-data.sql` rewritten for V27: it no longer ran (old category names, violations written as decided, steel-mill zones); now the tutorial's site with 13 accounts, visits with each attendance result, violations in every review state, an appeal with HSE asked, one ticket per category and pending overtime. Run for real: built, started, seeded; 5 roles signed in over HTTP and 17 pages checked; Generate answered in the running app. The stack is left running | Not committed |
| 14:58 | Make Report 4 diagram-first, like the reference report | `scripts/report4_diagrams.py` writes 61 PlantUML diagrams to `docs/diagrams/src`: architecture, layers, both package diagrams, deployment, a domain overview and an ERD per domain from `docs/database-design.md`, and per feature a class diagram whose operations and fields come from the Java source (it stops if a named method is gone), 24 sequence diagrams and 14 state diagrams. `scripts/render-diagrams.sh` renders them; `scripts/report4_build.py` rebuilds `Report4_Software_Design_Document.md` with numbered figures, Image Detail links, class specification tables and 58 numbered tables. The usage limit stopped the session at about 15:10, before rendering | Not committed |
| 17:39 | Continue (after granting one PlantUML download command) | PlantUML 1.2024.7 downloaded with the developer's one-off permission and a test diagram rendered; the generator's signature bug fixed. Rendering the 61 diagrams was left to the developer as one `!` command, since the permission covered only the test | Not committed |
| 17:46 | Render errors in four class diagrams (pasted) | Two generator bugs: real line breaks inside relationship labels, and class names with spaces used as aliases. Fixed for every diagram (escaped line breaks, safe aliases also in the relationships) | Not committed |
| 17:49 | All 61 rendered | Images reviewed: the domain overview was a tangle (an arrow per cross-domain foreign key), redrawn as one box per domain with 13 labelled arrows; two labels overlapped in the account lifecycle, fixed with a note. Re-rendered by the developer | Not committed |
| 17:53 | Can the images be inside the Markdown | They already are, as relative image links that resolve; the builder now also writes `Report4_Software_Design_Document.embedded.md` (11.5 MB) with every image as base64, for viewers without the image folder (not shown by GitHub or GitLab) | Not committed |
| 20:20 | Write today's chat log and transcript | `transcript/25-11-2026.md` rewritten for the whole day, and this update | Not committed |

### 2026-11-30

Work in the detection app (13:51 to 16:11, and 17:08 to 17:14) is logged in that repository and only listed here.

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 09:06 | Signing in to a deactivated account says the account doesn't exist rather than that it's locked | Explained why (Spring sends every failure to `/login?error`) and that a "deactivated" message shown before the password check would reveal which accounts exist | None |
| 09:09 | Implement it | `PasswordFirstAuthenticationProvider` checks the password first, then whether the account is active; a deactivated account with the right password goes to `/login?deactivated` with "This account has been deactivated. Please contact the Admin.", in both languages. A unit test and two login page tests | `26e5e8d` |
| 09:23 | Is the system, with Supabase and the detection app, microservices | No: a layered modular monolith (the ERP) and an edge app on the site laptop that share one database, with a sentence for the report | None |
| 09:55 | What `zalo_id` stores | The column is `zalo_chat_id`: the real chat ID Zalo sends when a person links to the bot, empty until linked; no seed data fakes it | None |
| 10:04 | Remove the face photo from New Account | The photo field and its handling removed; the photo is added on the edit page. Tests updated | `484afd2` |
| 10:13 | CI failure in `FacePhotoCleanupTest` (pasted) | The test still sent the photo with the New Account form; it now uploads it on the edit page | `0a3a675` |
| 10:33 | `POST /shifts` returns 400 for a team leader, and team leaders should only plan the morning or afternoon frame | Likely cause: New shift filled in tomorrow, in a week whose schedule was already sent. Team leaders now start on the first week they can still plan and get no **+** in sent weeks. `ShiftService` refuses anything but Morning (07:00–11:30) or Afternoon (13:30–17:30) from a team leader, on add, edit and Copy last week; the form shows a frame picker. Tests updated and added | `afbf39c` |
| 10:40 | Two more CI failures (pasted) | Both tests were written for the old behaviour: one used a sent week's **+** links, the other had a team leader plan custom times. A test that a sent week offers no **+** added | `1bf4843` |
| 11:16 | Search the Team page by name or code with role and team filters for the Admin, by name only for a team leader; check-in and check-out times on the shift page, including system-closed visits | Search and filters on the Team page, enforced on the server, kept across pages. An Attendance section on the shift page once it has started: status badges, each visit's times, "No check-out" and "Closed by the system at …", paid hours. Three page tests | `c8e7475` |
| 11:39 | What makes a shift completed or cancelled | Completed automatically at a real check-out (V25 trigger) or when it ends (hourly job); cancelled only by a person or when the account is deleted | None |
| 11:55 | Detection app: the gate screen says "Vui lòng nhìn vào camera" after 10 s without recognition; then always show it; then show a too-soon rescan on the gate screen | Built, then replaced by a fixed banner; the rescan banner says what was recorded and when to scan again | Detection repo |
| 13:00 | Detection app: the webcam freezes, deleting it hangs, the camera list is empty, another camera doesn't render | Windows refused to stream from the webcam; the delete hung in `CaptureWorker.stop()`, which now gives up after 3 s; the empty list was the app not running. The last problem cleared by itself | Detection repo |
| 13:51 | Detection app: no PPE detection on the face scanner, one save button for cameras, no gate type | Built | Detection repo |
| 14:21 | Detection app: "chấm công" only for people with a shift, check-in from 60 min before to 5 min after the start, check-out only after the shift end | Asked three questions, then built from the answers; the app reads shifts from Supabase | Detection repo |
| 15:36 | Detection app: rename cameras, and name alerts by zone | Built | Detection repo |
| 15:47 | Does a violation notify only the HSE Officers on shift, and everyone when nobody is | Yes, already: the V21 trigger `violation_alert_hse()`, covered by two tests. "On shift" means scheduled, in any zone, at the detection time | None |
| 15:52 | The HSE Zalo alert should give zone, missing item, time, suggested person if any, and the link below | Zone, item and time were right; "Gợi ý: -" was printed with no suggestion. The Zalo alert now has one item per line, the suggestion only when there is one (with its code), and the link last. `ViolationAlertTextTest` (4) | `d0cdf3d` |
| 16:07 | Detection app: camera tiles freeze when Supabase is unreachable while violations still count | The gate list held a lock while Supabase hung and used up the server's threads; fixed | Detection repo |
| 16:14 | Move the dismiss form on the violation page into a Dismiss button next to Confirm | Dismiss opens a `<dialog>` with the reason form; the browser confirm pop-up removed | `d0cdf3d` |
| 16:31 | Does the worker get zone, time, missing item, new score, bonus level and appeal deadline on Zalo, and office staff a reminder only | Yes, already (`ViolationService.tellPerson`), with existing tests | None |
| 16:33 | Does the report say what each bonus level means | The levels are there but not how a score becomes a level | None |
| 16:36 | Add the key under the table | Key under the Site summary table, read from `safety_policy`; a report test extended | `6c4e789` |
| 17:01 | An optional photo on the appeal form | The appeal ticket stores the photo (JPEG or PNG, 5 MB); it shows on the violation and ticket pages; it is deleted if the appeal is refused. Two page tests | `6c4e789` |
| 17:08 | Detection app: the camera lags when the ERP isn't connected | No queue or network call on the frame path; a frame-age figure added to each tile to find where the delay is | Detection repo |
| 17:36 | "This person already has a visit at that time" when approving an attendance error | Approve always opened the new visit form, even when a camera visit existed | None |
| 17:38 | Make Approve open the Correct form | `CheckInService.visitToCorrect` finds the visit (the one on the ticket, else the one matching the shift or gate time); the Correct form fills in the gate time and approves the ticket on save. A ticket test | `a570f26` |
| 17:44 | Is SRS 1.2.10 covered | Every step is built, but the 23:00 job only told visits it flagged itself, so visits the hourly job had flagged got no Zalo notice | None |
| 17:48 | Explain how it works | Step-by-step example | None |
| 17:51 | What "0 hours and To review" in step 7 means | Only a label after the explanation period; no ticket and no notice. Suggested different labels for "never explained" and "rejected", and listing unexplained shifts in the 07:00 summary | None |
| 22:07 | There is still a bug in the 1.2.10 Zalo notice | `SiteJobs.dayEnd` changed to tell every visit flagged in the last 25 hours that hadn't been told; a test where the hourly job flags first. This change didn't survive: the next morning only the test was in the working tree | Not kept |
| 22:15 | Docker is up, run the tests | The job and workflow tests passed; the developer stopped the check against the old code | None |

### 2026-12-01

Three sessions: 09:58 to 15:09, 15:15 to 16:52, and 21:39 for these logs. The developer committed the one-Admin work and the morning's logs in `73ad687` at 15:14, the 15:16 to 16:24 work in `fab19d6` at 16:25, and the reset script and review fixes in `07b5abd` at 16:46. Work in the detection app (16:00 to 16:09) is logged in that repository and only listed here.

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 09:58 | How to test the 1.2.10 Zalo fix on production | The fix wasn't in the code; only its test was. Explained the bug and a test plan | None |
| 10:00 | Fix it and run the tests | V28 adds `check_in.incomplete_notified_at`; the 23:00 job tells every flagged visit not told yet and sets it. Visits flagged more than 3 days ago are marked as told. Full suite 423 of 424; the failure came from `a570f26` | `1879ef3` |
| 10:11 | Check SRS 1.2.11 meanwhile | The rules match, but the SRS example counts pending overtime from the shift end while the code counted from the end plus 20 min; the 07:00 Zalo message gives a count, not a list; the Vietnamese text says hours instead of records | None |
| 10:19 | SQL for a test visit with no check-out for EMP-03175 | An insert for a shift and a visit, with what happens next and cleanup | None |
| 10:23 | CI failure (pasted) | The test from `a570f26` compared a check-out with seconds to one saved in minutes; it now compares to the minute | `3145314` |
| 10:37 | Does flagging send anything | No; only the 23:00 job. SQL to check V28 is deployed and to insert a notice by hand | None |
| 10:57 | Is 1.2.10 a scan at 23:00 and a notice at 00:00 | No: flagged within the hour, told at 23:00; Explain works from the flag | None |
| 11:13 | Warn the Admin in the web ERP 20 min after a shift ends with no check-out; scan at 23:00; tell the worker at 00:00 | V29 (`open_warned_at`, web-only `OPEN_VISIT`), a check every minute, the `incomplete-notices` job at 00:00. Full suite 426 of 426 | `4ca54d4` |
| 11:24 | Only a notification, and a dashboard | Explained the once-a-minute check; suggested a home card | None |
| 11:26 | Add the card, and update it without reloading | A home card refreshed by htmx every 30 s (`GET /home/not-checked-out`); polling chosen over a WebSocket. Full suite 427 of 427 | `4ca54d4` |
| 11:33 | Only the Admin sees the card; HSE deals with PPE violations only | Gated on `SHIFT_UPDATE_ALL` | `4ca54d4` |
| 11:38 | Do permissions match Reports 3 and 4 | Yes; HSE keeps the Attendance List and Form (SRS 3.1.3, UC-15); Report 4 still has the old ticket rule | None |
| 11:48 | Test 1.2.10 now with SQL | Steps with SQL, re-running the 00:00 job by deleting its `job_run` row | None |
| 12:03 | Step 2 found no row, step 3 showed no rows | Step 1 had inserted nothing; queries to find out why and to read `job_run` | None |
| 12:05–12:06 | How to know step 3 worked; it said `told=1` | Queries for the job result, the told time, the notice and its Zalo delivery; `told=1` confirmed the job | None |
| 12:32 | Ask HSE and HSE facts only on PPE tickets; put the HSE Officer on duty first | Built for PPE appeals only, with the officer on duty preselected | Replaced at 13:25 |
| 12:43 | Stay as close to SRS (5) as possible; what makes overtime different from a forgotten check-out, and overtime longer than 4 hours | A plan and three questions | None |
| 13:25 | Long overtime exactly as the SRS; pending overtime from the shift end; 1.2.10 back to the SRS with a small flag | Ask HSE and HSE facts back for appeals and attendance errors, the on-duty officer first. V30: removes V29's notices and column, restores the delivery trigger, adds `visit_end()` so an overtime shift continues a visit, and makes `close_stale_check_ins` use it. Worker told at 23:00 again; a "No check-out" badge in the home roster. Pending overtime starts at the shift end (1.58 h example); the attendance calculator gives an overtime shift the visit that runs into it. Full suite 429 of 430, the failing test fixed | `51ec280` |
| 13:49 | A worker has one shift a day, and lunch is a shift end | `visit_end()` limited to overtime shifts; a test that a later regular shift doesn't hide a forgotten check-out | `51ec280` |
| 14:08 | Admins can delete other Admins; a super admin, and how to recover its password | Asked two questions; the developer chose to clarify | None |
| 14:15 | One Admin account only, no role can add ADMIN; how the Admin recovers a password | Three questions: the Admin opens no tickets, other Admins are deactivated, and recovery by emailed OTP to be researched first. V31 deactivates other Admins (only while an active ADMIN exists) and removes `TICKET_CREATE` from the Admin role; ADMIN is out of the role list and refused on create and role change; ticket buttons hidden; the queue gets its own category list; `ADM02` removed from the sample data. `OneAdminAccountTest` (4) and the tests that assumed two Admins updated. Full suite 435 of 435 | `73ad687` |
| 15:04 | Suggestions for Admin password recovery | Email for a forgotten password, a reset from Render for a hacked account, and protecting the email address | None |
| 15:07 | What Odoo does | An emailed reset link, admins resetting users, and a server-side reset for a locked-out admin | None |
| 15:09 | Write today's and yesterday's docs and transcripts | `transcript/30-11-2026.md`, `transcript/1-12-2026.md` and this update | `73ad687` |
| 15:16 | `/impeccable init`: product context for design work | Three questions (audience, scope, field use). `PRODUCT.md` for the web ERP only: the four roles and the current rules, the demo panel first but holding up as if a real site used it, plain wording, Vietnamese first, readable on a phone outdoors. Noted that `docs/user-guide.md` still offers Admin as a role | `fab19d6` |
| 15:21 | `/impeccable hooks on` | The design hook on in `.impeccable/config.json`; explained that `hooks status` says "not wired" because the plugin ships its own hooks | `fab19d6` |
| 15:24 | SRS 1.2.11 has problems: what is the point of Leave from and Leave to | Pointed out the leave workflow is 1.2.12 (1.2.11 is Pending Overtime). Four cases where the two times go wrong, and a suggestion to replace them with "leave early" or "whole shift off" | None |
| 15:31 | What our workflow looks like; follow the workflow as closely as possible | The leave flow step by step against 1.2.12: it matches, except that the Timetable has no Request leave button and the service accepts an overtime shift. Suggested pre-filling the times instead of removing them | None |
| 15:34 | Are the times for long absences rather than emergency early leave | No: clock times inside one shift, one request per shift; emergencies are the main case. A week off takes one ticket per shift, which the SRS doesn't cover | None |
| 15:37 | Keep the design and pre-fill the times; better names, since "leave" and "early leave" both sound permitted | `web/LeaveTimes.java` suggests the shift start (future shift) or now (today's shift) until the shift end; the controller fills the form and `app.js` refills it when the shift changes; `LeaveTimesTest`. One question on names: the developer chose "Time off" and "Left early, not approved" (VI: nghỉ phép, về sớm không phép), used in both message files, the error texts, reports and the Zalo summary. V32 renames the category to "Time off request" (code stays `LEAVE`). Full suite 437 of 437 | `fab19d6` |
| 15:53 | Update the user guide and keep the SRS; how does a worker allowed to leave early check out, when the demo app only records a check-out after the shift end | User guide 3.4 (deciding time off; the old advice to cancel the shift removed), new 6.5 "Time off and leaving early", 6.6 (check-out before the shift end), Zalo moved to 6.7. Found that the demo's face scanner (`decide()` in `scanner.py`, `4dd362a`) refuses any check-out before the shift end, against BR-29, and what that does to a worker who leaves early | `fab19d6` |
| 15:59 | Let the scanner check out early anyone who has asked for time off; whether it is paid is the Admin's decision | V33 `time_off_shift_ids(user_id)`: shifts with an open, in-progress or approved time off request, callable by the detection role, which still can't read `ticket`. A test as the detection role, item 10 in `docs/detection-app-contract.md`, user guide 3.4, 6.5 and 6.6. In the detection app: the scanner rule, gate screen texts and ADR-124. Full ERP suite 438 of 438 | `fab19d6`; detection repo not committed |
| 16:11 | On the edit account page, a choice between uploading the face photo and taking it with a webcam (camera selector, capture button, preview); does cropping the face help | `fragments/face-capture.html`: Upload a file / Use a webcam for the front photo and both extra angles; a camera list remembered in the browser, a live preview with a face outline, Take photo and Retake. The photo goes into the same file input, so the server is unchanged. Messages for a blocked, missing or busy camera and a picture under 480 × 480. No cropping: the detection app finds and aligns the face itself, and a tight crop can make it miss the face. `AccountPagesTest` extended | `fab19d6` |
| 16:24 | The testing took too long | The local build for a browser check stopped; summary without a browser check | None |
| 16:36 | A SQL file that deletes everything but ADMIN, plus test data with shifts timed to try the workflows | `scripts/reset-and-seed-test-data.sql`: keeps ADMIN, roles, categories, settings, safety policy, zones and cameras. Adds HSE01–02, MGR01–02, WRK01–06 and OFC01 (ADMIN's password), two teams, live shifts starting when the script runs, yesterday with one of each attendance result, 5 future days, violations and tickets. Refuses to run before V33 | `07b5abd` |
| 16:39 | Review comments (pasted while Claude was working) | V34: a checked-out visit only runs into overtime shifts that started before the check-out, with a test through the 23:00 job. `UserService.setActive` won't reactivate an account that still has the ADMIN role, with a test. `app.js`: stale captures thrown away, camera requests numbered, the 5 MB check shown, "now" in the site's time zone. The BR-35 line in `SRS-TRACEABILITY.md`. The roster test skips itself before 01:00. Skipped: both V31 comments. 51 tests in 5 classes passed | `07b5abd` |
| 16:49 | Can only the reset part be pasted, for a fresh system | Yes: the reset part on its own, what it deletes and keeps, the Storage buckets to empty by hand, and two optional lines to remove zones and cameras | None |
| 16:51 | Isn't a team needed to create a worker | Only for site workers: create the team leader, then the team with that leader, then the workers, all in the app | None |
| 21:39 | Write today's transcript and logs | The second session in `transcript/1-12-2026.md`, this update, the detection log, and copies in the detection repo | Not committed |
| 21:44 | Fill in 30 November in the detection log too | The 30 November entries in the detection repo's log, from that day's transcript, and a copy of the transcript there | Not committed |
| 21:49 | Defense practice: why Spring Boot, Python for detection, YOLO26, InsightFace `buffalo_l`, Docker and GHCR, Render | Answers taken from ADR-002, 004, 023, 102 and 104, the detection README and `config.py`, with likely follow-ups. Pointed out that ADR-023 and `docs/deployment.md` still describe Render's free tier, and the AGPL and non-commercial licences of the models | None |
| 21:56 | Defense practice: how sign-in works, and authorization, step by step | The path from `login.html` through `SignInLimitFilter`, Spring's login filter, `PasswordFirstAuthenticationProvider`, `AppUserDetailsService`, `AppUserRepository` and `FirstSignInHandler`; the three authorization layers (URL, hidden menus, `AccessPolicy` with SQL `has_permission`) | None |
| 22:03 | `SecurityConfig` explained | The file block by block: filter chains as a line of guards, the API and browser chains, the custom filters, open URLs, CSRF, form login, sign-out, sessions | None |

### 2026-12-02

The session from 21:39 on 1 December continued at 09:59.

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 09:59 | Defense practice: how CSRF works, and which controller receives the login POST | No controller: Spring Security's `UsernamePasswordAuthenticationFilter` handles `POST /login` before Spring MVC. CSRF as a token kept in the session, added to every form by `th:action` and compared by `CsrfFilter`; how the "page expired" message works (`PageErrorController`) | None |
| 10:36 | Demo accounts with a team leader and a team, in a SQL script, and their details in Excel | `scripts/demo-accounts.sql`: DEMO-MGR01 leading "Demo Team", DEMO-WRK01–03 in it, DEMO-HSE01 and DEMO-OFC01, all with the password `Demo@2026` and no forced change; the team gets a free work area if there is one. Nothing deleted, safe to run again, refuses a database older than V31. `docs/demo-accounts.xlsx` lists them with what to show with each | Not committed |
| 10:48 | A script that wipes every violation | `scripts/wipe-violations.sql`: deletes the violations, their appeal tickets (with comments and participants) and the violation notices; frozen scores of locked months kept unless one line is uncommented | Not committed |
| 11:31 | Defense practice: how the Admin creates an account | The path from `team/new.html` and the Generate button through `TeamController.create`, `PageController.submit`, `UserService.create` (permission, no Admin, code, consent, phone, password, `placeInGroup`) and `saveAndFlush`, with Post/Redirect/Get | None |
| 11:52 | Today's transcript, then last night's part and this log | `transcript/2-12-2026.md`, last night's part added to `transcript/1-12-2026.md`, this update, and copies in the detection repo | Not committed |


### 2026-12-07

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 15:00 | Review Reports 3 and 4 for business rules that sound absurd and workflows that are unclear, e.g. whether every ticket category needs the HSE Officer | A review of SRS (5) and Report 4 against the code: 15 points (one missed gate scan swaps IN and OUT for the rest of the day, appeals against the month lock, repeated violations from one lapse, no leave after the shift, full shift paid for an explained missing check-out, text that still assumes several Admins or team leader approval, shift closing, HSE attendance rights, unclear BR-30, BR-36, BR-45). HSE on tickets: only PPE appeals and attendance errors show it, as the SRS says, but attendance errors wrongly required the HSE facts | None |
| 15:10 | Fix the attendance error first, with the docs | HSE facts are optional for an attendance error, as SRS 1.2.9 step 8 ("if needed") and Ticket Detail #9 (not required) say; still required for a PPE appeal (BR-65). `TicketService.decide`, `prepareAttendanceApproval` and `approveAttendanceError` no longer ask for them; Ticket Detail shows a hint in English and Vietnamese; tests updated and one added (reject without facts); `docs/workflow-tutorial.md` updated. SRS and Report 4 already matched and are unchanged | Not committed |
| 15:30 | One shift a day makes the missed-scan problem moot; WF 1.2.11 is hard to understand. Check it against the code, then rewrite the draft | Checked every step against `PendingOvertimeService`, `ShiftService.makeOvertimeValid`, `SiteJobs` and V30. `Report3_Software_Requirement_Specification (6) DRAFT.docx` made from (5): WF 1.2.11 rewritten (unplanned overtime only, 8 steps, the three terms explained, team leader's note, cancel rules, the 4-hour case) with a redrawn Figure 12; BR-34 and 3.2.15 field 5 count from the shift end as the code does; 3.2.15 says the leader writes a note; 1.1.4 and 1.2.4 say one regular shift a day; a Record of Changes row. The "shift end plus 20 minutes" wording fixed in the Report 4 markdown and `docs/detailed-design.md` | Not committed |
| 16:00 | Next, the appeal and month lock problem | Shown with December 2026 dates: an appeal sent near the lock could never be decided and stayed DISPUTED with its −5 in the frozen score, and the Zalo deadline could fall after the lock. The developer chose auto-overturn. `ViolationService.appealDeadline` is now the earlier of 3 working days and the lock (`SiteCalendar.lockAt`); the month-lock job first calls `TicketService.overturnUndecidedAppeals` (note "Not decided before the month lock…", the Admin as decider, the worker told), then freezes the scores. Warnings on the appeal decision form and in the month-end reminder (English and Vietnamese). 3 new tests. SRS (6) draft: BR-64, BR-69, BR-70, WF 1.2.7, 1.2.8, 1.2.13, UC-12, UC-13, 3.2.20, 3.2.22, 3.2.38, 3.2.40, MSG38. Report 4: appeal and month state diagrams, the month-lock job row; the diagram generator's stale `UserService.create` overload fixed, 8 diagrams re-rendered, Report 4 markdown rebuilt from `docs/` | Not committed |

### 2026-12-08

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 14:45 | Check the Report 6 reference and prepare ours, but first SRS 1.2.12: the time off request is more like a day off | Planned in plan mode; one question with two parts (how a request works, and what happens to leaving early). The developer chose a day off request for a range of days and a separate leave early request with no time fields | None |
| 14:52 | (Plan approved) | V35: `ticket.day_from`/`day_to`, category LEAVE renamed "Day off request", new LEAVE_EARLY "Leave early request", `time_off_shift_ids()` rewritten with the same signature. `TicketService`: `dayOff()` (at most 31 days, first day not over, no overlapping live day off) and `leaveEarly()` (today's regular shift, not ended, not overtime); approval checks every month of a day off is open. `ShiftAttendance.Leave` kinds TIMES, WHOLE_SHIFT and FROM_CHECK_OUT, which never cover time on site; the calculator loads approved days off by date. New Ticket form, My Attendance buttons (Day off, Leave early), ticket detail, English and Vietnamese messages; `LeaveTimes` and its JavaScript removed. Tests rewritten and added. User guide, workflow tutorial, detection contract, database design, two diagrams re-rendered, Report 4 rebuilt, traceability, seed script. SRS (6) draft: 1.2.12 rewritten with a redrawn Figure 13, UC-18, UC-24, 1.1, actors, screens, New Ticket fields, BR-29, BR-32, BR-60, BR-68, new BR-77, MSG43 to MSG45, CR-09, CR-20, data model notes and a Record of Changes row. Report 6 reference read: chapter VI (deliverable package, installation guide, user manual by workflow); an outline for ours suggested | Not committed |
| 15:19 | Git-ignore `docs/demo-accounts.xlsx` | Added to `.gitignore` and removed from the index (the file stays on disk); the next commit shows it deleted, older commits still have it | Not committed |
| 15:24 | Add these changes to the record of changes, and write today's transcript and logs | Report 4's Record of Changes (07/12 and 08/12 rows) through `scripts/report4_build.py`, `transcript/8-12-2026.md` and this update. The SRS (6) draft already had its 08/12 row; the `.gitignore` change belongs to no report and is logged here only | Not committed |
| 16:00 | Recheck that the 1.2.12 logic is correct | Each step walked through against the code. One bug: a day off and a leave early request on the same shift counted the time after the check-out twice (3.00 h instead of 1.50 h, shown by a failing test). `ShiftAttendance.withoutOverlap` now counts overlapping time off once, and leave early is refused on a day an open or approved day off covers. SRS (6) draft: step 2, BR-77 and UC-18 EX-02. Tutorial and traceability updated; 2 tests added; full suite 453 of 453 | Not committed |
| 16:21 | Fix the two open points: leaving without scanning out after a leave early request, and one leave early request per shift | Approving a missing check-out explanation now sets the check-out to when a leave early request for that shift was sent (after the check-in), not the shift end (`TicketService.leaveEarlySentAt`). A shift can have only one leave early request, also after a rejection; a cancelled one doesn't count. Future days off in the month summary left as they are. SRS (6) draft: WF 1.2.10 step 6, 1.2.12 step 2, BR-67, BR-77 and the ticket decision line. User guide, tutorial, traceability; 2 tests replace 1 | Not committed |
| 18:47 | The defense panel's six comments (pasted in Vietnamese); check Report 3 for wrong workflow diagrams | All 14 workflow figures of the SRS (6) draft checked against their step tables: six decisions in Figures 6, 7, 10 and 15 drew only one way out though the table names both; Figure 7 also alerted everyone when an HSE Officer was on duty; Figure 13 branched from a plain box and looped back into its start; Figure 8 asked "Who is the person?" with Yes/No; Figure 4 step 12 had the team leader complete the shift by hand, which the code does by itself; Figure 11 step 6 no longer matched its text. Redrawing in draw.io offered | None |
| 18:52 | Redraw them in draw.io and fix the text too | Figures 4, 6, 7, 8, 10, 11, 13 and 15 generated from one layout model as `.drawio` sources and PNGs (rendered with headless Edge) in `docs/diagrams/srs-workflows/` with a README, and swapped into the SRS (6) draft at the same width. Text: 1.2.3 step 12 "Complete the shift" by the Web ERP, UC-05 step 4, 1.2.7 step 5 "Suggested person right?" (Yes → 7; No → 6), 1.2.10 step 6 "Set check-out time", 1.2.12 step 3 "Leave early or day off?", 1.2.14 step 9 gains the "still not sent after 3 retries" end | Not committed |
| 19:13 | Write the transcript and the record of changes (with permission to download the draw.io desktop app) | draw.io 32.8.0 downloaded to `~/tools/drawio`; its export of a `.drawio` file has the same layout as the PNG in the SRS. `transcript/8-12-2026.md` extended with the 16:00 and 16:21 exchanges and this session. SRS (6) draft: two more 08/12 Record of Changes rows (the 1.2.12 recheck fixes, and the redrawn figures). Report 4: an 08/12 row for the recheck fixes through `scripts/report4_build.py`. The times of the 16:00 and 16:21 rows in this log corrected (they said 15:30 and 15:45) | Not committed |

### 2026-12-10

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 11:30 | Fix the SRS (6) draft's workflow Figures 5 to 15 to the current workflow (a list per figure), remove "ERP" from the docs and the code, swimlanes with Yes/No decisions only, Start and End, and no overlapping lines, and a rule of two shifts a day with a check-out and check-in at lunch | Planned in plan mode; two rounds of questions (the name for "web ERP", whether the code changes, Figures 5, 7, 11, 12 and 14), then a third about the Company Settings page | None |
| 11:46 | (Plan approved) | Code: V36 drops `company_setting.half_day_unexplained` and `pending_overtime.leader_note`; a missing check-out not explained in time or rejected always counts half and can't be explained again; only a PPE appeal asks an HSE Officer; the Company Settings page, its route and messages removed; the team leader's overtime note and the leaders' 07:00 notice removed; the monthly report exported only once the month is locked; a test for two shifts with a lunch check-out; `SteelsightErpApplication` renamed `SteelsightApplication` and "ERP" removed from the code outside the migrations. New `scripts/srs_workflow_diagrams.py` and `scripts/srs_workflow_figures.py` draw all 14 workflow figures (Figure 13 as parts a and b) and refuse a figure that breaks the swimlane rules. SRS (6) draft: figures, step tables, intros, BR-36, BR-71, new BR-78, UC-14, UC-16, UC-17, UC-20, 3.2.12, 3.2.13, 3.2.15, 3.2.24, new MSG62, the Company Settings screen removed with sections, figures and tables after it renumbered, mock-ups 29, 50, 53 and the Admin sidebars edited, "web ERP" renamed "web app", and a 10/12 Record of Changes row. Docs, Report 4, the diagram sources and three scripts updated; `transcript/10-12-2026.md` and this update | `bedf0f0` |

### 2026-12-11

The developer committed the 10 December work and the first two requests together at 17:26 (`bedf0f0`).

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 17:11 | Split Figure 13 into dedicated workflows instead of 13a and 13b | SRS (6) draft: 1.2.12 Day Off Request (Figure 13, Table 15) and a new 1.2.13 Leave Early Request (Figure 14, Table 16); month close becomes 1.2.14 and the offline queue 1.2.15, later figures and tables move up by one, Table 3, UC-18 and 3.2.22 updated, a 11/12 Record of Changes row, the table of contents refreshed. `scripts/srs_workflow_figures.py` draws two figures and the two-part code is removed; tutorial, test names, comments, `SRS-TRACEABILITY.md` and `docs/demo-script.md` renumbered | `bedf0f0` |
| 17:21 | Update Report 5 too | Report 5 (markdown, Word, `Report5_Test_Report.xlsx`, `scripts/report5_test_cases.py`): a new manual scenario ST-MAN-013 for leave early, later scenarios renumbered (16 in all), the automated month-close row moved to 1.2.14, a 11/12 Record of Changes row | `bedf0f0` |
| 17:35 | What still needs fixing? | The renamed tests run against a real database (59 of 59), then a list: Report 5's numbers from 25/11, SRS Figures 33 and 38 (wrongly called 32 and 37 in this log) still showing dropped columns, nothing committed, and small items | None |
| 17:40 | Fix the two diagrams first | SRS Figures 34 and 38: `leader_note` and `half_day_unexplained` erased from the existing pictures | Not committed |
| 17:47 | Fix the Report 4 diagrams too | The 12 Report 4 diagrams older than their sources rendered again with the PlantUML Docker image; `Report4_Software_Design_Document.embedded.md` rebuilt | Not committed |
| 18:16 | Bring the team's latest `Report4_Software_Design_Document.docx` up to date and remove GitLab CI/CD, since GitHub Actions is used | Two questions, then: four diagram sources fixed and all 62 software diagrams replaced; every GitLab row and mention removed; Render Starter plan; V36 and a V28–V36 history row; "ERP" → "web app" (about 135 places); six ticket categories, `day_from`/`day_to`, one Admin; Company Settings, `leader_note` and the half-day option removed; export only once the month is locked; SRS function numbers from 3.2.26 moved down by one; "Settings (3.2.25)" erased from Figure 107; a 11/12 Record of Changes row | Not committed |
| 18:43 | Fix `docs/deployment.md` too | `docs/deployment.md` on the Starter plan (it never mentioned GitLab); the same fix in `tech-stack.md`, `system-design.md` (and its broken Mermaid node), `security-and-report-design.md`, `database-design.md` and `demo-script.md`; `scripts/report4_build.py` header and change row; Report 4 markdown rebuilt | Not committed |
| 18:44 | Fix Report 5 too | Report 5 markdown and Word: GitHub instead of GitLab, "down or restarting" instead of sleeping, and in the Word document "ERP" → "web app" outside the Record of Changes; two "ERP" cells in `Report5_Test_Report.xlsx` | Not committed |
| 18:47 | Rerun the tests and update the Report 5 numbers | Web app 456 of 456 with JaCoCo (90.2% of lines, 72.6% of branches); detection 197 of 199 in the repository folder and 199 of 199 on a clean copy; the detection integration check 22 of 22 against V1–V36; both workbooks rebuilt; Report 5 markdown and Word updated (scope, milestone M12, results, coverage, new DEF-08, environment, conclusion) | Not committed |
| 20:20 | Make Figure 3 icon-style, like `steelsight-architecture-slide.drawio` | Report 4 Figure 3 replaced by the drawio rendered with the draw.io Docker image, after fixing its labels (Starter, web app, V1–V36, no GitLab text or logo); saved as `docs/diagrams/src/1-1-architecture.drawio` and `png/1-1-architecture.png`; `scripts/render-diagrams.sh` renders `.drawio` sources and `report4_build.py` links to them. Installed once Word was closed (20:30) | Not committed |
| 20:40 | Update the root drawio file too | `steelsight-architecture-slide.drawio` made the same as the fixed copy | Not committed |
| 20:42 | Write today's transcript and log | `transcript/11-12-2026.md` and this update | Not committed |

### 2026-12-14

The session ran past midnight, to about 00:15 on 15 December. The developer committed the work at 00:03 (`9a9712f`) and the test fixes at 00:08 (`483161f`), and merged both to `master` at 00:14 (PR #27).

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 23:37 | Why Zalo sent "Chấm công thiếu" on the 14th for a check-in at 10:38 on the 13th, when only an incomplete shift should cause it | V37: a visit with no shift, or whose shift was cancelled, is closed but no longer flagged Incomplete, and rows flagged wrongly before are cleared except in locked months; `SiteJobs` skips them too; three tests; `docs/database-design.md` and `SRS-TRACEABILITY.md` | `9a9712f` |
| 23:41 | Run the full test suite with Docker on | 459 of 459; V1 to V37 applied to an empty PostgreSQL 17. Claude reported that five old SRS files had been deleted during the run | None |
| 23:45 | Check the code against Report 3 and Report 4 | A list: Report 4 was back on its V27 text; the desktop app broke BR-45 and BR-29; small corrections for Report 3 | None |
| 23:50 | Say "Quét mặt vào công trường" instead of "Chấm công vào" when there is no shift, keep "(không có ca)", and do the same for the check-out | `notice.CHECK_IN.noShift` and `notice.CHECK_OUT.noShift` in both languages; `ZaloNoticesTest` updated | `9a9712f` |
| 23:54 | Keep two violations and change Report 3 instead, as a draft, with the table of changes | `Report3_Software_Requirement_Specification DRAFT.docx`: BR-45 and every place that repeats it, spoken reminders on all PPE cameras, no flag without a shift, one Admin who opens no tickets, GitHub only, V37; three 14/12 Record of Changes rows, one of them for the workflow merge that had no entry | `9a9712f` |
| 23:57 | Do Report 4 | `Report4_Software_Design_Document DRAFT.docx`: the 11 December version plus the new data set study (4.2.4), at V37, with two violations and the new Report 3 workflow numbers; Figures 3, 82, 83 and 86 rendered again from fixed sources; two 14/12 Record of Changes rows | `9a9712f` |
| 00:05 | (Pasted the log of a failed CI run) | Two tests that fail just after midnight fixed: `SrsWorkflowTest.workflow124` and `SrsTicketRulesTest.msg45` | `483161f` |
| 00:14 | Write today's transcript and log | `transcript/14-12-2026.md` and this update | Not committed |

### 2026-12-15

One session in the afternoon, from 13:59 to 14:23, about the defense slides and Report 5. No application code changed. These logs were written in a new session at 17:38.

| Time | What the developer asked for | What was produced | Commit |
|---|---|---|---|
| 13:59 | Whether the defense slides (`SteelSight_G7_Defense2.pdf`, 69 pages) are good enough or need changes | A review against the Report 3 and 4 drafts: ten slides or groups of slides with a wrong or out-of-date claim, what to cut to reach about 30–35 main slides, and what to add (screenshots, a demo slide, violation review and appeal, a conclusion) | None |
| 14:07 | Make the slides the same as the reference deck, `10260_APHL_SEP490_G8_APHL_Slide.pdf` | `SteelSight_G7_Defense3 DRAFT.pptx`: 62 editable slides in the reference's order and layout plus a Hardware & AI section, with the diagrams of the report drafts, the 11 December test numbers, and most of the workflow detail in speaker notes | Not committed |
| 14:21 | Add the missing DET-DPL row to Report 5 | `Report5_Test_Documentation DRAFT.docx` and `Report5_Test_Documentation.md`: the row (12 cases) in 5.4, DET-DPL in Table 1, and a 15/12 Record of Changes row | Not committed |
| 14:22 | Add DET-DPL to the script as well | One line in `DET_NAMES` in `scripts/report5_test_cases.py` | Not committed |
| 17:38 | Write the afternoon's transcript and log | `transcript/15-12-2026.md` and this update | Not committed |

## Decisions made by the developer

### 2026-11-04

- Product name is Steelsight. GitLab is the main repository and GitHub is temporary.
- Safety concern is a ticket category handled by HSE, with an optional zone and photo.
- Arriving up to 15 minutes late isn't tagged late, and managers or admins can edit that threshold.
- Late time is made up at the end of the shift, capped at the threshold: 17:15 on a 08:00 to 17:00 shift.
- Late and early rules live in the service layer, not stored in the database.
- Check-in corrections stay and get a version column.
- The missing camera image in the ERP is acceptable for now.
- Sample data is for local testing and is committed with the logs.

### 2026-11-05

- Keep server-rendered pages with `htmx` and add Tailwind, rather than moving to Next.js.
- Odoo is the design reference, with dark and light mode and Vietnamese and English.
- Safety scores apply to workers only. Each violation loses points, with a warning below one threshold and a pay deduction heads-up below a lower one. The app does no payroll.
- Required PPE in the reminder is a hard hat and a vest.
- Managers can view every worker, but only schedule and resolve tickets for their own team.
- HSE can see every worker's safety score.
- A "shift" in the HSE view is a time slot across the site, because one overview camera covers the working area.
- The detection software counts violations per minute, decides when it's critical, and calls the ERP. This avoids repeatedly querying the database.
- Remove the password default from `application.yaml` and commit the logs.
- Move to Supabase and build a GitHub to Render pipeline, after asking Claude whether to do either.
- GitLab CI/CD is the pipeline in the docs, and GitHub Actions only runs the tests while the code is on GitHub.
- Only admins upload or replace face photos, because they're biometric data.
- Account management extends the Team page rather than adding a separate section.
- New accounts, and accounts whose password an admin resets, must choose their own password at the next sign-in.
- Managers can't edit anyone's information. They only organise shifts for the teams they run, and keep the late check-in rule.
- Each team has one leader, a manager leads at most one team, and admin decides who is in each team.
- A team leader exports a monthly Excel report of their own team for accounting, and admin can export every worker.
- PPE disputes and safety concerns go to HSE, and every other ticket, including a new leave request category, goes to admin only. Team leaders no longer see or handle tickets.
- The report counts no-shows: past shifts with no check-in.

### 2026-11-09

- Add rate limiting and the fix for silenced alerts now, and leave request signing for later because it needs a change in the detection codebase.
- Fix the session, attendance history and Swagger findings first, and leave the other four low findings for later.
- Show the attendance change history on the visit edit page.

### 2026-11-17

- A worker can have more than one face photo, so a turned face at the gate can still be recognised (ADR-026).
- The ERP is changed for this, because the detection app can't get more photos any other way.

### 2026-11-21

- Only auto-close and the ticket categories change to match the SRS. The SRS itself stays as it is, so the code can be compared against it.
- Both ticket category lists are merged.
- No recorded-video analysis: the footage stays on the switch, for security.
- Workers get Telegram messages about their check-ins and their monthly schedule. Not every worker uses Telegram, so it's optional.
- The zone-to-team fallback for violations without a vest number is left out for now.
- At check-in, the gate says the worker's name, or what PPE they're missing.

### 2026-11-23

- Telegram is removed; Zalo is the only chat app, as in the SRS.
- Match the SRS as closely as possible. When the developer remembered UC-24 as splitting tickets between HSE and the Admin, the SRS text (every ticket to the Admin) was followed.
- Zones have several cameras and belong to one team. Telling people apart by vest number was unreliable.
- Shifts complete automatically. Manual steps are only for things the Admin has to decide.
- The phone number is required for new accounts; the database column stays nullable.
- The base Zalo notices are check-in and check-out.

### 2026-11-24

- The bot gets commands to read your own schedule and attendance, a team addition beyond the SRS.
- A check-out completes its shift at once, not only when the shift ends (25 November, 00:05).

### 2026-11-25

- The design documents go in `docs/`, one per title, and point to `03_implement` for the class and sequence diagrams.
- Report 5 is written from the template, with another project's Report 5 as reference, and kept as close to the code as possible.
- A Generate button for employee codes, which redraws when the code is taken.
- A local version to test-run, and a step-by-step tutorial of every workflow with its edge cases.
- Report 4 should be diagram-first, like the reference report, with PlantUML figures.
- One command to download and try PlantUML was allowed; rendering was run by the developer.

### 2026-11-30

- A deactivated account sees why it can't sign in.
- No face photo on New Account.
- Team leaders plan only the morning or afternoon frame.
- Search and filters on the Team page, and attendance on the shift page.
- The HSE alert on Zalo with one item per line and the link last; Dismiss in a dialog next to Confirm.
- A key to the safety levels under the Site summary table.
- An optional photo on appeals.
- Approve on an attendance error opens the Correct form.

### 2026-12-01

- The code follows SRS (5) as closely as possible; the SRS changes only where the developer picks a deviation.
- The Admin warning, the 00:00 notice and the home card (V29) were asked for, then dropped for the SRS (V30).
- Overtime longer than 4 hours with no overtime shift is handled exactly as BR-35 says.
- A worker has one regular shift a day, and lunch is a shift end.
- A small "No check-out" flag next to the attendance status.
- HSE Officers deal with PPE violations; shifts, attendance and tickets belong to the Admin (HSE keeps the Attendance List and Form, as the SRS says).
- One Admin account (ADMIN): no account can become an Admin, other Admins are deactivated, and the Admin opens no tickets.
- Admin password recovery by email is to be researched before anything is built.
- `PRODUCT.md`: the demo panel first, but holding up for a real site; the web ERP only; workers with little software experience, Vietnamese first, phones outdoors.
- The time off workflow stays as SRS 1.2.12 has it (clock times inside one shift, one request per shift); the times are only pre-filled.
- "Time off" for approved leave and "Left early, not approved" for BR-32, in both languages. The SRS keeps its wording; the user guide uses the new names.
- Before the shift ends, the face scanner checks out only a worker with a time off request, waiting or approved; the Admin decides the rest. A deviation from BR-29 (ADR-124 in the detection repo).
- Face photos can be taken with a webcam on the edit account page.
- The production database is emptied except ADMIN instead of creating a new Supabase project.

### 2026-12-02

- Demo accounts for the defense, with a team leader and a team, listed in a spreadsheet.
- A script that removes every violation from the database.

### 2026-12-08

- WF 1.2.12 becomes two requests: a day off request from one day to another, covering every regular shift on those days, and a leave early request for today's shift.
- Leave early has no "time off from" and "time off until": sending it lets the face scanner check the person out early, and the time off runs from the real check-out.
- `docs/demo-accounts.xlsx` stays out of git.

### 2026-12-10

- "Web ERP" becomes "web app" (lane "Web App") in the SRS, the docs and the code.
- The code changes with the SRS, not only the drawings.
- Figure 5's "Same person twice?" says something a reader understands without the table.
- Figure 7's first steps say what happens ("still missing after 10 s / 3 s?"), not "time the lapse".
- Last month's report can be looked at, but exported only from the 3rd working day of the next month.
- The team leader's note on pending overtime is removed from the code.
- An unexplained or rejected missing check-out always counts 50%; the company option goes.
- The Company Settings page and its SRS screen are removed.
- A worker works two regular shifts a day (8 h) and checks out and in again at lunch.

### 2026-12-11

- Figure 13 becomes two workflows with their own sections, figures and tables, and everything after them is renumbered.
- In Report 4 every software diagram (62) is replaced with the current render, even though the team's redrawn style is lost.
- GitHub is the only home of the code and CI/CD: every GitLab mention goes, including the planned move.
- Report 4's Figure 3 uses the developer's icon-style draw.io diagram.

### 2026-12-14

- "Chấm công thiếu" is only for a shift that ended with no check-out, never for a visit with no shift.
- A face scan with no shift is called "Quét mặt vào/ra công trường", not "Chấm công"; "(không có ca)" stays in the message for debugging.
- A missing hard hat and a missing vest stay two violations (up to 10 points), and Report 3 changes to match. Claude had recommended one violation.
- The reports become single files with no version number, and the old SRS copies and the Report 4 markdown are deleted.

### 2026-12-15

- The defense deck follows the G8 reference deck, not the shorter 30–35 slide version Claude had suggested.

## Decisions suggested by Claude and accepted by the developer

### 2026-11-04

- Close a visit with no check-out after the day its shift ends, not 2 hours after the shift.
- Record the shift's end as the estimated check-out, or midnight when the visit has no shift.

### 2026-11-05

- The score returns to 100 on the 1st of each month, in site time.
- The same worker and violation type loses points at most once per 30-minute block, because it wasn't known whether detection already limits repeats.

The rest of this list was in the plan the developer approved:

- The score is calculated from violation rows rather than stored, so the reset needs no scheduled job and an overturned violation gives its points back.
- Each counted violation costs 10 points. Warning is at 70 or below and danger at 40 or below, all editable in `safety_policy`.
- A database trigger creates worker notifications, because detection writes directly to Postgres.
- Notifications are in-app only, and their text is rendered in the reader's language.
- The HSE view ranks time slots by violations per 100 worker-hours, so large and small slots compare fairly.
- The detection API uses a key in `X-Api-Key`, refuses every call if no key is set, and treats a repeated `eventId` as a retry.
- HSE gets at most one alert notification per 15 minutes.
- Tickets from people with no team go to admin only. Managers lose access to other teams' tickets.

From the deployment plan the developer approved on 6 November:

- Treat the site as ready for a capstone demo with sample people only, not real workers' data.
- Run the tests in GitHub Actions and deploy through a Render deploy hook, leaving scanning and the image registry until the move to GitLab.
- Keep ticket photos in a private Supabase bucket, served through the ticket page so its permission checks apply.
- Lock sign-in for 15 minutes after 5 failures from one address on one employee code.

### 2026-11-09

- Not adding JWT. The developer asked for a suggestion; the advice was that it adds nothing for one machine calling one endpoint, and that server sessions suit a server-rendered app better. The developer moved on to the security review instead.
- Removing the Swagger library rather than switching it off, because nothing used it.

### 2026-11-17

- Each angle is its own `face_embedding` row with a `pose`, rather than extra vector columns or an averaged vector, so each photo keeps its own status and error (ADR-026).
- The CodeRabbit findings were checked against the code first; all three code findings were real.

### 2026-11-21

- Each worker links their own chat, rather than one group chat per team.
- The detection app sends gate check-in and check-out messages, because the ERP on Render may be asleep; the ERP sends visits entered by hand and schedules.
- A chat is linked with a one-time code from the home page.
- A month's schedule is sent with a button; after that, only changes in that month are sent, so building a month doesn't send a message on every save.

### 2026-11-23

- For a violation in a work zone, HSE still confirms one person; that zone's team is listed first. Scores stay individual.
- Each zone has one owning team (`zone.team_id`), set on the Zones page.
- At the gate, the SRS rule stays: the suggestion is whoever CAM-01 recorded within 30 seconds, and the gate zone has no team.
- The ERP changes stay compatible with the detection app: nothing it writes was dropped or renamed. This was later superseded when the detection app's folder was found and updated too.
- Keep the 6-digit link code and add a QR code, rather than linking by phone number.

### 2026-11-24

- The bot answers `/lich` and `/chamcong` with one line per shift instead of a grid, since Zalo shows plain text.

### 2026-11-25

- V26 removes what the SRS removes (vest tables, burst alerts, the per-team late tolerance) and adds `zone.code`.
- V27 gives team leaders `VIOLATION_READ_OWN` (SRS 3.1.3), found while writing the authorization matrix.

### 2026-11-30

- The password is checked before telling someone their account is deactivated, so the message can't be used to find deactivated accounts.
- Approve opens the Correct form when the worker already has a visit.
- The safety level key goes under the table.

### 2026-12-01

- Polling every 30 s for the home card instead of a WebSocket (later removed with the card).
- Pending overtime from the shift end, matching the SRS example.
- The Admin can't open tickets, since nobody else could decide them.
- Pre-filled time off: the shift start or now, until the shift end.
- The names "Time off" and "Left early, not approved" (the recommended option).
- No manual cropping of face photos.

### 2026-12-08

- The day off request is the option recommended first in the question (a date range); the separate leave early category followed the developer's own answer.

### 2026-12-10

- "Web app" as the new name, the code changed with the SRS, the overtime note removed from the code, always 50%, and the Company Settings page removed: the options recommended first in the questions.

### 2026-12-11

- Removing all GitLab mentions: the option recommended first in the question.

### 2026-12-14

- Rebuild Report 4 from the committed 11 December version and add only the data set study, instead of correcting the older text.
- Save both reports as DRAFT copies and leave the developer's files untouched.

### 2026-12-15

- Add DET-DPL to the module names in `scripts/report5_test_cases.py`, so the row doesn't go missing again.

## Decisions made by Claude and reported to the developer

### 2026-11-04

- The late threshold is stored per team, so a manager only affects their own people.
- No generic `BaseService` or CRUD controller, because every action has its own permission rules.
- A worker tagged late who also leaves before the required time gets both tags.

### 2026-11-05

- No log lines inside each service, because the request line already shows who did what.
- Passwords, form contents and query strings stay out of the logs.
- Added a limit of 20 failed sign-ins per employee code across all addresses, beyond the plan, because a client can fake its address. The trade-off is that a stranger can lock a worker out for 15 minutes.
- In the diagram, removed the arrow for browsers loading photos straight from Supabase through signed URLs, because the ERP now serves photos itself so its permission checks apply.
- Face photos get their own private bucket and local folder, apart from ticket photos.
- Old face photo files are removed only after the change commits, so a failed change never loses the photo in use.
- Passwords need at least 8 characters and at most 72 bytes, the most BCrypt uses.
- An admin can't change their own role, deactivate or delete themselves, so those sections are hidden on their own account.
- Admin's ticket queue shows admin's own categories, with an "All tickets" view for HSE's too.
- The report defaults to last month, uses site time, and counts a check-in for a shift when it's linked or overlaps it, because detection doesn't link them yet.
- fastexcel writes the report, because it streams and suits Render's 512 MB.
- A team can only be deleted once nobody is in it.
- GitHub's container registry holds the image for now, pushed with the workflow's own token, so no registry password is stored.
- Recommended making the image package public, because Render's support for private `ghcr.io` images wasn't confirmed. The code is public and the image has no secrets.
- Commits use the developer's name and email from the repository's history, because no git identity is set in WSL.

### 2026-11-06 (design documents)

- Split the code into 9 modules: IAM, Scheduling, Attendance, PPE & Safety, Ticketing, Notification & Detection API, Reporting, Photo Storage and Platform. The page controllers in `web/` went to the module whose service they call.
- Put the documents in `02_design/`, `03_implement/` and `04_testing/`, the folders the templates refer to, with one ADR file per decision.
- Kept the templates' headings as written, Vietnamese and English, and wrote the content in English like the other docs.
- Adapted the parts that assume TypeScript, Prisma and JWT: Flyway SQL for schemas, Java for interfaces, and session and CSRF form endpoints for the API tables.
- The app returns no error codes, so the error tables use codes as reference IDs only, with the real Vietnamese messages from `messages_vi.properties`.
- Performance targets are marked *proposed*, because nothing has been measured.
- There is no SRS, so the business rules come from what the code enforces and the user stories from `docs/user-guide.md`. Both are marked unconfirmed.
- The ADRs are recorded after the fact. Deciders are the commit author and Claude, and DPO sign-off is left pending everywhere.
- Laws are cited by name only, without article numbers, rather than guessing them.
- The Test-Specs say the tests were written alongside the code, not test-first, so the Red Gate was never run. Gaps get 🔴 test cases that aren't written yet.

### 2026-11-09

- Changed the first suggestion of putting the rate limit before the key check. `X-Forwarded-For` can be faked, so that order could have locked out the real detection server. The key is checked first, and wrong keys are counted separately.
- Limits of 60 calls a minute with the right key and 10 wrong keys a minute per address.
- Each registered camera has its own quiet period, and every other camera code shares one, so inventing codes can't flood HSE.
- An alert detected over 1 hour ago or over 5 minutes ahead is kept without notifying anyone. A wrong clock on the detection machine would silence alerts, which is logged as a warning.
- `violationCount` above 100,000 and `windowSeconds` above 86,400 return 400.
- A password change ends the person's other sessions, and an admin reset ends all of them, including the admin's own if they reset themselves.
- The attendance history can be seen only by people who can correct visits (`CHECKIN_EDIT`). It starts with this change, because older corrections had already overwritten their values.

### 2026-11-16

These came from the request to check every user error, and the developer hasn't reviewed them yet.

- The 5 MB photo rule is checked by the app, so the form shows the problem with what was typed. The container limit became a 20 MB ceiling (25 MB per request), and Tomcat discards up to 100 MB of a refused body instead of dropping the connection.
- The browser checks the photo size as soon as one is chosen, using the same limit in a `data-max-bytes` attribute.
- Uploads over the ceiling get the "Photo too large" error page, not the form. Sending them back to the form would need flash handling outside Spring MVC, and the browser check already catches them.
- Spring Boot's error controller is replaced, so no page can show JSON again; only addresses under `/api/` get JSON.
- A form whose security token no longer matches says "This page has expired" instead of "Not allowed", because that almost always means the session ended while the page was open.
- A failed POST goes back to the page it came from, using only the path and query of the Referer. Without a Referer it shows the error page.
- A form value that can't be read is a mistake (400), not a missing page. A bad id in the address, or in a GET filter such as `?week=nonsense`, is still 404.
- A stale edit keeps the form and what was typed. This amends ADR-006, which had accepted losing it.
- The report download sends a month that can't be exported back to the Team page with the reason, because Firefox desktop shows the month field as plain text.
- Line breaks count once when checking text length, as the browser counts them for `maxlength`.
- The language switch now keeps the page's query, such as the week shown, because it shares the new back-to-page helper.
- Recorded these as a new `ADR-025` rather than rewriting ADR-006, and recorded old values in each document's changelog, following the documents' immutable history rule.
- Not changed, and reported instead: ids that don't exist (only reachable by editing the HTML) still show "Page not found"; shifts have no maximum length; any database conflict when saving a check-in is reported as "already checked in".

### 2026-11-17

- The poses are fixed slots, FRONT, LEFT and RIGHT, rather than a free list of photos, so admins are guided to the angles that help.
- LEFT and RIGHT need a FRONT photo first, and the team list shows the FRONT photo's status.
- The row lock was also added to `softDelete`, which CodeRabbit didn't mention: without it, a delete could still miss a photo uploaded at the same moment.
- `requireForUpdate` skips soft-deleted users like `require` does, so deleting an already deleted account still gives 404.
- The report page fix is in an uncommitted change that wasn't part of this session; it only matters if the app gets a context path.

### 2026-11-21

- `V15` keeps the function's signature but drops and recreates it with its grants, as ADR-013 requires. A check-in after the shift has already ended gets 2 hours from check-in. Visits with no shift still close at midnight, which the SRS doesn't cover.
- The 2-hour rule brings back the cut-off for overtime that V7 removed; noted as an amendment in ADR-013.
- `V16` maps three SRS categories to existing names (PPE dispute, Safety concern, Leave request) and adds the other three under Admin, with "Other" last.
- Telegram messages are in Vietnamese (SRS CR-01), go out only after the change commits, on one background thread; a failed message is logged and dropped.
- The chat is written with plain SQL, so linking Telegram doesn't change `app_user.version` and make an admin's open form go stale.
- The webhook checks Telegram's secret header, is exempt from CSRF, and answers in the response body, so the ERP makes no call of its own. Only private chats are handled.
- Codes last 30 minutes and work once; linking a chat unlinks it from any other account.
- The Telegram card appears for people who have their own shifts; the schedule button for people who plan shifts, for the month most of the shown week is in.
- The schedule button went on the Shifts page, the planning page, not the worker timetable page named in the plan at 13:31.
- Telegram isn't in the SRS (it was removed there); it was built because the developer asked.

### 2026-11-23

- Telegram is removed with a new `V19`, not by editing V17, because a database may already have run V17.
- The detection app writes straight to the database and the ERP may be asleep, so the review, alert and check-in rules are database triggers: a person the detection app names becomes a suggestion, each violation alerts the HSE Officers on duty (or every HSE Officer and Admin), and a check-in is attached to a shift starting within 60 minutes.
- The burst-alert endpoint still accepts calls but notifies nobody (CR-02), so the old detection app's queue doesn't retry forever.
- Every notice is saved in the ERP first, then sent on Zalo in Vietnamese, with retries after 1, 5 and 15 minutes.
- The scheduled jobs record each run in `job_run`, so each runs once per scheduled time and a missed run is caught up once. They're off in tests.
- The categories outside the SRS's five, including "Safety concern", are hidden from new tickets, not deleted.
- The team late-rule setting is removed, because BR-31 fixes the grace period at 5 minutes.
- Automatic completion bumps the shift's version, so a form opened earlier is refused as stale, and it leaves locked months alone (BR-70).
- The QR is inline SVG drawn on the server, with no external script or image request. It's hidden when `ZALO_BOT_LINK` isn't set.
- Check-in and check-out notices are sent only for the detection app's writes. Visits entered by hand have their own notice, and corrections, approved missing check-outs and automatic closes send nothing.
- `MONTH_SCHEDULE` and `APPEAL_DECIDED` are defined but never sent; they were left alone.

### 2026-11-24

- The commands are `/lich`, `/lich tuantoi`, `/chamcong` and `/chamcong thangtruoc`, with English aliases. Anything else from a linked chat gets the command list; an unlinked chat only gets how to link.
- The statuses use the attendance pages' own words (`flag.*`) and calculation. Shifts that haven't started are left out of `/chamcong`.
- Replies go straight back to the chat and aren't saved as notices.
- `/chamcong` puts the totals, score, provisional note and link before the per-shift lines, so a split month has them in its first message.
- A check-out notice whose hours can't be worked out is sent with "-" and a warning in the log, rather than waiting for ever or being dropped.
- `CheckOutHours.fill` has no shared transaction, because a failed query would abort it for every notice after.

### 2026-11-25

- Where the schema and the SRS ERD differ only in names or shape, the ERD should change, since the code is tested. The list is in section 4 of `docs/database-design.md`; the developer hasn't decided yet.
- The database gives the zone code, in a trigger, so the ERP, the site setup script and the tests that insert zones get the same codes. Hibernate reads it back (`@Generated`).
- The `/api/**` key check stays with no endpoint behind it, in case an API comes back; the key is marked optional in `docs/deployment.md`.
- The bonus reductions stay fixed at 2/4/6% in `SafetyLevel`, since the developer didn't choose; the SRS puts them in `safety_policy`.
- Report 5's figures come from real runs, and its case sheets are generated from the Surefire and pytest results by `scripts/report5_test_cases.py`. Module, testing type and N/A/B are worked out from class and method names; the report says so. Manual system tests are listed as not run rather than claimed.
- Generated employee codes are the role's prefix (WRK, MGR, HSE, ADM, or EMP) and five random digits, checked against every account including deleted ones, up to 50 draws.
- The local version uses its own container names and port 55434, so the developer's stopped `steelsight-db` on 55433 is left alone; the sample data was rewritten to match the tutorial's site.
- Report 4's architecture figure is a new PlantUML diagram, since `steelsight_architecture_v2.drawio` shows the 6 November design. Without Graphviz, the render script uses PlantUML's built-in layout (Smetana).
- The embedded-image copy of Report 4 is a separate file, so the repository keeps the small linked version.

### 2026-11-30

- "Deactivated" rather than "locked" in the sign-in message, since "locked" already means the 15-minute lock.
- The team leader's New shift starts on the first week they can still plan.
- Copy last week skips custom-time shifts for a team leader and lists them as skipped.
- The Team page search ignores case but not Vietnamese accents, like the Workers page; `unaccent` was offered.
- The browser's "are you sure?" pop-up on Dismiss was removed, since the dialog is already a second step.
- The appeal photo reuses the ticket photo storage and checks, and is deleted if the appeal is refused.

### 2026-12-01

- V28 marks visits flagged more than 3 days ago as told, so the first run after the deploy doesn't message old visits.
- V30 deletes the `OPEN_VISIT` notices already sent, since they were test data.
- An overtime shift that starts before a visit would be closed (end + 4 h) continues it; chained overtime shifts are followed.
- V31 only deactivates other Admins while an active ADMIN exists, so it can't lock everyone out.
- The ticket queue has its own category list, so it no longer needs the permission to create tickets.
- The category name changes in a migration (V32), since names come from the database; its code stays `LEAVE`.
- The visit list's "Check-out early" badge keeps its neutral name, since it doesn't look at time off.
- V33 gives the detection role a function that returns shift IDs only, not the `ticket` table; rejected and cancelled requests don't count. Against an ERP without V33, the scanner refuses every early check-out as before.
- The webcam picture isn't mirrored, so the left and right angle photos aren't swapped; it is saved uncropped at up to 1280 × 720, and shown on a `<canvas>` instead of an empty `<img>`.
- The review fix to V30 went into V34 and the V31 comments were skipped, since both migrations are pushed and editing them breaks Flyway's checksum.
- The reset keeps zones and cameras, since the detection app's camera settings name them; the test accounts copy ADMIN's password hash, so no password is in the file.

### 2026-12-02

- The demo accounts are added by a separate script instead of the reset script, which deletes everything and gives the test accounts ADMIN's password, which can't go in a spreadsheet.
- The demo accounts share the password `Demo@2026` and aren't asked to change it, so a demo works the same way every time; the script and the spreadsheet say to delete or deactivate them afterwards.
- Demo codes start with `DEMO-` so they can't clash with codes the app suggests (`WRK-48213`); the consent time is set at creation, as the New Account form does.
- The violation wipe deletes appeal tickets first, since they point at violations; it finds violation notices by kind and by their `/violations/` link, and keeps frozen scores of locked months, which are final for pay.
- The spreadsheet was built in a temporary Python environment in the scratchpad, rather than installing a package into the system Python.

### 2026-12-08

- The day off keeps the category code `LEAVE`, so old tickets and the scanner function keep working; old tickets with clock times are still counted.
- A day off has no shift, so it also covers shifts planned after the approval; at most 31 days.
- Time off never covers time on site: on a day off the visit is paid and the rest is time off, and coming in late is not late. Leave early covers nothing while the person is on site or if they never came.
- An explained missing check-out after a leave early request is set to the time the request was sent, the latest moment the person is known to be leaving, and only when it was sent after the check-in; a rejected request still counts, a cancelled one doesn't.
- The new rule is BR-77, after BR-76, because BR-71 is the monthly report; nothing is renumbered.
- `time_off_shift_ids()` keeps its signature, so the detection app needs no change; overtime shifts never count for a day off.
- Figure 13 drawn with Pillow in Figure 12's style; Pillow, pypdf and lxml installed only in the scratchpad. The docx edited through its XML, with duplicate paragraph IDs made unique.
- In the redrawn workflow figures an unnumbered "End" shows each "→ end" of the step tables, so no step is renumbered; Figure 13 got an unnumbered "Start" so the "No → 1" loop doesn't enter a start shape, and step 3 itself became the "Leave early or day off?" decision.
- Figure 15's "Sent?" has a third way out (still not sent after 3 retries, marked FAILED), as the step text already said.
- Figures 2, 3, 5, 9, 12 and 14 kept as they were; 3.2.10 keeps the title "Add, Edit, Complete or Cancel a Shift".

### 2026-12-10

- "Face recognized?" for Figure 5 step 3, with the detail (2 matches 1 second apart, similarity 0.45) kept in the table; step 4 "Name not listed: report later", since the gate screen always shows the list of scans.
- Figure 13 drawn as two swimlanes, (a) day off and (b) leave early, with one Table 15 in two parts numbered on their own, so no later figure, table or section is renumbered.
- Figure 14 shows steps 2 and 3 between a fork bar and a join bar; the "check the provisional report" step goes, because nothing can be exported before the lock.
- Figure 15's retries move into step 8's text; the code still retries 1, 5 and 15 minutes later.
- The export of an unlocked month is refused with the date it opens (new MSG62); the `provisional` column of `report_export` stays for older exports.
- The `company_setting` table stays: it still holds the appeal and explanation working days. Only its half-day column is dropped.
- The new lunch rule is BR-78, added to the Teams and Shifts rules; nothing is renumbered.
- Applied Flyway migrations keep the word "ERP" in their comments (checksums), as do the transcripts, chat logs, bench results, the repository and image names, the Render address and the desktop app's own package.
- The screen mock-ups have no source, so Figures 29, 50 and 53 and the Admin sidebars were edited as pictures.
- The SRS saved by Word after updating its table of contents is the one installed; the original is kept in the scratchpad.

### 2026-12-11

- Fixing the other docs that feed the Report 4 markdown along with `docs/deployment.md`, and fixing Report 5's Word "ERP" wording along with GitLab.
- Running the detection tests and its integration check as part of the rerun; the throwaway database container was stopped afterwards.
- SRS Figures 34 and 38 were edited as pictures, not rendered again: a fresh PlantUML render looked different from the other five database diagrams. The picture size is unchanged, so the layout doesn't move.
- Report 4's 12 stale diagrams: only those rendered at first, with the same built-in layout. Later all 62 were replaced in the Word document, as the developer chose.
- Report 4's Word document was patched through its XML rather than rebuilt from the markdown, keeping the team's text; the Record of Changes table is skipped so history stays as written.
- Report 5's 25/11 Record of Changes row is left as it was; today's row says what changed.
- Report 5's detection round 2 ran on a `git archive` copy of the detection app, because the machine's git-ignored `data/settings.json` changes two defaults; the two round 1 failures are logged as DEF-08, a test defect. The detection repository wasn't changed.
- The Report 5 Word document installed is Claude's patched file with Word's table of contents page numbers copied in, not Word's own save, which re-embedded the fonts (1.3 MB against 248 KB).
- `steelsight-architecture-slide.drawio` labels changed to match the code: "Site laptop", "Render (Starter web service)", "web app", "GitHub Actions" (GitLab text and logo removed), "Flyway V1-V36".
- A diagram with a `.drawio` source is rendered from it and its `.puml` skipped, so a future render keeps the icon-style Figure 3.

### 2026-12-14

- Wrongly flagged visits are cleared by V37, except in locked months. Zalo messages already sent stay.
- The English text of the two no-shift notices changed with the Vietnamese.
- The type `NO_HARD_HAT_AND_VEST` stays in the code and both reports for older records only.
- MSG46 ("You cannot decide your own request") stays in Report 3 as a safeguard, since the code still has it.
- Figure 83 (visit lifecycle) also corrected: an unexplained missing check-out pays half the shift; it still showed the company setting removed in V36.
- The two CI failures were fixed in the tests, not the app: the shifts they create fall on the day before when the suite runs just after midnight.

### 2026-12-15

- The new deck keeps the project's blue instead of the reference's green, and adds one section the reference doesn't have, Hardware & AI. Hardware went from 14 slides to 3 and AI from 8 to 4.
- Test numbers in the deck are Report 5's, from the 11 December run (456 web app tests, 199 detection tests), not the 459 of 14 December.
- On the risk slide, Claude wrote the "How we reduce it" column and added the Internet risk. The first four risks are the developer's.
- The camera pole photo was left out, because its stamp says Bac Ninh and the site is in Ninh Binh.
- Plan details that aren't in the repository (start and end dates, weeks 12–14, the communication plan) are marked in yellow, and presenter names are placeholders.
- The deck and the Report 5 Word file are new DRAFT files; the originals weren't touched. The Report 5 markdown was edited directly.
- DET-DPL was also added to Report 5's Table 1, which left it out too.

## How the work was checked

### 2026-11-04

- The full suite last ran on `14e030d` before one database check was fixed: 143 tests passed against a real PostgreSQL with pgvector. That check was then rerun on its own and passed.
- 39 checks of the HSE and manager flows ran against the running app before commit `9d5f3d2`.
- Sample accounts for each role signed in, and their pages showed the sample data, including the late and early tags and paging. The inactive account was refused.
- The full suite passed with 149 tests while building the grid; only a CSS change for phones came after it.
- Main HSE, manager, admin and worker pages were screenshotted in a real browser on desktop and phone, and the grid in dark mode too. No page scrolled sideways. The check found two phone problems in the grid, both fixed.

### 2026-11-05

- The full suite passed with 192 tests and no failures at 16:18. No source file changed between that run and commit `0f3611f`.
- The logging was also checked in the real app, on a separate port. The error reference page and stack trace were only covered by tests.
- **Not checked in a browser by Claude:** both sessions ended before the screenshots were taken. That covers the redesign, dark mode, Vietnamese, phone layouts, the worker grid, and the new worker, safety and notification pages. These have automated page tests only.
- The detection API was covered by automated tests. The planned manual check against the running app wasn't recorded as finished.

### 2026-11-06

- The deployment code compiles, and 21 tests that need no Docker pass: the sign-in limit, Supabase storage against a mock server, storage selection and translations.
- The config files parse, and the old password isn't in any tracked or new file.
- **Not run:** the full test suite with the new sign-in and health tests, `docker build`, migrations on a real Supabase project, a real photo upload, and the browser check. Docker Desktop wasn't running.
- Account management compiles, and the 26 tests that need no Docker pass: storage for both albums, sign-in limit, storage selection and translations.
- Once Docker was running, the full suite passed with 244 tests at 15:31, on a real PostgreSQL with migrations `V10` and `V11`. It covers account management, photo cleanup after commit, the forced password change, team setup, ticket routing, and the Excel report read back with its figures checked.
- The first full run found 11 failures, all fixed before the passing run. Among them were a missing admin permission for the team report, and tests that still expected managers to handle tickets or edit people.
- **Not checked in a browser:** the account, team setup and report pages, and opening the `.xlsx` in Excel. They have automated page tests only.
- The image built locally at 508 MB. With the `prod` profile, a 512 MB memory limit and half a CPU, it started in 20 seconds, used 242 MB, and ran all 11 migrations on an empty database. Health showed `UP`, other actuator pages stayed closed, the session cookie was `Secure`, the first admin was created and signed in, and the detection API refused a call without a key. The test container and its database were then removed.
- **Not run yet:** the GitHub workflow itself, because it hasn't been pushed.
- For the design documents, the 39 tests that need no database ran again on `f005861` and passed: attendance rules, sign-in limit, the three storage classes and translations. `JAVA_HOME` had to be set to the Linux JDK first.
- **Not run for the documents:** the 205 tests that need a database, because Docker isn't installed in this WSL. The Test-Specs give their status from the 15:31 run, since no source file changed after `94a2c3c`.
- A script checked the documents: no broken links, every BR, US and ADR reference is defined, the code blocks are closed, and all 244 test methods map to a test case.
- Expected results in the Test-Specs were checked against the real test code for the main cases, and several were corrected.

### 2026-11-09

- The full suite passed with 266 tests at the end of the day, on a real PostgreSQL with migration `V12`. It ran with the developer's uncommitted attendance and report changes in the working tree.
- New tests cover the rate limits, the quiet period per camera, delayed alerts, ended sessions after a password change or reset, the correction history, the history section and the removed Swagger routes.
- The security review read every page controller with its service and the SQL permission functions. A temporary test requested 15 routes as a worker: 13 returned 403 and the 2 Swagger routes returned 200. That test was then deleted.
- **Not checked in a browser:** the history section.
- **Not reviewed:** dependency vulnerabilities, the real Render and Supabase settings, and the detection codebase. No live attack test was done.

### 2026-11-16

- The app couldn't start against the database in `.env`, which points at the remote Supabase project, and the local Postgres needed credentials Claude didn't have. Instead the app was started against an empty throwaway Postgres in a temporary folder, with Flyway off, to test the paths that run before sign-in on a real Tomcat. 30 MB and 60 MB uploads got the 413 "Photo too large" page as HTML, a form without its CSRF token got 403 "This page has expired", a broken upload got the 400 page, and a failing `/api/` call got JSON. The first version of the fix gave a 500 on a broken upload, which was fixed and checked again.
- Once the developer started Docker, the full suite ran on the uncommitted working tree: 282 tests in 33 classes, 0 failures, 0 errors. The first run had 2 failures, both wrong test expectations (see below).
- The case of a 5–20 MB photo on the form needs a signed-in user and the full schema, so it was checked by `ErrorPagesTest` only, not on a real Tomcat.
- **Not checked in a browser:** the browser's size message on the photo inputs, the redirect-back notices, and the expired-form page.

### 2026-11-17

- `./mvnw test-compile` while Docker was off; `TranslationsTest` on its own.
- V14 applied to a throwaway Postgres in WSL with every migration, through the detection app's `tests/erp_integration_check.py` as the `steelsight_detection` role: FRONT and LEFT rows both load, the role can't change a pose, and one row per worker and angle is enforced.
- The full suite with Docker: 284 tests, 0 failures.
- The new edit page section was rendered by the page tests but not looked at in a browser.

### 2026-11-21

- The database design document was compared with every migration, V1 to V14.
- The SRS review read the code and the SRS only; neither app was run.
- Full suite with Docker: 285 tests after V15 and V16, then 296 after Telegram, 0 failures.
- `TelegramNoticesTest` (10 tests) uses a mock bot. The tests roll back, so they run the after-commit step by hand, and check the exact Vietnamese message text.
- The detection app's `tests/erp_integration_check.py` applied V1–V17 to a real Postgres (pgserver) and ran as `steelsight_detection`: 35 of 35 checks, including the new V17 ones.
- Not checked: the new pages in a browser, a real Telegram bot, webhook registration, or the live gate.

### 2026-11-23

- Each migration was first run in order against a throwaway pgvector container, then through the full suite with Testcontainers.
- Full suite: 299 after Telegram and tickets, 293 after the overhaul's test updates, then 380 with the SRS test classes, 381 after automatic completion, 385 after the QR and 388 after V23, with 0 failures. `mvn verify` passed at the merge check.
- `schema_checks.sql` was rewritten for the new rules and run as the detection role, which also showed that role can't read notifications.
- A generated QR was rendered to an image and decoded with OpenCV; it gave back the exact bot link.
- The detection app's `tests/erp_integration_check.py` ran against V1–V22, and then V1–V23, in Docker as `steelsight_detection`: 21 of 21 checks each time.
- Not checked: the real Zalo bot and webhook, the Supabase Flyway history (unreachable from WSL), the new pages in a browser, a QR scanned with a phone, or the desktop app with real cameras.

### 2026-11-24

- The Render failure was traced through the code and GitHub's public API for the CI runs. Render's own dashboard couldn't be checked.
- `ZaloNoticesTest`: 26 of 26 with Docker. Full suite: 402 tests, 0 failures, after one test fix.
- `ZaloCommandsTest` (splitting and command matching) needs no database.
- Not checked: the commands with the real bot, or Render after the image fix.
- V24: `ZaloNoticesTest` 28 of 28, `ZaloCommandsTest` 4, `TranslationsTest` 3. Full suite (23:58 to 00:01): 407 tests, 1 failure, `SrsWorkflowTest.workflow124`, because it ran across midnight: its check-in "3 hours ago" was on the 24th and Team Attendance showed the 25th. Not caused by V24; it passed at 13:51.
- V25: full suite (00:05 to 00:09) 409 tests, 2 failures: `workflow124` again (midnight), and `ManagerPagesIntegrationTest.aFinishedShiftIsCompletedByTheSystem…`, which checked the old shift page wording. After updating that assertion, `ManagerPagesIntegrationTest` 27, `ZaloNoticesTest` 30, `SrsShiftsAndJobsTest` 17 and `TranslationsTest` 3 all pass.
- Not checked: the new wording with the real Zalo bot.

### 2026-11-25

- Report 3 was compared with the copy in git (`b6bbb9a`) by extracting the text of both and diffing; its ERD figures were read as images.
- Full suite: 402 tests, 0 failures, after fixing the new zone-code test.
- V26 on existing data: a throwaway pgvector database migrated to V25 with zones of every kind, a vest link, a visit and a violation using it, a team late setting and a burst alert, then V26. Codes came out GATE-IN, GATE-PPE, AREA-A, AREA-B and GATE-IN-2, every row survived, and the detection role could still read zones, write violations and visits, check out and close stale visits.
- The detection app's `tests/erp_integration_check.py` against V1–V26: 22 of 22.
- `docs/database-design.md` was compared with the migrated schema by a script: all 27 tables match column for column, with 52 foreign keys.
- Not checked: V26 against Supabase, the Zones page in a browser, or the desktop app's zone dropdown.
- Report 5: full ERP suite with JaCoCo attached from the command line, 402 of 402, 89.2% of lines and 70.6% of branches; detection pytest twice, 166 of 167 then 167 of 167 (one flaky test in the unused vest OCR code).
- V27: full suite 402 of 402, with the team-leader test rewritten. Generate: `EmployeeCodesTest` (4, with scripted draws forcing collisions) and a page test; full suite 407 of 407, twice.
- Local version: built and started with `scripts/local.sh`, sample data loaded and checked in the database, 5 roles signed in over HTTP and 17 pages opened, the Generate route called in the running app.
- Report 4 diagrams: every class and method name resolved against the code; all 61 rendered by the developer; 8 images reviewed, 2 fixed and re-rendered. Not checked: every one of the 61 images, or the report in a browser.
- The design documents were written from the code: roles and permissions from a migrated throwaway database, routes from the controllers, operations from the public methods, jobs from `JobScheduler` and `SiteJobs`, report sheets from `MonthlyReportWorkbook`. The package diagram was redrawn from the imports after the first draft was too tidy. Every relative link was checked.

### 2026-11-30

- Morning: Docker wasn't reachable, so only tests without a database ran (sign-in provider, translations, sign-in limiter). The database tests ran in the developer's CI, which found the three failures fixed at 10:13 and 10:40.
- After 11:16, every ERP change compiled and `TranslationsTest` passed; the page tests (Team search, shift attendance, alert text, dismiss, report key, appeal photo, Correct form) were left to CI. `ViolationAlertTextTest` ran.
- Evening: the job and workflow tests passed with Docker running; the check against the old code was stopped by the developer.
- Not checked: the new pages in a browser.

### 2026-12-01

- Full suite after V28: 423 of 424; the failing test was shown to fail without the change too, then fixed (`SrsTicketRulesTest`, 23 of 23).
- V29 and the card: full suite 426, then 427, with no failures.
- The 1.2.10 flow was tested on production by the developer with SQL: the re-run 00:00 job reported `told=1`.
- V30: full suite 429 of 430; the failing home page test fixed and run alone; after the overtime-only change, `SrsShiftsAndJobsTest` (23), `ShiftAttendanceTest` (22) and `AutoCloseCheckInTest` (7) passed.
- V31: full suite 435 of 435, after fixing 10 failing tests.
- Not checked: V30 and V31 on production, and the badge and ticket pages in a browser.
- Time off: full suite 437 of 437 after the names and V32, then 438 of 438 after V33. In the detection app the 6 new tests passed.
- Webcam: the translation, page and account tests passed. The design hook flagged an empty `<img>`, which was replaced. The local build for a browser check was stopped at the developer's request.
- Reset script: run twice on the local database after bringing it to V33.
- Review fixes: `SrsShiftsAndJobsTest` (24), `AccountPagesTest` (12), `AutoCloseCheckInTest` (7), `OneAdminAccountTest` (5) and `TranslationsTest` (3) passed. The full suite wasn't run again, and the JavaScript changes only had a syntax check.
- Not checked: the time off form and the webcam in a browser or with a real webcam, the scanner rule with a real camera, and the reset script on Supabase.

### 2026-12-02

- Demo accounts: run twice on the local database (V33): the first run created all six accounts and the team, the second changed nothing. The team got no work area locally, because every local area already belonged to Team A or B. Spring's `BCryptPasswordEncoder` 7.0.0 accepted the hash for `Demo@2026` and refused a wrong password. The spreadsheet was read back.
- Violation wipe: run twice on the local database: 11 violations, 1 appeal ticket and 33 notices removed, then nothing; 5 other tickets, 89 shifts and 27 visits left.
- Not checked: either script on Supabase, and signing in with a demo account in the app.

### 2026-12-08

- Full suite 448 of 448 after the change, then 451 of 451 with three new `ShiftAttendanceTest` cases (a day off with and without a visit, leave early).
- The SRS draft's text read back and compared with the previous version: only the intended paragraphs and rows changed; the zip tested.
- The diagram generator changed only the two ticket diagrams; Report 4's diff was only the ticket table.
- Not checked: the forms and buttons in a browser, V35 on Supabase, the scanner with a real camera, and the SRS draft opened in Word.
- Each redrawn figure looked at after rendering; every `.drawio` file and the SRS `document.xml` parse; the SRS draft opened in Word through automation and exported to a PDF of 166 pages without errors (the pages themselves not viewed: no PDF renderer). One `.drawio` file exported with draw.io 32.8.0: same layout, DejaVu font in place of Helvetica.

### 2026-12-10

- Each of the 14 figures passes the generator's checks and was looked at after rendering.
- The SRS draft validated against the schemas, opened in Word through automation, its table of contents updated and exported to a PDF of 168 pages; the pages of Figures 2 to 15, Table 15 and the edited screens were viewed. No "ERP" left except in the 10/12 Record of Changes row; the Company Settings screen gone.
- `report4_build.py` changed Report 4 only where the docs changed.
- Full suite: the first run had 2 failures and 3 errors (three messages with no Vietnamese text, a test still looking for the removed hint, the export tests locking a month without freezing the scores, and one overtime test that then passed alone). After the fixes, 456 of 456.
- Not checked: the pages in a browser, V36 on Supabase, and the ERD pictures (their sources changed, but they weren't rendered again).

### 2026-12-11

- SRS split: both new figures pass the swimlane checks; all 70 figure and 110 table captions run in order; Word refreshed the table of contents and the PDF pages 42–47 were viewed. The renamed tests: `SrsWorkflowTest` 9/9, `TeamsTicketsAndReportTest` 11/11, `SrsTicketRulesTest` 39/39.
- SRS Figures 34 and 38 viewed in a PDF export (pages 90 and 93); neither dropped column is named in the SRS text except the 10/12 change row.
- Report 4 Word document: opened by Word, table of contents updated, exported to a 188-page PDF; 116 figure and 122 table captions in order; leftover GitLab, free-tier and "ERP" mentions searched (only history rows and code names remain); key pages viewed.
- Docs: no GitLab left except the change row that records its removal; the Report 4 markdown rebuilt.
- Report 5: web app suite 456 of 456 (unit 84, integration 363, system 9), coverage from JaCoCo; detection 197/199 then 199/199; integration check 22/22 on a throwaway Docker database; the Word document exported to an 18-page PDF and pages 14, 17 and 18 viewed; tool versions confirmed unchanged.
- Figure 3: the rendered drawio viewed whole and the GitHub Actions box cropped after the GitLab logo was removed; page 11 of a PDF export viewed (still 188 pages, figures in order); the image inside the installed docx is byte-for-byte `docs/diagrams/png/1-1-architecture.png`. The Report 4 markdown changed only in the Figure 3 source link.
- Not checked: the pages in a browser, V36 on Supabase, and `scripts/render-diagrams.sh` run end to end with the new draw.io step.

### 2026-12-14

- V37: the bug was reproduced on a temporary PostgreSQL at V36, then V37 fixed both the existing and the new rows. Full suite: 459 of 459 at 23:43, and again after the new wording.
- Report 3 draft: every changed paragraph compared with the original text; only `word/document.xml` differs. Opened and exported by Word (168 pages); pages 9, 82 and 157 viewed.
- Report 4 draft: 119 figure and 124 table captions in order; opened and exported by Word (193 pages); pages 7, 89, 90, 92, 98 and 150 viewed. Rendering all 62 diagrams again changed only the four intended pictures, so `scripts/render-diagrams.sh` and its draw.io step work end to end.
- CI fix: the full suite run at 00:06, in the window that broke CI: 459 run, 0 failures, 2 skipped.
- Not checked: the developer's own 13 December visit on Supabase, the CI run and deploy after the merge, a real Zalo message with the new wording, and the pages in a browser.

### 2026-12-15

- Deck review: all 69 pages viewed, the main claims compared with the Report 3 and 4 drafts, and the claim about Intenseye and viAct checked with two web searches.
- New deck: passed the file validation, opened and exported by PowerPoint (62 slides), every slide viewed in overview sheets, and nine slides viewed again after the last layout fixes.
- Report 5: the 12 DET-DPL tests and both of their rounds read from `04_testing/Report5_Test_Report.xlsx`. The draft was opened and exported by Word (19 pages), and the three changed pages (3, 5 and 15) viewed.
- Not checked: `scripts/report5_test_cases.py` was only checked for syntax, not run, because it needs both apps' result files and overwrites the two workbooks. No tests were run on 15 December.

## Problems during the work

### 2026-11-04

| Problem | Outcome |
|---|---|
| Flyway deadlocked while enabling row level security | Moved to `afterMigrate__enable_rls.sql`, with a test that every table has it |
| Long test runs in the foreground blocked the developer's shell | Later runs went in the background |
| A headless browser install failed | Used scripted HTTP checks, then a later install without system packages worked |
| Port 5433 was already taken on Windows, so the database container could not start | Moved to port 55433 |
| An older database check depended on the time of day after the auto-close change | Fixed before the commit was finalised |

### 2026-11-05

| Problem | Outcome |
|---|---|
| `./mvnw` failed in WSL because `JAVA_HOME` points at the Windows JDK | Ran with the Linux JDK 17 |
| Port 8080 was already in use | Checked the logging on a separate copy on port 8099 |
| `Locale.of` doesn't exist on Java 17, which stopped the build | Replaced with `Locale.forLanguageTag` |
| A layout fragment named `head` also matched the page's `<head>` tag, causing 63 test errors | Renamed it `pageHead` |
| After that rename, 4 tests failed on the wording of shift times | Restored the original wording |
| The first full run of the safety work had 2 failures and 1 error out of 192 | Fixed the tests and code, including tests whose manager didn't run the worker's team, which the new rule requires |
| The headless browser wasn't ready in either session | The sessions ended first, so the browser check wasn't done |

### 2026-11-06

| Problem | Outcome |
|---|---|
| `0f3611f` had put the local database password in `application.yaml` and on GitHub | Removed from the file in `bc53de5`. It's still in git history, and history wasn't rewritten |
| Docker Desktop wasn't running | Wrote the Docker-dependent tests and the image without running them, then ran them all once Docker was back that afternoon |
| The first full run of the account, team and report work had 11 failures | Fixed: a missing admin permission in `V11`, tests reading the database before changes were written, and tests still expecting managers to handle tickets or edit people |
| The script that builds the transcript was in a temporary folder that was cleared | Rewritten for `6-11-2026.md` |
| The Supabase database URL, pasted as shown in Supabase, stopped the app at start-up | Split into a JDBC URL, username and password; the guide now warns about it |
| `git push` from WSL failed with no GitHub sign-in | The commit is local; the developer pushes from Windows, where they're signed in |
| The first test run for the documents failed at once because `JAVA_HOME` wasn't set | Ran again with `JAVA_HOME` set to the Linux JDK 17 |
| Docker isn't installed in this WSL | Only the 39 tests that need no database ran; the rest use the 15:31 results |
| The first list of test names missed three methods with digits in their names, such as `comingAt0815…` | Listed them again; all 244 are in the Test-Specs |
| Some expected results were first written from memory, such as the safety score times and the result of two officers deciding at once | Checked against the tests and corrected |
| A message key and its Vietnamese text in the IAM error table were guessed | Replaced with the real strings from `messages_vi.properties` |
| Several documents changed on disk while they were being written, probably in the editor | Left as they were and not overwritten |

### 2026-11-09

| Problem | Outcome |
|---|---|
| `./mvnw` failed in WSL because `JAVA_HOME` points at the Windows JDK | Ran with the Linux JDK 17 |
| Docker wasn't running for the first alert test run | Only the 12 tests that need no database ran; the alert tests passed once the developer started Docker |
| A test helper used the wrong `zone` column | Replaced with the helpers in `PageTestSupport` |
| A missing `AppUser` import stopped the first build of the fixes | Added the import |

### 2026-11-16

| Problem | Outcome |
|---|---|
| `./mvnw` failed in WSL because `JAVA_HOME` wasn't set | Ran with the Linux JDK 17 |
| `.env` points at the remote Supabase database, and its URL didn't resolve | Not used. Ran against an empty throwaway Postgres instead |
| The local Postgres needed credentials Claude didn't have, and pgvector isn't installed for the system Postgres, so migrations can't run locally | Tested only what runs before sign-in on a real Tomcat; the rest by the test suite in Docker |
| Docker wasn't reachable at first | Ran only the tests that need no database, then the full suite once the developer started Docker |
| The filter sent 413, but the `DispatcherServlet` read the broken upload again while showing the error page, which gave a 500 for a broken upload | The filter records the failure, so Spring doesn't read it again |
| Spring Security's default handler doesn't record why it refused, so the expired-form message never showed | `SecurityConfig` sets a handler that records the reason |
| Stopping the app with `pkill -f` matched Claude's own shell and ended it | Stopped it by process id instead |
| A new test expected `https://evil.example//x` to be refused, but Spring 7 reads it as the local path `/x` | Safe; the test now checks for `/x` |
| An existing test expected `decision=BOGUS` to give 404 | Updated to the new 400 on purpose |
| A start-up error printed the `.env` database URL, including its password, in a command's output during the session | Command output isn't part of the transcript. The transcript and this log were searched for the password and the Supabase host, with no matches. The password has been seen in this session's output, so consider changing it |

### 2026-11-17

| Problem | Outcome |
|---|---|
| Docker wasn't running at first | Compiled only, then ran the full suite once the developer started it |
| `TranslationsTest` failed: 4 new messages had no Vietnamese translation | Added the 4 keys; the test passes |
| `SoftDeletableRepository.require` treats a deleted user as not found, but the first lock query didn't | The lock query filters `deleted_at IS NULL`, so behaviour matches |
| The stylesheet is built by Tailwind from the templates, and wasn't rebuilt after the Extra angles section was added, so its `mt-2` class has no CSS | Not fixed yet; run `npm run build:css` |

### 2026-11-21

| Problem | Outcome |
|---|---|
| `./mvnw` failed because `JAVA_HOME` wasn't set | Ran with the Linux JDK 17 |
| Docker wasn't reachable from WSL at first, so the database tests couldn't start | Compiled only, then ran the full suite once the developer started Docker Desktop |
| `TranslationsTest` failed: English must not have `msg.*` keys, because English shows the text written in the code | Removed the 5 English `msg.*` keys; the Vietnamese ones stay |
| Telegram messages wait for a commit, and the tests roll back | The tests run only the Telegram after-commit steps by hand, leaving Spring's own alone |

### 2026-11-23

| Problem | Outcome |
|---|---|
| Docker Desktop wasn't connected to WSL at first, and the local PostgreSQL needed an unknown password | Compiled and ran the tests that need no database; the developer turned on Docker at 13:25 |
| The Supabase Flyway history query failed: the host is IPv6-only and WSL can't reach it | Not run. V19 is safe either way; the check is still needed before merging |
| After the overhaul, 103 tests failed across 17 classes | Mostly outdated tests, updated. Real bugs fixed: Violation Detail crashed with no reviewer, a duplicated `pattern` attribute on the account form, time fields shown as "7:00 AM", a damaged image causing a server error, an `Unpaged` crash, grace-period pay counted from the check-in, a duplicate zone name breaking the page, and team leaders able to open Pending Overtime |
| The usage limit was reached at 14:51 | Resumed at 19:23; the full suite then failed to start until Docker was back |
| The compiled stylesheet was missing classes the new templates use | Rebuilt during the merge check |
| `List.getFirst()` doesn't exist in Java 17 | Used `get(0)` |
| The usage limit was reached again at 23:14, before the logs were written | Written on 24 November |

### 2026-11-24

| Problem | Outcome |
|---|---|
| Docker Desktop wasn't connected to WSL at first | Compiled and ran the tests that need no database; the developer turned on Docker at 13:43 |
| The new hold-back test reset the retry time on every delivery row; in the full suite, SKIPPED rows from other tests broke a check constraint | Uses the existing `makeDue(user)` helper, which only touches that worker's PENDING rows |
| The local `.env` has no Zalo settings, so the value behind the bad QR couldn't be seen | Explained how to find and set the right link |
| `JAVA_HOME` wasn't set in the shell, so the first test run didn't start and only old reports were left | Ran with `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64` |
| `SrsWorkflowTest.workflow124` depends on the clock and fails when the suite runs across midnight | Reported as an open item; not changed |

### 2026-11-25

| Problem | Outcome |
|---|---|
| The local database needed a password, and reading it as the `postgres` system user was refused | Read the schema from the migrations, then from throwaway Docker databases |
| `JAVA_HOME` pointed at a Windows JDK | Ran Maven with `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64` |
| Many tests and the sample data insert zones without a code, so a `NOT NULL` code broke them | The code is given by a database trigger instead of the ERP |
| The new zone-code test assumed only work areas hold AREA codes, but other tests change a zone's kind after adding it | The test skips every code already taken |
| The translations test caught the Generate button's error message without a Vietnamese text | Translation added |
| The developer's stopped `steelsight-db` container already had that name and port 55433 | The local version uses `steelsight-local-db` and port 55434 |
| The sample data script no longer ran against the current schema (old category names, decided violations, steel-mill zones) | Rewritten for V27 |
| The user guide still described the per-team late rule and an account form with optional phone, WebP photos and no consent | Rewritten to match the code |
| No PDF tools for reading the reference report, and the scratch folder was cleared mid-session (its Python environments and files) | PyMuPDF installed in a new scratch environment; the folder recreated |
| Rendering PlantUML: Docker wasn't reachable from WSL, and downloading and running the PlantUML jar was refused by the permission check | The developer allowed one download-and-test command; the full render ran as the developer's own `!` command |
| The usage limit stopped the session at about 15:10 | Continued at 17:39 |
| Four class diagrams didn't render: line breaks in labels, aliases with spaces | Fixed in the generator for every diagram |
| The domain overview was unreadable and two labels overlapped in the account lifecycle | Redrawn and re-rendered |

### 2026-11-30

| Problem | Outcome |
|---|---|
| Docker wasn't reachable from WSL, and `JAVA_HOME` wasn't set | Ran tests without a database; the rest ran in CI |
| Taking the photo off New Account broke `FacePhotoCleanupTest` | Fixed |
| The frame rule broke two tests, one missed because the search only looked for `manager` and `leader` variables | Fixed, then every test that creates a shift was checked |
| A connection error cut off one reply at 15:56 | The work was finished in the next reply |
| The 22:07 fix to the 1.2.10 notice was lost; only its test was in the working tree the next morning | Fixed again on 1 December (V28) |

### 2026-12-01

| Problem | Outcome |
|---|---|
| Docker Desktop wasn't running | Started from WSL |
| A `Timestamp` would have changed the date format in the notice | Kept `OffsetDateTime` with a row mapper |
| The ticket test from `a570f26` compared seconds with minutes | Compared to the minute |
| The developer's first SQL test inserted nothing, and Supabase shows no rows for a `DELETE` | Queries to check `job_run` and the visit, `RETURNING` on the delete |
| V29 and the HSE-on-PPE-only change went against SRS (5) | Undone in V30 and the ticket changes |
| The first `visit_end()` let a second regular shift hide a forgotten check-out | Limited to overtime shifts |
| A Vietnamese text was missing for a new error, and the htmx option rendered with a line break | Translation added; the test matches the rendered option |
| A cached entity in a `@Transactional` test made the home page stale | The page is loaded once, after flagging |
| Removing `TICKET_CREATE` from the Admin broke the ticket queue (it listed categories through the new-ticket method) and tests that assumed two Admins or an Admin opening tickets | The queue has its own category list; those tests updated |
| The usage limit stopped the session at about 14:40 | Continued at 14:54 |
| The leave request is SRS 1.2.12, not 1.2.11 as asked | Pointed out, and 1.2.12 was used |
| Calling the visit list's early badge "not approved" would have been wrong, since it ignores time off | Its old wording kept |
| English category names come from the database, not the message files | V32 |
| A privilege check in the V33 test aborted the test transaction | The privilege is checked directly |
| The detection app's `.venv` is a Windows one | pytest ran through its Windows Python |
| `test_default_rescan_window_is_5_minutes` fails in the detection app because local settings set 120 s | Unrelated to the change; left as it is |
| The detection repo already had the developer's uncommitted changes in `engine.py`, `capture.py`, `app.js` and `test_frame_age.py` | Not touched |
| The screenshot tool can't sign in, and the local Docker build took too long | Stopped at the developer's request; no browser check |
| The local database was at V27 | V28 to V33 applied by hand, with Flyway history rows added locally only |
| The review asked to change V30 and V31, which are pushed | V34 for V30; the V31 comments skipped |

### 2026-12-02

| Problem | Outcome |
|---|---|
| Docker Desktop wasn't running | Started from WSL; the local database container was started for the tests |
| A query passed through `sh -c` lost its `$$` quoting | The queries were sent through a file |
| `openpyxl` wasn't installed, and the system Python refuses `pip install` | A temporary virtual environment in the scratchpad |
| The scratchpad's transcript script had been cleared | Written again |
| A few progress lines aren't in the session record | Left out of the transcript, as its header says |

### 2026-12-08

| Problem | Outcome |
|---|---|
| `JAVA_HOME` wasn't set for the Maven wrapper | Set to the system JDK 17 for each run |
| No PDF reader, image library or XML library in the system Python | Installed into the scratchpad only |
| The new test's 1-minute shift broke the 30-minute shift length rule | Made 1 hour |
| BR-71 was already the monthly report | The new rule is BR-77 |
| The plan-mode messages before the question aren't in the session record as text | Summarized in the transcript header |
| Downloading the draw.io desktop app to export the diagrams was refused by the permission check | Diagrams generated as draw.io XML and SVG from one model; the SVGs rendered with the installed Edge in headless mode. The developer later allowed the download, and draw.io's own export matched |
| The SRS draft was open in Word when the Record of Changes rows were added | Kept in the scratchpad until the file was closed |

### 2026-12-10

| Problem | Outcome |
|---|---|
| Python scripts that wrote Java text blocks broke on the `"""` quotes | Written with other quotes |
| The SRS was open in Word | Patched once the developer had closed it |
| No pandoc, zip or XML library in the system | Python's zipfile, and lxml, Pillow and PyMuPDF in a scratchpad environment |
| The summary had UC-16 removed with the Settings screen, but UC-16 is "Explain a Missing Check-out" | Only its link to the screen removed |
| The first patch removed the `company_setting` table from the SRS data model | Put back: V36 drops only a column |
| The two Figure 13 panels were kept together, leaving a page almost empty | Panel (a) may stand alone on its page |
| Running the downloaded PlantUML jar to render the ERD pictures was refused by the permission check | Sources updated; the pictures left for `scripts/render-diagrams.sh` |
| Two records of the session carry a time 7 hours early | Corrected in the transcript |

### 2026-12-11

| Problem | Outcome |
|---|---|
| Word had the SRS draft open at the start, and later Report 4 | Prepared on copies and installed once the developer had closed Word |
| The GitLab row filter for Report 4 also dropped the "Testing and images" row | Narrowed to the technology column |
| Word stores quotes as `&quot;`, so some text matches failed | Entities decoded before matching |
| The change-record insert searched for `<w:tr` and hit `<w:trPr>` | Searched for the row tag only |
| The first Report 5 rename also changed the 25/11 Record of Changes row | Re-run with the Record of Changes table skipped |
| A replacement `\190.2` was read as group 19; one general rule fired before a specific one | `\g<1>`, and the rules reordered |
| A scratch script named `numbers.py` shadowed the standard library and broke PyMuPDF | Renamed |
| The wait for Maven matched its own command line and never ended | Results read from the JaCoCo and Surefire files |
| Detection round 1 had 2 failures from the machine's own `data/settings.json` | Round 2 on a clean copy; DEF-08 |
| Word's own save of Report 5 was five times larger (fonts re-embedded) | Claude's patched file installed with Word's page numbers |
| An earlier "ERP" rename put a space in a Mermaid node id in `system-design.md` | Node renamed `WEB` |
| The permission check refused to run the draw.io Docker container twice | The developer allowed it; the first allowed run crashed and worked with `--shm-size=1g` |
| The developer's drawio still had GitLab text and a GitLab logo | Both removed before rendering |

### 2026-12-14

| Problem | Outcome |
|---|---|
| The permission check refused a read-only query on the production database. The developer approved that exact command later, but the host is IPv6 only and can't be reached from WSL, and no `DB_PASSWORD` was found in `.env` | Not worked around; a query was given for the Supabase SQL editor |
| No Linux JDK in WSL, and Docker was off at first | Maven run through `cmd.exe`; a temporary PostgreSQL used until Docker was on |
| Five SRS files disappeared during the test run | Reported with the restore command; the developer was tidying the folder |
| `ZaloNoticesTest` failed once after the new wording | Two old assertions removed |
| Word splits text across runs, so some searches in Report 4 failed | Matched on whole paragraphs |
| The data set pictures lost their XML namespaces when copied into Report 4 | Namespaces added; the file parses and Word opens it |
| The hidden Word used for the PDF check didn't quit | Only that process was stopped; the developer's own Word stayed open |

### 2026-12-15

| Problem | Outcome |
|---|---|
| No PDF tools in WSL (`pdftotext`, `pdftoppm`) | PyMuPDF run through `uv`, outside the project |
| Report 5's detection table added up to 187, but its total said 199 | The total was right: the script had no name for DET-DPL, so its 12 tests were skipped. Row and script fixed |
| Off-centre captions and a wrapped table row in the first version of the deck | Fixed before the deck was saved to the project |

## Open items

- The 15 December work isn't committed: the new deck, the Report 5 draft and markdown, `scripts/report5_test_cases.py`, and the 14 and 15 December transcripts and log.
- Deck: replace the `[Presenter – Part …]` placeholders and check the name on the AI slides; fill in the yellow text on slides 13, 15 and 17; check the risk answers on slide 18 against Report 2.
- Deck: slides 54, 58 and 60 show the 16 manual tests as not run. Run them before the defense, then update the slides and Report 5.
- Deck: decide which slides to hide as backup once the presentation time is known. 62 slides plus a 10–12 minute demo is a lot, and the architecture, class and sequence diagrams are small when projected.
- Report 5 draft: fill in "In charge" on the 15/12 row, then replace the main Word file.
- Any detection test file that `scripts/report5_test_cases.py` doesn't recognise is counted as DET-DPL. Add new files to `DET_MODULE`.
- Check that the CI run on `master` passed and Render deployed `3321e3e`, which runs V37 on Supabase.
- Confirm in the Supabase SQL editor that the 13 December 10:38 visit had no shift (the query is in the 14 December transcript, 00:08). If it had one, the late message has another cause.
- Report 3 and Report 4 drafts: fill in "In charge" on the 14/12 rows, update the tables of contents in Word, then replace the two main files.
- Report 3 says a person turns yellow at the 1.5 s reminder (1.2.5), but UC-08 says red. Decide which.
- The desktop app doesn't link a check-in more than 5 minutes late to its shift, so that person can check out early with no request (BR-29). Agreed on 14 December, not started.
- These still say one violation when both items are missing: `docs/database-design.md`, `docs/detailed-design.md`, `docs/detection-app-contract.md`, `docs/workflow-tutorial.md`, `02_design/DETECTION-MODULE-MAP.md` and `03_implement/STEELSIGHT-PPE-IMP-001_TDS.md`.
- The tutorial, test names and other docs still use the workflow numbers from before the merge in Report 3 (for example 1.2.12 and 1.2.13 for day off and leave early, now 1.2.11).
- `9a9712f` deleted the Report 4 markdown that `scripts/report4_build.py` builds. Retire the script or restore the file.
- `9a9712f` also committed a Word lock file, `~$port3_Software_Requirement_Specification.docx`. Remove it from git.
- `SrsWorkflowTest.workflow124` can still fail in the first hours of a month, because it opens My Attendance on the current month.
- ~~The 11 December work after 17:26 isn't committed.~~ Committed in `8a24436` on 11 December. The backups are in `target/srs-split/backup/`, which `mvn clean` deletes.
- Fill in "In charge" in the 11/12 Record of Changes rows of Report 4 and Report 5.
- Report 5: manual testing (M13) and acceptance (M14) haven't been run; DEF-02, DEF-04 and DEF-08 are open. For DEF-08, make the detection app's two default tests ignore the local `data/settings.json` (a change in that repository).
- Report 4's Figure 3 is wide, so its text is small at page width; it could go on a landscape page.
- ~~Run `scripts/render-diagrams.sh` once to check its new draw.io step.~~ Done on 14 December.
- `03_implement/STEELSIGHT-PLT-IMP-001_TDS.md` still mentions GitLab.
- Delete the old `Report5_Test Documentation.docx` and `Report4_Software Design Document.docx` (with spaces) and `Report5-Testing_Document.pdf` if nobody needs them; and the stale Word lock files `~$port5_Test Documentation.docx` and `04_testing/~$Report5_Unit_Test.xlsx`.
- The detection repository has an uncommitted `debug.bat` change from before this session.
- Run `scripts/demo-accounts.sql` on Supabase after the reset, add face photos for the demo workers, and delete or deactivate the demo accounts after the defense. `docs/demo-accounts.xlsx` is git-ignored since 8 December, but earlier commits still hold it and its shared password.
- Before running `scripts/wipe-violations.sql`, clear the detection app's failed and pending violations; afterwards empty the `evidence-photos` bucket (and appeal photos in `ticket-photos`).
- ADR-023 still describes Render's free tier, though the service has been on Starter since 29 November (`docs/deployment.md` was fixed on 11 December).
- The local `steelsight-local-db` container is running again: `docker stop steelsight-local-db`.
- Push, so Render runs V32 to V34. Then run `scripts/reset-and-seed-test-data.sql` (or only its reset part) in the Supabase SQL editor, and empty the `face-photos`, `ticket-photos` and `evidence-photos` buckets, keeping ADMIN's photo. After a reset without the test data, create team leaders, then teams, then workers.
- The detection app's scanner rule and ADR-124 aren't committed, and the same files have the developer's earlier uncommitted changes.
- A worker who leaves early with no time off request gets no check-out. If the Admin approves their Missing check-out explanation, the check-out is set to the shift end and they are paid in full. The user guide tells the Admin to reject it, but nothing enforces this. (Since 8 December, someone who did send a leave early request is set to the time they sent it.)
- Decide who resolves tickets that the retired Admins created or had in progress (review comment on V31); a V35 could apply the rule.
- Check in a browser: the "Left early (not approved)" column header on team attendance, and the webcam with a real camera.
- `docs/user-guide.md` (line 64) still offers Admin as a role when creating an account.
- Check in a browser and on a phone: the Day off and Leave early forms and buttons. Push so Render runs V35, then re-run the seed script if wanted. `demo-month.sql` and `dev-sample-data.sql` still insert old-style leave tickets. Open the SRS (6) draft in Word once to check the layout and refresh the table of contents.
- The local `steelsight-local-db` container may still be running: `docker stop steelsight-local-db`.
- On deploy, V31 (`73ad687`) deactivates every Admin account but ADMIN; the reset script then deletes them. V30 and the ticket changes (`51ec280`) deploy with it.
- Update the SRS (5) draft for one Admin account (it says "Another Admin will handle it" and lets the Admin open requests), the team leader frame rule (3.2.10), and the 1.2.11 Zalo message, which sends a count rather than a list.
- Report 4 still says HSE Officers handle PPE disputes and safety concerns.
- Decide how the Admin recovers a lost or hacked password: an emailed reset link or OTP (needs an email provider; check Render allows SMTP), and a reset from a Render setting.
- Decide whether "To review" after the explanation period should become "Not explained" and "Explanation rejected", and whether unexplained shifts go into the 07:00 summary.
- The Vietnamese `notice.PENDING_OVERTIME_LIST` says "giờ" (hours) for a number of records.
- Check in a browser: the Team search, the shift page's attendance, the Dismiss dialog, the appeal photo, the Correct form from a ticket, the "No check-out" badge and the ticket HSE forms.
- Report 4's "IAM create account" diagram still shows the face photo stored at creation.

- Nothing from 24 or 25 November is committed: the bot commands, the two review fixes, V24, V25, V26 (vest tables, burst alerts and the team late tolerance removed, zone codes), V27 (team leaders see their own violations), the rewritten `docs/database-design.md`, the new design documents and the logs, along with V23 from 23 November.
- Report 4 is rebuilt around 61 PlantUML figures in `Report4_Software_Design_Document.md`. Look through every figure, then carry the text and images into `Report4_Software Design Document.docx`; after a code change, rerun `scripts/report4_diagrams.py`, `scripts/render-diagrams.sh` and `scripts/report4_build.py`. The PlantUML jar is in a temporary folder; keep a copy, or use Docker or an installed `plantuml`.
- The local stack (`steelsight-local-db`, `steelsight-local-erp`) may still be running: `scripts/local.sh stop` or `reset`.
- Update Report 3's ERD (3.1.5) from section 4 of `docs/database-design.md`, or decide to change the code instead. Also fix its cover date (September) and restore the 23/11 row of its Record of Changes.
- Decide whether the bonus reductions (2/4/6%) move into `safety_policy`, as the SRS says, or stay fixed in the ERP.
- Decide whether to remove the `/api/**` key check, now that no endpoint is left behind it.
- Make the desktop app's camera settings name the zone by `zone.code` (SRS 3.2.30), and check the Zones page in a browser in both languages.
- Run the 15 manual system scenarios of `04_testing/Report5_Test_Report.xlsx` (sheet "System manual") on the deployed build with the real cameras and Zalo bot, then the acceptance session; fill in the team's testing roles in Report 5, section 3.1.
- ~~Give the MANAGER role `VIOLATION_READ_OWN`.~~ Done in V27 on 25 November.
- Update the TDS diagrams in `03_implement` that the detailed design marks out of date (ATT, SCH, PPE, TKT, NTF, RPT), and the detection TDS and Test-Specs (`STEELSIGHT-DET-*`, now also in this repo), which still describe vest numbers, the Telegram notifier and burst alerts and name deleted files. ADR-105 doesn't mention the face scanner that SRS BR-27 to BR-29 use.
- ~~Make `SrsWorkflowTest.workflow124` independent of the clock; it fails when the suite runs across midnight.~~ Fixed in `483161f`, except for the first hours of a month.
- Note in the SRS (3.2.10) that a shift is completed at check-out or when it ends, with no manual step.
- Fix Render: set the image URL to `ghcr.io/owochiii/steelsight_erp:latest` and deploy. Don't roll back to an image older than `febb2bf`, since the database is at V21 or later.
- Set `ZALO_BOT_LINK` to the bot's full `https://` link, then scan the QR again. If the bot token was ever in that variable, regenerate it.
- Try `/lich` and `/chamcong` with the real bot once deployed.
- Keep the local `.env` away from production while V23 is uncommitted, or a local run applies it to Supabase.
- Before merging to `master`: take a Supabase backup and run `select version from flyway_schema_history order by installed_rank;` from somewhere that can reach the IPv6-only host. If production is at V14, the merge runs V15–V23 against real data. Deploy the ERP before the updated desktop app.
- Test Zalo against the real bot: create it, set `ZALO_BOT_TOKEN`, `ZALO_BOT_LINK`, `ZALO_WEBHOOK_SECRET`, `ZALO_WEBHOOK_URL` and `APP_BASE_URL` on Render, link an account by scanning the QR with a phone, change a shift, and block the bot to see the retries end in FAILED. Set up the uptime ping (CR-13), or Render's sleep delays messages.
- Decide what should happen when someone with no shift checks in: today the visit is recorded with no pay and nobody is told.
- Update the SRS: zones with several cameras owned by a team (1.1.3, 1.4, BR-49), automatic shift completion (3.2.10 #10), BR-42's camera roles, and notes that BR-46 and BR-47 often give no suggestion. The list is in `04_testing/SRS-TRACEABILITY.md`.
- Decide whether to retire the "Safety concern" ticket category for good; it's hidden from new tickets.
- HSE no longer sees a worker's appeal reason unless the Admin uses "Ask HSE Officer".
- Rewrite `03_implement/STEELSIGHT-PPE-IMP-001_TDS.md`, which still describes the vest-link design (it has a note at the top).
- ~~Drop the `ppe_vest` and `ppe_linking` tables in a later migration, now that the desktop app no longer uses them.~~ Done in V26 on 25 November, with `safety_alert`.
- Check the new pages in a browser, in both languages: Review Queue, My and Team Attendance, Pending Overtime, Zones, Company Settings, Monthly Report, and the QR.
- Decide whether `Report3_Software_Requirement_Specification.docx` should stay in git; `b6bbb9a` added it.
- ~~The 21 November work isn't committed, in either repository.~~ The ERP part was committed in `b6bbb9a` on 23 November.
- ~~Set up Telegram~~ Telegram was removed on 23 November (V19). It was going to need: create a bot with @BotFather; on Render set `TELEGRAM_BOT_TOKEN`, `TELEGRAM_BOT_USERNAME`, `TELEGRAM_WEBHOOK_SECRET` and `TELEGRAM_WEBHOOK_URL`; put the same token in the detection app's `.env`.
- ~~Check the Telegram card on the home page and the schedule button on the Shifts page in a browser.~~ Telegram was removed on 23 November; the schedule button now sends on Zalo, and the stylesheet was rebuilt.
- ~~Decide whether Telegram goes back into the SRS, or stays an extra.~~ Removed on 23 November.
- ~~With V15, someone working more than 2 hours past their shift gets an estimated check-out that HSE must correct.~~ V22 follows BR-35 instead: the visit is flagged Incomplete and closed 4 hours after the shift, with no guessed check-out time.
- ~~The other SRS gaps from the 21 November review are still open (transcript, 13:10). The zone-to-team fallback is parked.~~ The 23 November work covers the SRS rules the ERP can enforce, and zones are now owned by teams; `04_testing/SRS-TRACEABILITY.md` lists what's left.
- The 17 November work isn't committed: V14, the extra face angles, the CodeRabbit fixes and the documents.
- Deploy V14 to Supabase (Flyway runs it on the next start), then upload LEFT and RIGHT photos for workers, ideally photos taken by the gate camera.
- Run `npm run build:css` so the Extra angles section's spacing (`mt-2`) gets its CSS, and check the section in a browser in both languages.
- The ERP's `camera` table is empty, so every violation the detection app sends is refused. Add the cameras (the SQL is in the 17 November transcript).
- Name the extra face photos in the consent record for biometric processing (gap G11).
- ~~Today's security work isn't committed.~~ Committed as `23e5929` on 12 November. `V12` and `V13` run on the next deploy.
- The 16 November error handling work (ADR-025) isn't committed.
- Check in a browser: the photo size message when choosing a large photo, a notice after a failed button, a stale edit keeping the form, and the expired-form page, in both languages.
- Decide whether a shift needs a maximum length.
- The `.env` database URL looks malformed (it didn't resolve as a host); check it if the app is meant to run locally against Supabase.
- The detection service must retry on 429, keep its clock accurate, and send camera codes that exactly match the `camera` table.
- Sign the detection API's requests with HMAC, which needs a matching change in the detection codebase.
- Remaining low findings from the review: no Content-Security-Policy, no second login factor for admins and the first admin isn't forced to change the password, sign-in lockouts can be triggered by anyone and reset on restart, and ~~no limit on photo uploads~~ (photos are limited to 5 MB by the app since 16 November, with a 20 MB ceiling).
- Run a dependency vulnerability scan; the app is on Spring Boot 4.0.0.
- Check the attendance change history in a browser, in both languages.
- The database password default was removed from `application.yaml`, but it stays in git history on GitHub through `0f3611f` and older commits. Change it anywhere it's used, and don't reuse it for Supabase.
- The deployment work isn't fully tested. The new tests that need no Docker pass (21, including translations), but the full suite and `docker build` need Docker Desktop running. Nothing has run against a real Supabase project or Render yet.
- `94a2c3c` and `f005861` are pushed and merged to `master` (PRs #1 and #2). Check the workflow ran, make the image package public, then create the Render service from the image, following `docs/deployment.md`.
- The design documents need DPO sign-off, the article numbers of Luật 91/2025 and NĐ 356/2025, and a review of the ADR deciders.
- Decide on the 12 gaps in `02_design/MODULE-MAP.md` §6, especially manual check-ins with no shift (G1), no consent record for face enrolment (G11), and forgotten check-outs staying open when detection is off (G7).
- Run the Red Gate from the Test-Specs on the critical test cases, and add JaCoCo if coverage should be measured.
- Answer whether the detection service notes move from `.env.example` into `docs/deployment.md`.
- Check the account, team and report pages in a browser, and open an exported report in Excel.
- A leave request doesn't cancel shifts, so an approved leave day still counts as a no-show unless admin cancels that shift.
- The detection service needs the face bucket name, and must process `PENDING` face photos from it.
- Check the redesign and new pages in a browser, on desktop and phone, in both themes and both languages.
- ~~The detection software needs its own change to count violations and call the alert API, and it needs `STEELSIGHT_DETECTION_API_KEY` set on both sides.~~ Burst alerts were removed (CR-02); the API went in V26 on 25 November.
- Show the camera image once Supabase Storage is added. A worker warned about their pay can't currently see the photo when disputing a violation.
- The detection service must call `close_stale_check_ins()` and set `shift_id` on check-ins.
- Managers who were already signed in need to sign in again for their menu to update.
- No-shows appear on the dashboard's roster for today, but not on the Attendance page.
- A worker who leaves and returns mid-shift gets "early" on the first visit and "late" on the second.
- ~~The 10 December work isn't committed.~~ Committed in `bedf0f0` on 11 December. V36 runs on the next deploy and drops `company_setting.half_day_unexplained` and `pending_overtime.leader_note`.
- ~~Render the changed ERD and design diagrams again with `scripts/render-diagrams.sh` (2-3 and 2-7 ERDs, 3-5 class, 3-10 state, 3-11 sequence), rebuild Report 4, and swap SRS Figures 32 and 37 if their pictures change: they still show `leader_note` and `half_day_unexplained`.~~ Done on 11 December; the SRS figures were 34 and 38.
- The desktop app still says "ERP" (its `steelsight/erp/` package and the labels "Mã camera ERP", "Đồng bộ ERP"); the SRS now calls them "web app".
- On demo day only a locked month can be exported: export last month, not the current one.
- `docs/workflow-tutorial.md` says a check-out 1 hour after the shift end gives 40 minutes pending; BR-34 counts all the time from the shift end (60 minutes).
- `SrsShiftsAndJobsTest.aVisitThatRunsOnIntoAnOvertimeShiftIsNotFlaggedAndCountsAsOvertime` failed once in a full run and passed alone and in the next run; it may depend on the time of day or on test order.
