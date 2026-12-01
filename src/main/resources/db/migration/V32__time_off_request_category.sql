-- The LEAVE ticket category is shown as "Time off request" (Vietnamese "Xin nghỉ phép"), so that approved
-- time off can't be mixed up with leaving early without approval (BR-32). Only the name changes; the code
-- LEAVE and every ticket stay as they are.
UPDATE ticket_category SET category_name = 'Time off request' WHERE code = 'LEAVE';
