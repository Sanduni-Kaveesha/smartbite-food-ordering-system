-- ===================================================================
-- SMARTBITE UNIFIED DATABASE — SEED DATA (V2)
-- ===================================================================

-- 1. Roles
IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE name = 'ROLE_SYSTEM_ADMIN')
    INSERT INTO dbo.roles (name, description) VALUES ('ROLE_SYSTEM_ADMIN', 'Full system administrative access');

IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE name = 'ROLE_RESTAURANT_MANAGER')
    INSERT INTO dbo.roles (name, description) VALUES ('ROLE_RESTAURANT_MANAGER', 'Restaurant operations, shift, and menu management');

IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE name = 'ROLE_KITCHEN_SUPERVISOR')
    INSERT INTO dbo.roles (name, description) VALUES ('ROLE_KITCHEN_SUPERVISOR', 'Kitchen queue and preparation order management');

IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE name = 'ROLE_INVENTORY_MANAGER')
    INSERT INTO dbo.roles (name, description) VALUES ('ROLE_INVENTORY_MANAGER', 'Stock and inventory control');

IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE name = 'ROLE_DELIVERY_COORDINATOR')
    INSERT INTO dbo.roles (name, description) VALUES ('ROLE_DELIVERY_COORDINATOR', 'Order dispatch and rider coordination');

IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE name = 'ROLE_RIDER')
    INSERT INTO dbo.roles (name, description) VALUES ('ROLE_RIDER', 'Delivery rider fleet member');

IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE name = 'ROLE_CUSTOMER')
    INSERT INTO dbo.roles (name, description) VALUES ('ROLE_CUSTOMER', 'Registered online ordering customer');

IF NOT EXISTS (SELECT 1 FROM dbo.roles WHERE name = 'ROLE_STAFF')
    INSERT INTO dbo.roles (name, description) VALUES ('ROLE_STAFF', 'General restaurant floor and kitchen staff');

-- 2. Permissions
INSERT INTO dbo.permissions (name, description)
SELECT p.name, p.description FROM (VALUES
    ('USER_MANAGEMENT', 'View and manage system users'),
    ('ROLE_MANAGEMENT', 'View and manage roles and permissions'),
    ('MENU_MANAGEMENT', 'Create and modify menu items and customizations'),
    ('ORDER_MANAGEMENT', 'View and update order status'),
    ('KITCHEN_OPERATIONS', 'View and manage kitchen preparation tickets'),
    ('INVENTORY_MANAGEMENT', 'Manage ingredient stock and restock operations'),
    ('DISPATCH_OPERATIONS', 'Assign riders and coordinate deliveries'),
    ('REPORTS_VIEW', 'Access sales and performance analytics'),
    ('SETTINGS_MANAGEMENT', 'Configure system settings')
) AS p(name, description)
WHERE NOT EXISTS (SELECT 1 FROM dbo.permissions WHERE name = p.name);

-- 3. Menu Categories
IF NOT EXISTS (SELECT 1 FROM dbo.menu_categories WHERE name = 'Burgers')
    INSERT INTO dbo.menu_categories (name, description, display_order, active)
    VALUES ('Burgers', 'Gourmet burgers and sandwiches', 1, 1);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_categories WHERE name = 'Pizza')
    INSERT INTO dbo.menu_categories (name, description, display_order, active)
    VALUES ('Pizza', 'Freshly baked artisan pizzas', 2, 1);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_categories WHERE name = 'Kottu')
    INSERT INTO dbo.menu_categories (name, description, display_order, active)
    VALUES ('Kottu', 'Sri Lankan street-style kottu roti', 3, 1);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_categories WHERE name = 'Rice Dishes')
    INSERT INTO dbo.menu_categories (name, description, display_order, active)
    VALUES ('Rice Dishes', 'Fried rice, biryani, and rice bowls', 4, 1);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_categories WHERE name = 'Beverages')
    INSERT INTO dbo.menu_categories (name, description, display_order, active)
    VALUES ('Beverages', 'Refreshing drinks, fresh juices, and coffees', 5, 1);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_categories WHERE name = 'Desserts')
    INSERT INTO dbo.menu_categories (name, description, display_order, active)
    VALUES ('Desserts', 'Sweet treats and cakes', 6, 1);

-- 4. Menu Items
DECLARE @catBurgers BIGINT = (SELECT category_id FROM dbo.menu_categories WHERE name = 'Burgers');
DECLARE @catPizza BIGINT = (SELECT category_id FROM dbo.menu_categories WHERE name = 'Pizza');
DECLARE @catKottu BIGINT = (SELECT category_id FROM dbo.menu_categories WHERE name = 'Kottu');
DECLARE @catRice BIGINT = (SELECT category_id FROM dbo.menu_categories WHERE name = 'Rice Dishes');
DECLARE @catBeverages BIGINT = (SELECT category_id FROM dbo.menu_categories WHERE name = 'Beverages');
DECLARE @catDesserts BIGINT = (SELECT category_id FROM dbo.menu_categories WHERE name = 'Desserts');

