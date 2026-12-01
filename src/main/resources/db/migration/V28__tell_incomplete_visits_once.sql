-- BR-35: the 23:00 job tells every flagged visit not told yet, including those the hourly job flagged
-- earlier in the day. Set when the Incomplete attendance notice is created, so it goes out only once.
ALTER TABLE check_in ADD COLUMN incomplete_notified_at timestamptz;

-- Visits flagged more than 3 days ago are past the time to explain; don't tell them now.
UPDATE check_in SET incomplete_notified_at = incomplete_at
WHERE incomplete AND incomplete_at < now() - interval '3 days';
