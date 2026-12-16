# Report 4: from "(3)" to "(3) DRAFT"

- **New draft:** `Report4_Software_Design_Document (3) DRAFT.docx` (261 pages)
- **Made from:** `Report4_Software_Design_Document (3).docx`
- **Date:** 16/12/2026
- **Hardware, network and AI parts (2, 3.1, 4):** only the points in the second table were changed; 3.2 and 8 are unchanged

"Page" is the page number printed in the draft. Row numbers that only moved are left out.

## Pictures replaced

Figures 1, 2, 3, 4, 5, 40, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 113, 115, 116, 117, 119.

## Text and tables

| # | Page | Section | Row | Before | Now |
| --- | --- | --- | --- | --- | --- |
| 1 | 19 | I. Record of changes | 16/12/2026 | (new) | Two new rows; "In charge" is blank |
| 2 | 2 to 17 | Contents, lists of figures and tables | | | Page numbers updated; Table 47 is "after V40"; the two lists are plain text, so that "Update field" does not replace them with the main contents |
| 3 | 23 | 1.3 Software Architecture | under the picture | Image Details | (deleted) |
| 4 | 21 | 1.1 System Context Diagram | Worker / office staff | error, missing check-out, leave, other), Zalo | error, missing check-out, day off, leave early, other), Zalo |
| 5 | 21 | 1.1 System Context Diagram | Manager (team leader) | of his team, comments on team tickets, overtime facts. | of his team, overtime facts. |
| 6 | 21 | 1.1 System Context Diagram | Guard / desktop operator | and detection settings after the desktop login. Out: live | and detection settings (no login needed). Out: live |
| 7 | 22 | 1.2 Multi-Tier System Architecture | 3. AI and backend processing | even while the free Render service sleeps. | even while the Web app restarts or is being deployed. |
| 8 | 23 | 1.3 Software Architecture |  | code after migration V38 (25/11/2026). | code after migration V40 (16/12/2026). |
| 9 | 24 | 1.3 Software Architecture |  | the Web app sleeps on the free tier of Render live in | the Web app restarts or is being deployed live in |
| 10 | 26 | 1.5 Deployment | Render web service (Starter plan) | Render free web service … free web service | Render web service … Render web service (Starter plan) |
| 11 | 26 | 1.5 Deployment | Render web service (Starter plan) | at start-up. The service sleeps after 15 minutes idle; an uptime … an uptime monitor keeps it awake | at start-up. The Starter plan (0.5 CPU, 512 MB) does not sleep; an uptime … an uptime monitor checks /actuator/health every 5 minutes |
| 12 | 26 | 1.5 Deployment |  | changes the schema. Render's free service sleeps … Render's free service sleeps after 15 minutes idle and takes about a minute to wake; an outside … every 5 minutes to keep it awake, and a | changes the schema. The Render service is … The Render service is on the Starter plan, which does not sleep; an outside … every 5 minutes and reports when the site is down, and a |
| 13 | 28 | 1.6 Technology Stack and Justification | Backend | migrations V1 to V38, plus row | migrations V1 to V40, plus row |
| 14 | 28 | 1.6 Technology Stack and Justification | Backend | caught up after Render wakes | caught up after a restart |
| 15 | 30 | 1.6 Technology Stack and Justification | Hosting | Render free web service … free web service | Render web service … Render web service (Starter plan) |
| 16 | 30 | 1.6 Technology Stack and Justification | Hosting | Keeps the free … Keeps the free Render service awake | Reports when the site … Reports when the site is down |
| 17 | 30 | 1.6 Technology Stack and Justification | Hosting | Jobs and Zalo messages aren't delayed by Render sleeping (CR-13) | An outage or a failed deploy is seen at once (CR-13) |
| 18 | 32 | 1.7 Communication Protocols and Ports | HTTPS | Every 5 minutes, so the free … minutes, so the free service stays awake | Every 5 minutes, to see that the site … see that the site is up |
| 19 | 32 | 1.7 Communication Protocols and Ports | HTTPS | deploy after the pipeline passes on main … pipeline passes on main | deploy after the tests pass on master … tests pass on master |
| 20 | 33 | 1.7 Communication Protocols and Ports | HTTPS | and pull request while the code is on GitHub | and pull request |
| 21 | 125 | 3.3 Authentication and Authorization | Guard or desktop operator | Local password hashed with PBKDF2 | No login. The application runs locally on the site computer, and its pages open only in the window that the application starts (launch token) |
| 22 | 125 | 3.3 Authentication and Authorization | Handle and decide tickets, decide appeals | Yes, not their own | Yes |
| 23 | 126 | 3.3 Authentication and Authorization | Read the team's tickets | Read and comment on the team's | Read the team's |
| 24 | 126 | 3.3 Authentication and Authorization | Read a PPE appeal and write the facts when asked | Read and comment … Read and comment on a ticket when asked … ticket when asked for facts | Read a PPE appeal and write … PPE appeal and write the facts when asked … facts when asked |
| 25 | 125 | 3.3 Authentication and Authorization | Create a ticket, view own tickets | Yes | - |
| 26 | 126 | 3.3 Authentication and Authorization | Zones and cameras | Zones, cameras, company settings | Zones and cameras |
| 27 | 127 | 3.3 Authentication and Authorization |  | given VIOLATION_READ_OWN in V40 (16/12/2026), as Report | given VIOLATION_READ_OWN in V27 (25/11/2026), as Report |
| 28 | 129 | 3.4 Protection of Personal Data |  | on Render and masked variables in CI … masked variables in CI (GitHub Actions). They are | on Render and secrets in GitHub … and secrets in GitHub Actions. They are |
| 29 | 170 | 5.2 Domains and Entity Relationships | Tickets | errors, missing check-outs, leave and … missing check-outs, leave and others. | errors, missing check-outs, day off and leave early … off and leave early requests, and others. |
| 30 | 170 | 5.2 Domains and Entity Relationships | Month Closing, Settings and Jobs | of report exports, company options and the | of report exports, the appeal and explanation periods and the |
| 31 | 177 | 5.3.2 Teams, Zones and Shifts | code | it (SRS 3.2.23, 3.2.30; V26) | it (SRS 3.2.23, 3.2.29; V26) |
| 32 | 178 | 5.3.3 Attendance |  | by hand by an HSE Officer. A hand | by hand by the Admin. A hand |
| 33 | 181 | 5.3.3 Attendance | incomplete | shift end (BR-35). Defaults to | shift end (BR-35). Never set by the system on a visit with no shift (V37). Defaults to |
| 34 | 182 | 5.3.3 Attendance |  | after the shift end plus 20 minutes … plus 20 minutes without an … an overtime shift (BR-34). It is | after the shift end, when the check-out is more than 20 minutes … than 20 minutes late, without an … an overtime shift (BR-34, WF 1.2.10). It is |
| 35 | 175 | 5.3.3 Attendance |  | 12 / leader_note / text / Variable /  / Yes / No / The team leader's note for the Admin, up to 500 characters | (deleted) |
| 36 | 183 | 5.3.3 Attendance | start_at | the shift end plus 20 minutes | the shift end (visit_end, so the end of an overtime shift the visit ran on into) |
| 37 | 184 | 5.3.4 PPE Violations and Safety Score | violation_type | NO_HARD_HAT, NO_VEST or NO_HARD_HAT_AND_VEST … NO_HARD_HAT, NO_VEST or NO_HARD_HAT_AND_VEST when both are … NO_HARD_HAT_AND_VEST when both are missing (BR-45). … both are missing (BR-45). NO_GLOVES … are missing (BR-45). NO_GLOVES and | NO_HARD_HAT or NO_VEST; … NO_HARD_HAT or NO_VEST; both items … or NO_VEST; both items missing gives … both items missing gives two rows, one per item (BR-45). NO_HARD_HAT_AND_VEST, … per item (BR-45). NO_HARD_HAT_AND_VEST, NO_GLOVES and |
| 38 | 187 | 5.3.5 Tickets |  | is ADMIN, and an Admin can't … and an Admin can't handle a ticket they opened. The team … ticket can read it and comment, but not … not decide it. The Admin can … Admin can ask an HSE Officer … an HSE Officer for the … Officer for the facts of a shift, who can … can then read and comment on that ticket … on that ticket (SRS 3.2.22). | is ADMIN, and the one Admin account, … the one Admin account, which decides every ticket, opens none (V31). The team … ticket can read it, but not … not decide it. For a PPE appeal (and only then), the Admin can … Admin can ask the HSE Officer … the HSE Officer of that shift for the … shift for the facts, who can … can then read that ticket … read that ticket and writes the facts on it (SRS 3.2.22 |
| 39 | 188 | 5.3.5 Tickets |  | of ticket. The five categories of … error, Missing check-out, Leave request … Missing check-out, Leave request and … check-out, Leave request and Other. | of ticket. The six categories of … error, Missing check-out, Day off request (code LEAVE), Leave early … (code LEAVE), Leave early request (LEAVE_EARLY) … Leave early request (LEAVE_EARLY) and Other. |
| 40 | 190 | 5.3.5 Tickets |  | (new) | 20 / day_from / date / 4 bytes /  / Yes / No / First day of a day off request (BR-68) |
| 41 | 190 | 5.3.5 Tickets |  | (new) | 21 / day_to / date / 4 bytes /  / Yes / No / Last day of a day off request; required with day_from, and not before it |
| 42 | 189 | 5.3.5 Tickets | assignee_id | The Admin working on it | The Admin who started to handle it; set by the Web app, nobody is assigned by hand |
| 43 | 189 | 5.3.5 Tickets | shift_id | attendance error, missing check-out or leave … missing check-out or leave request; … check-out or leave request; one open | attendance error, missing check-out, leave early request or an … early request or an older leave ticket; … an older leave ticket; one open |
| 44 | 190 | 5.3.5 Tickets | leave_type | UNPAID for a leave request … for a leave request | UNPAID for a day off or leave early … off or leave early request |
| 45 | 190 | 5.3.5 Tickets | leave_from | Start of the leave … of the leave | Start of the leave, on older leave tickets … on older leave tickets only (before V35) |
| 46 | 190 | 5.3.5 Tickets | leave_to | End of the leave; required with | End of the leave on older leave tickets; required with |
| 47 | 191 | 5.3.5 Tickets |  | facts of a ticket; they may … read it and comment (SRS 3.1.3). | facts of a PPE appeal; they may … read it and write the facts (SRS 3.1.3). |
| 48 | 191 | 5.3.6 Notifications |  | app may be asleep: one VIOLATION_ALERT | app may be down: one VIOLATION_ALERT |
| 49 | 194 | 5.3.7 Month Closing, Settings and Jobs | provisional | True when the month wasn't … when the month wasn't locked yet, … month wasn't locked yet, so the … locked yet, so the figures may still change | True for a file exported before its month was … before its month was locked (before … month was locked (before V36); since then a month is exported only once it is locked, so it … is locked, so it is always false |
| 50 | 195 | 5.3.7 Month Closing, Settings and Jobs |  | 94 (company_setting). The company options, in a | 94 (company_setting). The working-day periods for appeals and explanations, in a |
| 51 | 194 | 5.3.7 Month Closing, Settings and Jobs |  | 2 / half_day_unexplained / boolean / 1 byte /  / No / No / On: an unexplained missing check-out is paid 50% of the shift; off: 0 hours and To review (BR-36). The Admin sets it on Company Settings. Defaults to false | (deleted) |
| 52 | 195 | 5.3.7 Month Closing, Settings and Jobs |  | the Web app slept is caught … up once (SRS 3.2.38, CR-12). | the Web app was down is caught … up once (SRS 3.2.37, CR-12). |
| 53 | 195 | 5.4 Functions, Triggers and Row Level Security |  | app may be asleep on Render's free tier. Table 96 | app may be down or restarting. Table 96 |
| 54 | 196 | 5.4 Functions, Triggers and Row Level Security | close_stale_check_ins(time_zone) | 20 minutes after its shift end and closes … visit with no shift closes … with no shift closes once … day has passed (BR-35). Called by … by the detection app and the | 20 minutes after visit_end and closes … visit with no shift, or whose shift was … or whose shift was cancelled, closes once … day has passed and is not flagged (BR-35, V37). Called by … by the detection app, the hourly job and the |
| 55 | 198 | 5.6 Photo Storage Layout |  | photo goes through an Web app | photo goes through a Web app |
| 56 | 199 | 5.8 Differences from the Report 3 Data Model | pending_overtime | also user_id, overtime_shift_id, leader_note, decided_at | also user_id, overtime_shift_id, decided_at |
| 57 | 200 | 5.8 Differences from the Report 3 Data Model | ticket | leave_from, leave_to; also cancelled_at | day_from, day_to (V35); leave_from and leave_to stay for older tickets; also cancelled_at |
| 58 | 200 | 5.8 Differences from the Report 3 Data Model | ticket | A ticket can | A day off runs from one day to another with no clock times; a ticket can |
| 59 | 200 | 5.8 Differences from the Report 3 Data Model | ticket_category | The five categories of | The six categories of |
| 60 | 202 | 6.1.1 Web app | identity | that record" check), Permissions, CompanySettings | that record" check), Permissions |
| 61 | 202 | 6.1.1 Web app | ticketing | Ticket, TicketCategory, CategoryCode, TicketComment, TicketStatus, TicketOutcome; | Ticket, TicketCategory, CategoryCode, TicketStatus, TicketOutcome; |
| 62 | 202 | 6.1.1 Web app | jobs | jobs of SRS 3.2.38) | jobs of SRS 3.2.37) |
| 63 | 205 | 6.2 Feature Design | 6.2.8 | ticket, ticket_category, ticket_comment, ticket_participant | ticket, ticket_category, ticket_participant |
| 64 | 208 | 6.2.2 Accounts, Face Photos and Zalo Link | AccessPolicy | canUpdateUser, canAssignShift, canReadTicket, canUpdateTicket, canCommentTicket: every record-level | canUpdateUser, canAssignShift, canReadTicket, canUpdateTicket: every record-level |
| 65 | 208 | 6.2.2 Accounts, Face Photos and Zalo Link | PhotoStorage | See 3.12 | See Section 6.2.12 |
| 66 | 207 | 6.2.2 Accounts, Face Photos and Zalo Link | AppUser, FaceEmbedding | See Section 5.3.1 and 2.3.1 | See Section 5.3.1 |
| 67 | 214 | 6.2.5 Attendance and Pending Overtime |  | with no guessed time (BR-35). Only … visit by hand, from an … or missing check-out ticket with a photo … of the gate screen; each correction keeps … its history (BR-39). Time after the shift … the shift end plus 20 minutes becomes pending | with no guessed time; a visit with no shift is closed after midnight but not flagged, and its notices say "Quét mặt vào/ra công trường" (face scan into or out of the site) instead of "Chấm công" (BR-35). Only … visit by hand, usually from an … or missing check-out ticket; an attendance error needs a photo … of the gate screen (BR-66). Each correction keeps … its history (BR-39). With a check-out m |
| 68 | 215 | 6.2.5 Attendance and Pending Overtime | AttendanceCalculator, ShiftAttendance | hours, absences, half day for an … half day for an unexplained missing check-out … unexplained missing check-out (company setting, BR-36), valid and | hours, absences, half the shift for a … the shift for a missing check-out … a missing check-out not explained in time or rejected (BR-36), valid and |
| 69 | 215 | 6.2.5 Attendance and Pending Overtime | PendingOvertimeService | createFromVisits, expire, cancel, leaderNote, listOpen | createFromVisits, expire, cancel, listOpen |
| 70 | 223 | 6.2.8 Tickets |  | in one of five categories: PPE … error, missing check-out, leave request … missing check-out, leave request and … and other (BR-60). Every ticket … Admin (BR-61), and an Admin can't … and an Admin can't handle a ticket they opened. The team … author can read and comment. The Admin can … Admin can ask an HSE Officer … an HSE Officer for the … Officer for the facts of a shift, who can … can then rea | in one of six categories: PPE … error, missing check-out, day off request, leave early … off request, leave early request and … and other (BR-60). A day off covers every regular shift of the person from one day to another (BR-68); a leave early request has no clock times and counts from the real check-out to the shift end (BR-77). Every ticket … Admin (BR-61), and the one Admin account … the one A |
| 71 | 223 | 6.2.8 Tickets | Ticket, TicketCategory | Ticket, TicketCategory, TicketComment | Ticket, TicketCategory |
| 72 | 223 | 6.2.8 Tickets | TicketController | new ticket, detail, comment, take, assign, ask HSE, | new ticket, detail, ask HSE, |
| 73 | 223 | 6.2.8 Tickets | TicketService | create, openDispute, addComment, assign, askHse, saveHseFacts, | create, openDispute, askHse, saveHseFacts, |
| 74 | 227 | 6.2.10 Scheduled Jobs and Month Closing |  | run missed while Render slept runs once | run missed while the Web app was down runs once |
| 75 | 227 | 6.2.10 Scheduled Jobs and Month Closing | day-end | closes stale visits (BR-35), splits time after the shift … the shift end plus 20 minutes into pending overtime (BR-34), sets | closes stale visits (BR-35) and tells each person with a flagged visit once, turns a check-out more than 20 minutes late into pending overtime from the shift … the shift end (BR-34), sets |
| 76 | 227 | 6.2.10 Scheduled Jobs and Month Closing | morning | Tells the Admins how many … much overtime is pending, and each team leader their team's pending overtime … their team's pending overtime | Tells the Admin how many … much overtime is pending (WF … overtime is pending (WF 1.2.10) |
| 77 | 227 | 6.2.10 Scheduled Jobs and Month Closing | old-tickets | Tells the Admins how many | Tells the Admin how many |
| 78 | 227 | 6.2.10 Scheduled Jobs and Month Closing | month-end | Tells the Admins the open | Tells the Admin the open |
| 79 | 227 | 6.2.10 Scheduled Jobs and Month Closing | month-lock | Locks last month … Locks last month and | Overturns last month's … Overturns last month's appeals that are still undecided (BR-64), then locks the month and |
| 80 | 229 | 6.2.11 Home Page and Monthly Report |  | and violations; HSE's queue and on-site list; the Admin's | and violations; HSE's review queue; the Admin's |
| 81 | 229 | 6.2.11 Home Page and Monthly Report |  | the site (BR-71). Before the month … (BR-71). Before the month is locked it says "Provisional". Each export | the site (BR-71). A month can be exported only once it is locked, from the 3rd … locked, from the 3rd working day of the next month. Each export |
| 82 | 232 | 6.2.13 Desktop Application: Gate, PPE, Outbox and Sync |  | a hard hat for 10 seconds or a … a vest for 3 seconds gets … gets a spoken reminder, then a violation … both missing is one NO_HARD_HAT_AND_VEST … missing is one NO_HARD_HAT_AND_VEST (BR-40 to | a hard hat or a … a vest for 1.5 seconds gets … gets a spoken reminder; after 10 seconds (hard hat) or 3 seconds (vest) it is a violation … both missing is two violations, one for … two violations, one for each item (BR-40 to |
| 83 | 235 | 6.3.3 Photo Storage |  | photo goes through an Web app | photo goes through a Web app |
| 84 | 235 | 6.3.3 Photo Storage | evidence-photos | local copies (SRS 3.2.41) | local copies (SRS 3.2.40) |
| 85 | 237 | 6.3.4 Web app Routes | GET, POST | /tickets, /tickets/new, /tickets/{id}, /tickets/{id}/comments, /tickets/{id}/cancel, /tickets/{id}/photo | /tickets, /tickets/new, /tickets/{id}, /tickets/{id}/cancel, /tickets/{id}/photo |
| 86 | 237 | 6.3.4 Web app Routes | GET, POST | leader also reads and comments on the team's; … was asked reads and comments … asked reads and comments | leader also reads the team's; … was asked reads the PPE appeal and writes … PPE appeal and writes the facts |
| 87 | 237 | 6.3.4 Web app Routes | GET, POST | /tickets/queue, /tickets/{id}/take, /tickets/{id}/assignee, /tickets/{id}/ask, /tickets/{id}/decide, … /tickets/{id}/take, /tickets/{id}/assignee, /tickets/{id}/ask, /tickets/{id}/decide, /tickets/{id}/resolve | /tickets/queue, /tickets/{id}/ask, /tickets/{id}/facts, … /tickets/queue, /tickets/{id}/ask, /tickets/{id}/facts, /tickets/{id}/decide, /tickets/{id}/resolve |
| 88 | 237 | 6.3.4 Web app Routes | GET, POST | The ticket queue; an Admin can't … queue; an Admin can't handle a ticket they opened | The ticket queue and the decision; the Admin opens … decision; the Admin opens no tickets (V31). /facts is also open to the HSE Officer who was asked |
| 89 | 236 | 6.3.4 Web app Routes | GET, POST | /overtime, /overtime/cancel, /overtime/{id}/note | /overtime, /overtime/cancel |
| 90 | 235 | 6.3.4 Web app Routes | GET, POST | Admin; leader for the note | Admin |
| 91 | 236 | 6.3.4 Web app Routes | GET | The team's visits and pending overtime | The team's visits |
| 92 | 236 | 6.3.4 Web app Routes | GET, POST | Correct a visit … Correct a visit from a ticket, with a | Record or correct a visit, … or correct a visit, with a |
| 93 | 235 | 6.3.4 Web app Routes |  | 11 / GET, POST / /settings / Admin / Company settings (half day for an unexplained missing check-out) | (deleted) |
| 94 | 236 | 6.3.4 Web app Routes | GET, POST | /team, /team/new, /team/{id}/edit, /team/{id}, | /team, /team/new, /team/new/code, /team/{id}/edit, /team/{id}, |
| 95 | 237 | 6.3.5 Cameras |  | zone's code (SRS 3.2.30). | zone's code (SRS 3.2.29). |
| 96 | 238 | 6.3.6 Desktop Local API |  | column "Desktop login" | (column deleted) |
| 97 | 238 | 6.3.6 Desktop Local API | GET /, GET /gate, GET /login, GET /logout | view page; gate screen; local sign-in page … local sign-in page | view page; gate screen. The sign-in page … The sign-in page is left in the code but not used |
| 98 | 238 | 6.3.6 Desktop Local API | POST /api/login, POST /api/logout, GET /api/auth-status, POST /api/setup | Local staff accounts, first set-up (BR-73) | Local staff accounts: left in the code but not used, because the application needs no login (BR-73) |
| 99 | 240 | 7.2 Navigation by Role |  | (3.2.27), Violation History (3.2.28) and the gate screen … gate screen (3.2.26) open without … open without a login; Settings (3.2.29) needs the desktop staff login. | (3.2.27), Violation History (3.2.28), gate screen … gate screen (3.2.26) and Settings (3.2.29) all open without … open without a login (BR-73). |
| 100 | 241 | 7.3.2 Gate Screen |  | last one (BR-29). The list | last one (BR-29). A scan before the shift ends, with no leave early or day off request, records nothing and shows when the shift ends (proposed text MSG66). The list |
| 101 | 242 | 7.3.3 Camera Settings |  | Settings open only after the desktop … only after the desktop staff login (BR-73). The | Settings open without a login, because the application … login, because the application runs locally on the site computer (BR-73). The |
| 102 | 246 | 7.4.4 Ticket Detail of an Appeal |  | side is the conversation: the worker's … conversation: the worker's reason, the comments of his team leader and of … team leader and of the HSE … the HSE Officer (BR-61). The right | side is the appeal: the worker's … appeal: the worker's reason and what … worker's reason and what the HSE … the HSE Officer of that shift said (BR-65). The right |
| 103 | 248 | 7.4.6 Monthly Report Export |  | The page shows … The page shows whether the month is locked before the export, so accounting … export, so accounting never takes a provisional file for the final one … for the final one (BR-71, BR-70). … logged with the user, the scope and the … scope and the mark. | A month can be exported only once it is locked, from the 3rd working day of the next month; before that the page says … that the page says from which day, so accounting … day, so accounting only gets final figures … only gets final figures (BR-71, BR-70). … logged with the user and the … user and the scope. |

## Hardware, AI and tunnel points fixed afterwards

| # | Page | Section | Row | Before | Now |
| --- | --- | --- | --- | --- | --- |
| 104 | 140 | 4.2.3 InsightFace buffalo_l |  | consent (Report 3, UC-46). Several photos … the worker leaves (UC-47). | consent (Report 3, UC-02). Several photos … the worker leaves (UC-02). |
| 105 | 144 | 4.2.3 InsightFace buffalo_l |  | an unknown person (UC-56) or by … a manual check-in (UC-57). | an unknown person (UC-07) or by … a manual check-in (UC-15). |
| 106 | 156 | 4.4 Attendance Pipeline (CAM-01) | Feedback | scans. See Section 2.2.3.6. | scans. See Section 2.2.3. |
| 107 | 156 | 4.4 Attendance Pipeline (CAM-01) |  | verified as implemented): after desktop login, validate unique … intended main stream settings before saving; reject or | verified as implemented): before saving, validate unique … intended main stream settings; reject or |
| 108 | 160 | 4.5 PPE Pipeline (CAM-02, CAM-03, CAM-04) | REMINDED | Apply BR-45 combined-item logic; durably save | Build one event for each missing item (BR-45); durably save |
| 109 | 161 | 4.5 PPE Pipeline (CAM-02, CAM-03, CAM-04) |  | cooldown (BR-44) and combined-item rule (BR-45). … and combined-item rule (BR-45). HSE | cooldown (BR-44) and the rule of … and the rule of one violation for each missing item (BR-45). HSE |
| 110 | 161 | 4.5 PPE Pipeline (CAM-02, CAM-03, CAM-04) |  | When both items are missing, Report 3 asks for one violation of the type NO_HARD_HAT_AND_VEST (BR-45). The vest timer reaches its threshold first (3 s). If the hard hat is also missing at that moment, the vest violation is held: if the hard hat is still missing at 10 s, one NO_HARD_HAT_AND_VEST event is saved with the time of the first detection; if the hard hat is seen before 10 s, a NO_VEST event is saved with its own time. Both cooldowns then start together. | When both items are missing, the two state machines run side by side and the result is two violations, one NO_VEST and one NO_HARD_HAT (BR-45). The vest timer ends first (3 s) and its violation is saved at once; if the hard hat is still missing at 10 s, its own violation is saved then. Each violation has its own event ID, photo, alert, review, appeal and 60 s cooldown. If both timers end at the same moment, the speaker says one sentence for both. The type NO_HARD_HAT_AND_VEST stays in the database only for older records. |
| 111 | 161 | 4.5 PPE Pipeline (CAM-02, CAM-03, CAM-04) |  | specified in Section 2.2.3.6; verify in | specified in Section 2.2.3; verify in |
| 112 | 162 | 4.6 Events and Evidence | violation_type, detected_at | NO_HARD_HAT, NO_VEST or NO_HARD_HAT_AND_VEST; start of the missing period | NO_HARD_HAT or NO_VEST, one event per item (BR-45); start of the missing period |
| 113 | 163 | 4.7 Failure Handling | Web app asleep on Render | it when it wakes. | it when it is back. |
| 114 | 163 | 4.7 Failure Handling | Web app asleep on Render | Web app asleep on Render | Web app restarting or being deployed on Render |
| 115 | 118 | 2.8 Bill of Materials and Upgrade Path | Supabase Pro when the photos | a Render web service; free tiers … web service; free tiers for the | a Render web service on the Starter plan; the Supabase free tier … the Supabase free tier for the |
| 116 | 26 | 1.5 Deployment | row 8 | (new) | Cloudflare Tunnel (demo backup) / Exposes the Web app running on the site computer if Render is too slow on demo day |
| 117 | 123 | 3.1 Network Topology and Addressing | Figure 39 | Render: web ERP (HTTPS 443) | Render: web app (HTTPS 443) |
| 118 | 83 | 2.2.3 Gate Audio-Visual Station | whole section | (missing in (3), but the text refers to it) | Section added with Table 19l and Table 19m, from our earlier draft |

## Still open, for the hardware and AI authors

| Page | Section | Point |
| --- | --- | --- |
| 33, 38, 167 | 2, 2.1, 4.9 | Says Report 3 still uses HFOV 82°. Report 3 (HW-01) now uses 78° / 45°, the same as this report |
| 158 | 4.4 | The example scan is confirmed at 1.2 s from matches at 0.4 s and 1.2 s. They are only 0.8 s apart, but the rule needs at least 1 s. It should be 1.6 s |
| 166 to 168 | 4.9 | M12 and M13 are used for manual testing and supervisor acceptance. In Report 5 they are M13 and M14 |
| 167 | 4.9 | Two rows refer to Section 2.2.2.6, which does not exist |
