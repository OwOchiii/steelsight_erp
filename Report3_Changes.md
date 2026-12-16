# Report 3: what to fix, and what changed

- **Latest:** `Report3_Software_Requirement_Specification.docx` (saved 15/12/2026 21:55)
- **Previous:** `Report3_Software_Requirement_Specification DRAFT.docx` (saved 14/12/2026 23:56)
- **Compared on:** 15/12/2026

## DRAFT 3 (16/12/2026): only the Admin corrects attendance; tickets without comments, Take or Assign

`Report3_Software_Requirement_Specification DRAFT 3.docx` is DRAFT 2 plus these edits. "Page" is the page printed in DRAFT 3.

| # | Page | Where | Change |
| --- | --- | --- | --- |
| 1 | 11 | Record of changes | New row 16/12/2026 |
| 2 | 16-17 | 1.1.5, Table 2, HSE Officer | "Manual attendance entries and corrections." deleted |
| 3 | 65 | 2.1, Table 20, HSE Officer | "Enters or corrects attendance by hand." deleted |
| 4 | 67 | 2.2.1.4, Figure 30 | UC-15 removed from the HSE Officer |
| 5 | 69 | 2.2.2, Table 21, UC-15 | Actor "HSE Officer, Admin" is "Admin" |
| 6 | 75 | UC-07, EX-03 | CAM-01 offline: the employee reports the error and the Admin records it, not the HSE Officer |
| 7 | 79 | UC-15 | Primary actor, trigger and pre-condition: the Admin only |
| 8 | 84 | UC-24, step 2 | "For appeals and attendance errors" is "For appeals" |
| 9 | 87 | 3.1.1.1, Figure 33 | "(Admin only)" added to Attendance List and Attendance Form |
| 10 | 90 | 3.1.3, Table 47 | HSE Officer on Attendance List, Attendance Form: "X" removed |
| 11 | 91 | 3.1.5 | Migration V37 is V40 (two places) |
| 12 | 120 | 3.2.14, trigger and description | The Admin only |
| 13 | 121 | 3.2.14, Table 65, rows 1 and 12 | "Add a check-in" and "Correct" are for the Admin only |
| 14 | 134 | 3.2.22, Ticket Detail, row 9 | HSE facts: "PPE appeal and Attendance error" is "PPE appeal only" |
| 15 | 176 | 5.1.5, BR-39 | First sentence added: "Only the Admin adds or corrects attendance by hand." |
| 16 | 88 | 3.1.2, Home | Today's roster: "Manager, HSE Officer and Admin" is "Manager and Admin" |
| 17 | 106 | 3.2.3, On site now | "Manager (own team), HSE Officer and Admin" is "Manager (own team) and Admin" |

Tickets without comments, Take or Assign (V40):

