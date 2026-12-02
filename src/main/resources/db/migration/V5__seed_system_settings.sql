-- Flyway Migration V5: Seed Payment, Notification, and Security System Settings

IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'PAYMENT_CURRENCY')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('PAYMENT_CURRENCY', 'LKR', 'Default currency for transactions');

IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'TAX_PERCENTAGE')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('TAX_PERCENTAGE', '15', 'Government tax percentage applied to orders');

IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'EMAIL_NOTIFICATIONS_ENABLED')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('EMAIL_NOTIFICATIONS_ENABLED', 'true', 'Send email receipts to customers');

IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'SMS_NOTIFICATIONS_ENABLED')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('SMS_NOTIFICATIONS_ENABLED', 'true', 'Send SMS order updates to customers');

IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'SESSION_TIMEOUT_MINUTES')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('SESSION_TIMEOUT_MINUTES', '30', 'Auto-logout time for inactive users');

IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'MAX_LOGIN_ATTEMPTS')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('MAX_LOGIN_ATTEMPTS', '5', 'Account lockout threshold for failed logins');
