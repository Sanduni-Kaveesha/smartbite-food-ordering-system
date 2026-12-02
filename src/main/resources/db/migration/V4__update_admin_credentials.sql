-- ===================================================================
-- SMARTBITE UNIFIED DATABASE — MIGRATION V4: UPDATE SYSTEM ADMIN USER
-- ===================================================================

IF EXISTS (SELECT 1 FROM dbo.users WHERE username = 'admin' OR email = 'admin@smartbite.lk')
BEGIN
    UPDATE dbo.users
    SET username = 'sithupa_admin',
        email = 'admin@smartbite.com'
    WHERE username = 'admin' OR email = 'admin@smartbite.lk';
END
