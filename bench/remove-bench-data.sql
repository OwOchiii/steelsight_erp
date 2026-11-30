-- Removes everything seed-bench-data.sql added: accounts BENCH-..., teams "BENCH Tổ n", zones BN-...,
-- cameras BN-CAM-... and every row that belongs to them, including what the load test itself made
-- (sign-in sessions are in memory; report exports, notices and job notices are rows).
--
--   psql "$BENCH_DB" -f bench/remove-bench-data.sql                  shows what would go, changes nothing
--   psql "$BENCH_DB" -v confirm=yes -f bench/remove-bench-data.sql   removes it
--
-- One transaction: if any row of a real account still points at bench data, it stops and removes nothing.

\set ON_ERROR_STOP on
\if :{?confirm}
\else
    \set confirm no
\endif

BEGIN;

CREATE TEMP TABLE bu ON COMMIT DROP AS SELECT id FROM app_user WHERE employee_code LIKE 'BENCH-%';
CREATE TEMP TABLE bz ON COMMIT DROP AS SELECT id FROM zone WHERE code LIKE 'BN-%';
CREATE TEMP TABLE bc ON COMMIT DROP AS SELECT id FROM camera WHERE camera_code LIKE 'BN-CAM-%' OR zone_id IN (SELECT id FROM bz);
CREATE TEMP TABLE bt ON COMMIT DROP AS SELECT id FROM team WHERE name LIKE 'BENCH Tổ %';
CREATE TEMP TABLE bs ON COMMIT DROP AS
    SELECT id FROM shift WHERE user_id IN (SELECT id FROM bu) OR zone_id IN (SELECT id FROM bz);
CREATE TEMP TABLE bci ON COMMIT DROP AS
    SELECT id FROM check_in
    WHERE user_id IN (SELECT id FROM bu) OR shift_id IN (SELECT id FROM bs)
       OR camera_id IN (SELECT id FROM bc) OR zone_id IN (SELECT id FROM bz);
CREATE TEMP TABLE bv ON COMMIT DROP AS
    SELECT id FROM violation
    WHERE camera_id IN (SELECT id FROM bc) OR zone_id IN (SELECT id FROM bz) OR user_id IN (SELECT id FROM bu);
CREATE TEMP TABLE btk ON COMMIT DROP AS
    SELECT id FROM ticket
    WHERE created_by IN (SELECT id FROM bu) OR violation_id IN (SELECT id FROM bv)
       OR shift_id IN (SELECT id FROM bs) OR check_in_id IN (SELECT id FROM bci) OR zone_id IN (SELECT id FROM bz);

SELECT 'accounts' AS what, count(*) AS rows FROM bu
UNION ALL SELECT 'teams', count(*) FROM bt
UNION ALL SELECT 'zones', count(*) FROM bz
UNION ALL SELECT 'cameras', count(*) FROM bc
UNION ALL SELECT 'shifts', count(*) FROM bs
UNION ALL SELECT 'visits', count(*) FROM bci
UNION ALL SELECT 'violations', count(*) FROM bv
UNION ALL SELECT 'tickets', count(*) FROM btk
UNION ALL SELECT 'notices', count(*) FROM notification WHERE user_id IN (SELECT id FROM bu)
UNION ALL SELECT 'report exports', count(*) FROM report_export WHERE user_id IN (SELECT id FROM bu);

-- Rows of real accounts that would block the removal; must all be 0
SELECT 'real tickets touched by a bench account' AS blocker, count(*) AS rows
FROM ticket WHERE id NOT IN (SELECT id FROM btk)
  AND (assignee_id IN (SELECT id FROM bu) OR resolver_id IN (SELECT id FROM bu))
UNION ALL SELECT 'real violations reviewed or suggested by bench', count(*)
FROM violation WHERE id NOT IN (SELECT id FROM bv)
  AND (reviewed_by IN (SELECT id FROM bu) OR taken_by IN (SELECT id FROM bu)
       OR suggested_user_id IN (SELECT id FROM bu) OR appeal_decided_by IN (SELECT id FROM bu))
UNION ALL SELECT 'real shifts created by bench', count(*)
FROM shift WHERE id NOT IN (SELECT id FROM bs)
  AND (created_by IN (SELECT id FROM bu) OR updated_by IN (SELECT id FROM bu))
UNION ALL SELECT 'real accounts in a bench team', count(*)
FROM app_user WHERE id NOT IN (SELECT id FROM bu) AND team_id IN (SELECT id FROM bt);

DELETE FROM check_in_correction WHERE check_in_id IN (SELECT id FROM bci) OR ticket_id IN (SELECT id FROM btk)
                                  OR corrected_by IN (SELECT id FROM bu);
DELETE FROM ticket_comment     WHERE ticket_id IN (SELECT id FROM btk) OR author_id IN (SELECT id FROM bu);
DELETE FROM ticket_participant WHERE ticket_id IN (SELECT id FROM btk) OR user_id IN (SELECT id FROM bu)
                                  OR asked_by IN (SELECT id FROM bu);
DELETE FROM ticket             WHERE id IN (SELECT id FROM btk);
DELETE FROM pending_overtime   WHERE user_id IN (SELECT id FROM bu) OR check_in_id IN (SELECT id FROM bci)
                                  OR shift_id IN (SELECT id FROM bs) OR overtime_shift_id IN (SELECT id FROM bs);
DELETE FROM check_in           WHERE id IN (SELECT id FROM bci);
DELETE FROM violation          WHERE id IN (SELECT id FROM bv);
DELETE FROM shift              WHERE id IN (SELECT id FROM bs);
DELETE FROM notification       WHERE user_id IN (SELECT id FROM bu);   -- deliveries go with them (ON DELETE CASCADE)
DELETE FROM report_export      WHERE user_id IN (SELECT id FROM bu);
DELETE FROM monthly_score      WHERE user_id IN (SELECT id FROM bu);
DELETE FROM face_embedding     WHERE user_id IN (SELECT id FROM bu);
DO $$
BEGIN
    IF to_regclass('schedule_notice') IS NOT NULL THEN
        DELETE FROM schedule_notice WHERE user_id IN (SELECT id FROM bu);
    END IF;
    IF to_regclass('zalo_link_code') IS NOT NULL THEN
        DELETE FROM zalo_link_code WHERE user_id IN (SELECT id FROM bu);
    END IF;
END $$;
DELETE FROM camera   WHERE id IN (SELECT id FROM bc);
UPDATE team SET manager_id = NULL WHERE id IN (SELECT id FROM bt);
DELETE FROM zone     WHERE id IN (SELECT id FROM bz);
DELETE FROM app_user WHERE id IN (SELECT id FROM bu);
DELETE FROM team     WHERE id IN (SELECT id FROM bt);

\if :confirm
    \echo 'Bench data removed.'
    COMMIT;
\else
    \echo 'Nothing was changed. Run again with -v confirm=yes to remove the rows counted above.'
    ROLLBACK;
\endif
