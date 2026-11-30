-- Generated data for the capacity and load tests (SRS PE-06, PE-07). Remove it with remove-bench-data.sql.
--
--   psql "$BENCH_DB" -v bench_password='<10+ characters>' -f bench/seed-bench-data.sql
--   optional: -v days=92 -v violations_per_day=200
--
-- What it adds, all tagged so the removal script finds exactly these rows:
--   200 accounts with codes BENCH-...: 1 Admin, 2 HSE Officers, 8 team leaders, 180 site workers, 9 office staff
--   8 teams "BENCH Tổ n", zones BN-..., cameras BN-CAM-...
--   For each past day (Sundays off, about 8% absent): a shift and a closed visit per site person,
--   so about 300 gate records a day; 200 reviewed violations a day; a few closed tickets; read notices.
--   Next 7 days: scheduled shifts, so the timetable and shift pages have something to show.
--
-- Why it is safe to run on the live database:
--   * It runs as the ERP's database user, not steelsight_detection, so no check-in notice is made (V23).
--   * Every violation is already reviewed (never PENDING_REVIEW), so no HSE alert fires (V21) and the
--     review deadline jobs have nothing to chase.
--   * The bench HSE Officers have no shift in the last 5 days or later, so a real violation is never
--     routed to them instead of the real officer on duty.
--   * No bench account has a Zalo chat ID or a face vector: no message leaves the ERP, and the detection
--     app's face gallery does not change.
--   * Nothing touches month_lock, monthly_score, company_setting or any existing row.
-- Remove it as soon as the test is over: scheduled jobs will still see the bench team leaders and the
-- future shifts, and their notices go only to bench accounts.

\set ON_ERROR_STOP on
\if :{?bench_password}
\else
    \echo 'Give the password of the bench accounts: -v bench_password=...'
    \quit
\endif
\if :{?days}
\else
    \set days 92
\endif
\if :{?violations_per_day}
\else
    \set violations_per_day 200
\endif

BEGIN;
-- pgcrypto lives in the "extensions" schema on Supabase
SET LOCAL search_path = public, extensions, pg_temp;
SET LOCAL statement_timeout = 0;   -- about 100,000 rows with their triggers: a minute or two over the pooler
-- Sent to the output-less void, so the password is never printed
\o /dev/null
SELECT set_config('bench.pw', :'bench_password', true),
       set_config('bench.days', :'days', true),
       set_config('bench.vpd', :'violations_per_day', true);
\o

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM app_user WHERE employee_code LIKE 'BENCH-%')
       OR EXISTS (SELECT 1 FROM zone WHERE code LIKE 'BN-%')
       OR EXISTS (SELECT 1 FROM team WHERE name LIKE 'BENCH %') THEN
        RAISE EXCEPTION 'Bench data is already loaded. Run bench/remove-bench-data.sql first';
    END IF;
    IF length(current_setting('bench.pw')) < 10 THEN
        RAISE EXCEPTION 'Use a bench password of at least 10 characters';
    END IF;
    -- to_regprocedure, not to_regproc: gen_salt has two signatures, and to_regproc returns NULL then
    IF to_regprocedure('crypt(text, text)') IS NULL OR to_regprocedure('gen_salt(text, integer)') IS NULL THEN
        RAISE EXCEPTION 'pgcrypto is missing. Supabase has it; locally run: CREATE EXTENSION pgcrypto';
    END IF;
    IF current_setting('bench.days')::int NOT BETWEEN 7 AND 400 THEN
        RAISE EXCEPTION 'days must be between 7 and 400';
    END IF;
END $$;

CREATE TEMP TABLE bench_clock ON COMMIT DROP AS
SELECT COALESCE((SELECT time_zone FROM safety_policy LIMIT 1), 'Asia/Ho_Chi_Minh') AS tz,
       (now() AT TIME ZONE COALESCE((SELECT time_zone FROM safety_policy LIMIT 1), 'Asia/Ho_Chi_Minh'))::date AS today,
       current_setting('bench.days')::int AS days,
       current_setting('bench.vpd')::int AS vpd;

-- --------------------------------------------------------------------------------------------------
-- Teams, accounts, zones and cameras
-- --------------------------------------------------------------------------------------------------
INSERT INTO team (name) SELECT 'BENCH Tổ ' || n FROM generate_series(1, 8) n;

CREATE TEMP TABLE bench_hash ON COMMIT DROP AS
SELECT crypt(current_setting('bench.pw'), gen_salt('bf', 10)) AS hash;