IF NOT EXISTS (SELECT 1 FROM dbo.menu_items WHERE name = 'Classic Beef Burger')
    INSERT INTO dbo.menu_items (category_id, name, description, price, available, is_vegetarian, is_spicy, preparation_time_minutes)
    VALUES (@catBurgers, 'Classic Beef Burger', 'Grilled beef patty, cheddar, lettuce, tomato, special sauce on toasted brioche', 850.00, 1, 0, 0, 15);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_items WHERE name = 'Crispy Chicken Burger')
    INSERT INTO dbo.menu_items (category_id, name, description, price, available, is_vegetarian, is_spicy, preparation_time_minutes)
    VALUES (@catBurgers, 'Crispy Chicken Burger', 'Crispy fried chicken breast, coleslaw, pickles, spicy mayo', 780.00, 1, 0, 1, 15);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_items WHERE name = 'Margherita Pizza')
    INSERT INTO dbo.menu_items (category_id, name, description, price, available, is_vegetarian, is_spicy, preparation_time_minutes)
    VALUES (@catPizza, 'Margherita Pizza', 'San Marzano tomato sauce, fresh mozzarella, basil, extra virgin olive oil', 1200.00, 1, 1, 0, 20);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_items WHERE name = 'BBQ Chicken Pizza')
    INSERT INTO dbo.menu_items (category_id, name, description, price, available, is_vegetarian, is_spicy, preparation_time_minutes)
    VALUES (@catPizza, 'BBQ Chicken Pizza', 'Smoked chicken, barbecue glaze, red onion, bell peppers, mozzarella', 1450.00, 1, 0, 0, 20);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_items WHERE name = 'Chicken Cheese Kottu')
    INSERT INTO dbo.menu_items (category_id, name, description, price, available, is_vegetarian, is_spicy, preparation_time_minutes)
    VALUES (@catKottu, 'Chicken Cheese Kottu', 'Chopped godamba roti tossed with spicy chicken, eggs, veg, and creamy cheese', 950.00, 1, 0, 1, 15);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_items WHERE name = 'Chicken Fried Rice')
    INSERT INTO dbo.menu_items (category_id, name, description, price, available, is_vegetarian, is_spicy, preparation_time_minutes)
    VALUES (@catRice, 'Chicken Fried Rice', 'Wok-tossed basmati rice with seasoned chicken, scrambled eggs, and vegetables', 690.00, 1, 0, 0, 12);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_items WHERE name = 'Iced Coffee')
    INSERT INTO dbo.menu_items (category_id, name, description, price, available, is_vegetarian, is_spicy, preparation_time_minutes)
    VALUES (@catBeverages, 'Iced Coffee', 'Fresh cold brew espresso with condensed milk and cream', 450.00, 1, 1, 0, 5);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_items WHERE name = 'Coke')
    INSERT INTO dbo.menu_items (category_id, name, description, price, available, is_vegetarian, is_spicy, preparation_time_minutes)
    VALUES (@catBeverages, 'Coke', '330ml chilled can', 180.00, 1, 1, 0, 2);

IF NOT EXISTS (SELECT 1 FROM dbo.menu_items WHERE name = 'Chocolate Lava Cake')
    INSERT INTO dbo.menu_items (category_id, name, description, price, available, is_vegetarian, is_spicy, preparation_time_minutes)
    VALUES (@catDesserts, 'Chocolate Lava Cake', 'Warm chocolate molten center served with vanilla bean ice cream', 620.00, 1, 1, 0, 10);

-- 5. Customization Options (Decorator Pattern Support)
DECLARE @burgerId BIGINT = (SELECT menu_item_id FROM dbo.menu_items WHERE name = 'Classic Beef Burger');
IF @burgerId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM dbo.customization_options WHERE menu_item_id = @burgerId)
BEGIN
    INSERT INTO dbo.customization_options (menu_item_id, name, customization_group, selection_mode, additional_price, active)
    VALUES
        (@burgerId, 'Single Patty', 'SIZE', 'SINGLE', 0.00, 1),
        (@burgerId, 'Double Patty', 'SIZE', 'SINGLE', 300.00, 1),
        (@burgerId, 'Extra Cheddar Cheese', 'TOPPING', 'MULTIPLE', 120.00, 1),
        (@burgerId, 'Crispy Bacon', 'TOPPING', 'MULTIPLE', 200.00, 1),
        (@burgerId, 'Grilled Mushrooms', 'TOPPING', 'MULTIPLE', 100.00, 1);
