-- ============================================================================
-- Omega Service 初始化数据脚本
-- 执行顺序：先执行 omega.sql 初始化表结构，再执行本脚本初始化基础数据。
-- 示例：
--   mysql -h 127.0.0.1 -u <user> -p <database> < resource/sql/omega.sql
--   mysql -h 127.0.0.1 -u <user> -p <database> < resource/sql/omega-data.sql
--
-- 说明：
-- 1. 脚本使用 INSERT IGNORE，可重复执行，不会覆盖已被业务修改的数据；
-- 2. 内置管理员账号：admin / ChangeMe@123456（首次登录后请立即修改密码）；
-- 3. OAuth2 客户端（omega-web / omega-service）由授权服务启动时
--    OAuth2ClientInitializer 根据 OAUTH2_* 环境变量自动初始化，不在此脚本中写入明文密钥。
-- ============================================================================

SET NAMES utf8mb4;

START TRANSACTION;

-- 组织：根组织
INSERT IGNORE INTO system_org
(id, parent_id, org_code, org_name, org_name_english, org_abbreviation, org_letter_code,
 sort_order, is_deleted)
VALUES (1, 0, 1000, 'Omega 总部', 'Omega Headquarters', 'Omega', 'OMEGA', 1, 0);

-- 用户：内置超级管理员
-- 密码：ChangeMe@123456（PBKDF2-HMAC-SHA256，首次登录后请立即修改）
INSERT IGNORE INTO system_user
(id, org_id, username, email, mobile, gender, avatar, password, salt,
 is_internal, is_disabled, last_password_update_time, is_deleted)
VALUES (1, 1, 'admin', 'admin@omega.local', NULL, 'U', '',
        'pbkdf2_sha256$600000$py3ir2XrVdOux8EZxjnB04yKrxp9tz4Z21at92u56lI=',
        'y6Dtaf7HLSC7K1yJNgRsFQ==',
        1, 0, NOW(), 0);

-- 角色
INSERT IGNORE INTO system_role
(id, role_code, role_name, data_scope, remark, sort_order, is_deleted)
VALUES (1, 'SUPER_ADMIN', '超级管理员', 'ALL', '系统内置超级管理员，拥有全部数据范围与功能权限', 1, 0),
       (2, 'USER', '普通用户', 'SELF', '系统默认注册用户角色', 2, 0);

-- 用户角色关系：管理员绑定超级管理员角色
INSERT IGNORE INTO system_user_role (id, user_id, role_id)
VALUES (1, 1, 1);

-- 菜单
INSERT IGNORE INTO system_menu
(id, parent_id, menu_name, path, is_visible, is_frame, is_cache, remark, sort_order, is_deleted)
VALUES (1, 0, '系统管理', '/system', 1, 1, 1, '系统管理目录', 1, 0),
       (2, 1, '用户管理', '/system/user', 1, 1, 1, '用户账号管理', 1, 0),
       (3, 1, '角色管理', '/system/role', 1, 1, 1, '角色与权限绑定管理', 2, 0),
       (4, 1, '权限管理', '/system/permission', 1, 1, 1, '接口权限管理', 3, 0),
       (5, 1, '菜单管理', '/system/menu', 1, 1, 1, '菜单管理', 4, 0),
       (6, 1, '组织管理', '/system/org', 1, 1, 1, '组织机构管理', 5, 0);

-- 权限（类型：I=接口权限，对应管理端接口操作）
INSERT IGNORE INTO system_permission
(id, permission_code, permission_name, permission_type, menu_id, http_method, api_path, sort_order,
 is_deleted)
