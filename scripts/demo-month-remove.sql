-- Removes everything scripts/demo-month.sql loaded: the RPT- accounts with their shifts, visits, overtime,
-- tickets and scores, the violations whose snapshot_path starts with demo-month/, and the two RPT- teams.
-- Nothing else is changed. Earlier report exports stay in the export history. One transaction; can run again.

BEGIN;

DELETE FROM ticket WHERE created_by IN (SELECT id FROM app_user WHERE employee_code LIKE 'RPT-%');
DELETE FROM violation WHERE snapshot_path LIKE 'demo-month/%';
DELETE FROM pending_overtime WHERE user_id IN (SELECT id FROM app_user WHERE employee_code LIKE 'RPT-%');
DELETE FROM check_in WHERE user_id IN (SELECT id FROM app_user WHERE employee_code LIKE 'RPT-%');
DELETE FROM shift WHERE user_id IN (SELECT id FROM app_user WHERE employee_code LIKE 'RPT-%');
DELETE FROM monthly_score WHERE user_id IN (SELECT id FROM app_user WHERE employee_code LIKE 'RPT-%');
DELETE FROM notification WHERE user_id IN (SELECT id FROM app_user WHERE employee_code LIKE 'RPT-%');
UPDATE app_user SET team_id = NULL WHERE employee_code LIKE 'RPT-%';
DELETE FROM team WHERE manager_id IN (SELECT id FROM app_user WHERE employee_code LIKE 'RPT-%');
DELETE FROM app_user WHERE employee_code LIKE 'RPT-%';

SELECT (SELECT count(*) FROM app_user WHERE employee_code LIKE 'RPT-%') AS people_left,
       (SELECT count(*) FROM violation WHERE snapshot_path LIKE 'demo-month/%') AS violations_left;

COMMIT;
