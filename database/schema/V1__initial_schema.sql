-- ===================================================================
-- SMARTBITE UNIFIED DATABASE — INITIAL SCHEMA (V1)
-- Target RDBMS: Microsoft SQL Server 2019+ / 2022
-- ===================================================================

-- 1. Security & RBAC Tables
IF OBJECT_ID('dbo.roles', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.roles (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        name NVARCHAR(50) NOT NULL UNIQUE,
        description NVARCHAR(255) NULL
    );
END;

IF OBJECT_ID('dbo.permissions', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.permissions (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        name NVARCHAR(100) NOT NULL UNIQUE,
        description NVARCHAR(255) NULL
    );
END;

IF OBJECT_ID('dbo.role_permissions', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.role_permissions (
        role_id BIGINT NOT NULL,
        permission_id BIGINT NOT NULL,
        PRIMARY KEY (role_id, permission_id),
        CONSTRAINT FK_RolePerm_Role FOREIGN KEY (role_id) REFERENCES dbo.roles(id) ON DELETE CASCADE,
        CONSTRAINT FK_RolePerm_Permission FOREIGN KEY (permission_id) REFERENCES dbo.permissions(id) ON DELETE CASCADE
    );
END;

IF OBJECT_ID('dbo.users', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.users (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        username NVARCHAR(50) NOT NULL UNIQUE,
        email NVARCHAR(100) NOT NULL UNIQUE,
        password NVARCHAR(255) NOT NULL,
        is_active BIT NOT NULL DEFAULT 1,
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;

IF OBJECT_ID('dbo.user_roles', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.user_roles (
        user_id BIGINT NOT NULL,
        role_id BIGINT NOT NULL,
        PRIMARY KEY (user_id, role_id),
        CONSTRAINT FK_UserRole_User FOREIGN KEY (user_id) REFERENCES dbo.users(id) ON DELETE CASCADE,
        CONSTRAINT FK_UserRole_Role FOREIGN KEY (role_id) REFERENCES dbo.roles(id) ON DELETE CASCADE
    );
END;

-- 2. Customer Profile
IF OBJECT_ID('dbo.customers', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.customers (
        customer_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        user_id BIGINT NULL,
        name NVARCHAR(100) NOT NULL,
        email NVARCHAR(100) NOT NULL UNIQUE,
        password NVARCHAR(255) NOT NULL,
        phone_number NVARCHAR(20) NULL,
        address NVARCHAR(255) NULL,
        latitude FLOAT NULL,
        longitude FLOAT NULL,
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT FK_Customer_User FOREIGN KEY (user_id) REFERENCES dbo.users(id) ON DELETE SET NULL
    );
END;

-- 3. Staff & Operations
IF OBJECT_ID('dbo.staff', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.staff (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        user_id BIGINT NULL,
        full_name NVARCHAR(100) NOT NULL,
        role NVARCHAR(50) NOT NULL,
        email NVARCHAR(100) NULL,
        phone NVARCHAR(20) NULL,
        active BIT NOT NULL DEFAULT 1,
        CONSTRAINT FK_Staff_User FOREIGN KEY (user_id) REFERENCES dbo.users(id) ON DELETE SET NULL
    );
END;

IF OBJECT_ID('dbo.staff_shifts', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.staff_shifts (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        staff_id BIGINT NOT NULL,
        date DATE NOT NULL,
        start_time NVARCHAR(10) NOT NULL,
        end_time NVARCHAR(10) NOT NULL,
        assigned_station NVARCHAR(100) NULL,
        status NVARCHAR(30) NOT NULL DEFAULT 'ON_DUTY',
        notes NVARCHAR(255) NULL,
        CONSTRAINT FK_Shift_Staff FOREIGN KEY (staff_id) REFERENCES dbo.staff(id) ON DELETE CASCADE
    );
END;

-- 4. Riders & Delivery Fleet
IF OBJECT_ID('dbo.riders', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.riders (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        staff_id BIGINT NULL,
        name NVARCHAR(100) NOT NULL,
        phone NVARCHAR(20) NOT NULL,
        available BIT NOT NULL DEFAULT 1,
        CONSTRAINT FK_Rider_Staff FOREIGN KEY (staff_id) REFERENCES dbo.staff(id) ON DELETE SET NULL
    );
END;

-- 5. Menu & Customization
IF OBJECT_ID('dbo.menu_categories', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.menu_categories (
        category_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        name NVARCHAR(100) NOT NULL UNIQUE,
        description NVARCHAR(255) NULL,
        display_order INT NOT NULL DEFAULT 0,
        active BIT NOT NULL DEFAULT 1
    );
END;

IF OBJECT_ID('dbo.menu_items', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.menu_items (
        menu_item_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        category_id BIGINT NOT NULL,
        name NVARCHAR(100) NOT NULL,
        description NVARCHAR(500) NULL,
        price DECIMAL(10,2) NOT NULL,
        available BIT NOT NULL DEFAULT 1,
        is_vegetarian BIT NOT NULL DEFAULT 0,
        is_spicy BIT NOT NULL DEFAULT 0,
        preparation_time_minutes INT NOT NULL DEFAULT 15,
        image_url NVARCHAR(255) NULL,
        CONSTRAINT FK_MenuItem_Category FOREIGN KEY (category_id) REFERENCES dbo.menu_categories(category_id) ON DELETE CASCADE
    );
END;

IF OBJECT_ID('dbo.customization_options', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.customization_options (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        menu_item_id BIGINT NOT NULL,
        name NVARCHAR(100) NOT NULL,
        customization_group NVARCHAR(50) NOT NULL,
        selection_mode NVARCHAR(20) NOT NULL,
        additional_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
        active BIT NOT NULL DEFAULT 1,
        CONSTRAINT FK_Customization_MenuItem FOREIGN KEY (menu_item_id) REFERENCES dbo.menu_items(menu_item_id) ON DELETE CASCADE
    );
END;

-- 6. Inventory Items & Stock Control
IF OBJECT_ID('dbo.inventory_items', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.inventory_items (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        item_name NVARCHAR(100) NOT NULL,
        category NVARCHAR(50) NULL,
        quantity INT NOT NULL DEFAULT 0,
        unit NVARCHAR(20) NOT NULL,
        price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
        reorder_level INT NOT NULL DEFAULT 10,
        supplier NVARCHAR(100) NULL,
        last_updated DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;

-- 7. Orders & Order Items
IF OBJECT_ID('dbo.orders', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.orders (
        order_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        order_number NVARCHAR(50) NOT NULL UNIQUE,
        order_reference NVARCHAR(50) NOT NULL UNIQUE,
        order_type NVARCHAR(30) NOT NULL DEFAULT 'DELIVERY',
        table_number NVARCHAR(20) NULL,
        customer_id BIGINT NULL,
        customer_name NVARCHAR(100) NULL,
        customer_phone NVARCHAR(30) NULL,
        total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
        payment_status NVARCHAR(30) NOT NULL DEFAULT 'PENDING',
        order_status NVARCHAR(30) NOT NULL DEFAULT 'NEW',
        delivery_address NVARCHAR(255) NULL,
        delivery_latitude FLOAT NULL,
        delivery_longitude FLOAT NULL,
        special_instructions NVARCHAR(MAX) NULL,
        assigned_staff_id BIGINT NULL,
        estimated_completion_time DATETIME2 NULL,
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT FK_Order_Customer FOREIGN KEY (customer_id) REFERENCES dbo.customers(customer_id) ON DELETE SET NULL,
        CONSTRAINT FK_Order_Staff FOREIGN KEY (assigned_staff_id) REFERENCES dbo.staff(id) ON DELETE SET NULL
    );
END;

IF OBJECT_ID('dbo.order_items', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.order_items (
        order_item_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        order_id BIGINT NOT NULL,
        menu_item_id BIGINT NULL,
        menu_item_name NVARCHAR(100) NOT NULL,
        quantity INT NOT NULL,
        unit_price DECIMAL(10,2) NOT NULL,
        subtotal DECIMAL(10,2) NOT NULL,
        notes NVARCHAR(255) NULL,
        CONSTRAINT FK_OrderItem_Order FOREIGN KEY (order_id) REFERENCES dbo.orders(order_id) ON DELETE CASCADE,
        CONSTRAINT FK_OrderItem_MenuItem FOREIGN KEY (menu_item_id) REFERENCES dbo.menu_items(menu_item_id) ON DELETE SET NULL
    );
END;

IF OBJECT_ID('dbo.order_status_history', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.order_status_history (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        order_id BIGINT NOT NULL,
        status NVARCHAR(50) NOT NULL,
        changed_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        changed_by NVARCHAR(100) NULL,
        CONSTRAINT FK_StatusHistory_Order FOREIGN KEY (order_id) REFERENCES dbo.orders(order_id) ON DELETE CASCADE
    );
END;

IF OBJECT_ID('dbo.order_staff_assignments', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.order_staff_assignments (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        order_id BIGINT NOT NULL,
        staff_id BIGINT NOT NULL,
        assigned_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        role_at_assignment NVARCHAR(50) NULL,
        CONSTRAINT FK_StaffAssign_Order FOREIGN KEY (order_id) REFERENCES dbo.orders(order_id) ON DELETE CASCADE,
        CONSTRAINT FK_StaffAssign_Staff FOREIGN KEY (staff_id) REFERENCES dbo.staff(id) ON DELETE CASCADE
    );
END;

-- 8. Payment Methods & Payments
IF OBJECT_ID('dbo.payment_methods', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.payment_methods (
        payment_method_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        code NVARCHAR(50) NOT NULL UNIQUE,
        name NVARCHAR(100) NOT NULL,
        description NVARCHAR(255) NULL,
        active BIT NOT NULL DEFAULT 1,
        display_order INT NOT NULL DEFAULT 1
    );
END;

IF OBJECT_ID('dbo.payments', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.payments (
        payment_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        order_id BIGINT NOT NULL UNIQUE,
        payment_method_id BIGINT NOT NULL,
        amount DECIMAL(12,2) NOT NULL,
        status NVARCHAR(30) NOT NULL DEFAULT 'PENDING',
        transaction_reference NVARCHAR(100) NULL,
        paid_at DATETIME2 NULL,
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT FK_Payment_Order FOREIGN KEY (order_id) REFERENCES dbo.orders(order_id) ON DELETE CASCADE,
        CONSTRAINT FK_Payment_Method FOREIGN KEY (payment_method_id) REFERENCES dbo.payment_methods(payment_method_id)
    );
END;

-- 9. Deliveries & Notifications
IF OBJECT_ID('dbo.deliveries', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.deliveries (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        order_id BIGINT NOT NULL,
        rider_id BIGINT NULL,
        status NVARCHAR(50) NOT NULL DEFAULT 'PENDING',
        delivery_address NVARCHAR(255) NULL,
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        completed_at DATETIME2 NULL,
        CONSTRAINT FK_Delivery_Order FOREIGN KEY (order_id) REFERENCES dbo.orders(order_id) ON DELETE CASCADE,
        CONSTRAINT FK_Delivery_Rider FOREIGN KEY (rider_id) REFERENCES dbo.riders(id) ON DELETE SET NULL
    );
END;

IF OBJECT_ID('dbo.notifications', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.notifications (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        user_email NVARCHAR(100) NOT NULL,
        message NVARCHAR(MAX) NOT NULL,
        order_id BIGINT NULL,
        read_status BIT NOT NULL DEFAULT 0,
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;

-- 10. Operations, Alerts & Hours
IF OBJECT_ID('dbo.department_alerts', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.department_alerts (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        title NVARCHAR(100) NOT NULL,
        message NVARCHAR(MAX) NOT NULL,
        department NVARCHAR(50) NOT NULL,
        severity NVARCHAR(20) NOT NULL DEFAULT 'WARNING',
        resolved BIT NOT NULL DEFAULT 0,
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;

IF OBJECT_ID('dbo.staff_notifications', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.staff_notifications (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        title NVARCHAR(100) NOT NULL,
        message NVARCHAR(MAX) NOT NULL,
        target_role NVARCHAR(50) NOT NULL DEFAULT 'ALL',
        created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        read_by_count INT NOT NULL DEFAULT 0
    );
END;

IF OBJECT_ID('dbo.operating_hours', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.operating_hours (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        day_of_week INT NOT NULL UNIQUE, -- 1=Monday, 7=Sunday
        open_time NVARCHAR(10) NULL,
        close_time NVARCHAR(10) NULL,
        closed BIT NOT NULL DEFAULT 0
    );
END;

IF OBJECT_ID('dbo.special_operating_hours', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.special_operating_hours (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        special_date DATE NOT NULL UNIQUE,
        open_time NVARCHAR(10) NULL,
        close_time NVARCHAR(10) NULL,
        closed BIT NOT NULL DEFAULT 0,
        reason NVARCHAR(255) NULL
    );
END;

-- 11. System Admin Settings & Error Logs
IF OBJECT_ID('dbo.system_settings', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.system_settings (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        setting_key NVARCHAR(100) NOT NULL UNIQUE,
        setting_value NVARCHAR(MAX) NOT NULL,
        description NVARCHAR(255) NULL,
        updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;

IF OBJECT_ID('dbo.system_error_logs', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.system_error_logs (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        error_source NVARCHAR(100) NOT NULL,
        error_message NVARCHAR(MAX) NOT NULL,
        stack_trace NVARCHAR(MAX) NULL,
        timestamp DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;

-- Indexes for high-performance querying
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_Orders_Customer' AND object_id = OBJECT_ID('dbo.orders'))
    CREATE INDEX IX_Orders_Customer ON dbo.orders(customer_id);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_Orders_Status' AND object_id = OBJECT_ID('dbo.orders'))
    CREATE INDEX IX_Orders_Status ON dbo.orders(order_status);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_Orders_CreatedAt' AND object_id = OBJECT_ID('dbo.orders'))
    CREATE INDEX IX_Orders_CreatedAt ON dbo.orders(created_at);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_OrderItems_Order' AND object_id = OBJECT_ID('dbo.order_items'))
    CREATE INDEX IX_OrderItems_Order ON dbo.order_items(order_id);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_MenuItems_Category' AND object_id = OBJECT_ID('dbo.menu_items'))
    CREATE INDEX IX_MenuItems_Category ON dbo.menu_items(category_id);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_StaffShifts_StaffDate' AND object_id = OBJECT_ID('dbo.staff_shifts'))
    CREATE INDEX IX_StaffShifts_StaffDate ON dbo.staff_shifts(staff_id, date);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_Deliveries_Status' AND object_id = OBJECT_ID('dbo.deliveries'))
    CREATE INDEX IX_Deliveries_Status ON dbo.deliveries(status);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_Deliveries_Rider' AND object_id = OBJECT_ID('dbo.deliveries'))
    CREATE INDEX IX_Deliveries_Rider ON dbo.deliveries(rider_id);
