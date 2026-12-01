-- Back to SRS (5) for WF 1.2.10, and WF 1.2.11 overtime that continues a visit.

-- ---------------------------------------------------------------------------------------------------
-- WF 1.2.10: the worker is told at 23:00 (SRS 1.2.10 step 2, BR-35). The Admin warning of V29 goes.
-- ---------------------------------------------------------------------------------------------------
DELETE FROM notification WHERE kind = 'OPEN_VISIT';   -- deliveries go with them (ON DELETE CASCADE)
ALTER TABLE check_in DROP COLUMN open_warned_at;

-- As in V21: PENDING for someone with a linked Zalo chat, SKIPPED for everyone else (BR-16).
CREATE OR REPLACE FUNCTION notification_add_delivery() RETURNS trigger AS $$
BEGIN
    INSERT INTO notification_delivery (notification_id, status, next_attempt_at)
    SELECT NEW.id,
           CASE WHEN u.zalo_chat_id IS NOT NULL THEN 'PENDING' ELSE 'SKIPPED' END,
           CASE WHEN u.zalo_chat_id IS NOT NULL THEN now() END
    FROM app_user u WHERE u.id = NEW.user_id;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = public, pg_temp;

-- ---------------------------------------------------------------------------------------------------
-- WF 1.2.11: a visit stays attached to the shift it started in (BR-30). When the person has an OVERTIME
-- shift that starts before the visit would be closed (its end + 4 hours), for example 17:30-22:00 after
-- the regular shift that ends at 17:00, the visit runs on into it: it is not a forgotten check-out until
-- 20 minutes after the overtime ends (BR-35). Only overtime: a worker has one regular shift a day, and
-- leaving for lunch is a shift end, so a second regular shift never hides a forgotten check-out.
-- NULL for a visit with no shift, or whose shift was cancelled.
-- ---------------------------------------------------------------------------------------------------
CREATE FUNCTION visit_end(p_check_in_id bigint) RETURNS timestamptz AS $$
DECLARE
    v_user bigint;
    v_end  timestamptz;
    v_next timestamptz;
BEGIN
    SELECT c.user_id, s.end_at INTO v_user, v_end
    FROM check_in c JOIN shift s ON s.id = c.shift_id AND s.status <> 'CANCELLED'
    WHERE c.id = p_check_in_id;
    IF v_end IS NULL THEN
        RETURN NULL;
    END IF;
    LOOP
        SELECT max(o.end_at) INTO v_next
        FROM shift o
        WHERE o.user_id = v_user AND o.kind = 'OVERTIME' AND o.status <> 'CANCELLED'
          AND o.start_at < v_end + interval '4 hours' AND o.end_at > v_end;
        EXIT WHEN v_next IS NULL;
        v_end := v_next;
    END LOOP;
    RETURN v_end;
END;
$$ LANGUAGE plpgsql STABLE SET search_path = public, pg_temp;

-- BR-35 with visit_end: flagged Incomplete 20 minutes after it, closed 4 hours after it. A visit with no
-- shift closes once its day has passed. Same signature as V22.
CREATE OR REPLACE FUNCTION close_stale_check_ins(p_time_zone text DEFAULT 'Asia/Ho_Chi_Minh') RETURNS integer AS $$
DECLARE
    v_closed integer;
BEGIN
    UPDATE check_in c SET incomplete = true, incomplete_at = now()
    WHERE c.check_out_at IS NULL AND NOT c.incomplete AND c.shift_id IS NOT NULL
      AND visit_end(c.id) + interval '20 minutes' <= now();

    WITH closed AS (
        UPDATE check_in c
        SET check_out_at = d.close_at, auto_closed = true,
            incomplete = true, incomplete_at = COALESCE(c.incomplete_at, now())
        FROM (
            SELECT o.id,
                   CASE WHEN e.end_at IS NOT NULL THEN GREATEST(e.end_at, o.check_in_at) + interval '4 hours'
                        ELSE (((o.check_in_at AT TIME ZONE p_time_zone)::date + 1)::timestamp) AT TIME ZONE p_time_zone
                   END AS close_at
            FROM check_in o CROSS JOIN LATERAL (SELECT visit_end(o.id) AS end_at) e
            WHERE o.check_out_at IS NULL
        ) d
        WHERE c.id = d.id AND d.close_at <= now()
        RETURNING c.id
    )
    SELECT count(*)::integer INTO v_closed FROM closed;
    RETURN v_closed;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = public, pg_temp;
REVOKE EXECUTE ON FUNCTION close_stale_check_ins(text) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION close_stale_check_ins(text) TO steelsight_detection;
