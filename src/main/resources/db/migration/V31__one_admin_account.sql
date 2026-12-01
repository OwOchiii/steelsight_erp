-- One Admin account (employee code ADMIN) runs the system. No other account can be made an Admin
-- (UserService), so no Admin can delete, deactivate, demote or reset another.

-- Other Admin accounts are deactivated: nobody signs in with them, their history stays. Only when the
-- ADMIN account itself is active, so this can never lock everyone out.
UPDATE app_user u SET is_active = false
FROM role r
WHERE r.id = u.role_id AND r.role_name = 'ADMIN'
  AND u.employee_code <> 'ADMIN' AND u.is_active AND u.deleted_at IS NULL
  AND EXISTS (SELECT 1 FROM app_user a JOIN role ar ON ar.id = a.role_id
              WHERE a.employee_code = 'ADMIN' AND ar.role_name = 'ADMIN' AND a.is_active AND a.deleted_at IS NULL);

-- The Admin decides every ticket and can't decide their own request, so the one Admin opens none.
DELETE FROM role_permission rp
USING role r, permission p
WHERE rp.role_id = r.id AND rp.permission_id = p.id
  AND r.role_name = 'ADMIN' AND p.code = 'TICKET_CREATE';
