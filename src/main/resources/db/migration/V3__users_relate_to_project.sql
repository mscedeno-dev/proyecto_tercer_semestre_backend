DROP INDEX IF EXISTS idx_users_id_skill;

ALTER TABLE users
    ADD COLUMN id_project INT;

UPDATE users u
SET id_project = s.id_project
FROM skills s
WHERE s.id = u.id_skill;

ALTER TABLE users
    DROP CONSTRAINT users_id_skill_fkey,
    DROP COLUMN id_skill,
    ALTER COLUMN id_project SET NOT NULL,
    ADD CONSTRAINT users_id_project_fkey FOREIGN KEY (id_project) REFERENCES projects(id);

CREATE INDEX idx_users_id_project ON users(id_project);