INSERT INTO app_user (role_id, team_id, employee_code, full_name, password_hash, staff_group, created_at)
SELECT r.id, p.team_id, p.code, p.name, h.hash, p.grp, now() - make_interval(days => c.days + 30)
FROM (
    SELECT 'ADMIN' AS role, NULL::bigint AS team_id, 'BENCH-ADM' AS code, 'Bench Admin' AS name, 'OFFICE' AS grp
    UNION ALL
    SELECT 'HSE_OFFICER', NULL, 'BENCH-HSE' || n, 'Bench HSE ' || n, 'OFFICE' FROM generate_series(1, 2) n
    UNION ALL
    SELECT 'MANAGER', (SELECT id FROM team WHERE name = 'BENCH Tổ ' || n), 'BENCH-MGR' || n, 'Bench Tổ trưởng ' || n, 'SITE'
    FROM generate_series(1, 8) n
    UNION ALL
    SELECT 'WORKER', (SELECT id FROM team WHERE name = 'BENCH Tổ ' || ((n - 1) % 8 + 1)),
           'BENCH-W' || lpad(n::text, 3, '0'), 'Bench Công nhân ' || lpad(n::text, 3, '0'), 'SITE'
    FROM generate_series(1, 180) n
    UNION ALL
    SELECT 'WORKER', NULL, 'BENCH-OFF' || n, 'Bench Văn phòng ' || n, 'OFFICE' FROM generate_series(1, 9) n
) p
JOIN role r ON r.role_name = p.role
CROSS JOIN bench_hash h CROSS JOIN bench_clock c;

UPDATE team t SET manager_id = u.id
FROM app_user u
WHERE t.name LIKE 'BENCH Tổ %' AND u.employee_code = 'BENCH-MGR' || substring(t.name FROM 'BENCH Tổ (\d+)');

INSERT INTO zone (code, name, kind, team_id)
SELECT 'BN-GATE-IN', 'BENCH Cổng chấm công', 'GATE_ATTENDANCE', NULL::bigint
UNION ALL SELECT 'BN-GATE-PPE', 'BENCH Cổng kiểm tra PPE', 'GATE_PPE', NULL::bigint
UNION ALL
SELECT 'BN-AREA-' || n, 'BENCH Khu ' || n, 'WORK_AREA', (SELECT id FROM team WHERE name = 'BENCH Tổ ' || n)
FROM generate_series(1, 4) n;

INSERT INTO camera (camera_code, zone_id, role)
SELECT 'BN-CAM-01', (SELECT id FROM zone WHERE code = 'BN-GATE-IN'), 'ATTENDANCE'
UNION ALL SELECT 'BN-CAM-02', (SELECT id FROM zone WHERE code = 'BN-GATE-PPE'), 'PPE'
UNION ALL
SELECT 'BN-CAM-0' || (n + 2), (SELECT id FROM zone WHERE code = 'BN-AREA-' || n), 'PPE' FROM generate_series(1, 4) n;

-- Handy lists for the rest of the script
CREATE TEMP TABLE bench_people ON COMMIT DROP AS
SELECT u.id, u.employee_code, r.role_name, u.staff_group, u.team_id,
       row_number() OVER (ORDER BY u.id) AS n
FROM app_user u JOIN role r ON r.id = u.role_id
WHERE u.employee_code LIKE 'BENCH-%';

CREATE TEMP TABLE bench_site ON COMMIT DROP AS          -- people who come through the gate every day
SELECT p.id, p.team_id, row_number() OVER (ORDER BY p.id) AS n,
       (SELECT z.id FROM zone z JOIN team t ON true
        WHERE t.id = p.team_id
          AND z.code = 'BN-AREA-' || ((substring(t.name FROM 'BENCH Tổ (\d+)')::int - 1) % 4 + 1)) AS zone_id
FROM bench_people p WHERE p.staff_group = 'SITE' AND p.role_name IN ('WORKER', 'MANAGER');

CREATE TEMP TABLE bench_ids ON COMMIT DROP AS
SELECT (SELECT id FROM app_user WHERE employee_code = 'BENCH-ADM')  AS admin,
       (SELECT id FROM app_user WHERE employee_code = 'BENCH-HSE1') AS hse1,
       (SELECT id FROM app_user WHERE employee_code = 'BENCH-HSE2') AS hse2,
       (SELECT id FROM camera WHERE camera_code = 'BN-CAM-01')      AS gate_cam,
       (SELECT id FROM zone WHERE code = 'BN-GATE-IN')               AS gate_zone;

CREATE TEMP TABLE bench_days ON COMMIT DROP AS
SELECT d::date AS day
FROM bench_clock c, generate_series(c.today - c.days, c.today - 1, interval '1 day') d
WHERE extract(isodow FROM d) <> 7;