END;

-- 6. Payment Methods
IF NOT EXISTS (SELECT 1 FROM dbo.payment_methods WHERE code = 'CASH_ON_DELIVERY')
    INSERT INTO dbo.payment_methods (code, name, description, active, display_order)
    VALUES ('CASH_ON_DELIVERY', 'Cash on Delivery', 'Pay in cash to the rider upon delivery.', 1, 1);

IF NOT EXISTS (SELECT 1 FROM dbo.payment_methods WHERE code = 'PAYPAL')
    INSERT INTO dbo.payment_methods (code, name, description, active, display_order)
    VALUES ('PAYPAL', 'PayPal', 'Pay securely online with PayPal account or card.', 1, 2);

IF NOT EXISTS (SELECT 1 FROM dbo.payment_methods WHERE code = 'BANK_TRANSFER')
    INSERT INTO dbo.payment_methods (code, name, description, active, display_order)
    VALUES ('BANK_TRANSFER', 'Bank Transfer', 'Direct bank deposit with payment proof reference.', 1, 3);

-- 7. Inventory Items
IF NOT EXISTS (SELECT 1 FROM dbo.inventory_items WHERE item_name = 'Beef Patties')
    INSERT INTO dbo.inventory_items (item_name, category, quantity, unit, price, reorder_level, supplier)
    VALUES ('Beef Patties', 'Meat', 85, 'pcs', 250.00, 20, 'Premium Meats Ltd');

IF NOT EXISTS (SELECT 1 FROM dbo.inventory_items WHERE item_name = 'Burger Buns')
    INSERT INTO dbo.inventory_items (item_name, category, quantity, unit, price, reorder_level, supplier)
    VALUES ('Burger Buns', 'Bakery', 120, 'pcs', 50.00, 30, 'Sunrise Bakery');

IF NOT EXISTS (SELECT 1 FROM dbo.inventory_items WHERE item_name = 'Chicken Breast')
    INSERT INTO dbo.inventory_items (item_name, category, quantity, unit, price, reorder_level, supplier)
    VALUES ('Chicken Breast', 'Meat', 45, 'kg', 1100.00, 10, 'Island Farm Fresh');

IF NOT EXISTS (SELECT 1 FROM dbo.inventory_items WHERE item_name = 'Mozzarella Cheese')
    INSERT INTO dbo.inventory_items (item_name, category, quantity, unit, price, reorder_level, supplier)
    VALUES ('Mozzarella Cheese', 'Dairy', 25, 'kg', 2200.00, 8, 'Dairy Lanka');

IF NOT EXISTS (SELECT 1 FROM dbo.inventory_items WHERE item_name = 'Basmati Rice')
    INSERT INTO dbo.inventory_items (item_name, category, quantity, unit, price, reorder_level, supplier)
    VALUES ('Basmati Rice', 'Grains', 150, 'kg', 380.00, 25, 'Arpico Commodities');

IF NOT EXISTS (SELECT 1 FROM dbo.inventory_items WHERE item_name = 'Cooking Oil')
    INSERT INTO dbo.inventory_items (item_name, category, quantity, unit, price, reorder_level, supplier)
    VALUES ('Cooking Oil', 'Pantry', 60, 'litre', 650.00, 15, 'Fortune Oils');

-- 8. Operating Hours (Monday=1 through Sunday=7)
IF NOT EXISTS (SELECT 1 FROM dbo.operating_hours WHERE day_of_week = 1)
BEGIN
    INSERT INTO dbo.operating_hours (day_of_week, open_time, close_time, closed) VALUES
        (1, '08:00', '23:00', 0),
        (2, '08:00', '23:00', 0),
        (3, '08:00', '23:00', 0),
        (4, '08:00', '23:00', 0),
        (5, '08:00', '23:30', 0),
        (6, '08:00', '23:30', 0),
        (7, '09:00', '22:30', 0);
END;

-- 9. System Settings
IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'RESTAURANT_NAME')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('RESTAURANT_NAME', 'SmartBite Gourmet Restaurant', 'Display name of restaurant');

IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'DELIVERY_FEE')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('DELIVERY_FEE', '250.00', 'Standard delivery fee in LKR');

IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'TAX_RATE_PERCENT')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('TAX_RATE_PERCENT', '2.5', 'Applicable VAT / service charge percent');

IF NOT EXISTS (SELECT 1 FROM dbo.system_settings WHERE setting_key = 'MAINTENANCE_MODE')
    INSERT INTO dbo.system_settings (setting_key, setting_value, description)
    VALUES ('MAINTENANCE_MODE', 'false', 'Enable or disable maintenance banner');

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
