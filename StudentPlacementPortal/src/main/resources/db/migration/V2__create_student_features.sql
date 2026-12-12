CREATE TABLE students (
    id BIGSERIAL PRIMARY KEY,
    account_id UUID NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    roll_number VARCHAR(40),
    phone VARCHAR(20),
    branch VARCHAR(80),
    cgpa NUMERIC(3,2),
    tenth_pct NUMERIC(5,2),
    twelfth_pct NUMERIC(5,2),
    backlogs INTEGER NOT NULL DEFAULT 0,
    grad_year INTEGER,
    github VARCHAR(500),
    linkedin VARCHAR(500),
    about TEXT,
    resume_file_name VARCHAR(255),
    resume_content_type VARCHAR(100),
    resume_data BYTEA,
    is_placed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_students_account FOREIGN KEY (account_id) REFERENCES app_users(id) ON DELETE CASCADE
);

CREATE TABLE skills (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(80),
    CONSTRAINT uq_skills_name UNIQUE (name)
);

CREATE TABLE student_skills (
    student_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    level VARCHAR(20) NOT NULL,
    PRIMARY KEY (student_id, skill_id),
    CONSTRAINT fk_student_skills_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_student_skills_skill FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE,
    CONSTRAINT ck_student_skills_level CHECK (level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'))
);

CREATE TABLE student_experiences (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    url VARCHAR(500),
    start_date DATE,
    end_date DATE,
    CONSTRAINT fk_experiences_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT ck_experiences_type CHECK (type IN ('PROJECT', 'INTERNSHIP', 'WORK', 'CERTIFICATION'))
);

CREATE TABLE jobs (
    id BIGSERIAL PRIMARY KEY,
    company_id UUID,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    job_type VARCHAR(20),
    ctc NUMERIC(10,2),
    location VARCHAR(120),
    deadline DATE,
    openings INTEGER,
    min_cgpa NUMERIC(3,2),
    max_backlogs INTEGER,
    grad_year INTEGER,
    allowed_branches TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    approval_status VARCHAR(20) NOT NULL DEFAULT 'APPROVED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE job_skills (
    job_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    mandatory BOOLEAN NOT NULL DEFAULT TRUE,
    min_level VARCHAR(20) NOT NULL DEFAULT 'BEGINNER',
    PRIMARY KEY (job_id, skill_id),
    CONSTRAINT fk_job_skills_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT fk_job_skills_skill FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

CREATE TABLE applications (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    cover_note TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'APPLIED',
    match_percent NUMERIC(5,2),
    remarks TEXT,
    applied_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_application_student_job UNIQUE (student_id, job_id),
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);

CREATE TABLE interviews (
    id BIGSERIAL PRIMARY KEY,
    application_id BIGINT NOT NULL UNIQUE,
    date_time TIMESTAMPTZ NOT NULL,
    mode VARCHAR(20) NOT NULL,
    link_or_venue VARCHAR(500),
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_interviews_application FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE
);

CREATE TABLE saved_jobs (
    student_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    saved_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (student_id, job_id),
    CONSTRAINT fk_saved_jobs_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_saved_jobs_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);