-- --------------------------------------------------------------------------------------------------
-- Past shifts and visits: 08:00 to 17:00, about 8% absent (shift left Scheduled, no visit)
-- --------------------------------------------------------------------------------------------------
CREATE TEMP TABLE bench_plan ON COMMIT DROP AS
SELECT s.id AS user_id, s.zone_id, d.day, random() < 0.92 AS attended, random() AS lateness
FROM bench_site s CROSS JOIN bench_days d;

INSERT INTO shift (user_id, zone_id, start_at, end_at, status, created_by, created_at, kind)
SELECT p.user_id, p.zone_id,
       (p.day + time '08:00') AT TIME ZONE c.tz,
       (p.day + time '17:00') AT TIME ZONE c.tz,
       CASE WHEN p.attended THEN 'COMPLETED' ELSE 'SCHEDULED' END,
       i.admin, ((p.day - 7) + time '18:00') AT TIME ZONE c.tz, 'REGULAR'
FROM bench_plan p CROSS JOIN bench_clock c CROSS JOIN bench_ids i;

-- HSE Officers on duty 07:00 to 17:00, only until 5 days ago (see the header)
INSERT INTO shift (user_id, zone_id, start_at, end_at, status, created_by, created_at, kind)
SELECT h.id, (SELECT id FROM zone WHERE code = 'BN-GATE-PPE'),
       (d.day + time '07:00') AT TIME ZONE c.tz, (d.day + time '17:00') AT TIME ZONE c.tz,
       'COMPLETED', i.admin, ((d.day - 7) + time '18:00') AT TIME ZONE c.tz, 'REGULAR'
FROM bench_days d CROSS JOIN bench_clock c CROSS JOIN bench_ids i
JOIN bench_people h ON h.role_name = 'HSE_OFFICER'
WHERE d.day < c.today - 5;

-- 90% arrive 5 to 55 minutes early, 10% are 6 to 40 minutes late; all leave 0 to 14 minutes after 17:00
INSERT INTO check_in (user_id, shift_id, zone_id, camera_id, check_in_at, check_out_at, method,
                      face_similarity, event_id, created_at)
SELECT p.user_id, s.id, i.gate_zone, i.gate_cam,
       CASE WHEN p.lateness < 0.9 THEN s.start_at - make_interval(mins => 5 + floor(random() * 50)::int)
            ELSE s.start_at + make_interval(mins => 6 + floor(random() * 34)::int) END,
       s.end_at + make_interval(mins => floor(random() * 15)::int),
       'FACE', round((80 + random() * 18)::numeric, 2), gen_random_uuid(), s.start_at
FROM bench_plan p
JOIN shift s ON s.user_id = p.user_id AND s.start_at = (p.day + time '08:00') AT TIME ZONE (SELECT tz FROM bench_clock)
CROSS JOIN bench_ids i
WHERE p.attended;

-- The visit notices a real check-in would have made (already read, no Zalo: deliveries are SKIPPED)
INSERT INTO notification (user_id, kind, params, link, read_at, created_at)
SELECT ci.user_id, 'CHECK_IN',
       jsonb_build_object('checkInId', ci.id, 'checkInAt', ci.check_in_at, 'shift', shift_label(ci.shift_id)),
       '/attendance/mine', ci.check_in_at + interval '2 hours', ci.check_in_at
FROM check_in ci JOIN bench_site s ON s.id = ci.user_id;

-- Next 7 days, scheduled (today is left out, so nothing is due while the test runs)
INSERT INTO shift (user_id, zone_id, start_at, end_at, status, created_by, kind)
SELECT s.id, s.zone_id, (d::date + time '08:00') AT TIME ZONE c.tz, (d::date + time '17:00') AT TIME ZONE c.tz,
       'SCHEDULED', i.admin, 'REGULAR'
FROM bench_site s CROSS JOIN bench_clock c CROSS JOIN bench_ids i
CROSS JOIN generate_series(c.today + 1, c.today + 7, interval '1 day') d
WHERE extract(isodow FROM d) <> 7;

-- --------------------------------------------------------------------------------------------------
-- Violations: :violations_per_day a day, all reviewed. Most are confirmed on a site person; some are
-- strangers, dismissed, or reminders for office staff.
-- --------------------------------------------------------------------------------------------------
CREATE TEMP TABLE bench_v ON COMMIT DROP AS
SELECT d.day, g,
       (d.day + time '07:00' + make_interval(secs => floor(random() * 37800)::int)) AT TIME ZONE c.tz AS detected_at,
       2 + floor(random() * 5)::int AS cam_no,       -- BN-CAM-02 .. BN-CAM-06
       random() AS r_type, random() AS r_status, random() AS r_person, random() AS r_appeal