| # | Page | Where | Change |
| --- | --- | --- | --- |
| 18 | 11 | Record of changes | The 16/12/2026 row also names the ticket change |
| 19 | 16 | 1.1.4 | Team leader: "may only add a comment on a ticket" is "can only read the tickets of his team" |
| 20 | 17 | 1.1.5, Table 2, Manager | "Comments on tickets of the team." deleted |
| 21 | 38, 39 | 1.2.7, Figure 11 and step 6 | "Take ticket, ask HSE" is "Ask HSE Officer" |
| 22 | 39 | 1.2.7, steps 5 and 7 | Step 5: the team leader reads the ticket. Step 7: the HSE Officer writes the facts on the ticket |
| 23 | 41 | 1.2.8, step 7 | "takes the ticket" is "opens the ticket" |
| 24 | 43 | 1.2.9, steps 4 to 6 | Comment of the team leader removed; the Admin asks the team leader if needed |
| 25 | 49, 50 | 1.2.11, queue and approve steps | The same: the team leader reads, the Admin asks if needed |
| 26 | 65 | 2.1, Table 20 | Manager no longer comments. HSE Officer "deals with PPE violations only" |
| 27 | 67 | 2.2.1.3, Figure 29 | "UC-24: Comment on team tickets" is "UC-24: View team tickets" |
| 28 | 80, 81 | UC-16, UC-18 | Manager "(may comment)" is "(can read the ticket)" |
| 29 | 84 | UC-24 | No take or comment step; In progress starts when the Admin starts to handle the ticket |
| 30 | 88, 89 | 3.1.2, Ticket Detail and Ticket Queue | Comment, Take and assignee removed; Ask HSE Officer added |
| 31 | 90, 91 | 3.1.3, Table 47 and the text under it | Ticket Detail: Manager "read"; HSE Officer "PPE appeal when asked: read, write the facts" |
| 32 | 91, 100 to 102 | 3.1.5 | Migration V40; ticket_comment only keeps old comments; ticket_participant writes the facts |
| 33 | 108 | 3.2.4, kinds of notice | "ticket comment" is "facts asked (HSE Officer), facts given (Admin)" |
| 34 | 120 | 3.2.13, Team attendance | The Manager opens a ticket and reads it |
| 35 | 130, 131 | 3.2.20, 3.2.21 | The team leader can only read the tickets of his team |
| 36 | 132 | 3.2.22, Figure 64 and Table 74 | "Assigned to" removed; rows numbered again |
| 37 | 133, 134 | 3.2.22, Figure 65 and Table 75 | Take, Assign to, Assign, Add a comment and Post comment removed; rows numbered again; who writes the HSE facts is added |
| 38 | 170, 178, 179 | BR-08, BR-61, BR-62 | Read only for the team leader; no comments, Take or Assign; when In progress starts |
| 39 | 181 | 5.2, CM-03 | "comments 1,000" is "HSE facts 1,000" |
| 40 | 184 | 5.3, MSG45 | "Open it to add more details." deleted in English and Vietnamese |
| 41 | 188 | 5.5, CR-09 | Team leader may only read |
| 42 | 11 | Record of changes | The notice to the Admin at a worse bonus level is added to the row of 16/12/2026 |
| 43 | 36 | 1.2.6, Table 10, step 8 | The Admin also receives one notice when the bonus level becomes worse |
| 44 | 108 | 3.2.4, kinds of notice | "repeated violations (Admin)" added |
| 45 | 126 | 3.2.17, Confirm for a Site employee | What the notice to the Admin contains; for information only |
| 46 | 152 | 3.2.39 | The Admin is told at 4, 6 and 8 confirmed violations |
| 47 | 178 | BR-59 | The Admin receives one notice when the level becomes worse |

## What to fix in Report 3

Open `Report3_Software_Requirement_Specification.docx`, press **Ctrl+F**, paste the "Find" text, then change it to the "Change to" text. Do only Steps 1 to 3. Everything after them is history, with nothing to fix.

### Step 1: fix the text

| # | Page | Where | Find | Change to |
| --- | --- | --- | --- | --- |
| 1 | 9 | Record of Changes, second BinhNT row | `BR-45 combined events` | `BR-45 two separate violations` |
| 2 | 162 | RE-05 | `Because the Render free instance is suspended after 15 minutes without inbound traffic, an external` | `An external` |
| 3 | 183 | MSG46, English | `Another Admin will handle it.` | Delete it |
| 4 | 183 | MSG46, Vietnamese | `Admin khác sẽ xử lý.` | Delete it |
| 5 | 189 | 5.6, first paragraph | `Table 64a` | `Table 66a` |
| 6 | 189 | 5.6, Table 110, row HW-03, PE-05 | `4.3; Table 59` | `4.3; Table 61` |
| 7 | 189 and 191 | 5.6, Table 110, rows HW-01 and AC-06 (2 places) | `Tables 19a-f` | `Tables 19a to 19w` |
| 8 | 190 | 5.6, Table 110, row PE-01 | `4.4; 6.3.5; 7.3.3` | `4.4; 6.3.5; 7.3.2` |
| 9 | 191 and 192 | 5.6, Table 110, two AC-03 rows and the AC-07 row (3 places) | `4.8; Table 64` | `4.8; Table 66` |

