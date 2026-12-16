-- Delete every PPE violation, with what exists only because of one: appeal tickets (and their comments,
-- participants and notices) and the violation notices people received. Accounts, shifts, attendance,
-- other tickets and settings are kept. Afterwards every live safety score is back to 100, because the
-- score is counted from violations.
--
-- Run it in the Supabase SQL editor (paste the whole file and click Run), or with psql:
--   psql "$DATABASE_URL" -v ON_ERROR_STOP=1 -f scripts/wipe-violations.sql
-- It runs in one transaction: if anything fails, nothing changes. It can run again; it then finds nothing.
--
-- NOT deleted:
--   - Photo files. SQL can't remove Supabase Storage files: empty the evidence-photos bucket in the
--     dashboard (Storage), and in ticket-photos the photos of appeals, if any were added.
--   - Frozen scores of LOCKED months (monthly_score). A locked month is final for pay, so its frozen
--     scores stay. To clear them too, remove the two dashes in front of the DELETE near the end.
--   - Violations the detection app still has in its local queue. Clear its failed and pending
--     violations in the app first, or it may send them again.

BEGIN;

-- What will go
SELECT (SELECT count(*) FROM violation)                                 AS violations,
       (SELECT count(*) FROM ticket WHERE violation_id IS NOT NULL)     AS appeal_tickets,
       (SELECT count(*) FROM monthly_score)                             AS frozen_scores_kept;

-- The appeal tickets, deleted or not: they point at violations, so they go first
CREATE TEMP TABLE appeal ON COMMIT DROP AS
SELECT id FROM ticket WHERE violation_id IS NOT NULL;

-- Notices about violations, and notices about the appeal tickets. Deliveries go with them (ON DELETE CASCADE).
DELETE FROM notification
WHERE kind IN ('VIOLATION_ALERT', 'VIOLATION_CONFIRMED', 'REMINDER', 'LEVEL_WORSE', 'REPEATED_VIOLATIONS', 'APPEAL_DECIDED',
               'OVERDUE_VIOLATIONS', 'LEGACY_ALERT', 'LEGACY_SCORE')
   OR link LIKE '/violations/%'
   OR link IN (SELECT '/tickets/' || id FROM appeal);

-- Comments and participants go with their ticket (ON DELETE CASCADE)
DELETE FROM ticket WHERE id IN (SELECT id FROM appeal);

DELETE FROM violation;

-- DELETE FROM monthly_score;

-- What is left (all should be 0)
SELECT (SELECT count(*) FROM violation)                                 AS violations_left,
       (SELECT count(*) FROM ticket WHERE violation_id IS NOT NULL)     AS appeal_tickets_left,
       (SELECT count(*) FROM notification WHERE link LIKE '/violations/%') AS violation_notices_left;

COMMIT;
