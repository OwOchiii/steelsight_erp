-- SRS 1.2.10: 20 minutes after a shift ends with no check-out, the Admins are warned in the web ERP
-- (not on Zalo), so one of them can remind the worker before the visit is closed 4 hours after the end.
-- Set when the warning is made, so each visit is warned once.
ALTER TABLE check_in ADD COLUMN open_warned_at timestamptz;

-- OPEN_VISIT is for the web ERP only: its delivery is SKIPPED even for an Admin with a linked Zalo chat.
CREATE OR REPLACE FUNCTION notification_add_delivery() RETURNS trigger AS $$
BEGIN
    INSERT INTO notification_delivery (notification_id, status, next_attempt_at)
    SELECT NEW.id,
           CASE WHEN u.zalo_chat_id IS NOT NULL AND NEW.kind <> 'OPEN_VISIT' THEN 'PENDING' ELSE 'SKIPPED' END,
           CASE WHEN u.zalo_chat_id IS NOT NULL AND NEW.kind <> 'OPEN_VISIT' THEN now() END
    FROM app_user u WHERE u.id = NEW.user_id;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = public, pg_temp;
