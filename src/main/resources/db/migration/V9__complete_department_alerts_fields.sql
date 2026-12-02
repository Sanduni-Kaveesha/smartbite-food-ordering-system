-- V9: Complete department_alerts fields to support orderId, senderName, acknowledged, acknowledgedAt, acknowledgedBy
-- and ensure title is nullable so alerts created from modal/REST without explicit title never fail.

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('dbo.department_alerts') AND name = 'order_id')
    ALTER TABLE dbo.department_alerts ADD order_id BIGINT NULL;

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('dbo.department_alerts') AND name = 'sender_name')
    ALTER TABLE dbo.department_alerts ADD sender_name NVARCHAR(100) NULL DEFAULT 'Restaurant Operations Manager';

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('dbo.department_alerts') AND name = 'acknowledged')
    ALTER TABLE dbo.department_alerts ADD acknowledged BIT NOT NULL DEFAULT 0;

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('dbo.department_alerts') AND name = 'acknowledged_at')
    ALTER TABLE dbo.department_alerts ADD acknowledged_at DATETIME2 NULL;

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('dbo.department_alerts') AND name = 'acknowledged_by')
    ALTER TABLE dbo.department_alerts ADD acknowledged_by NVARCHAR(100) NULL;

-- Allow title to be optional/nullable so alerts created without title succeed
ALTER TABLE dbo.department_alerts ALTER COLUMN title NVARCHAR(100) NULL;

-- Dynamic SQL prevents "Invalid column name 'acknowledged'" parse error in same batch
EXEC('UPDATE dbo.department_alerts SET acknowledged = resolved WHERE acknowledged = 0 AND resolved = 1');
