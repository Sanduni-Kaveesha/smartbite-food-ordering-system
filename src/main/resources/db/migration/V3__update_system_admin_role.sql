-- ===================================================================
-- SMARTBITE UNIFIED DATABASE — MIGRATION V3: UPDATE SYSTEM_ADMIN ROLE
-- ===================================================================

IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE name = 'SYSTEM_ADMIN')
BEGIN
    IF EXISTS (SELECT 1 FROM dbo.roles WHERE name = 'ROLE_SYSTEM_ADMIN')
    BEGIN
        UPDATE dbo.roles SET name = 'SYSTEM_ADMIN' WHERE name = 'ROLE_SYSTEM_ADMIN';
    END
    ELSE
    BEGIN
        INSERT INTO dbo.roles (name, description) VALUES ('SYSTEM_ADMIN', 'Full system administrative access');
    END
END
