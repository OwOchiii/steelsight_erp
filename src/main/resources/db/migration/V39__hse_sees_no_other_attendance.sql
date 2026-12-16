-- Decided on 16/12/2026, after V38: an HSE Officer handles PPE violations only and doesn't see other
-- people's attendance. The person list of a violation review, with who was on site at that time (BR-49),
-- needs only VIOLATION_REVIEW. The Admin sees every visit; a team leader still sees their own team's.
DELETE FROM role_permission rp
USING role r, permission p
WHERE rp.role_id = r.id AND rp.permission_id = p.id
  AND r.role_name = 'HSE_OFFICER' AND p.code = 'CHECKIN_READ_ALL';
