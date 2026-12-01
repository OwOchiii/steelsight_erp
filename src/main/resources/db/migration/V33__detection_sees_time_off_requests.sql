-- The face scanner refuses a check-out before the shift ends, except for a person who has asked for time
-- off on that shift (WF 1.2.12 step 1). Whether the time off is paid, unpaid or rejected stays the Admin's
-- decision; the scanner only needs to know a request exists. It gets that from this function, never from
-- the ticket table itself, so the detection role still reads no ticket text (ADR-110).
--
-- A request counts while it is OPEN or IN_PROGRESS, or once it is APPROVED. A rejected or cancelled one
-- doesn't. Only shifts from yesterday to tomorrow are returned, the same window as the scanner's shifts.
-- p_user_id NULL returns every person's, for the scanner's periodic refresh; a user id is the live check
-- the scanner makes before it refuses someone.
CREATE OR REPLACE FUNCTION time_off_shift_ids(p_user_id bigint DEFAULT NULL)
RETURNS SETOF bigint AS $$
    SELECT DISTINCT t.shift_id
    FROM ticket t
    JOIN ticket_category c ON c.id = t.category_id
    JOIN shift s ON s.id = t.shift_id
    WHERE c.code = 'LEAVE'
      AND t.deleted_at IS NULL
      AND (t.status IN ('OPEN', 'IN_PROGRESS') OR (t.status = 'RESOLVED' AND t.outcome = 'APPROVED'))
      AND s.user_id = t.created_by
      AND s.end_at > now() - interval '1 day'
      AND s.start_at < now() + interval '1 day'
      AND (p_user_id IS NULL OR t.created_by = p_user_id);
$$ LANGUAGE sql STABLE SECURITY DEFINER SET search_path = public, pg_temp;
REVOKE EXECUTE ON FUNCTION time_off_shift_ids(bigint) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION time_off_shift_ids(bigint) TO steelsight_detection;
