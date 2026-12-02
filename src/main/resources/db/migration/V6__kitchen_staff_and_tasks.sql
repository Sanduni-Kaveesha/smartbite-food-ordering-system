-- ===================================================================
-- Migration V6: Kitchen Staff Management & Task Assignments
-- ===================================================================

-- 1. Create kitchen_tasks table
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'kitchen_tasks')
BEGIN
    CREATE TABLE dbo.kitchen_tasks (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        task_number NVARCHAR(50) NOT NULL,
        task_title NVARCHAR(150) NOT NULL,
        food_category NVARCHAR(50) NOT NULL,
        order_id BIGINT NULL,
        order_number NVARCHAR(50) NULL,
        staff_id BIGINT NOT NULL,
        priority NVARCHAR(20) NOT NULL DEFAULT 'NORMAL',
        status NVARCHAR(30) NOT NULL DEFAULT 'ASSIGNED',
        estimated_minutes INT NOT NULL DEFAULT 15,
        instructions NVARCHAR(MAX) NULL,
        assigned_by NVARCHAR(100) NULL,
        created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
        updated_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
        CONSTRAINT FK_kitchen_tasks_order FOREIGN KEY (order_id) REFERENCES dbo.orders(order_id) ON DELETE SET NULL,
        CONSTRAINT FK_kitchen_tasks_staff FOREIGN KEY (staff_id) REFERENCES dbo.staff(id) ON DELETE CASCADE
    );
END;

-- 2. Seed Five Kitchen Staff Members
IF NOT EXISTS (SELECT 1 FROM dbo.staff WHERE email = 'kasun.chef@smartbite.lk')
    INSERT INTO dbo.staff (full_name, role, email, phone, active)
    VALUES ('Kasun Silva', 'KITCHEN_STAFF', 'kasun.chef@smartbite.lk', '+94771112201', 1);

IF NOT EXISTS (SELECT 1 FROM dbo.staff WHERE email = 'dinuka.chef@smartbite.lk')
    INSERT INTO dbo.staff (full_name, role, email, phone, active)
    VALUES ('Dinuka Fernando', 'KITCHEN_STAFF', 'dinuka.chef@smartbite.lk', '+94771112202', 1);

IF NOT EXISTS (SELECT 1 FROM dbo.staff WHERE email = 'nuwan.chef@smartbite.lk')
    INSERT INTO dbo.staff (full_name, role, email, phone, active)
    VALUES ('Nuwan Pradeep', 'KITCHEN_STAFF', 'nuwan.chef@smartbite.lk', '+94771112203', 1);

IF NOT EXISTS (SELECT 1 FROM dbo.staff WHERE email = 'tharindu.chef@smartbite.lk')
    INSERT INTO dbo.staff (full_name, role, email, phone, active)
    VALUES ('Tharindu Jayawardena', 'KITCHEN_STAFF', 'tharindu.chef@smartbite.lk', '+94771112204', 1);

IF NOT EXISTS (SELECT 1 FROM dbo.staff WHERE email = 'malith.chef@smartbite.lk')
    INSERT INTO dbo.staff (full_name, role, email, phone, active)
    VALUES ('Malith Perera', 'KITCHEN_STAFF', 'malith.chef@smartbite.lk', '+94771112205', 1);

-- 3. Initial Sample Kitchen Preparation Tasks
DECLARE @chefKasun BIGINT = (SELECT TOP 1 id FROM dbo.staff WHERE email = 'kasun.chef@smartbite.lk');
DECLARE @chefDinuka BIGINT = (SELECT TOP 1 id FROM dbo.staff WHERE email = 'dinuka.chef@smartbite.lk');
DECLARE @chefNuwan BIGINT = (SELECT TOP 1 id FROM dbo.staff WHERE email = 'nuwan.chef@smartbite.lk');
DECLARE @firstOrder BIGINT = (SELECT TOP 1 order_id FROM dbo.orders WHERE order_status = 'PREPARING');
DECLARE @firstOrderNum NVARCHAR(50) = (SELECT TOP 1 order_number FROM dbo.orders WHERE order_id = @firstOrder);

IF @chefKasun IS NOT NULL AND NOT EXISTS (SELECT 1 FROM dbo.kitchen_tasks WHERE task_number = 'TASK-101')
BEGIN
    INSERT INTO dbo.kitchen_tasks (task_number, task_title, food_category, order_id, order_number, staff_id, priority, status, estimated_minutes, instructions, assigned_by)
    VALUES ('TASK-101', 'Grill Double Beef Patties & Toast Brioche', 'Burgers', @firstOrder, ISNULL(@firstOrderNum, 'ORD-CUST-1002'), @chefKasun, 'HIGH', 'IN_PREPARATION', 15, 'Cook medium-well, extra cheese melt on grill', 'Shali Kulathunga');
END;

IF @chefDinuka IS NOT NULL AND NOT EXISTS (SELECT 1 FROM dbo.kitchen_tasks WHERE task_number = 'TASK-102')
BEGIN
    INSERT INTO dbo.kitchen_tasks (task_number, task_title, food_category, order_id, order_number, staff_id, priority, status, estimated_minutes, instructions, assigned_by)
    VALUES ('TASK-102', 'Woodfired Pizza Crust Prep & Toppings', 'Pizza', NULL, NULL, @chefDinuka, 'NORMAL', 'ASSIGNED', 20, 'Preheat deck oven to 320C, prepare tomato reduction', 'Shali Kulathunga');
END;

IF @chefNuwan IS NOT NULL AND NOT EXISTS (SELECT 1 FROM dbo.kitchen_tasks WHERE task_number = 'TASK-103')
BEGIN
    INSERT INTO dbo.kitchen_tasks (task_number, task_title, food_category, order_id, order_number, staff_id, priority, status, estimated_minutes, instructions, assigned_by)
    VALUES ('TASK-103', 'Street Style Chicken Kottu Chop & Wok Sauté', 'Kottu', NULL, NULL, @chefNuwan, 'URGENT', 'ASSIGNED', 12, 'Double spicy chicken gravy, fresh leeks and carrots', 'Shali Kulathunga');
END;
