# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

Steelsight is a site-safety and attendance ERP for one construction site. Four roles use it in a browser:

- **Worker** (Site or Office group): sees their timetable, attendance, PPE violations and safety score, disputes a wrong violation, and opens tickets such as leave requests or safety concerns. Usually on a phone, on site.
- **Team leader** (Manager): plans shifts for their one team, sees the team's attendance, reads and comments on the team's tickets, and exports the team's monthly report for accounting. Is also treated as a worker for their own violations and score. Often on a phone, on site.
- **HSE officer**: reviews PPE violations from the cameras, names the worker on unidentified ones, gives the Admin the facts about attendance errors when asked, records check-ins by hand, and watches safety by shift. HSE handles PPE only.
- **Admin**: there is exactly one Admin account. No other account can become Admin, and the Admin opens no tickets. The Admin manages every account and team, handles every ticket (shifts, attendance, safety concerns), decides PPE disputes, can plan any shift, and exports the monthly report for every worker.

The product's first audience is the grading panel at the course demo (see `docs/demo-script.md`). It must also hold up as if a real site used it every day.

## Product Purpose

Cameras at the site gate and work zones detect who checked in and out, and who isn't wearing a hard hat or vest. Steelsight turns those detections into attendance records, confirmed PPE violations, a safety score per worker, and a monthly report that accounting uses for bonuses. The demo story is "one violation, from gate to bonus".

It succeeds when each role can finish its job without help: a worker understands why their score changed and can appeal, the HSE officer clears the review queue quickly, and the Admin trusts the monthly export.

## Positioning

Attendance and PPE compliance come from the same cameras. The detection app on the site laptop (YOLO26 for hard hats and vests, InsightFace for faces) only records events. The ERP makes the decisions: it computes attendance tags, has people confirm violations, routes disputes to the Admin, and produces the safety score. Notices go to the ERP first, then to Zalo.

## Operating Context

- Workers and team leaders mostly use phones outdoors, sometimes in direct sunlight, sometimes wearing gloves. The HSE officer and the Admin use a desktop or laptop browser in the office.
- Notices go to Zalo, which is the channel workers already use.
- Monthly reports are exported as `.xlsx` for accounting.
- The detection app is a separate Windows desktop app with its own pywebview window. That window is not part of this product record.
- SRS version 5 (`Report3_Software_Requirement_Specification (5).docx`) is the source of truth. Code follows it as closely as possible.

## Capabilities and Constraints

- Server-rendered Spring Boot 4 with Thymeleaf templates and htmx partial swaps (ADR-002). There is no SPA, and the only page script is `static/js/app.js`. Tailwind 4 is built from `src/main/frontend/app.css` into `src/main/resources/static/css/app.css`, which is committed. Icons are a committed Lucide sprite (`static/img/icons.svg`).
- Two languages, English and Vietnamese, switched with EN / VI on every page (`messages.properties`, `messages_vi.properties`). Every label must fit in both.
- Light and dark themes, toggled at the top of every page.
- Sign-in uses an employee code and password. A password set by the Admin forces a change at the next sign-in, and the menu stays hidden until it's done.
- The sidebar shows only what the signed-in role can use.
- Mistakes are shown where they were made (ADR-025).
- Routine status changes happen automatically (for example, a shift becomes COMPLETED on its own). Manual steps remain only where the Admin must decide.
- Hosted on Render Starter (0.5 CPU, 512 MB) with Supabase. Pages must stay light to render.
- Undecided: password reset by email OTP is still being researched.

## Brand Commitments

- The product name is **Steelsight**. Never call it "Siteworks".
- The UI should look like a working ERP, with Odoo as the reference (ADR-002, `docs/tech-stack.md`).
- Role names in the UI: Worker, Team leader (Manager), HSE officer, Admin.

## Evidence on Hand

- Role-by-role workflows: `docs/user-guide.md`, `docs/workflow-tutorial.md`.
- Demo flow and seeded accounts: `docs/demo-script.md`. Local sample data: `scripts/dev-sample-data.sql`. Load-test rows on prod use the `BENCH-` prefix.
- Design and requirements: Report 3 (SRS v5), Report 4 (SDD, `Report4_Software_Design_Document.md`), Report 5 (tests), and the ADRs in `02_design/adr/`.
- There are no real customers, testimonials or field metrics. Don't make any up.

## Product Principles

1. **Plain for people who don't use software much.** One clear job per screen, plain words, and no jargon. A worker should understand their own score and violations without being shown how.
2. **Vietnamese first.** Write and size every label for Vietnamese. English is secondary.
3. **Works on a phone in the sun.** Worker and team-leader pages must be readable outdoors and usable with big touch targets.
4. **The system handles routine steps; people decide the rest.** Automate status changes, and ask for a person only where judgement is needed: confirming a violation, deciding a dispute, handling a ticket.
5. **Ready for the demo, honest in use.** Every screen in the demo path must be convincing, but nothing should be faked. Show real states, including empty ones and errors.

## Accessibility & Inclusion

- Outdoor phone use: strong contrast (at least WCAG AA, higher for key status and score information), large touch targets, and nothing that depends on hover.
- Low tech literacy: plain labels, explicit confirmations for actions that can't be undone, and errors that say what to do next.
- Vietnamese-first: every layout must handle Vietnamese text, which is longer and uses diacritics, without clipping.