FROM bench_days d CROSS JOIN bench_clock c CROSS JOIN generate_series(1, c.vpd) g;

INSERT INTO violation (camera_id, violation_type, detected_at, confidence, snapshot_path,
                       box_x, box_y, box_w, box_h, review_status, subject, user_id, dismiss_reason,
                       suggested_user_id, suggestion_similarity, reviewed_by, reviewed_at, taken_by, taken_at,
                       event_id, created_at)
SELECT cam.id,
       CASE WHEN v.r_type < 0.6 THEN 'NO_HARD_HAT' WHEN v.r_type < 0.9 THEN 'NO_VEST' ELSE 'NO_HARD_HAT_AND_VEST' END,
       v.detected_at,
       round((60 + random() * 38)::numeric, 2),
       'bench/' || to_char(v.day, 'YYYY/MM/DD') || '/bn-cam-0' || v.cam_no || '-' || v.g || '.jpg',
       round((random() * 70)::numeric, 2), round((random() * 50)::numeric, 2), 12.5, 35.0,
       x.status, x.subject, x.person, x.reason,
       CASE WHEN x.status = 'CONFIRMED' AND x.subject = 'EMPLOYEE' AND v.r_person < 0.6 THEN x.person END,
       CASE WHEN x.status = 'CONFIRMED' AND x.subject = 'EMPLOYEE' AND v.r_person < 0.6
            THEN round((0.45 + random() * 0.5)::numeric, 3) END,
       x.reviewer, v.detected_at + make_interval(mins => 10 + floor(random() * 80)::int),
       x.reviewer, v.detected_at + make_interval(mins => 5 + floor(random() * 5)::int),
       gen_random_uuid(), v.detected_at + interval '3 seconds'
FROM bench_v v
JOIN camera cam ON cam.camera_code = 'BN-CAM-0' || v.cam_no
CROSS JOIN bench_ids i
CROSS JOIN LATERAL (
    SELECT CASE WHEN v.r_status < 0.77 THEN 'CONFIRMED'
                WHEN v.r_status < 0.87 THEN 'CONFIRMED'
                WHEN v.r_status < 0.95 THEN 'DISMISSED'
                ELSE 'REMINDER' END AS status,
           CASE WHEN v.r_status < 0.77 THEN 'EMPLOYEE'
                WHEN v.r_status < 0.87 THEN 'STRANGER'
                WHEN v.r_status < 0.95 THEN NULL
                ELSE 'EMPLOYEE' END AS subject,
           CASE WHEN v.r_status < 0.77
                    THEN (SELECT s.id FROM bench_site s WHERE s.n = 1 + floor(v.r_person * (SELECT count(*) FROM bench_site)))
                WHEN v.r_status >= 0.95
                    THEN (SELECT p.id FROM bench_people p WHERE p.employee_code = 'BENCH-OFF' || (1 + floor(v.r_person * 9)::int))
           END AS person,
           CASE WHEN v.r_status >= 0.87 AND v.r_status < 0.95
                THEN (ARRAY['FALSE_DETECTION', 'FALSE_DETECTION', 'OUTSIDE_PERSON', 'ALLOWED_REMOVAL'])[1 + floor(v.r_person * 4)::int]
           END AS reason,
           CASE WHEN v.g % 2 = 0 THEN i.hse1 ELSE i.hse2 END AS reviewer
) x;

-- About 3% of confirmed employee violations were appealed and decided by the Admin
UPDATE violation v
SET dispute_status = CASE WHEN random() < 0.7 THEN 'UPHELD' ELSE 'OVERTURNED' END,
    appeal_decided_by = i.admin,
    appeal_decided_at = v.reviewed_at + interval '2 days'
FROM camera cam, bench_ids i
WHERE cam.id = v.camera_id AND cam.camera_code LIKE 'BN-CAM-%'
  AND v.review_status = 'CONFIRMED' AND v.subject = 'EMPLOYEE' AND random() < 0.03;

-- The alert each violation sent to the HSE Officer (already read)
INSERT INTO notification (user_id, kind, params, link, read_at, created_at)
SELECT i.hse1, 'VIOLATION_ALERT',
       jsonb_build_object('violationId', v.id, 'type', v.violation_type, 'zone', z.name, 'camera', cam.camera_code,
                          'detectedAt', v.detected_at, 'receivedAt', v.created_at),
       '/violations/' || v.id, v.reviewed_at, v.created_at
