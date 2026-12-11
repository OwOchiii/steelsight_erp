-- SRS (6) DRAFT, 10/12/2026:
--   WF 1.2.10 / BR-36: a missing check-out that is not explained in time, or whose explanation is rejected,
--   always counts half the shift. The company option (0 hours and To review instead) and with it the
--   Company Settings page are gone.
--   WF 1.2.11: the team leader no longer writes a note on pending overtime; the Admin decides alone.
ALTER TABLE company_setting DROP COLUMN IF EXISTS half_day_unexplained;
ALTER TABLE pending_overtime DROP COLUMN IF EXISTS leader_note;
