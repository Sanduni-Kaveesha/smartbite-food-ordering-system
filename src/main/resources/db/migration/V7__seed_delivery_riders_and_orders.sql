-- ============================================================
-- V7: Seed Delivery Riders, Sample Deliveries, and Notifications
-- Matches the Delivery & Dispatch Dashboard reference
-- ============================================================

-- 1. Alter notifications table to include rider_id, status, and type
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('dbo.notifications') AND name = 'rider_id')
BEGIN
    ALTER TABLE dbo.notifications ADD rider_id BIGINT NULL;
END;

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('dbo.notifications') AND name = 'status')
BEGIN
    ALTER TABLE dbo.notifications ADD status NVARCHAR(50) NULL;
END;

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('dbo.notifications') AND name = 'type')
BEGIN
    ALTER TABLE dbo.notifications ADD type NVARCHAR(50) NULL;
END;

ALTER TABLE dbo.notifications ALTER COLUMN user_email NVARCHAR(100) NULL;

-- 2. Seed Riders (Nimal - Available, Kamal - Unavailable)
IF NOT EXISTS (SELECT 1 FROM dbo.riders WHERE name = 'Nimal')
BEGIN
    INSERT INTO dbo.riders (name, phone, available)
    VALUES ('Nimal', '0779876543', 1);
END
ELSE
BEGIN
    UPDATE dbo.riders SET phone = '0779876543', available = 1 WHERE name = 'Nimal';
END;

IF NOT EXISTS (SELECT 1 FROM dbo.riders WHERE name = 'Kamal')
BEGIN
    INSERT INTO dbo.riders (name, phone, available)
    VALUES ('Kamal', '0771234567', 0);
END
ELSE
BEGIN
    UPDATE dbo.riders SET phone = '0771234567', available = 0 WHERE name = 'Kamal';
END;

-- 3. Seed canonical Orders 100 & 101 for Foreign Key Integrity
IF NOT EXISTS (SELECT 1 FROM dbo.orders WHERE order_id = 100)
BEGIN
    SET IDENTITY_INSERT dbo.orders ON;
    INSERT INTO dbo.orders (order_id, order_number, order_reference, order_type, customer_name, customer_phone, total_amount, payment_status, order_status, delivery_address, created_at, updated_at)
    VALUES (100, '100', 'REF-100', 'DELIVERY', 'Sunil Perera', '0779876543', 2500.00, 'PAID', 'DELIVERED', 'Colombo 07', SYSDATETIME(), SYSDATETIME());
    SET IDENTITY_INSERT dbo.orders OFF;
END;

IF NOT EXISTS (SELECT 1 FROM dbo.orders WHERE order_id = 101)
BEGIN
    SET IDENTITY_INSERT dbo.orders ON;
    INSERT INTO dbo.orders (order_id, order_number, order_reference, order_type, customer_name, customer_phone, total_amount, payment_status, order_status, delivery_address, created_at, updated_at)
    VALUES (101, '101', 'REF-101', 'DELIVERY', 'Kamal Bandara', '0771234567', 1850.00, 'PAID', 'OUT_FOR_DELIVERY', 'Colombo 05', SYSDATETIME(), SYSDATETIME());
    SET IDENTITY_INSERT dbo.orders OFF;
END;

-- 4. Seed Deliveries (Delivery 1 -> Order 100, Nimal, Delivered; Delivery 2 -> Order 101, Kamal, Picked Up)
DECLARE @NimalId BIGINT = (SELECT TOP 1 id FROM dbo.riders WHERE name = 'Nimal');
DECLARE @KamalId BIGINT = (SELECT TOP 1 id FROM dbo.riders WHERE name = 'Kamal');

IF NOT EXISTS (SELECT 1 FROM dbo.deliveries WHERE id = 1)
BEGIN
    SET IDENTITY_INSERT dbo.deliveries ON;
    INSERT INTO dbo.deliveries (id, order_id, rider_id, status, delivery_address, created_at, completed_at)
    VALUES (1, 100, @NimalId, 'Delivered', 'Colombo 07', SYSDATETIME(), SYSDATETIME());
    SET IDENTITY_INSERT dbo.deliveries OFF;
END
ELSE
BEGIN
    UPDATE dbo.deliveries
    SET order_id = 100, rider_id = @NimalId, status = 'Delivered', delivery_address = 'Colombo 07'
    WHERE id = 1;
END;

IF NOT EXISTS (SELECT 1 FROM dbo.deliveries WHERE id = 2)
BEGIN
    SET IDENTITY_INSERT dbo.deliveries ON;
    INSERT INTO dbo.deliveries (id, order_id, rider_id, status, delivery_address, created_at, completed_at)
    VALUES (2, 101, @KamalId, 'Picked Up', 'Colombo 05', SYSDATETIME(), NULL);
    SET IDENTITY_INSERT dbo.deliveries OFF;
END
ELSE
BEGIN
    UPDATE dbo.deliveries
    SET order_id = 101, rider_id = @KamalId, status = 'Picked Up', delivery_address = 'Colombo 05'
    WHERE id = 2;
END;

-- 5. Seed Initial Notifications using dynamic SQL so batch compilation doesn't fail on newly added columns
IF NOT EXISTS (SELECT 1 FROM dbo.notifications WHERE order_id = 100)
BEGIN
    EXEC sp_executesql N'INSERT INTO dbo.notifications (user_email, message, order_id, rider_id, status, type, read_status, created_at)
    VALUES (''customer@example.com'', ''Your order #100 has been safely delivered to Colombo 07. Thank you for ordering with SmartBite!'', 100, @RiderId, ''Delivered'', ''DELIVERY_UPDATE'', 0, SYSDATETIME())',
    N'@RiderId BIGINT', @RiderId = @NimalId;
END;

IF NOT EXISTS (SELECT 1 FROM dbo.notifications WHERE order_id = 101)
BEGIN
    EXEC sp_executesql N'INSERT INTO dbo.notifications (user_email, message, order_id, rider_id, status, type, read_status, created_at)
    VALUES (''customer@example.com'', ''Your order #101 was picked up by rider Kamal and is on the way to Colombo 05.'', 101, @RiderId, ''Picked Up'', ''DELIVERY_UPDATE'', 0, SYSDATETIME())',
    N'@RiderId BIGINT', @RiderId = @KamalId;
END;