### Step 2: fix the pictures

| # | Page | Picture | What to change |
| --- | --- | --- | --- |
| 10 | 13 | Figure 2 | Reverse the order of the zones. From the camera outwards: Identification (6.32 m), Recognition (12.65 m), Observation (25.49 m), Detection (63.23 m) |
| 11 | 16 | Figure 3 | In the circle, change "Web ERP" to "Web App" |
| 12 | 58 | Figure 21 | Change "yaw ≤ 15°" to "yaw ≤ 30°" and "Yaw > 15°" to "Yaw > 30°", because AC-01 (page 164) tests faces turned about 30° |

### Step 3: choose who plays the 1.5-second reminder

The text says CAM-02, CAM-03 and CAM-04. Figure 8 (page 31) says CAM-02 only. Choose **one** option.

**Option A (fits "only CAM-02 has the speaker"):** keep Figure 8 and change these 11 places.

| # | Page | Where | Find | Change to |
| --- | --- | --- | --- | --- |
| 13 | 14 | 1.1.4 | `On CAM-03/04 the speaker plays the same reminder and the person is highlighted` | `On CAM-03/04 the person is highlighted` |
| 14 | 30 | 1.2.5, first paragraph | `A short lapse triggers a spoken reminder on every PPE camera and a highlight on the Live Monitor (BR-42)` | `A short lapse triggers a spoken reminder on CAM-02 and, for every PPE camera, a highlight on the Live Monitor (BR-42)` |
| 15 | 32 | 1.2.5, step 4 | `CAM-02, CAM-03 and CAM-04 each play one short Vietnamese spoken reminder (MSG54), and the person is highlighted` | `CAM-02 plays one short Vietnamese spoken reminder (MSG54). On all three cameras the person is highlighted` |
| 16 | 33 | 1.2.5, text about Figure 9 | `its spoken reminder applies to CAM-02, CAM-03 and CAM-04 (BR-42)` | `its spoken reminder applies to CAM-02 only (BR-42)` |
| 17 | 55 | 1.4, Table 19, gate speaker row | `Spoken PPE reminders of CAM-03/04 follow BR-42.` | Delete it |
| 18 | 76 | UC-09, step 2 | `the speaker plays one reminder (BR-42) and the person is highlighted` | `the person is highlighted` |
| 19 | 146 | 3.2.31 | `play the PPE reminders of CAM-02, CAM-03 and CAM-04 (BR-42)` | `play the PPE reminder of CAM-02 (BR-42)` |
| 20 | 147 | 3.2.32 | `MSG54 on the speaker, for CAM-02, CAM-03 and CAM-04` | `MSG54 on the speaker for CAM-02; a yellow box on the Live Monitor for all three cameras` |
| 21 | 176 | BR-42 | `gives one spoken reminder on every PPE camera (CAM-02, CAM-03, CAM-04), and the person is highlighted on the Live Monitor.` | `gives one spoken reminder on CAM-02. On every PPE camera (CAM-02, CAM-03, CAM-04) the person is highlighted on the Live Monitor.` |
| 22 | 184 | MSG54 | `Reminder of CAM-02, CAM-03 or CAM-04.` | `Reminder of CAM-02.` |
| 23 | 188 | CR-24 | `Spoken reminders on every PPE camera: CAM-02, CAM-03 and CAM-04 (BR-42). First planned only for CAM-02.` | `Spoken reminders only at CAM-02 (BR-42). CAM-03 and CAM-04 highlight the person on the Live Monitor.` |

**Option B (less work):** keep the text and change only Figure 8, step 4, from "Play reminder (CAM-02), mark person in yellow" to "Play reminder, mark person in yellow".

After the fixes, add one row to the Record of Changes and update the table of contents.

