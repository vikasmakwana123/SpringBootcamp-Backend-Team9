CREATE INDEX idx_app_users_role_approval_status ON app_users (role, approval_status);
CREATE INDEX idx_app_users_role_enabled ON app_users (role, enabled);
