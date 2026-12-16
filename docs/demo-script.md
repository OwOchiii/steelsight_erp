# SteelSight: Workflow Demo Script (Happy Case)

**Story:** "One violation, from gate to bonus". A worker checks in by face, works without a hard hat,
the HSE Officer confirms the violation, the safety score drops, and the Admin exports the monthly
report for accounting.

**Length:** 10 to 12 minutes, plus 3 minutes for the optional appeal.
**Rule:** say the same words and click the same buttons every time. Rehearse at least 5 times
(log at the end).

---

## 1. Team roles during the demo

| Role in the room | Who (fill in) | Job |
| --- | --- | --- |
| Presenter | | Talks, says each workflow and use case number before it runs |
| Driver | | Clicks in the browser and in the detection app, switches tabs |
| Demo worker | | Stands at the cameras, holds the phone with Zalo, shows Zalo to the panel |
| Backup | | Watches the clock, has the fallback steps (section 6) open, answers testing questions |

---

## 2. Account Demo List

Print this table and keep it next to the laptop.

| Employee code | Role | Password | Used in step | Browser |
| --- | --- | --- | --- | --- |
| `ADMIN` | Admin | `__________` | 1, 2, 9, (A) | Chrome profile 1 |
| `MGR01` | Team leader, Team A (Area A) | `__________` | 3 | Chrome profile 2 |
| `HSE01` | HSE Officer, **on duty during the demo** | `__________` | 6 | Chrome profile 3 |
| `__________` (demo worker) | Worker, Team A, Site | `__________` | 4, 5, 7, 8, (A) | Phone + Chrome profile 4 |
| `WRK03` | Worker, Team A (4 confirmed violations, score 80, Level 1) | `__________` | 9 (background) | |
| `OFC01` | Office worker (violations become reminders) | `__________` | only if asked | |

Detection app login (site laptop): user `__________` / password `__________`

> On the local copy every seeded account uses the Admin password (`Admin12345` by default).
> `scripts/dev-sample-data.sql` is for local databases only. For a demo on Render + Supabase,
> create the same people, team, zones, cameras and shifts by hand (see `docs/workflow-tutorial.md`,
> section 0) or use a separate demo Supabase project.

---

## 3. Prepared data (check the day before)

| Item | Expected | OK |
| --- | --- | --- |
| Zones | GATE-IN (Main gate), GATE-PPE, AREA-A (Team A), AREA-B (Team B) | ☐ |
| Cameras | CAM-01 → Main gate (Attendance), CAM-02 → Gate PPE, CAM-03 → Area A, CAM-04 → Area B | ☐ |
| Teams | Team A led by MGR01 (WRK01–WRK03 + demo worker), Team B led by MGR02 | ☐ |
| Demo worker account | Role Worker, Group Site, Team A, consent ticked, password already changed | ☐ |
| Face | Front + left + right photos, status **Face enrolled** (enrol the day before; the gate reloads within 5 min) | ☐ |
| Zalo | Demo worker's Zalo card shows **Linked**; HSE01 Zalo linked too | ☐ |
| Demo worker shift | A shift in **Area A** covering the demo time (check-in must be ≤ 60 min before the start) | ☐ |
| HSE duty | HSE01 has a duty shift covering the demo time (otherwise the alert goes to everyone) | ☐ |
| Background data | Past visits (on time, late, early, overtime), WRK03 at score 80, WRK02's appeal waiting | ☐ |
| Demo worker score | **100** at the start (no confirmed violation this month) | ☐ |
| Detection app | **Bật đồng bộ web app** ticked, CAM-01 role *Máy quét khuôn mặt*, camera codes match the Zones page | ☐ |

---

## 4. Setup on the demo day (30 minutes before)

1. Laptop on power, notifications off, screen brightness up, zoom the browser to 125%.
2. Internet working (hotspot as backup). Open the web app URL, check that it loads and `/actuator/health` shows UP.
3. Detection app running, **Màn hình cổng ↗** open on the second screen, live view of all cameras visible.
4. Mark point X on the floor 1.5 to 2 m in front of CAM-01. Even light on the face, no window behind.
5. Open four Chrome profiles, each signed in (session lasts 30 minutes, so sign in shortly before):
   - Tab 1 `ADMIN`: **Team** → demo worker's account page
   - Tab 2 `MGR01`: **Shifts**, current week
   - Tab 3 `HSE01`: **PPE review**
   - Tab 4 demo worker: **Violations**
