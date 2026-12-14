-- BR-35: Incomplete attendance means a shift ended and nobody checked out. A visit with no shift (or whose
-- shift was cancelled) has no shift end to miss, so the system still closes it, but no longer flags it. Before,
-- it was flagged at the midnight close, the person was told at 23:00 the day after, and was asked for an
-- explanation that could not be approved, because there is no shift end to set the check-out to.

-- The gate check-in closes a visit left open from an earlier day (SRS 3.2.35). As in V22, except for the flag.
CREATE OR REPLACE FUNCTION check_in_attach_shift() RETURNS trigger AS $$
DECLARE
    v_zone text;
BEGIN
    SELECT time_zone INTO v_zone FROM safety_policy;
    UPDATE check_in o
    SET check_out_at = GREATEST(NEW.check_in_at, o.check_in_at + interval '1 minute'), auto_closed = true,
        incomplete = o.incomplete OR visit_end(o.id) IS NOT NULL,
        incomplete_at = CASE WHEN visit_end(o.id) IS NOT NULL THEN COALESCE(o.incomplete_at, now()) ELSE o.incomplete_at END
    WHERE o.user_id = NEW.user_id AND o.check_out_at IS NULL
      AND (o.check_in_at AT TIME ZONE v_zone)::date < (NEW.check_in_at AT TIME ZONE v_zone)::date;
    IF NEW.shift_id IS NULL THEN
        SELECT s.id INTO NEW.shift_id
        FROM shift s
        WHERE s.user_id = NEW.user_id AND s.status <> 'CANCELLED'
          AND NEW.check_in_at >= s.start_at - interval '60 minutes' AND NEW.check_in_at < s.end_at
        ORDER BY s.start_at
        LIMIT 1;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = public, pg_temp;

-- As in V30, except that a visit with no shift is closed without the flag. Same signature.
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
            incomplete = c.incomplete OR d.has_shift,
            incomplete_at = CASE WHEN d.has_shift THEN COALESCE(c.incomplete_at, now()) ELSE c.incomplete_at END
        FROM (
            SELECT o.id, e.end_at IS NOT NULL AS has_shift,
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

-- Visits already flagged by mistake. Locked months stay as they were reported (BR-70).
UPDATE check_in c SET incomplete = false, incomplete_at = NULL
WHERE c.incomplete AND visit_end(c.id) IS NULL
  AND NOT EXISTS (SELECT 1 FROM month_lock m
                  WHERE m.month = date_trunc('month', c.check_in_at AT TIME ZONE (SELECT time_zone FROM safety_policy))::date);
