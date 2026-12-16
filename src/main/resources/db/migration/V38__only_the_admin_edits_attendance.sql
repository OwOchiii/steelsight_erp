-- Decided by the team on 16/12/2026: only the Admin records or corrects a visit by hand (BR-39, UC-15).
-- An attendance error or a missing check-out reaches the Admin as a ticket. An HSE Officer keeps
-- CHECKIN_READ_ALL: the attendance list, read-only, shows who is on site when a violation is reviewed.
DELETE FROM role_permission rp
USING role r, permission p
WHERE rp.role_id = r.id AND rp.permission_id = p.id
  AND r.role_name = 'HSE_OFFICER' AND p.code = 'CHECKIN_EDIT';