6. Demo worker: hard hat and vest **on**, phone unlocked, Zalo open on the SteelSight bot chat, sound on.
7. Do a test scan, then **delete or correct that visit** so the real demo starts clean, or test with a
   different account.

---

## 5. The script

### Step 1: Log in (WF 1.2.1, UC-01). 30 s. Tab 1, `ADMIN`

| Do | Say |
| --- | --- |
| Show the **Sign in** page, type `ADMIN` and the password, **Sign in** | "There is no self-registration. Every employee gets an account from the Admin and must change the starting password at first sign-in." |
| The **Dashboard** opens | "Each role sees its own menu." |

### Step 2: The new employee is ready (WF 1.2.2, UC-02, UC-03). 1 min. Tab 1

| Do | Say |
| --- | --- |
| **Team** → open the demo worker's account | "On the first day the worker signs the paper consent form for face data, as Decree 13 requires." |
| Point at the consent tick, **Face enrolled**, the three photos | "The Admin takes front, left and right photos. The desktop app builds a 512-number face vector and checks there is exactly one face that matches nobody else." |
| Point at **Zalo: Linked** | "The worker linked Zalo by sending a 6-digit code to our bot, so every notice reaches their phone." |
| (Optional) click **New account**, choose Role, click **Generate**, then **leave the page without saving** | "The employee code is generated per role." |

### Step 3: The weekly schedule (WF 1.2.3, UC-04 to UC-06). 1.5 min. Tab 2, `MGR01`

| Do | Say |
| --- | --- |
| **Shifts** → **Next week** → **Copy last week** | "Before Saturday 12:00 the team leader plans the regular shifts of their own team." |
| Click an empty cell of the demo worker → Zone **Area A**, Kind **Regular**, Frame **Morning 07:00-11:30** → **Add shift** | "The system checks 30 minutes to 12 hours, no overlap, not started yet." |
| Show "The shift was added." and the grid | "At Saturday 18:00 everyone gets next week's schedule on Zalo. After that only the Admin changes it, and the worker is told at once." |
| Show today's shift of the demo worker in Area A | "Today our worker has this shift in Area A." |

### Step 4: Check in by face (WF 1.2.4, UC-07). 1.5 min. Detection app + phone

| Do | Say |
| --- | --- |
| Demo worker stands on point X, looks at CAM-01 for 2 seconds | "CAM-01 is the only attendance camera. It must see the same person twice, 1 second apart, with similarity at least 0.45." |
| Gate screen shows name, code, time; speaker says "Chấm công vào …" | "It works even without Internet; the record waits in a local queue." |
| Demo worker holds up the phone: Zalo "Check-in at HH:MM, …shift…" | "The web app attaches the visit to the shift and sends the Zalo message." |
| Tab 4 (demo worker) → **My attendance** shows the open visit | |

### Step 5: Hard hat off in Area A (WF 1.2.6, UC-09, UC-10). 2 min. Detection app

| Do | Say |
| --- | --- |
| Demo worker walks into the view of CAM-03 (Area A) **with** PPE | "Area A is watched by CAM-03. A hard hat counts only in the top 35% of the person box, so a hat held in the hand doesn't count." |
| Demo worker takes off the hard hat and stays in view, **count 12 seconds aloud in your head** | "After 1.5 seconds the person turns yellow. A short lapse is only a reminder." |
| Alert "Phát hiện thiếu mũ bảo hộ tại Khu vực A" with photo and sound | "After 10 seconds without a hard hat (3 for a vest) it becomes a violation with an evidence photo. The same fault isn't recorded again within 60 seconds." |
| Demo worker puts the hard hat back on | |
| HSE01's phone/bell: alert with zone, item, time, link | "Only the HSE Officer on duty now gets the Zalo alert. If nobody is on duty, all HSE Officers and the Admin get it." |

### Step 6: The HSE Officer confirms (WF 1.2.7, UC-11). 2 min. Tab 3, `HSE01`

| Do | Say |
| --- | --- |
| **PPE review** → **Review queue** → open the new violation (top or newest) | "The camera is 15 to 28 metres away, so it cannot reliably know who it is. The violation arrives as Pending review with no person." |
| Show photo, zone, time, missing item, **Suggested person** | "The HSE Officer goes to the place, makes the worker put the hard hat on, then decides here." |
| Click **Take** | "Other officers see someone is already going." |
| **Confirm who it was** → **Person**: the demo worker (group *On site at that time*) → **Confirm** | "The list shows who checked in and has not checked out." |
| Status **Confirmed** | "A site worker loses 5 points. An office employee would only get a reminder." |

