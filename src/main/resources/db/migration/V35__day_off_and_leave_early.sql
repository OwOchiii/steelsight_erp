-- WF 1.2.12 split in two (SRS (6) DRAFT, BR-68 and BR-77):
--
--   Day off request (code LEAVE): paid or unpaid days off, from one day to another. It covers every
--   regular shift of the person on those days, also a shift planned after the request. It has no shift
--   and no clock times.
--   Leave early request (code LEAVE_EARLY): for today's shift, sent before leaving. It has no clock
--   times either: approved, the time from the real check-out to the shift end is time off.
--
-- Older LEAVE tickets keep their shift and leave_from / leave_to and are still counted as before.

ALTER TABLE ticket
    ADD COLUMN day_from date,
    ADD COLUMN day_to   date,
    ADD CONSTRAINT ticket_day_range CHECK (day_from IS NULL OR (day_to IS NOT NULL AND day_to >= day_from));

CREATE INDEX idx_ticket_day_off ON ticket(created_by, day_from, day_to) WHERE day_from IS NOT NULL;

ALTER TABLE ticket_category DROP CONSTRAINT IF EXISTS ticket_category_code_check;
ALTER TABLE ticket_category ADD CONSTRAINT ticket_category_code_check
    CHECK (code IN ('PPE_APPEAL', 'ATTENDANCE_ERROR', 'MISSING_CHECK_OUT', 'LEAVE', 'LEAVE_EARLY', 'OTHER'));

UPDATE ticket_category SET category_name = 'Day off request' WHERE code = 'LEAVE';
INSERT INTO ticket_category (category_name, handler_role_id, code)
SELECT 'Leave early request', id, 'LEAVE_EARLY' FROM role WHERE role_name = 'ADMIN'
ON CONFLICT (category_name) DO UPDATE SET code = 'LEAVE_EARLY', active = true;

-- The face scanner checks a person out before the shift ends only for a shift returned here (BR-77).
-- That is a shift with a leave early request, or a day off request covering its day, that is OPEN,
-- IN_PROGRESS or APPROVED. Whether the time off is paid, unpaid or rejected stays the Admin's decision.
-- Same signature, grant and window (shifts from yesterday to tomorrow) as V33.
CREATE OR REPLACE FUNCTION time_off_shift_ids(p_user_id bigint DEFAULT NULL)
RETURNS SETOF bigint AS $$
    WITH zone AS (SELECT COALESCE((SELECT time_zone FROM safety_policy LIMIT 1), 'Asia/Ho_Chi_Minh') AS tz),
    live AS (
        SELECT t.*, c.code
        FROM ticket t JOIN ticket_category c ON c.id = t.category_id
        WHERE c.code IN ('LEAVE', 'LEAVE_EARLY')
          AND t.deleted_at IS NULL
          AND (t.status IN ('OPEN', 'IN_PROGRESS') OR (t.status = 'RESOLVED' AND t.outcome = 'APPROVED'))
          AND (p_user_id IS NULL OR t.created_by = p_user_id)
    )
    SELECT DISTINCT s.id
    FROM shift s CROSS JOIN zone
    WHERE s.status <> 'CANCELLED'
      AND s.end_at > now() - interval '1 day'
      AND s.start_at < now() + interval '1 day'
      AND (p_user_id IS NULL OR s.user_id = p_user_id)
      AND EXISTS (
          SELECT 1 FROM live t
          WHERE t.created_by = s.user_id
            AND (t.shift_id = s.id
                 OR (t.code = 'LEAVE' AND t.day_from IS NOT NULL AND s.kind <> 'OVERTIME'
                     AND (s.start_at AT TIME ZONE zone.tz)::date BETWEEN t.day_from AND t.day_to)));
$$ LANGUAGE sql STABLE SECURITY DEFINER SET search_path = public, pg_temp;
REVOKE EXECUTE ON FUNCTION time_off_shift_ids(bigint) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION time_off_shift_ids(bigint) TO steelsight_detection;