---

# History: what changed in Report 3 (nothing to fix here)

The latest version is built on the previous one and adds the group's camera, image quality, gate display and speaker, and acceptance requirements. Word has no fixed line numbers, so each change is located by its section and its step, row or ID. "…" marks text left out of a quote.

| Part | What it lists |
| --- | --- |
| Part 1 | Previous to latest, numbered A1 to A46 |
| Part 2 | The earlier changes, numbered 1 to 28. All of them are still in the latest version |

## Part 1: previous version to latest version

### Record of Changes

| # | Change |
| --- | --- |
| A1 | Two new rows by BinhNT, dated 14/12/2026: the HFOV, zone and camera requirements (M/A), and corrections to figures, PPE and early check-out flows and gate audio (M) |
| A2 | "In charge" is now "AnNV" in the rows of 07/12, 08/12 and 10/12/2026 |

### Changes repeated across the report

| # | Previous | Latest |
| --- | --- | --- |
| A3 | "x" in sizes and formulas, for example "2560 x 1440" | "×", for example "2560 × 1440" |
| A4 | Figures 1 to 16 | Figures 3 to 18 |
| A5 | Figure 17 | Figure 20 |
| A6 | Figures 18 to 69 | Figures 22 to 73 |

Table numbers are the same; Tables 110 and 111 are new.

### New sections, figures and tables

| # | New item | Subject |
| --- | --- | --- |
| A7 | 5.6 and Table 110 | Camera requirement traceability: each requirement with its place in Report 4 and its proposed test case |
| A8 | 5.7 and Table 111 | Camera acceptance gates G01 to G09, all "Not Run" |
| A9 | Figures 1 and 2 | Camera field of view (78°) and DORI distances |
| A10 | Figure 19 | Cameras and zones, and the proposed expansion (CR-25) |
| A11 | Figure 21 | Face scan area at point X |
| A12 | Figure 74 | Gate display and speaker flow |
| A13 | Figure 75 | Image checks before the AI |
| A14 | Figure 76 | Camera connection loss and recovery |

The pictures of the context diagram (now Figure 3), the PPE workflow (now Figure 8) and the five site photos (now Figures 20 and 22 to 25) were also replaced.

### 1. Product overview and workflows

| # | Where | Previous | Latest |
| --- | --- | --- | --- |
| A15 | 1.1.3, CAM-04 | "Area B - abutment M1 and sand yard" | "Area B – M1 abutment (approved usable coverage)"; the far bank and the sand and stone yard are excluded. Also in 1.4 |
| A16 | 1.1.3, zones | "Each monitoring zone is watched by exactly one camera" | "The four-camera POC uses four zones, one camera per zone." More PPE cameras in a zone need CR-25 |
| A17 | 1.1.3, lens | "about 82° horizontally and 45° vertically" | "HFOV 78° as a provisional design input and VFOV 45° as a reference assumption" |
| A18 | 1.1.3, DORI distances | "about 59 m to detect, 24 m to observe, 12 m to recognize and 6 m to identify" | "63.23 m (Detect), 25.49 m (Observe), 12.65 m (Recognize) and 6.32 m (Identify)" |
| A19 | 1.2.4, step 7 | "The last record is IN: this scan is a check-out." | "Last record IN: candidate check-out, subject to BR-29 validation in step 10." |
| A20 | 1.2.4, step 10 | Saves the check-out | Before the shift ends, a check-out needs a leave early or day off request; otherwise the screen shows the shift end (proposed MSG66) |
| A21 | 1.2.5, steps 4 and 5 | "Missing for 1.5 s?" and "Play reminder" | One step, "Issue reminder". Later steps move up by one; the workflow has 11 steps, not 12 |
| A22 | 1.2.5, recorded violation | Alert on the Live Monitor | Adds "CAM-02 only also queues a distinct gate warning (MSG63)", proposed in CR-28 |
| A23 | 1.2.5, face range in work zones | "A face is usable only within about 7 m" | "~7 m unverified estimate; HSE confirmation required." |
| A24 | 1.4 | Site photos described as camera views | Adds the coverage targets of each camera and says the photos are "not native RTSP frames or measured FOV" |