### Step 7: The worker is told (WF 1.2.7 step 8). 1 min. Phone + Tab 4

| Do | Say |
| --- | --- |
| Demo worker shows Zalo: zone, time, item, new score **95**, bonus level, last day to appeal | "The worker learns the new score at once and has 3 working days to appeal." |
| Tab 4 → **Violations**: score 95, the violation with its photo | "Every worker can see their own evidence." |

### Step 8: Check out (WF 1.2.4). 45 s. Detection app + phone

| Do | Say |
| --- | --- |
| Demo worker (at least 5 min after check-in) scans at CAM-01 | "A scan within 5 minutes is ignored, so standing too long doesn't create a check-out." |
| Speaker "Chấm công ra …"; Zalo "Check-out at HH:MM, … hours worked N.NN" | "Paid hours are worked out from the shift: late, early and buffer rules. Overtime counts only inside an overtime shift the Admin added." |

> Steps 5 to 7 take more than 5 minutes, so the check-out is accepted. If you went fast, talk through
> the attendance page for a minute first.

### Step 9: Monthly score, bonus level and report (WF 1.2.14, UC-19, UC-20). 1.5 min. Tab 1, `ADMIN`

| Do | Say |
| --- | --- |
| Open WRK03's **Violations** (or the team view): score 80, **Level 1** | "Everyone starts the month at 100. Above 80 full bonus; 80 or less −2%, 70 −4%, 60 −6%." |
| **Monthly report** → **Month** = last month, **Scope** = Whole site → **Export** | "At 23:59 of the 2nd working day of the next month the month locks automatically. Only a locked month can be exported, from the 3rd working day; this month is refused with the date it opens." |
| Open the Excel: sheets Site summary, Office summary, Violations, Attendance, Absences; find the demo worker at 95 | "Accounting receives this file and calculates pay and bonus outside SteelSight." |

**Closing line:** "From one face scan to the bonus, every step is automatic except the decisions
only a person can make: who broke the rule, and appeals."

---

### (A) Optional, only if asked: Appeal (WF 1.2.8, UC-12, UC-13). 3 min

| Do | Say |
| --- | --- |
| Tab 4 (demo worker) → **Violations** → the new violation → **Why do you disagree?** "I put the hard hat back on at once" → **Send appeal** | "Every complaint is a ticket handled by the Admin, within 3 working days." |
| Violation shows **Disputed** | "The 5 points stay deducted until the decision." |
| Tab 1 `ADMIN` → **Ticket queue** → the appeal → **Ask an HSE Officer for the facts**: HSE01 → **Ask** | "The Admin asks the officer who was on duty." |
| **Go to the decision** → fill **What the HSE Officer of that shift said**, **Note to the employee** → **Uphold: the violation stands** | "The decision is final and the worker is told on Zalo." |

> Shortcut: WRK02's appeal is already waiting in the seed data with HSE01 asked. Open that one
> instead of creating a new one if time is short.

---

## 6. If something goes wrong

| Problem | What to do |
| --- | --- |
| Face not recognised after 10 s | Step closer to point X, take off cap or mask, face the light. Second fail: say "this is workflow 1.2.9, the worker reports it in a ticket" and continue with a manual visit by the Admin (**Attendance** → **Add a check-in**) |
| No Zalo message | Show the bell / notification in the web app instead: "every notice is also saved in the web app" (WF 1.2.15) |
| PPE alert does not appear | Check the person is fully in view and big enough (40 px). Second fail: continue in **PPE review** with a violation recorded during preparation |
| Internet down | Say "the desktop app keeps working with a local queue" (WF 1.2.15), show the gate screen still working, switch to hotspot |
| Web app sleeping / slow on Render | Open it 30 min before and keep a tab refreshing; backup is the local copy (`scripts/local.sh up`) |
| Session expired | Sign in again; all passwords are on this sheet |
| Panel asks about testing | Backup opens the Playwright system tests and runs one (UI mode shows the browser) |

---

## 7. Rehearsal log (at least 5 full runs, same script)

| # | Date | Time taken | Steps that failed or were slow | Fix |
| --- | --- | --- | --- | --- |
| 1 | | | | |
| 2 | | | | |
| 3 | | | | |
| 4 | | | | |
| 5 | | | | |
| 6 | | | | |
| 7 | | | | |

**Reset between runs:** remove the demo worker's test visits and violation (or overturn it) so the
score is back to 100; check the shift is still in the future for the next run.
