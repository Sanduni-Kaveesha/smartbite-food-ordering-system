-- V8: Add priority, order_number, supervisor_name, supervisor_role columns to department_alerts
-- These fields are referenced by the Restaurant Manager dashboard template (pendingAlerts)

ALTER TABLE dbo.department_alerts
    ADD priority        NVARCHAR(30)  NOT NULL DEFAULT 'URGENT',
        order_number    NVARCHAR(50)  NULL,
        supervisor_name NVARCHAR(100) NULL,
        supervisor_role NVARCHAR(100) NULL;

-- Seed the restaurant status setting if not already present
IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'RESTAURANT_STATUS')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('RESTAURANT_STATUS', 'OPEN', 'Current restaurant open/closed status (OPEN, CLOSED, TEMPORARILY_CLOSED)');
