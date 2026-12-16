-- SAMPLE DATA for demonstrating the monthly Excel report: one ordinary working month of a made-up crew.
-- None of these people, shifts, visits or violations are real.
--
-- Run it in the Supabase SQL editor (paste the whole file and click Run), or with psql:
--   psql "$DATABASE_URL" -v ON_ERROR_STOP=1 -f scripts/demo-month.sql
-- If Supabase asks about Row Level Security, choose "Run without RLS": the tables it sees are temporary.
-- The work is one DO block: if anything fails, nothing changes. Running it again first removes its own
-- earlier data, then loads it again. To remove everything: scripts/demo-month-remove.sql
--
-- THE MONTH is last month. To choose another, change the one line marked "THE MONTH" below. For the current
-- month it fills the days up to yesterday.
--
-- WHAT IT TOUCHES: only accounts whose code starts with RPT- (and their shifts, visits, tickets and scores),
-- violations whose snapshot_path starts with demo-month/, and the two teams led by RPT-MGR01 and RPT-MGR02.
-- Existing people, zones, cameras and settings are not changed. The existing cameras and zones are used.
--
-- THE RPT- ACCOUNTS are deactivated and have no usable password: nobody can sign in with them, they get no
-- notices, and the report still lists them. Export as ADMIN: the whole site, or one of the two teams.
-- A whole-site file also lists everyone else in the database. Violations have no photo.
--
-- LOCKED MONTH (BR-70): a locked month reads frozen scores, so the script then also writes the frozen scores
-- of the RPT- people (only theirs). Before the lock the file says "Provisional"; afterwards it doesn't.

DO $demo$
BEGIN

CREATE TEMP TABLE cfg ON COMMIT DROP AS
SELECT date_trunc('month', m.chosen)::date AS month
FROM (SELECT
    (now() AT TIME ZONE 'Asia/Ho_Chi_Minh') - interval '1 month'   -- THE MONTH, or for example: date '2026-11-01'
    AS chosen) m;

IF NOT EXISTS (SELECT 1 FROM app_user WHERE employee_code = 'ADMIN' AND deleted_at IS NULL) THEN
    RAISE EXCEPTION 'No ADMIN account: start the app once first, so it creates ADMIN';
END IF;
IF (SELECT max(version::int) FROM flyway_schema_history WHERE success AND version ~ '^[0-9]+$') < 33 THEN
    RAISE EXCEPTION 'The database is older than V33: deploy the app and start it once first';
END IF;
IF NOT EXISTS (SELECT 1 FROM camera WHERE role = 'ATTENDANCE')
   OR NOT EXISTS (SELECT 1 FROM camera c JOIN zone z ON z.id = c.zone_id WHERE c.role = 'PPE' AND z.kind = 'WORK_AREA') THEN
    RAISE EXCEPTION 'Add an ATTENDANCE camera and a PPE camera in a work area first (Zones page)';
