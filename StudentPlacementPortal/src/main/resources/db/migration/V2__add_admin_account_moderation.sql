ALTER TABLE app_users
    ADD COLUMN enabled BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN approval_status VARCHAR(20),
    ADD COLUMN approval_reason VARCHAR(255);

UPDATE app_users
SET approval_status = 'PENDING'
WHERE role = 'COMPANY';

ALTER TABLE app_users
    ADD CONSTRAINT ck_app_users_approval_status
        CHECK (approval_status IS NULL OR approval_status IN ('PENDING', 'APPROVED', 'REJECTED')),
    ADD CONSTRAINT ck_app_users_company_approval
        CHECK ((role = 'COMPANY' AND approval_status IS NOT NULL)
            OR (role <> 'COMPANY' AND approval_status IS NULL));