### 2 and 3. Use cases and functions

| # | Where | Previous | Latest |
| --- | --- | --- | --- |
| A25 | UC-07 | No early check-out case | New EX-06, "Early OUT without qualifying request" |
| A26 | UC-08, step 2 | "the person turns red on the site screen" | "the person is highlighted yellow on the site screen" |
| A27 | UC-22 | 4 steps | New step 5: check the camera, zone and role, and keep the valid settings if a check fails |
| A28 | 3.2.23, Zones | One camera for each zone | Several PPE cameras may be linked to a work zone (CR-25) |
| A29 | 3.2.29, desktop Settings | Test camera shows one frame | Adds proposed checks of the stream, camera code, zone and role before saving (CR-26) |
| A30 | 3.2.31, gate attendance | Any recognized face of at least 36 pixels | Proposed: only one clear face inside the point X area (CR-26); early check-out rule added |
| A31 | 3.2.32, PPE | Timers count while the item is not seen | Proposed: hidden or unclear PPE is not "missing" and resets the timer (CR-27) |

### 4. Non-functional requirements

| # | Where | Previous | Latest |
| --- | --- | --- | --- |
| A32 | UI-05, UI-06 | Text size and sound level only | Adds reading and listening tests, and proposed speaker limits: "Max 8 waiting messages", order and deadlines (CR-28) |
| A33 | HW-01 to HW-06 | Short hardware list | Adds what must be measured on each device; HW-01 uses 78° |
| A34 | HW-08 | No such row | New: installation and coverage acceptance, draft tolerances "lens height ±0.10 m, pitch/yaw ±2°, roll ±2°" |
| A35 | PE-01, PE-02, PE-03, PE-05 | Same targets | Same targets, with detailed test methods and proposed audio times |
| A36 | PE-08, PE-09 | No such rows | New: camera stream limits ("≥99.5%" valid stream) and image checks, both proposed |
| A37 | RE-01 to RE-04 | Same targets | RE-01 test is now 72 hours, not 1 hour, with "≥8 GiB free at start"; RE-03 covers frozen frames |
| A38 | RE-09 | No such row | New: attendance, PPE and alerts go on when the gate display or speaker fails (proposed) |
| A39 | AC-01 to AC-05 | Same limits | Same limits, with sample sizes, for example "600 attempts" for AC-01. AC-03 now applies to each item separately |
| A40 | AC-06, AC-07, AC-08 | No such rows | New: usable coverage, PPE events from start to end, and lighting |
| A41 | MA-06 | No such row | New: camera settings are kept by version and checked again after a change |

### 5. Business rules, messages and change requests

| # | Where | Previous | Latest |
| --- | --- | --- | --- |
| A42 | BR-28, BR-41 to BR-44, BR-75 | Current rules | Same rules, with the proposed CR-26 to CR-28 additions |
| A43 | BR-40 | CAM-03 and CAM-04 check "everyone in their view at any time of day" | They "check approved usable zones"; HSE or guards watch the other areas |
| A44 | MSG51, MSG52 | One text for screen and speaker, with the time | The speaker says only the name, for example "Speaker: Chấm công vào, {name}." |
| A45 | MSG63 to MSG66 | No such messages | New, all proposed: gate violation warning, device fault, late audio, early check-out refused |
| A46 | CR-25 to CR-28 | No such rows | New: several cameras in a zone, scan area and settings checks, unclear PPE, gate display and speaker. CR-26 to CR-28 are "Proposed" |

OR-07 and OR-08 now point to AC-01 to AC-08 and to the new Sections 5.6 and 5.7.

## Part 2: earlier changes, still in the latest version