END IF;
IF (SELECT month FROM cfg) > (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date THEN
    RAISE EXCEPTION 'That month has not started yet';
END IF;

CREATE OR REPLACE FUNCTION pg_temp.person(p_code text) RETURNS bigint AS $$
    SELECT id FROM app_user WHERE employee_code = p_code;
$$ LANGUAGE sql STABLE;

-- A number from p_from to p_to that looks random but is the same on every run
CREATE OR REPLACE FUNCTION pg_temp.pick(p_seed text, p_from int, p_to int) RETURNS int AS $$
    SELECT p_from + (('x' || substr(md5(p_seed), 1, 7))::bit(28)::int % (p_to - p_from + 1));
$$ LANGUAGE sql IMMUTABLE;

-- ---------------------------------------------------------------------------------------------------
-- 1. Remove what an earlier run loaded (accounts and teams stay)
-- ---------------------------------------------------------------------------------------------------
CREATE TEMP TABLE rpt ON COMMIT DROP AS SELECT id FROM app_user WHERE employee_code LIKE 'RPT-%';

DELETE FROM ticket WHERE created_by IN (SELECT id FROM rpt);          -- comments go with them
DELETE FROM violation WHERE snapshot_path LIKE 'demo-month/%';
DELETE FROM pending_overtime WHERE user_id IN (SELECT id FROM rpt);
DELETE FROM check_in WHERE user_id IN (SELECT id FROM rpt);
DELETE FROM shift WHERE user_id IN (SELECT id FROM rpt);
DELETE FROM monthly_score WHERE user_id IN (SELECT id FROM rpt);

-- ---------------------------------------------------------------------------------------------------
-- 2. The crew
-- ---------------------------------------------------------------------------------------------------
CREATE TEMP TABLE crew ON COMMIT DROP AS
SELECT * FROM (VALUES
    ('RPT-MGR01', 'Nguyễn Văn Hải',     'MANAGER',     'SITE',   1),
    ('RPT-WRK01', 'Trần Quốc Bảo',      'WORKER',      'SITE',   1),
    ('RPT-WRK02', 'Lê Minh Đức',        'WORKER',      'SITE',   1),
    ('RPT-WRK03', 'Phạm Văn Thành',     'WORKER',      'SITE',   1),
    ('RPT-WRK04', 'Hoàng Đình Nam',     'WORKER',      'SITE',   1),
    ('RPT-WRK05', 'Vũ Thị Lan',         'WORKER',      'SITE',   1),
    ('RPT-WRK06', 'Đặng Văn Phúc',      'WORKER',      'SITE',   1),
    ('RPT-MGR02', 'Bùi Thanh Sơn',      'MANAGER',     'SITE',   2),
    ('RPT-WRK07', 'Đỗ Văn Kiên',        'WORKER',      'SITE',   2),
    ('RPT-WRK08', 'Ngô Quang Huy',      'WORKER',      'SITE',   2),
    ('RPT-WRK09', 'Dương Văn Tài',      'WORKER',      'SITE',   2),
    ('RPT-WRK10', 'Lý Thị Hoa',         'WORKER',      'SITE',   2),
    ('RPT-WRK11', 'Hồ Văn Long',        'WORKER',      'SITE',   2),
    ('RPT-WRK12', 'Mai Xuân Trường',    'WORKER',      'SITE',   2),
    ('RPT-HSE01', 'Phan Thị Thu Hà',    'HSE_OFFICER', 'OFFICE', NULL),
    ('RPT-OFC01', 'Trịnh Ngọc Anh',     'WORKER',      'OFFICE', NULL),
    ('RPT-OFC02', 'Cao Đức Mạnh',       'WORKER',      'OFFICE', NULL)
) AS v(code, name, role, grp, team_no);

-- '!' is not a BCrypt hash, so no password ever matches it
INSERT INTO app_user (role_id, employee_code, full_name, password_hash, is_active, staff_group, must_change_password)
SELECT r.id, c.code, c.name, '!', false, c.grp, true
FROM crew c JOIN role r ON r.role_name = c.role
ON CONFLICT (employee_code) DO NOTHING;

INSERT INTO team (name, manager_id)
SELECT v.name, pg_temp.person(v.leader)
FROM (VALUES ('Tổ Cốt thép', 'RPT-MGR01'), ('Tổ Cốp pha', 'RPT-MGR02')) AS v(name, leader)
WHERE NOT EXISTS (SELECT 1 FROM team t WHERE t.manager_id = pg_temp.person(v.leader));

UPDATE app_user u SET team_id = t.id
FROM crew c JOIN team t ON t.manager_id = pg_temp.person('RPT-MGR0' || c.team_no)
WHERE u.employee_code = c.code AND u.team_id IS DISTINCT FROM t.id;

-- The existing cameras: the gate, and the first two work-area cameras (one for both crews if there is one)
CREATE TEMP TABLE place ON COMMIT DROP AS
WITH ppe AS (
    SELECT c.id, c.zone_id, row_number() OVER (ORDER BY c.id) AS n
    FROM camera c JOIN zone z ON z.id = c.zone_id WHERE c.role = 'PPE' AND z.kind = 'WORK_AREA'
)
SELECT g.id AS gate_cam, g.zone_id AS gate_zone, a.id AS cam1, a.zone_id AS zone1,
       COALESCE(b.id, a.id) AS cam2, COALESCE(b.zone_id, a.zone_id) AS zone2
FROM (SELECT id, zone_id FROM camera WHERE role = 'ATTENDANCE' ORDER BY id LIMIT 1) g
     CROSS JOIN (SELECT * FROM ppe WHERE n = 1) a
     LEFT JOIN (SELECT * FROM ppe WHERE n = 2) b ON true;

-- ---------------------------------------------------------------------------------------------------
-- 3. Shifts, 08:00 to 16:00: site Monday to Saturday, office Monday to Friday
-- ---------------------------------------------------------------------------------------------------
INSERT INTO shift (user_id, zone_id, start_at, end_at, status, created_by)
SELECT pg_temp.person(c.code),
       CASE c.team_no WHEN 1 THEN p.zone1 WHEN 2 THEN p.zone2 ELSE p.gate_zone END,
       (d::date + time '08:00') AT TIME ZONE 'Asia/Ho_Chi_Minh',
       (d::date + time '16:00') AT TIME ZONE 'Asia/Ho_Chi_Minh', 'COMPLETED', pg_temp.person('ADMIN')
FROM cfg CROSS JOIN LATERAL generate_series(cfg.month::timestamp, cfg.month + interval '1 month' - interval '1 day', interval '1 day') AS d
     CROSS JOIN crew c CROSS JOIN place p
WHERE extract(isodow FROM d) <= CASE c.grp WHEN 'SITE' THEN 6 ELSE 5 END
  AND d::date < (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date;

-- Each person's shifts numbered 1, 2, 3 ... so that the lists below work in any month
CREATE TEMP TABLE day_of ON COMMIT DROP AS
SELECT u.employee_code AS code, s.id AS shift_id, s.user_id, s.zone_id, s.start_at, s.end_at,
       row_number() OVER (PARTITION BY s.user_id ORDER BY s.start_at)::int AS n
FROM shift s JOIN app_user u ON u.id = s.user_id WHERE u.employee_code LIKE 'RPT-%';

-- ---------------------------------------------------------------------------------------------------
-- 4. What was not an ordinary day. Everyone else arrives a little early and leaves a little after 16:00.
--    LATE / EARLY minutes; ABSENT; PAID_DAY / UNPAID_DAY / PAID_PM (from 12:00) approved time off;
--    OT approved overtime, OT_CANCELLED not approved in time (minutes); NO_OUT forgot to check out;
--    MANUAL entered by the Admin
-- ---------------------------------------------------------------------------------------------------
CREATE TEMP TABLE event ON COMMIT DROP AS
SELECT * FROM (VALUES
    ('RPT-MGR01', 10, 'OT', 120),         ('RPT-MGR01', 18, 'PAID_PM', 0),
    ('RPT-WRK01',  6, 'LATE', 12),        ('RPT-WRK01', 10, 'OT', 120),       ('RPT-WRK01', 17, 'OT', 120),
    ('RPT-WRK02',  3, 'LATE', 22),        ('RPT-WRK02', 13, 'LATE', 9),       ('RPT-WRK02', 20, 'ABSENT', 0),
    ('RPT-WRK03',  8, 'PAID_DAY', 0),     ('RPT-WRK03', 10, 'OT', 120),
    ('RPT-WRK04',  5, 'EARLY', 35),       ('RPT-WRK04', 15, 'NO_OUT', 0),     ('RPT-WRK04', 21, 'LATE', 16),
    ('RPT-WRK05', 12, 'PAID_PM', 0),
    ('RPT-WRK06',  9, 'OT_CANCELLED', 55),('RPT-WRK06', 16, 'UNPAID_DAY', 0),
    ('RPT-MGR02', 14, 'OT', 180),
    ('RPT-WRK07',  4, 'LATE', 31),        ('RPT-WRK07', 11, 'ABSENT', 0),     ('RPT-WRK07', 19, 'LATE', 14),
    ('RPT-WRK08', 14, 'OT', 180),         ('RPT-WRK08', 22, 'OT', 120),
    ('RPT-WRK09',  7, 'MANUAL', 0),       ('RPT-WRK09', 14, 'OT', 180),
    ('RPT-WRK10', 10, 'PAID_DAY', 0),     ('RPT-WRK10', 11, 'PAID_DAY', 0),
    ('RPT-WRK11',  2, 'LATE', 8),         ('RPT-WRK11', 18, 'EARLY', 50),
    ('RPT-WRK12', 13, 'UNPAID_DAY', 0),   ('RPT-WRK12', 22, 'OT', 120),
    ('RPT-HSE01', 15, 'PAID_DAY', 0),
    ('RPT-OFC01',  9, 'LATE', 11),
    ('RPT-OFC02',  5, 'PAID_PM', 0),      ('RPT-OFC02', 17, 'LATE', 18)
) AS v(code, n, what, minutes);

-- Approved overtime is a shift of its own, straight after the regular one
INSERT INTO shift (user_id, zone_id, start_at, end_at, status, kind, reason, created_by)
SELECT d.user_id, d.zone_id, d.end_at, d.end_at + make_interval(mins => e.minutes), 'COMPLETED', 'OVERTIME',
       'Đổ bê tông theo tiến độ', pg_temp.person('ADMIN')
FROM event e JOIN day_of d USING (code, n) WHERE e.what = 'OT';

INSERT INTO check_in (user_id, shift_id, zone_id, camera_id, method, recorded_by, note, face_similarity,
                      check_in_at, check_out_at, auto_closed, incomplete, incomplete_at, incomplete_notified_at)
SELECT d.user_id, d.shift_id, p.gate_zone,
       CASE WHEN e.what = 'MANUAL' THEN NULL ELSE p.gate_cam END,
       CASE WHEN e.what = 'MANUAL' THEN 'MANUAL' ELSE 'FACE' END,
       CASE WHEN e.what = 'MANUAL' THEN pg_temp.person('ADMIN') END,
       CASE WHEN e.what = 'MANUAL' THEN 'Camera cổng mất kết nối buổi sáng' END,
       CASE WHEN e.what IS DISTINCT FROM 'MANUAL' THEN pg_temp.pick(s.seed || 'face', 7200, 9600) / 100.0 END,
       CASE WHEN e.what = 'LATE' THEN d.start_at + make_interval(mins => e.minutes, secs => pg_temp.pick(s.seed || 'is', 0, 59))
            ELSE d.start_at - make_interval(secs => pg_temp.pick(s.seed || 'in', 60, 1300)) END,
       CASE e.what
            WHEN 'EARLY'        THEN d.end_at - make_interval(mins => e.minutes)
            WHEN 'PAID_PM'      THEN d.start_at + interval '4 hours' + make_interval(secs => pg_temp.pick(s.seed || 'pm', 10, 170))
            WHEN 'NO_OUT'       THEN d.end_at + interval '4 hours'            -- closed by the system, never paid (BR-35)
            WHEN 'OT_CANCELLED' THEN d.end_at + make_interval(mins => e.minutes)
            WHEN 'OT'           THEN d.end_at + make_interval(mins => e.minutes, secs => pg_temp.pick(s.seed || 'ot', 30, 600))
            ELSE d.end_at + make_interval(secs => pg_temp.pick(s.seed || 'out', 30, 840)) END,
       COALESCE(e.what = 'NO_OUT', false), COALESCE(e.what = 'NO_OUT', false),
       CASE WHEN e.what = 'NO_OUT' THEN d.end_at + interval '1 hour' END,
       CASE WHEN e.what = 'NO_OUT' THEN d.end_at + interval '7 hours' END
FROM day_of d LEFT JOIN event e USING (code, n) CROSS JOIN place p
     CROSS JOIN LATERAL (SELECT d.code || d.start_at::date AS seed) s
WHERE e.what IS NULL OR e.what NOT IN ('ABSENT', 'PAID_DAY', 'UNPAID_DAY');

-- The overtime decisions (BR-34, BR-37)
INSERT INTO pending_overtime (check_in_id, user_id, shift_id, start_at, end_at, status, created_at, expires_at,
                              decided_at, overtime_shift_id)
SELECT c.id, d.user_id, d.shift_id, d.end_at, c.check_out_at,
       CASE WHEN e.what = 'OT' THEN 'VALID' ELSE 'CANCELLED' END,
       d.end_at + interval '7 hours', d.end_at + interval '55 hours',
       LEAST(now(), d.end_at + CASE WHEN e.what = 'OT' THEN interval '17 hours' ELSE interval '55 hours' END),
       o.id
FROM event e JOIN day_of d USING (code, n) JOIN check_in c ON c.shift_id = d.shift_id
     LEFT JOIN shift o ON o.user_id = d.user_id AND o.kind = 'OVERTIME' AND o.start_at = d.end_at
WHERE e.what IN ('OT', 'OT_CANCELLED');

-- Time off, approved by the Admin the day before
INSERT INTO ticket (category_id, subject, description, created_by, shift_id, leave_type, leave_from, leave_to,
                    status, outcome, decision_note, assignee_id, resolver_id, resolved_at, created_at)
SELECT (SELECT id FROM ticket_category WHERE code = 'LEAVE'), 'Xin nghỉ phép', 'Nghỉ giải quyết việc gia đình.',
       d.user_id, d.shift_id, CASE WHEN e.what = 'UNPAID_DAY' THEN 'UNPAID' ELSE 'PAID' END,
       CASE WHEN e.what = 'PAID_PM' THEN d.start_at + interval '4 hours' ELSE d.start_at END, d.end_at,
       'RESOLVED', 'APPROVED', 'Đồng ý.', pg_temp.person('ADMIN'), pg_temp.person('ADMIN'),
       d.start_at - interval '16 hours', d.start_at - interval '44 hours'
FROM event e JOIN day_of d USING (code, n) WHERE e.what IN ('PAID_DAY', 'UNPAID_DAY', 'PAID_PM');

-- ---------------------------------------------------------------------------------------------------
-- 5. Violations, already decided by RPT-HSE01, so nobody is alerted. n = the person's n-th shift, at = minutes
--    after 08:00. A missing hard hat and a missing vest are two records, as the desktop app writes them.
--    For a stranger (no person) the code only says whose shift and work area to use.
-- ---------------------------------------------------------------------------------------------------
CREATE TEMP TABLE viol ON COMMIT DROP AS
SELECT row_number() OVER () AS k, v.* FROM (VALUES
    ('RPT-WRK01',  4,  95, 'NO_VEST',     'CONFIRMED', 'NONE'),
    ('RPT-WRK02',  2, 140, 'NO_HARD_HAT', 'CONFIRMED', 'NONE'),
    ('RPT-WRK02',  7, 310, 'NO_VEST',     'CONFIRMED', 'NONE'),
    ('RPT-WRK02', 12,  62, 'NO_HARD_HAT', 'CONFIRMED', 'NONE'),
    ('RPT-WRK02', 18, 385, 'NO_HARD_HAT', 'CONFIRMED', 'UPHELD'),      -- 4 violations: score 80, level 1
    ('RPT-WRK04',  9, 205, 'NO_HARD_HAT', 'CONFIRMED', 'NONE'),
    ('RPT-WRK04', 17,  48, 'NO_VEST',     'CONFIRMED', 'NONE'),
    ('RPT-WRK05',  6, 172, 'NO_HARD_HAT', 'CONFIRMED', 'OVERTURNED'),  -- the points came back: score 100
    ('RPT-WRK06', 13, 260, 'NO_VEST',     'CONFIRMED', 'NONE'),
    ('RPT-MGR02',  8, 118, 'NO_HARD_HAT', 'CONFIRMED', 'NONE'),
    ('RPT-WRK07',  2, 233, 'NO_HARD_HAT', 'CONFIRMED', 'NONE'),
    ('RPT-WRK07',  6,  75, 'NO_VEST',     'CONFIRMED', 'NONE'),
    ('RPT-WRK07',  6,  76, 'NO_HARD_HAT', 'CONFIRMED', 'NONE'),
    ('RPT-WRK07', 12, 341, 'NO_VEST',     'CONFIRMED', 'NONE'),
    ('RPT-WRK07', 16, 190, 'NO_HARD_HAT', 'CONFIRMED', 'NONE'),
    ('RPT-WRK07', 21, 402, 'NO_VEST',     'CONFIRMED', 'NONE'),        -- 6 violations: score 70, level 2
    ('RPT-WRK09', 11, 155, 'NO_VEST',     'CONFIRMED', 'NONE'),
    ('RPT-WRK11',  5, 288, 'NO_HARD_HAT', 'CONFIRMED', 'NONE'),
    ('RPT-WRK11', 15, 110, 'NO_VEST',     'CONFIRMED', 'NONE'),
    ('RPT-WRK12', 19, 322, 'NO_HARD_HAT', 'CONFIRMED', 'NONE'),
    ('RPT-OFC01',  7, 150, 'NO_HARD_HAT', 'REMINDER',  'NONE'),        -- office staff: a reminder, no points
    ('RPT-WRK03',  5, 215, 'NO_VEST',     'STRANGER',  'NONE'),
    ('RPT-WRK08', 16, 130, 'NO_HARD_HAT', 'STRANGER',  'NONE')
) AS v(code, n, at, type, result, appeal);

INSERT INTO violation (camera_id, violation_type, detected_at, confidence, snapshot_path, user_id, subject, review_status,
                       suggested_user_id, suggestion_similarity, reviewed_by, reviewed_at,
                       dispute_status, appeal_decided_by, appeal_decided_at, event_id, created_at)
SELECT CASE WHEN c.team_no = 2 THEN p.cam2 ELSE p.cam1 END, v.type, t.seen, pg_temp.pick('conf' || v.k, 6800, 9500) / 100.0,
       'demo-month/' || v.k || '.jpg',
       CASE WHEN v.result <> 'STRANGER' THEN d.user_id END,
       CASE WHEN v.result = 'STRANGER' THEN 'STRANGER' ELSE 'EMPLOYEE' END,
       CASE WHEN v.result = 'REMINDER' THEN 'REMINDER' ELSE 'CONFIRMED' END,
       CASE WHEN v.result <> 'STRANGER' THEN d.user_id END,
       CASE WHEN v.result <> 'STRANGER' THEN pg_temp.pick('sim' || v.k, 520, 880) / 1000.0 END,
       pg_temp.person('RPT-HSE01'), t.seen + make_interval(mins => pg_temp.pick('rev' || v.k, 8, 70)),
       v.appeal, CASE WHEN v.appeal <> 'NONE' THEN pg_temp.person('ADMIN') END,
       CASE WHEN v.appeal <> 'NONE' THEN LEAST(now(), t.seen + interval '1 day') END,
       gen_random_uuid(), t.seen
FROM viol v JOIN crew c USING (code) JOIN day_of d USING (code, n) CROSS JOIN place p
     CROSS JOIN LATERAL (SELECT d.start_at + make_interval(mins => v.at, secs => pg_temp.pick('sec' || v.k, 0, 59)) AS seen) t;

INSERT INTO ticket (category_id, subject, description, created_by, violation_id, status, outcome, decision_note,
                    assignee_id, resolver_id, resolved_at, created_at)
SELECT (SELECT id FROM ticket_category WHERE code = 'PPE_APPEAL'), 'Khiếu nại vi phạm #' || v.id,
       'Tôi có đội mũ bảo hộ tại thời điểm camera ghi nhận.', v.user_id, v.id, 'RESOLVED', v.dispute_status,
       CASE v.dispute_status WHEN 'OVERTURNED' THEN 'Ảnh bị che khuất, chấp nhận khiếu nại.' ELSE 'Ảnh thể hiện rõ, giữ nguyên vi phạm.' END,
       pg_temp.person('ADMIN'), pg_temp.person('ADMIN'), v.appeal_decided_at, LEAST(v.appeal_decided_at, v.reviewed_at + interval '2 hours')
FROM violation v WHERE v.snapshot_path LIKE 'demo-month/%' AND v.dispute_status <> 'NONE';

-- ---------------------------------------------------------------------------------------------------
-- 6. A locked month: the frozen scores of the RPT- site people, by the same rule as safety_scores()
-- ---------------------------------------------------------------------------------------------------
INSERT INTO monthly_score (user_id, month, violations, score, level)
SELECT s.id, cfg.month, s.hits, s.score,
       CASE WHEN s.score <= p.level3_at THEN 3 WHEN s.score <= p.level2_at THEN 2 WHEN s.score <= p.level1_at THEN 1 ELSE 0 END
FROM cfg CROSS JOIN safety_policy p CROSS JOIN LATERAL (
    SELECT u.id, count(v.id)::int AS hits, GREATEST(0, 100 - p.points_per_violation * count(v.id))::int AS score
    FROM app_user u LEFT JOIN violation v ON v.user_id = u.id AND v.review_status = 'CONFIRMED' AND v.dispute_status <> 'OVERTURNED'
    WHERE u.employee_code LIKE 'RPT-%' AND u.staff_group = 'SITE'
    GROUP BY u.id) s
WHERE EXISTS (SELECT 1 FROM month_lock l WHERE l.month = cfg.month);

DROP FUNCTION pg_temp.person(text);
DROP FUNCTION pg_temp.pick(text, int, int);

END $demo$;

-- What was loaded
SELECT (SELECT to_char(min(s.start_at AT TIME ZONE 'Asia/Ho_Chi_Minh'), 'MM/YYYY')
        FROM shift s JOIN app_user u ON u.id = s.user_id WHERE u.employee_code LIKE 'RPT-%') AS report_month,
       (SELECT count(*) FROM app_user WHERE employee_code LIKE 'RPT-%') AS people,
       (SELECT count(*) FROM shift s JOIN app_user u ON u.id = s.user_id WHERE u.employee_code LIKE 'RPT-%') AS shifts,
       (SELECT count(*) FROM check_in c JOIN app_user u ON u.id = c.user_id WHERE u.employee_code LIKE 'RPT-%') AS visits,
       (SELECT count(*) FROM violation WHERE snapshot_path LIKE 'demo-month/%') AS violations;
