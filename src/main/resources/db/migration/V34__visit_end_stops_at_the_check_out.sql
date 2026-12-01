-- WF 1.2.11, BR-34: a visit that has a check-out runs on only into OVERTIME shifts that started before that
-- check-out. Before, an overtime shift planned later in the evening (regular shift ends 17:00, check-out
-- 18:30, overtime 19:00-22:00) moved the visit's end to 22:00, so the 23:00 job never made the
-- 17:00-18:30 pending overtime. A visit still open keeps running on into any overtime shift that starts
-- before it would be closed (its end + 4 hours), as in V30. Same signature, so close_stale_check_ins()
-- and PendingOvertimeService.createFromVisits() use it unchanged.
CREATE OR REPLACE FUNCTION visit_end(p_check_in_id bigint) RETURNS timestamptz AS $$
DECLARE
    v_user bigint;
    v_out  timestamptz;
    v_end  timestamptz;
    v_next timestamptz;
BEGIN
    SELECT c.user_id, c.check_out_at, s.end_at INTO v_user, v_out, v_end
    FROM check_in c JOIN shift s ON s.id = c.shift_id AND s.status <> 'CANCELLED'
    WHERE c.id = p_check_in_id;
    IF v_end IS NULL THEN
        RETURN NULL;
    END IF;
    LOOP
        SELECT max(o.end_at) INTO v_next
        FROM shift o
        WHERE o.user_id = v_user AND o.kind = 'OVERTIME' AND o.status <> 'CANCELLED'
          AND o.start_at < v_end + interval '4 hours' AND o.end_at > v_end
          AND (v_out IS NULL OR o.start_at < v_out);
        EXIT WHEN v_next IS NULL;
        v_end := v_next;
    END LOOP;
    RETURN v_end;
END;
$$ LANGUAGE plpgsql STABLE SET search_path = public, pg_temp;