VALUES
    -- 组织管理
    (1, 'admin:org:list', '查询组织列表', 'I', 6, 'GET', '/org/page', 1, 0),
    (2, 'admin:org:create', '新增组织', 'I', 6, 'POST', '/org', 2, 0),
    (3, 'admin:org:update', '修改组织', 'I', 6, 'PUT', '/org', 3, 0),
    (4, 'admin:org:delete', '删除组织', 'I', 6, 'DELETE', '/org/{id}', 4, 0),
    -- 用户管理
    (5, 'admin:user:list', '查询用户列表', 'I', 2, 'GET', '/user/page', 5, 0),
    (6, 'admin:user:create', '新增用户', 'I', 2, 'POST', '/user', 6, 0),
    (7, 'admin:user:update', '修改用户', 'I', 2, 'PUT', '/user', 7, 0),
    (8, 'admin:user:delete', '删除用户', 'I', 2, 'DELETE', '/user/{id}', 8, 0),
    (9, 'admin:user:reset-password', '重置用户密码', 'I', 2, 'PUT', '/user/{id}/password', 9, 0),
    (10, 'admin:user:status', '启用禁用用户', 'I', 2, 'PUT', '/user/{id}/status', 10, 0),
    (11, 'admin:user:assign-role', '分配用户角色', 'I', 2, 'PUT', '/user/{id}/roles', 11, 0),
    -- 角色管理
    (12, 'admin:role:list', '查询角色列表', 'I', 3, 'GET', '/role/page', 12, 0),
    (13, 'admin:role:create', '新增角色', 'I', 3, 'POST', '/role', 13, 0),
    (14, 'admin:role:update', '修改角色', 'I', 3, 'PUT', '/role', 14, 0),
    (15, 'admin:role:delete', '删除角色', 'I', 3, 'DELETE', '/role/{id}', 15, 0),
    (16, 'admin:role:assign-menu', '分配角色菜单', 'I', 3, 'PUT', '/role/{id}/menus', 16, 0),
    (17, 'admin:role:assign-permission', '分配角色权限', 'I', 3, 'PUT', '/role/{id}/permissions', 17, 0),
    (18, 'admin:role:assign-org', '分配角色数据范围组织', 'I', 3, 'PUT', '/role/{id}/orgs', 18, 0),
    -- 权限管理
    (19, 'admin:permission:list', '查询权限列表', 'I', 4, 'GET', '/permission/page', 19, 0),
    (20, 'admin:permission:create', '新增权限', 'I', 4, 'POST', '/permission', 20, 0),
    (21, 'admin:permission:update', '修改权限', 'I', 4, 'PUT', '/permission', 21, 0),
    (22, 'admin:permission:delete', '删除权限', 'I', 4, 'DELETE', '/permission/{id}', 22, 0),
    -- 菜单管理
    (23, 'admin:menu:list', '查询菜单列表', 'I', 5, 'GET', '/menu/page', 23, 0),
    (24, 'admin:menu:create', '新增菜单', 'I', 5, 'POST', '/menu', 24, 0),
    (25, 'admin:menu:update', '修改菜单', 'I', 5, 'PUT', '/menu', 25, 0),
    (26, 'admin:menu:delete', '删除菜单', 'I', 5, 'DELETE', '/menu/{id}', 26, 0);

-- 文件管理 / 客服管理接口权限
INSERT IGNORE INTO system_permission
(permission_code, permission_name, permission_type, menu_id, http_method, api_path, sort_order,
 is_deleted)
VALUES
    ('admin:file:list', '查询文件列表', 'I', NULL, 'GET', '/file/page', 27, 0),
    ('admin:file:upload', '上传文件', 'I', NULL, 'POST', '/file/upload', 28, 0),
    ('admin:file:download', '下载文件', 'I', NULL, 'GET', '/file/download/{id}', 29, 0),
    ('admin:file:update', '修改文件元数据', 'I', NULL, 'PUT', '/file/file-metadata', 30, 0),
    ('admin:file:delete', '删除文件', 'I', NULL, 'DELETE', '/file/{id}', 31, 0),
    ('admin:cs:config:update', '修改客服配置', 'I', NULL, 'PUT', '/chat/config', 32, 0),
    ('admin:cs:record:list', '查询留言记录', 'I', NULL, 'GET', '/chat/record/page', 33, 0);

-- 超级管理员关联全部菜单
INSERT IGNORE INTO system_role_menu (id, role_id, menu_id)
VALUES (1, 1, 1),
       (2, 1, 2),
       (3, 1, 3),
       (4, 1, 4),
       (5, 1, 5),
       (6, 1, 6);

-- 超级管理员关联全部权限
INSERT IGNORE INTO system_role_permission (id, role_id, permission_id)
VALUES (1, 1, 1),
       (2, 1, 2),
       (3, 1, 3),
       (4, 1, 4),
       (5, 1, 5),
       (6, 1, 6),
       (7, 1, 7),
       (8, 1, 8),
       (9, 1, 9),
       (10, 1, 10),
       (11, 1, 11),
       (12, 1, 12),
       (13, 1, 13),
       (14, 1, 14),
       (15, 1, 15),
       (16, 1, 16),
       (17, 1, 17),
       (18, 1, 18),
       (19, 1, 19),
       (20, 1, 20),
       (21, 1, 21),
       (22, 1, 22),
       (23, 1, 23),
       (24, 1, 24),
       (25, 1, 25),
       (26, 1, 26);

-- 超级管理员关联文件/客服管理权限
INSERT IGNORE INTO system_role_permission (role_id, permission_id)
SELECT 1, id FROM system_permission
WHERE permission_code IN (
    'admin:file:list', 'admin:file:upload', 'admin:file:download',
    'admin:file:update', 'admin:file:delete',
    'admin:cs:config:update', 'admin:cs:record:list'
);

-- 客服会话默认配置（单例，其他字段使用表默认值）
INSERT IGNORE INTO chat_config (id) VALUES (1);

COMMIT;
