ALTER TABLE projects
    ALTER COLUMN title SET NOT NULL;

ALTER TABLE users
    ALTER COLUMN fullname SET NOT NULL,
    ALTER COLUMN email SET NOT NULL,
    ADD CONSTRAINT users_email_unique UNIQUE (email);

CREATE INDEX idx_skills_id_project ON skills(id_project);
CREATE INDEX idx_users_id_skill ON users(id_skill);
