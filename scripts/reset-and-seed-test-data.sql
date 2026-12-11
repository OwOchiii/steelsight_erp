-- Reset Steelsight to an empty site with only the ADMIN account, then load test people and work for trying
-- the workflows of SRS (5) section 1.2: check-in, check-out, late, time off, leaving early, overtime,
-- missing check-out, PPE review and appeals. For the production Supabase database, when a new project
-- isn't wanted. Needs migrations up to V35 (start the app once after deploying).
--
-- Run it in the Supabase SQL editor (paste the whole file and click Run), or with psql:
--   psql "$DATABASE_URL" -v ON_ERROR_STOP=1 -f scripts/reset-and-seed-test-data.sql
-- It runs in one transaction: if anything fails, nothing changes.
--
-- WHAT IS DELETED: every account except ADMIN (with their face data), teams, shifts, visits, overtime,
-- violations, tickets, notifications, Zalo link codes, monthly scores, month locks and report history.
-- WHAT IS KEPT: ADMIN (password, face photo), roles and permissions, ticket categories, company settings,
-- safety policy, zones and cameras (the detection app's camera settings name them), migration history.
-- PHOTO FILES are not deleted: SQL can't remove Supabase Storage files. Empty the buckets face-photos,
-- ticket-photos and evidence-photos in the dashboard (Storage), keeping ADMIN's face photo if there is one.
-- The old face photos are biometric data of people who are no longer in the system.
--
-- TEST ACCOUNTS all sign in with ADMIN's password (its hash is copied, so no password is written here):
--   HSE01, HSE02   HSE officers. HSE01 is on duty today and every planned day, so violations alert them
--   MGR01          team leader of Team A (WRK01 to WRK03), owns the first work area
--   MGR02          team leader of Team B (WRK04 to WRK06), owns the second work area
--   WRK01..WRK06   site workers, no face photo yet: add one in Team > Edit (upload or webcam) to scan
--   OFC01          an office worker: no safety score, a violation becomes a reminder
--
-- TODAY'S LIVE SHIFTS start from the moment the script runs (T = now, rounded up to 5 minutes), so each
-- workflow can be tried at the gate scanner straight away. The last result of the script lists them with
-- their times and what to do. Run the script again to move them to a new time (it starts from empty).
--
-- HISTORY (the last 3 days, 08:00 to 17:00) shows yesterday one of each result: on time, late, time off
-- approved, left early without approval, pending overtime, incomplete attendance; 3 days ago WRK04 was
-- absent. FUTURE: 08:00 to 17:00 for the next 5 days, and WRK01 has asked for a whole shift off.

BEGIN;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM app_user WHERE employee_code = 'ADMIN' AND deleted_at IS NULL) THEN
        RAISE EXCEPTION 'No ADMIN account: start the app once first, so it creates ADMIN';
    END IF;
    IF (SELECT max(version::int) FROM flyway_schema_history WHERE success AND version ~ '^[0-9]+$') < 35 THEN
        RAISE EXCEPTION 'The database is older than V35: deploy the app and start it once first';
    END IF;
END $$;

-- ===================================================================================================
-- 1. RESET
-- ===================================================================================================
TRUNCATE check_in_correction, pending_overtime, ticket_participant, ticket_comment, ticket, check_in,
         violation, notification_delivery, notification, shift, monthly_score, month_lock, report_export,
         schedule_notice, zalo_link_code;

UPDATE app_user SET team_id = NULL WHERE team_id IS NOT NULL;
DELETE FROM team;                                    -- zones lose their team (ON DELETE SET NULL)
DELETE FROM app_user WHERE employee_code <> 'ADMIN'; -- their face_embedding rows go with them

-- ===================================================================================================
-- 2. TEST DATA
-- ===================================================================================================

