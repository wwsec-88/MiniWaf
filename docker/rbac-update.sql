SET NAMES utf8mb4;
DELETE FROM sys_menus WHERE menu_id = 151;
INSERT IGNORE INTO sys_roles (role_id, role_name, role_key, status, remark, sort, created_at, updated_at) VALUES (2, '大屏查看员', 'bigscreen', 1, '仅可访问安全大屏及其所需接口', 2, 0, 0) ON DUPLICATE KEY UPDATE role_name=VALUES(role_name);
INSERT IGNORE INTO sys_role_menus (role_id, menu_id, created_at) VALUES (2, 180, 0);
INSERT IGNORE INTO sys_role_menus (role_id, menu_id, created_at) VALUES (2, 1009, 0);
INSERT IGNORE INTO sys_role_menus (role_id, menu_id, created_at) VALUES (2, 1010, 0);