These were first made in the previous version, against the file saved on 14/12/2026 at 23:43. "DRAFT" below means the previous version. Four entries have newer wording in the latest version, with the same decision:

- **2:** the speaker reminder is still there, next to "the person is highlighted on the control-room Live Monitor".
- **3:** this is now step 5. It ends "… two violations, each saved when its own timer ends (BR-45)".
- **4:** "in a row" is now "of continuous evaluable absence".
- **26:** the paragraph now introduces CR-25 to CR-28 and no longer names V37.

### New rows

All three are in I. Record of Changes, dated 14/12/2026, type M.

| # | Subject of the row |
| --- | --- |
| N1 | Workflows merged: PPE monitoring is now 1.2.5; day off and leave early are now 1.2.11; later workflows, figures and tables renumbered |
| N2 | Both items missing is now two violations, one for the hard hat and one for the vest |
| N3 | Aligned with the code after migration V37: spoken reminders, visits with no shift, one Admin account, GitHub only, data model notes |

### Changed wording

#### 1. Product overview and workflows

| # | Where | Original | DRAFT |
| --- | --- | --- | --- |
| 1 | 1.1.2, desktop application | "plays spoken reminders at the gate" | "plays spoken PPE reminders" |
| 2 | 1.1.4, "SteelSight warns; people act" | "the site computer shows an alert" | "the speaker plays the same reminder; if the lapse lasts, the site computer shows an alert" |
| 3 | 1.2.5, step 6 | Ends at "in the last 60 seconds." | Adds "Each item has its own timer, so a person with neither item gets two violations (BR-45)." |

#### 2. Use cases

| # | Where | Original | DRAFT |
| --- | --- | --- | --- |
| 4 | UC-09, Normal Flow step 2 | "No hard hat for 10 seconds or no vest for 3 seconds in a row." | "An item is missing for 1.5 seconds: the speaker plays one reminder (BR-42). It is still missing after 10 seconds (hard hat) or 3 seconds (vest) in a row." |
| 5 | UC-09, Normal Flow step 5 | "(or vest, or both)" | "(or the vest)" |
| 6 | UC-09, AF-01 | "one violation with type "hard hat and vest"." | "two violations, one for the hard hat and one for the vest (BR-45)." |
| 7 | UC-24, EX-01 | "An Admin cannot handle his own ticket; it goes to another Admin." | "The Admin account cannot create tickets, so the Admin never handles his own (BR-61)." |

#### 3. Functional requirements

| # | Where | Original | DRAFT |
| --- | --- | --- | --- |
| 8 | 3.1.3, row "My Tickets, New Ticket", Admin column | "X" | "(no new tickets)" |
| 9 | 3.1.5, first paragraph | "V1 to V27" | "V1 to V37" |
| 10 | 3.1.5, table header | "Schema after V27" | "Schema after V37" |
| 11 | 3.1.5, row `check_in` / `incomplete` | "also incomplete_at"; "When the visit was flagged" | "also incomplete_at, incomplete_notified_at"; "When the visit was flagged, and when the employee was told (V28)" |
| 12 | 3.2.22, Admin queue | "An Admin who opens his own ticket sees the decision buttons disabled and MSG46 (BR-61)." | "The Admin account cannot create tickets, so no ticket in the queue is his own; MSG46 is only a safeguard (BR-61)." |
| 13 | 3.2.25, row 9 (Live violation feed) | "a critical alert (both items missing) is highlighted and the alert voice plays" | "with both items missing there are two entries, one for each item (BR-45); the alert voice plays" |
| 14a | 3.2.32, 1.5 seconds line | "MSG54 on the gate speaker for CAM-02; a yellow box for CAM-03 and CAM-04" | "MSG54 on the speaker, for CAM-02, CAM-03 and CAM-04" |
| 14b | 3.2.32, 10 / 3 seconds line | "NO_HARD_HAT, NO_VEST or NO_HARD_HAT_AND_VEST" | "NO_HARD_HAT or NO_VEST; with both items missing, two violations" |
| 15 | 3.2.34, check-in and check-out notice | Ends at "(3.2.36)." | Adds the notice for a visit with no shift: "Quét mặt vào công trường" or "Quét mặt ra công trường", with the time and "không có ca" |

