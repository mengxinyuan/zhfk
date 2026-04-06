-- 添加工作流配置菜单
-- 首先获取系统管理菜单的ID（parent_id = 1002）

-- 插入工作流配置菜单（目录类型）
INSERT INTO p_sys_menu (menu_name, parent_id, path, component, perms, type, icon, sort, status, create_user_id, create_date, update_user_id, update_date)
VALUES ('工作流配置', 1002, 'workflow', 'system/workflow/index.vue', 'system:workflow:view', 2, 'Workflow', 4, 1, 1, NOW(), 1, NOW());

-- 获取刚插入的工作流配置菜单ID
SET @workflow_menu_id = LAST_INSERT_ID();

-- 插入工作流配置的操作权限（按钮类型）
INSERT INTO p_sys_menu (menu_name, parent_id, path, component, perms, type, icon, sort, status, create_user_id, create_date, update_user_id, update_date)
VALUES 
('工作流配置-新增', @workflow_menu_id, '', '', 'system:workflow:add', 3, '', 1, 1, 1, NOW(), 1, NOW()),
('工作流配置-编辑', @workflow_menu_id, '', '', 'system:workflow:edit', 3, '', 2, 1, 1, NOW(), 1, NOW()),
('工作流配置-删除', @workflow_menu_id, '', '', 'system:workflow:delete', 3, '', 3, 1, 1, NOW(), 1, NOW());

-- 为管理员角色（role_id = 1）分配工作流配置权限
INSERT INTO p_sys_roles_menu (role_id, menu_id, create_user_id, create_date)
SELECT 1, id, 1, NOW() FROM p_sys_menu WHERE menu_name LIKE '工作流配置%';