-- A time at the site, counted in days from today
CREATE FUNCTION pg_temp.at(p_day int, p_time text) RETURNS timestamptz AS $$
    SELECT (((now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date + p_day) + p_time::time) AT TIME ZONE 'Asia/Ho_Chi_Minh';
$$ LANGUAGE sql STABLE;

-- T plus some minutes, for today's live shifts. T is now rounded up to the next 5 minutes.
CREATE FUNCTION pg_temp.live(p_minutes int) RETURNS timestamptz AS $$
    SELECT date_bin('5 minutes', now(), timestamptz '2000-01-01') + make_interval(mins => 5 + p_minutes);
$$ LANGUAGE sql STABLE;

-- Some hours ago, but never before this month started, so it counts in this month's score
CREATE FUNCTION pg_temp.recent(p_hours int) RETURNS timestamptz AS $$
    SELECT LEAST(now(), GREATEST(now() - make_interval(hours => p_hours),
           (date_trunc('month', now() AT TIME ZONE 'Asia/Ho_Chi_Minh') AT TIME ZONE 'Asia/Ho_Chi_Minh') + interval '1 minute'));
$$ LANGUAGE sql STABLE;

CREATE FUNCTION pg_temp.person(p_code text) RETURNS bigint AS $$
    SELECT id FROM app_user WHERE employee_code = p_code;
$$ LANGUAGE sql STABLE;

CREATE FUNCTION pg_temp.category(p_code text) RETURNS bigint AS $$
    SELECT id FROM ticket_category WHERE code = p_code;
$$ LANGUAGE sql STABLE;

CREATE FUNCTION pg_temp.shift_of(p_code text, p_day int) RETURNS bigint AS $$
    SELECT id FROM shift WHERE user_id = pg_temp.person(p_code) AND start_at = pg_temp.at(p_day, '08:00');
$$ LANGUAGE sql STABLE;

-- ---------------------------------------------------------------------------------------------------
-- People and teams
-- ---------------------------------------------------------------------------------------------------
INSERT INTO app_user (role_id, employee_code, full_name, phone_number, password_hash, is_active, staff_group,
                      face_consent_at, must_change_password)
SELECT r.id, v.code, v.name, v.phone, (SELECT password_hash FROM app_user WHERE employee_code = 'ADMIN'),
       true, v.grp, CASE WHEN v.grp = 'SITE' THEN now() END, false
FROM (VALUES
    ('HSE01', 'Hana Tran',  '0900000001', 'HSE_OFFICER', 'OFFICE'),
    ('HSE02', 'Huy Pham',   '0900000002', 'HSE_OFFICER', 'OFFICE'),
    ('MGR01', 'Minh Le',    '0900000003', 'MANAGER',     'SITE'),
    ('MGR02', 'Mai Nguyen', '0900000004', 'MANAGER',     'SITE'),
    ('WRK01', 'An Vo',      '0900000011', 'WORKER',      'SITE'),
    ('WRK02', 'Binh Do',    '0900000012', 'WORKER',      'SITE'),
    ('WRK03', 'Chi Hoang',  '0900000013', 'WORKER',      'SITE'),
    ('WRK04', 'Dung Bui',   '0900000014', 'WORKER',      'SITE'),
    ('WRK05', 'Giang Ngo',  '0900000015', 'WORKER',      'SITE'),
    ('WRK06', 'Khoa Dang',  '0900000016', 'WORKER',      'SITE'),
    ('OFC01', 'Oanh Ly',    '0900000030', 'WORKER',      'OFFICE')
) AS v(code, name, phone, role, grp)
JOIN role r ON r.role_name = v.role;

INSERT INTO team (name, manager_id) VALUES ('Team A', pg_temp.person('MGR01')), ('Team B', pg_temp.person('MGR02'));
UPDATE app_user SET team_id = (SELECT id FROM team WHERE name = 'Team A') WHERE employee_code IN ('MGR01', 'WRK01', 'WRK02', 'WRK03');
UPDATE app_user SET team_id = (SELECT id FROM team WHERE name = 'Team B') WHERE employee_code IN ('MGR02', 'WRK04', 'WRK05', 'WRK06');

-- ---------------------------------------------------------------------------------------------------
-- Zones and cameras: the existing ones are kept. Only what is missing is added, with the usual codes.
-- ---------------------------------------------------------------------------------------------------
INSERT INTO zone (name, kind, code)
SELECT 'Main gate', 'GATE_ATTENDANCE', 'GATE-IN'
WHERE NOT EXISTS (SELECT 1 FROM zone WHERE kind = 'GATE_ATTENDANCE' OR code = 'GATE-IN' OR name = 'Main gate');
INSERT INTO zone (name, kind, code)
SELECT 'Gate PPE check', 'GATE_PPE', 'GATE-PPE'
WHERE NOT EXISTS (SELECT 1 FROM zone WHERE kind = 'GATE_PPE' OR code = 'GATE-PPE' OR name = 'Gate PPE check');
INSERT INTO zone (name, kind, code)
SELECT 'Area A - west embankment', 'WORK_AREA', 'AREA-A'
WHERE (SELECT count(*) FROM zone WHERE kind = 'WORK_AREA') < 2
  AND NOT EXISTS (SELECT 1 FROM zone WHERE code = 'AREA-A' OR name = 'Area A - west embankment');
INSERT INTO zone (name, kind, code)
SELECT 'Area B - pier 3', 'WORK_AREA', 'AREA-B'
WHERE (SELECT count(*) FROM zone WHERE kind = 'WORK_AREA') < 2
  AND NOT EXISTS (SELECT 1 FROM zone WHERE code = 'AREA-B' OR name = 'Area B - pier 3');

-- The zones the test data uses: the first gate zone, and the first two work areas for Team A and Team B
CREATE TEMP TABLE place ON COMMIT DROP AS
SELECT (SELECT id FROM zone WHERE kind = 'GATE_ATTENDANCE' ORDER BY id LIMIT 1) AS gate,
       (SELECT id FROM zone WHERE kind = 'WORK_AREA' ORDER BY id LIMIT 1) AS area_a,
       (SELECT id FROM zone WHERE kind = 'WORK_AREA' ORDER BY id OFFSET 1 LIMIT 1) AS area_b;
UPDATE place SET area_b = area_a WHERE area_b IS NULL;
UPDATE zone SET team_id = (SELECT id FROM team WHERE name = 'Team A') WHERE id = (SELECT area_a FROM place);
UPDATE zone SET team_id = (SELECT id FROM team WHERE name = 'Team B')
WHERE id = (SELECT area_b FROM place) AND id <> (SELECT area_a FROM place);

INSERT INTO camera (camera_code, zone_id, role)
SELECT v.code, v.zone, v.role FROM (VALUES
    ('CAM-01', (SELECT gate FROM place),   'ATTENDANCE'),
    ('CAM-02', (SELECT id FROM zone WHERE kind = 'GATE_PPE' ORDER BY id LIMIT 1), 'PPE'),
    ('CAM-03', (SELECT area_a FROM place), 'PPE'),
    ('CAM-04', (SELECT area_b FROM place), 'PPE')
) AS v(code, zone, role)
WHERE v.zone IS NOT NULL AND NOT EXISTS (SELECT 1 FROM camera c WHERE c.camera_code = v.code);

CREATE TEMP TABLE cams ON COMMIT DROP AS
SELECT (SELECT id FROM camera WHERE role = 'ATTENDANCE' ORDER BY id LIMIT 1) AS gate,
       (SELECT c.id FROM camera c WHERE c.role = 'PPE' AND c.zone_id = (SELECT area_a FROM place) ORDER BY c.id LIMIT 1) AS area_a,
       (SELECT c.id FROM camera c WHERE c.role = 'PPE' AND c.zone_id = (SELECT area_b FROM place) ORDER BY c.id LIMIT 1) AS area_b,
       (SELECT id FROM camera WHERE role = 'PPE' ORDER BY id LIMIT 1) AS any_ppe;

-- ---------------------------------------------------------------------------------------------------
-- Shifts. History: 3 days ago to yesterday (completed). Future: tomorrow to 5 days ahead. 08:00 to 17:00;
-- HSE01 07:00 to 17:00. Today has only the live shifts further down, so nothing overlaps.
-- ---------------------------------------------------------------------------------------------------
CREATE TEMP TABLE crew ON COMMIT DROP AS
SELECT * FROM (VALUES
    ('MGR01', 'A', 'ADMIN'), ('WRK01', 'A', 'MGR01'), ('WRK02', 'A', 'MGR01'), ('WRK03', 'A', 'MGR01'),
    ('MGR02', 'B', 'ADMIN'), ('WRK04', 'B', 'MGR02'), ('WRK05', 'B', 'MGR02'), ('WRK06', 'B', 'MGR02'),
    ('OFC01', 'G', 'ADMIN')
) AS v(code, area, planner);

INSERT INTO shift (user_id, zone_id, start_at, end_at, status, created_by)
SELECT pg_temp.person(c.code),
       CASE c.area WHEN 'A' THEN p.area_a WHEN 'B' THEN p.area_b ELSE p.gate END,
       pg_temp.at(d, '08:00'), pg_temp.at(d, '17:00'),
       CASE WHEN d < 0 THEN 'COMPLETED' ELSE 'SCHEDULED' END, pg_temp.person(c.planner)
FROM crew c CROSS JOIN place p CROSS JOIN (SELECT generate_series(-3, 5) AS d) days
WHERE d <> 0;

INSERT INTO shift (user_id, zone_id, start_at, end_at, status, created_by)
SELECT pg_temp.person('HSE01'), p.area_a, pg_temp.at(d, '07:00'), pg_temp.at(d, '17:00'),
       CASE WHEN d < 0 THEN 'COMPLETED' ELSE 'SCHEDULED' END, pg_temp.person('ADMIN')
FROM place p CROSS JOIN generate_series(-3, 5) AS d
WHERE d <> 0;

-- Today's live shifts (see the list printed at the end). The longest ends 6 hours after T, so even when
-- the script runs near midnight it ends before tomorrow's 07:00 shifts start.
CREATE TEMP TABLE live ON COMMIT DROP AS
SELECT * FROM (VALUES
    (1, 'HSE01', 'G', -60, 360, 'On duty: violations alert HSE01. Review them in PPE review.'),
    (2, 'MGR01', 'A', -60, 300, 'On site: Team attendance shows Team A live.'),
    (3, 'WRK01', 'A',  10,  70, 'Normal day: scan in before the start, scan out after the end. Result: On time.'),
    (4, 'WRK02', 'A', -30,  60, 'Late: scan in now. The web app records Late with the minutes (BR-31).'),
    (5, 'WRK03', 'A',   0, 240, 'Leave early: scan in, press Leave early on My attendance, then scan out. The scanner lets you out early; the Admin approves or rejects.'),
    (6, 'WRK04', 'B',   0, 240, 'Leaving early without asking: scan in, scan out early. The scanner refuses. Send Leave early and have the Admin reject it: counts as Left early, not approved.'),
    (7, 'WRK05', 'B',   0,  30, 'Overtime: scan in, scan out more than 20 min after the end. Pending overtime appears after the 23:00 job; the Admin adds an overtime shift.'),
    (8, 'WRK06', 'B',   0,  30, 'Forgot to check out: scan in, never scan out. Flagged Incomplete 20 min after the end; then Explain on My attendance.'),
    (9, 'OFC01', 'G',   0,  60, 'Office worker: scan in and out. No safety score; a violation is only a reminder.')
) AS v(n, code, area, from_min, to_min, what);

INSERT INTO shift (user_id, zone_id, start_at, end_at, status, created_by)
SELECT pg_temp.person(l.code),
       CASE l.area WHEN 'A' THEN p.area_a WHEN 'B' THEN p.area_b ELSE p.gate END,
       pg_temp.live(l.from_min), pg_temp.live(l.to_min), 'SCHEDULED', pg_temp.person('ADMIN')
FROM live l CROSS JOIN place p;

-- ---------------------------------------------------------------------------------------------------
-- Visits in the history. Yesterday has one of each result.
-- ---------------------------------------------------------------------------------------------------
INSERT INTO check_in (user_id, shift_id, zone_id, camera_id, check_in_at, check_out_at, face_similarity)
SELECT pg_temp.person(v.code), pg_temp.shift_of(v.code, -1), p.gate, k.gate, pg_temp.at(-1, v.arrived), pg_temp.at(-1, v.left_at), 93.5
FROM (VALUES
    ('MGR01', '07:50', '17:05'),
    ('WRK01', '07:58', '17:02'),   -- on time
    ('WRK02', '08:20', '17:00'),   -- late 20 min (BR-31); WRK02 reports it as an attendance error below
    ('WRK03', '08:00', '15:00'),   -- left at 15:00 with an approved leave early request: 2 h paid time off (BR-77)
    ('WRK04', '07:59', '16:30'),   -- left 30 min early, not approved (BR-32)
    ('WRK05', '07:55', '18:30'),   -- stayed late: pending overtime 17:00 to 18:30 (BR-34)
    ('OFC01', '08:03', '17:00')
) AS v(code, arrived, left_at) CROSS JOIN place p CROSS JOIN cams k;

-- WRK06 forgot to check out yesterday: Incomplete, closed by the system 4 hours after the shift (BR-35)
INSERT INTO check_in (user_id, shift_id, zone_id, camera_id, check_in_at, check_out_at, face_similarity,
                      auto_closed, incomplete, incomplete_at)
SELECT pg_temp.person('WRK06'), pg_temp.shift_of('WRK06', -1), p.gate, k.gate,
       pg_temp.at(-1, '08:01'), pg_temp.at(-1, '21:00'), 92.0, true, true, pg_temp.at(-1, '17:30')
FROM place p CROSS JOIN cams k;

INSERT INTO pending_overtime (check_in_id, user_id, shift_id, start_at, end_at, created_at, expires_at)
SELECT c.id, c.user_id, c.shift_id, pg_temp.at(-1, '17:00'), pg_temp.at(-1, '18:30'),
       pg_temp.at(-1, '23:00'), pg_temp.at(-1, '23:00') + interval '48 hours'
FROM check_in c WHERE c.user_id = pg_temp.person('WRK05') AND c.shift_id = pg_temp.shift_of('WRK05', -1);

-- 2 and 3 days ago: everyone on time, except WRK04 absent 3 days ago, and WRK05 entered by hand 2 days ago
INSERT INTO check_in (user_id, shift_id, zone_id, camera_id, check_in_at, check_out_at, face_similarity)
SELECT s.user_id, s.id, p.gate, k.gate, s.start_at - interval '5 minutes', s.end_at + interval '5 minutes', 95
FROM shift s CROSS JOIN place p CROSS JOIN cams k
WHERE s.start_at IN (pg_temp.at(-2, '08:00'), pg_temp.at(-3, '08:00'), pg_temp.at(-2, '07:00'), pg_temp.at(-3, '07:00'))
  AND NOT (s.user_id = pg_temp.person('WRK04') AND s.start_at = pg_temp.at(-3, '08:00'))
  AND NOT (s.user_id = pg_temp.person('WRK05') AND s.start_at = pg_temp.at(-2, '08:00'));

INSERT INTO check_in (user_id, shift_id, zone_id, method, recorded_by, check_in_at, check_out_at, note)
SELECT pg_temp.person('WRK05'), pg_temp.shift_of('WRK05', -2), p.gate, 'MANUAL', pg_temp.person('HSE01'),
       pg_temp.at(-2, '08:05'), pg_temp.at(-2, '17:05'), 'Gate camera was offline in the morning'
FROM place p;

-- ---------------------------------------------------------------------------------------------------
-- Violations, as the detection app writes them: PENDING_REVIEW with only a suggestion. Some are then
-- decided as HSE would. The photos don't exist in Storage, so the pages show no picture for them.
-- ---------------------------------------------------------------------------------------------------
INSERT INTO violation (camera_id, violation_type, detected_at, confidence, snapshot_path, suggested_user_id, suggestion_similarity, event_id)
SELECT COALESCE(v.cam, k.any_ppe), v.type, pg_temp.recent(v.hours), v.conf, v.path, pg_temp.person(v.who), v.sim, gen_random_uuid()
FROM cams k CROSS JOIN LATERAL (VALUES
    (k.area_a, 'NO_HARD_HAT',          1,  91.2, 'test/v01.jpg', 'WRK01', 0.871),
    (k.any_ppe, 'NO_VEST',             2,  88.0, 'test/v02.jpg', NULL,    NULL),
    (k.area_b, 'NO_HARD_HAT_AND_VEST', 26, 84.5, 'test/v03.jpg', 'WRK04', 0.702),
    (k.area_a, 'NO_HARD_HAT',          27, 96.8, 'test/v04.jpg', 'WRK02', 0.912),
    (k.area_a, 'NO_VEST',              50, 93.1, 'test/v05.jpg', 'WRK02', 0.884),
    (k.area_b, 'NO_VEST',              51, 61.0, 'test/v06.jpg', NULL,    NULL),
    (k.any_ppe, 'NO_HARD_HAT',         28, 90.0, 'test/v07.jpg', 'OFC01', 0.801),
    (k.area_a, 'NO_HARD_HAT',          29, 92.0, 'test/v08.jpg', 'WRK03', 0.850),
    (k.area_a, 'NO_VEST',              30, 92.0, 'test/v09.jpg', 'WRK03', 0.850),
    (k.area_a, 'NO_HARD_HAT',          52, 92.0, 'test/v10.jpg', 'WRK03', 0.850),
    (k.area_a, 'NO_HARD_HAT',          53, 92.0, 'test/v11.jpg', 'WRK03', 0.850)
) AS v(cam, type, hours, conf, path, who, sim);

-- v01, v02: waiting in PPE review. v03: not reviewed in time, so OVERDUE (BR-53).
UPDATE violation SET review_status = 'OVERDUE' WHERE snapshot_path = 'test/v03.jpg';
-- v04, v05: confirmed for WRK02 (score 90); v05 is appealed, see the tickets below
UPDATE violation SET user_id = pg_temp.person('WRK02'), subject = 'EMPLOYEE', review_status = 'CONFIRMED',
                     reviewed_by = pg_temp.person('HSE01'), reviewed_at = detected_at + interval '20 minutes'
WHERE snapshot_path IN ('test/v04.jpg', 'test/v05.jpg');
UPDATE violation SET dispute_status = 'DISPUTED' WHERE snapshot_path = 'test/v05.jpg';
-- v06: dismissed as a false detection
UPDATE violation SET review_status = 'DISMISSED', dismiss_reason = 'FALSE_DETECTION',
                     reviewed_by = pg_temp.person('HSE02'), reviewed_at = detected_at + interval '15 minutes'
WHERE snapshot_path = 'test/v06.jpg';
-- v07: an office worker, so a reminder with no points (BR-51)
UPDATE violation SET user_id = pg_temp.person('OFC01'), subject = 'EMPLOYEE', review_status = 'REMINDER',
                     reviewed_by = pg_temp.person('HSE01'), reviewed_at = detected_at + interval '10 minutes'
WHERE snapshot_path = 'test/v07.jpg';
-- v08 to v11: four confirmed for WRK03: score 80, bonus level 1 (BR-57, BR-58)
UPDATE violation SET user_id = pg_temp.person('WRK03'), subject = 'EMPLOYEE', review_status = 'CONFIRMED',
                     reviewed_by = pg_temp.person('HSE01'), reviewed_at = detected_at + interval '20 minutes'
WHERE snapshot_path IN ('test/v08.jpg', 'test/v09.jpg', 'test/v10.jpg', 'test/v11.jpg');

-- ---------------------------------------------------------------------------------------------------
-- Tickets, all handled by the Admin (BR-60, BR-61)
-- ---------------------------------------------------------------------------------------------------
-- WRK02 appeals v05; the Admin has asked HSE01 for the facts
INSERT INTO ticket (category_id, subject, description, created_by, violation_id, created_at)
SELECT pg_temp.category('PPE_APPEAL'), 'Appeal - violation #' || v.id,
       'I was wearing my vest; it was under my raincoat for a moment.', pg_temp.person('WRK02'), v.id,
       LEAST(now(), v.reviewed_at + interval '2 hours')
FROM violation v WHERE v.snapshot_path = 'test/v05.jpg';
INSERT INTO ticket_participant (ticket_id, user_id, asked_by)
SELECT t.id, pg_temp.person('HSE01'), pg_temp.person('ADMIN') FROM ticket t WHERE t.subject LIKE 'Appeal - violation #%';

-- WRK02 says yesterday's check-in was earlier than recorded (open; the Admin asks HSE, then corrects)
INSERT INTO ticket (category_id, subject, description, created_by, shift_id, direction, gate_time)
VALUES (pg_temp.category('ATTENDANCE_ERROR'), 'Check-in recorded late', 'I was at the gate at 08:00 but the camera only saw me later.',
        pg_temp.person('WRK02'), pg_temp.shift_of('WRK02', -1), 'IN', pg_temp.at(-1, '08:00'));

-- WRK06 explains yesterday's missing check-out (open)
INSERT INTO ticket (category_id, subject, description, created_by, shift_id, check_in_id)
SELECT pg_temp.category('MISSING_CHECK_OUT'), 'Forgot to check out', 'I left at 17:00 by the side gate because the main gate was busy.',
       pg_temp.person('WRK06'), c.shift_id, c.id
FROM check_in c WHERE c.user_id = pg_temp.person('WRK06') AND c.incomplete;

-- WRK03 left early yesterday with an approved leave early request: from the 15:00 check-out to 17:00 is
-- Paid time off 2 h, not Left early (BR-77)
INSERT INTO ticket (category_id, subject, description, created_by, shift_id, leave_type,
                    status, outcome, decision_note, assignee_id, resolver_id, resolved_at, created_at)
VALUES (pg_temp.category('LEAVE_EARLY'), 'Leave early for a family matter', 'My child is sick; I need to take them to the clinic.',
        pg_temp.person('WRK03'), pg_temp.shift_of('WRK03', -1), 'PAID',
        'RESOLVED', 'APPROVED', 'Approved. The team leader confirmed the team could finish without you.',
        pg_temp.person('ADMIN'), pg_temp.person('ADMIN'), pg_temp.at(-1, '16:00'), pg_temp.at(-1, '11:30'));

-- WRK01 asks for two days off from the day after tomorrow (open); the team leader has commented (BR-68)
INSERT INTO ticket (category_id, subject, description, created_by, leave_type, day_from, day_to)
VALUES (pg_temp.category('LEAVE'), 'Day off for a wedding', 'My sister''s wedding is in my home town.',
        pg_temp.person('WRK01'), 'UNPAID', (pg_temp.at(2, '08:00') AT TIME ZONE 'Asia/Ho_Chi_Minh')::date,
        (pg_temp.at(3, '08:00') AT TIME ZONE 'Asia/Ho_Chi_Minh')::date);
INSERT INTO ticket_comment (ticket_id, author_id, body)
SELECT t.id, pg_temp.person('MGR01'), 'Agreed, the team can cover that day.' FROM ticket t WHERE t.subject = 'Day off for a wedding';

-- An "other" request the Admin already approved
INSERT INTO ticket (category_id, subject, description, created_by, status, outcome, decision_note,
                    assignee_id, resolver_id, resolved_at, created_at)
VALUES (pg_temp.category('OTHER'), 'New safety boots', 'Mine have split at the toe. Size 42.', pg_temp.person('WRK05'),
        'RESOLVED', 'APPROVED', 'New boots are at the site office; collect them on Monday.',
        pg_temp.person('ADMIN'), pg_temp.person('ADMIN'), pg_temp.at(-1, '10:00'), pg_temp.at(-2, '12:15'));

-- ---------------------------------------------------------------------------------------------------
-- Today's live shifts, in site time, with what to try
-- ---------------------------------------------------------------------------------------------------
SELECT l.code AS employee_code,
       to_char(s.start_at AT TIME ZONE 'Asia/Ho_Chi_Minh', 'DD/MM HH24:MI') AS shift_start,
       to_char(s.end_at AT TIME ZONE 'Asia/Ho_Chi_Minh', 'HH24:MI') AS shift_end,
       l.what AS try_this
FROM live l JOIN shift s ON s.user_id = pg_temp.person(l.code) AND s.start_at = pg_temp.live(l.from_min)
ORDER BY l.n;

COMMIT;