#### 4. Non-functional requirements

| # | Where | Original | DRAFT |
| --- | --- | --- | --- |
| 16 | 4.2.5, SE-05 | "GitHub or GitLab repository" | "GitHub repository" |
| 17 | 4.2.7, MA-05 | "only code that passes is pushed to GitLab, the official repository of the project." | "only code that passes is deployed. GitHub is the official repository of the project." |

#### 5. Business rules, messages and change requests

| # | Where | Original | DRAFT |
| --- | --- | --- | --- |
| 18 | 5.1.5, BR-35 | Stray words "Incomplete attendance." in the middle of the rule | Stray words removed. Adds "A visit with no shift, or whose shift was cancelled, is closed by the system after midnight without the flag, and no incomplete attendance notice is sent." |
| 19 | 5.1.6, BR-42 | "one spoken reminder at the gate (CAM-02) or one screen highlight (CAM-03, CAM-04)" | "one spoken reminder on every PPE camera (CAM-02, CAM-03, CAM-04), and the person is highlighted on the Live Monitor. With both items missing it is one sentence for both." |
| 20 | 5.1.6, BR-45 | "one violation of the type NO_HARD_HAT_AND_VEST, which costs 5 points like the others" | "two separate violations, one for each item, each saved when its own timer ends (BR-43)". Each is alerted, reviewed and appealed on its own and costs 5 points if confirmed. "The type NO_HARD_HAT_AND_VEST is kept only for older records." |
| 21 | 5.1.8, BR-61 | "every active Admin is told. An Admin cannot decide his own ticket; another Admin does." | "the Admin is told. SteelSight has one Admin account, which decides every ticket and cannot create one, so the Admin never decides his own ticket." |
| 22 | 5.3, MSG46, context | "Admin tries to decide his own ticket." | "Safeguard: the Admin tries to decide his own ticket. It does not happen in release 1.0, because the one Admin account cannot create tickets (BR-61)." |
| 23a | 5.3, MSG54, context | "CAM-02 reminder." | "Reminder of CAM-02, CAM-03 or CAM-04." |
| 23b | 5.3, MSG54, message | "Vui lòng {đội mũ bảo hộ / mặc áo bảo hộ} trước khi vào công trường." | "Vui lòng {đội mũ bảo hộ / mặc áo phản quang / đội mũ bảo hộ và mặc áo phản quang}." The English meaning changes in the same way. |
| 24 | 5.3, MSG55, context | Ends at "CAM-02, CAM-03 or CAM-04." | Adds "The wording for both items is used only when both violations are recorded at the same moment." |
| 25 | 5.4, OR-06 | "The team tests on GitHub (GitHub Actions) and then pushes the code to GitLab, the official repository of the project. Both repositories hold the same history." | "The code is kept on GitHub, the official repository of the project. GitHub Actions runs the tests on every push and pull request, builds the image of the web app and deploys it." |
| 26 | 5.5, first paragraph | "Flyway migration V27" | "Flyway migration V37" |
| 27 | 5.5, CR-06 | "Violation type NO_HARD_HAT_AND_VEST for both items missing; one violation instead of two rows." | "Both items missing: first planned as one violation of the type NO_HARD_HAT_AND_VEST; changed on 14/12/2026 to two violations, one for each item (BR-45). The type stays for older records." |
| 28 | 5.5, CR-24 | "Spoken reminders only at the gate PPE camera (CAM-02); work-area cameras show the alert on the site computer without voice (BR-42)." | "Spoken reminders on every PPE camera: CAM-02, CAM-03 and CAM-04 (BR-42). First planned only for CAM-02." |
