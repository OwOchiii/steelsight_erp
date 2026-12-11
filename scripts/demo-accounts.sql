-- Demo accounts for showing Steelsight: one team leader with his team, three site workers, an HSE officer
-- and an office worker. Nothing is deleted, and it can run again: an account, team or zone link that
-- already exists is left as it is. Needs migrations up to V31 (start the app once after deploying).
--
-- Run it in the Supabase SQL editor (paste the whole file and click Run), or with psql:
--   psql "$DATABASE_URL" -v ON_ERROR_STOP=1 -f scripts/demo-accounts.sql
-- It runs in one transaction: if anything fails, nothing changes.
--
-- Every account signs in with the password Demo@2026 and is NOT asked to change it, so the demo works the
-- same way every time. The list is in docs/demo-accounts.xlsx. These are shared, known passwords: delete
-- or deactivate the accounts (Team page) when the demo is over, and never give a real person one of them.
--
--   DEMO-MGR01  Team leader of "Demo Team"
--   DEMO-WRK01  Site worker, Demo Team
--   DEMO-WRK02  Site worker, Demo Team
--   DEMO-WRK03  Site worker, Demo Team
--   DEMO-HSE01  HSE officer (office side, no team)
--   DEMO-OFC01  Office worker (no team, no safety score)
--
-- No face photo is added: upload one, or take it with a webcam, in Team > Edit, so the scanner knows them.
-- The consent time is set at creation, as the New Account form does once its consent box is ticked.

BEGIN;

DO $$
BEGIN
    IF (SELECT max(version::int) FROM flyway_schema_history WHERE success AND version ~ '^[0-9]+$') < 31 THEN
        RAISE EXCEPTION 'The database is older than V31: deploy the app and start it once first';
    END IF;
END $$;

-- BCrypt hash of Demo@2026 (the web app's BCryptPasswordEncoder reads it)
INSERT INTO app_user (role_id, employee_code, full_name, phone_number, password_hash, is_active, staff_group,
                      face_consent_at, must_change_password)
SELECT r.id, v.code, v.name, v.phone, '$2a$10$FzqnHmr0PwzigFDY34fmIu7p0dpbKUvfiJ4cFSy5hQymd1u4ldDY6',
       true, v.grp, now(), false
FROM (VALUES
    ('DEMO-MGR01', 'Demo Team Leader',  '0911000001', 'MANAGER',     'SITE'),
    ('DEMO-WRK01', 'Demo Worker One',   '0911000011', 'WORKER',      'SITE'),
    ('DEMO-WRK02', 'Demo Worker Two',   '0911000012', 'WORKER',      'SITE'),
    ('DEMO-WRK03', 'Demo Worker Three', '0911000013', 'WORKER',      'SITE'),
    ('DEMO-HSE01', 'Demo HSE Officer',  '0911000021', 'HSE_OFFICER', 'OFFICE'),
    ('DEMO-OFC01', 'Demo Office Staff', '0911000031', 'WORKER',      'OFFICE')
) AS v(code, name, phone, role, grp)
JOIN role r ON r.role_name = v.role
ON CONFLICT (employee_code) DO NOTHING;

-- The team, led by DEMO-MGR01 (each team has one leader, and a leader leads one team)
INSERT INTO team (name, manager_id)
SELECT 'Demo Team', id FROM app_user WHERE employee_code = 'DEMO-MGR01' AND deleted_at IS NULL
ON CONFLICT DO NOTHING;

-- The leader and the three site workers belong to it; HSE and office staff belong to no team
UPDATE app_user SET team_id = (SELECT id FROM team WHERE name = 'Demo Team')
WHERE employee_code IN ('DEMO-MGR01', 'DEMO-WRK01', 'DEMO-WRK02', 'DEMO-WRK03')
  AND team_id IS NULL AND deleted_at IS NULL;

-- Give the team a work area if one has no team yet, so HSE's suggested person works for violations there.
-- With no free work area, link one later in Zones.
UPDATE zone SET team_id = (SELECT id FROM team WHERE name = 'Demo Team')
WHERE id = (SELECT id FROM zone WHERE kind = 'WORK_AREA' AND team_id IS NULL ORDER BY id LIMIT 1)
  AND NOT EXISTS (SELECT 1 FROM zone WHERE team_id = (SELECT id FROM team WHERE name = 'Demo Team'));

-- What the database now holds for the demo accounts
SELECT u.employee_code, u.full_name, r.role_name, u.staff_group, t.name AS team,
       (SELECT string_agg(z.name, ', ') FROM zone z WHERE z.team_id = t.id) AS work_area,
       u.is_active, u.must_change_password
FROM app_user u
JOIN role r ON r.id = u.role_id
LEFT JOIN team t ON t.id = u.team_id
WHERE u.employee_code LIKE 'DEMO-%' AND u.deleted_at IS NULL
ORDER BY u.employee_code;

COMMIT;