FROM violation v JOIN camera cam ON cam.id = v.camera_id JOIN zone z ON z.id = v.zone_id
CROSS JOIN bench_ids i
WHERE cam.camera_code LIKE 'BN-CAM-%';

-- --------------------------------------------------------------------------------------------------
-- Tickets, all closed: the appeals above, and about 6 a day of attendance errors, leave and other
-- --------------------------------------------------------------------------------------------------
INSERT INTO ticket (category_id, subject, description, created_by, assignee_id, resolver_id, violation_id,
                    status, outcome, decision_note, resolved_at, created_at, updated_at)
SELECT tc.id, 'Khiếu nại vi phạm #' || v.id, 'Bench: appeal against a confirmed violation.',
       v.user_id, i.admin, i.admin, v.id, 'RESOLVED', v.dispute_status, 'Bench decision.',
       v.appeal_decided_at, v.reviewed_at + interval '1 day', v.appeal_decided_at
FROM violation v
JOIN camera cam ON cam.id = v.camera_id AND cam.camera_code LIKE 'BN-CAM-%'
JOIN ticket_category tc ON tc.code = 'PPE_APPEAL'
CROSS JOIN bench_ids i
WHERE v.dispute_status IN ('UPHELD', 'OVERTURNED');

INSERT INTO ticket (category_id, subject, description, created_by, assignee_id, resolver_id, status, outcome,
                    decision_note, resolved_at, created_at, updated_at, shift_id, direction, gate_time,
                    leave_type, leave_from, leave_to)
SELECT tc.id,
       CASE tc.code WHEN 'ATTENDANCE_ERROR' THEN 'Không nhận diện được khuôn mặt'
                    WHEN 'LEAVE' THEN 'Xin nghỉ phép' ELSE 'Yêu cầu khác' END,
       'Bench: generated ticket.', s.user_id, i.admin, i.admin, 'RESOLVED',
       CASE WHEN random() < 0.8 THEN 'APPROVED' ELSE 'REJECTED' END, 'Bench decision.',
       s.end_at + interval '1 day', s.end_at + interval '2 hours', s.end_at + interval '1 day',
       CASE WHEN tc.code IN ('ATTENDANCE_ERROR', 'LEAVE') THEN s.id END,
       CASE WHEN tc.code = 'ATTENDANCE_ERROR' THEN 'IN' END,
       CASE WHEN tc.code = 'ATTENDANCE_ERROR' THEN s.start_at - interval '10 minutes' END,
       CASE WHEN tc.code = 'LEAVE' THEN 'PAID' END,
       CASE WHEN tc.code = 'LEAVE' THEN s.start_at END,
       CASE WHEN tc.code = 'LEAVE' THEN s.end_at END
FROM (
    SELECT s.*, (ARRAY['ATTENDANCE_ERROR', 'ATTENDANCE_ERROR', 'LEAVE', 'OTHER'])[1 + floor(random() * 4)::int] AS code
    FROM shift s JOIN bench_site b ON b.id = s.user_id
    WHERE s.start_at < now() AND random() < 6.0 / (SELECT count(*) FROM bench_site)
) s
JOIN ticket_category tc ON tc.code = s.code
CROSS JOIN bench_ids i;

-- --------------------------------------------------------------------------------------------------
-- What was loaded
-- --------------------------------------------------------------------------------------------------
SELECT 'accounts' AS what, count(*) AS rows FROM app_user WHERE employee_code LIKE 'BENCH-%'
UNION ALL SELECT 'shifts', count(*) FROM shift s JOIN bench_people p ON p.id = s.user_id
UNION ALL SELECT 'visits (2 gate records each)', count(*) FROM check_in c JOIN bench_people p ON p.id = c.user_id
UNION ALL SELECT 'violations', count(*) FROM violation v JOIN camera c ON c.id = v.camera_id WHERE c.camera_code LIKE 'BN-CAM-%'
UNION ALL SELECT 'tickets', count(*) FROM ticket t JOIN bench_people p ON p.id = t.created_by
UNION ALL SELECT 'notices', count(*) FROM notification n JOIN bench_people p ON p.id = n.user_id
-- A notice made by a trigger during this script has created_at = now(), the time this transaction began
UNION ALL SELECT 'notices sent to anyone else (must be 0)', count(*)
          FROM notification n WHERE n.created_at = now() AND n.user_id NOT IN (SELECT id FROM bench_people);

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM notification n WHERE n.created_at = now()
               AND n.user_id NOT IN (SELECT id FROM app_user WHERE employee_code LIKE 'BENCH-%')) THEN
        RAISE EXCEPTION 'A trigger made a notice for a real account. Nothing was saved';
    END IF;
END $$;

COMMIT;
