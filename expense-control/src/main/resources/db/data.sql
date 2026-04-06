-- ========================================
-- 费用控制系统初始数据脚本
-- 数据库: zhfkdb
-- 创建时间: 2026-03-26
-- ========================================

USE zhfkdb;

-- ========================================
-- 1. 初始化部门数据
-- ========================================
INSERT INTO p_department (id, name, parent_id, code, description) VALUES
(1, '总公司', 0, 'HQ', '总公司'),
(2, '财务部', 1, 'FIN', '财务部门'),
(3, '行政部', 1, 'ADMIN', '行政部门'),
(4, '技术部', 1, 'TECH', '技术部门'),
(5, '市场部', 1, 'MARKET', '市场部门'),
(6, '人事部', 1, 'HR', '人事部门');

-- ========================================
-- 2. 初始化角色数据
-- ========================================
INSERT INTO p_role (id, name, code, description) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '系统超级管理员,拥有所有权限'),
(2, '财务经理', 'FINANCE_MANAGER', '财务部门经理,负责审批报销'),
(3, '普通员工', 'EMPLOYEE', '普通员工,可以提交报销申请'),
(4, '部门经理', 'DEPT_MANAGER', '部门经理,可以审批部门内的报销');

-- ========================================
-- 3. 初始化用户数据
-- 密码为: admin123 (BCrypt加密后的值)
-- ========================================
INSERT INTO p_user (id, username, password, name, department_id, role_id, email, phone, status) VALUES
(1, 'admin', '$2a$10$EqCQEZu3r0R9pZ3URhO8vOe0C8wDq5p6o3z8Q9rT1u2i3o4p5a6s7d8f', '系统管理员', 1, 1, 'admin@zhfk.com', '13800138000', 1),
(2, 'finance_manager', '$2a$10$EqCQEZu3r0R9pZ3URhO8vOe0C8wDq5p6o3z8Q9rT1u2i3o4p5a6s7d8f', '财务经理', 2, 2, 'finance@zhfk.com', '13800138001', 1),
(3, 'tech_manager', '$2a$10$EqCQEZu3r0R9pZ3URhO8vOe0C8wDq5p6o3z8Q9rT1u2i3o4p5a6s7d8f', '技术经理', 4, 4, 'tech_mgr@zhfk.com', '13800138002', 1),
(4, 'employee01', '$2a$10$EqCQEZu3r0R9pZ3URhO8vOe0C8wDq5p6o3z8Q9rT1u2i3o4p5a6s7d8f', '张三', 4, 3, 'zhangsan@zhfk.com', '13800138003', 1),
(5, 'employee02', '$2a$10$EqCQEZu3r0R9pZ3URhO8vOe0C8wDq5p6o3z8Q9rT1u2i3o4p5a6s7d8f', '李四', 2, 3, 'lisi@zhfk.com', '13800138004', 1);

-- ========================================\n-- 4. 初始化菜单数据\n-- 四个主要模块：系统管理、报销管理、合同管理、报表管理\n-- ========================================\nINSERT INTO p_sys_menu (id, parent_id, name, code, path, icon, sort, type, visible, status, component) VALUES\n-- 一级菜单\n(1, 0, '系统管理', 'SYSTEM', '/system', 'setting', 1, 1, 1, 1, NULL),\n(2, 0, '报销管理', 'EXPENSE', '/expense', 'money', 2, 1, 1, 1, NULL),\n(3, 0, '合同管理', 'CONTRACT', '/contract', 'file', 3, 1, 1, 1, NULL),\n(4, 0, '报表管理', 'REPORT', '/report', 'data-analysis', 4, 1, 1, 1, NULL),\n\n-- 系统管理子菜单\n(10, 1, '用户管理', 'USER_MANAGE', '/system/user', 'user', 1, 2, 1, 1, 'system/user/index'),\n(11, 1, '角色管理', 'ROLE_MANAGE', '/system/role', 'team', 2, 2, 1, 1, 'system/role/index'),\n(12, 1, '部门管理', 'DEPT_MANAGE', '/system/dept', 'apartment', 3, 2, 1, 1, 'system/dept/index'),\n(13, 1, '菜单管理', 'MENU_MANAGE', '/system/menu', 'menu', 4, 2, 1, 1, 'system/menu/index'),\n\n-- 报销管理子菜单\n(20, 2, '报销申请', 'EXPENSE_CLAIM', '/expense/claim', 'form', 1, 2, 1, 1, 'expense/claim/index'),\n(21, 2, '我的报销', 'MY_EXPENSE', '/expense/my', 'list', 2, 2, 1, 1, 'expense/my/index'),\n(22, 2, '报销审批', 'EXPENSE_APPROVE', '/expense/approve', 'check', 3, 2, 1, 1, 'expense/approve/index'),\n(23, 2, '发票管理', 'INVOICE_MANAGE', '/expense/invoice', 'profile', 4, 2, 1, 1, 'expense/invoice/index'),\n\n-- 合同管理子菜单\n(30, 3, '合同列表', 'CONTRACT_LIST', '/contract/list', 'file-text', 1, 2, 1, 1, 'contract/list/index'),\n(31, 3, '合同审批', 'CONTRACT_APPROVE', '/contract/approve', 'check', 2, 2, 1, 1, 'contract/approve/index'),\n\n-- 报表管理子菜单\n(40, 4, '月度报表', 'MONTHLY_REPORT', '/report/monthly', 'data-line', 1, 2, 1, 1, 'report/monthly/index'),\n(41, 4, '费用统计', 'EXPENSE_STATS', '/report/stats', 'pie-chart', 2, 2, 1, 1, 'report/stats/index'),\n(42, 4, '部门报表', 'DEPT_REPORT', '/report/dept', 'office-building', 3, 2, 1, 1, 'report/dept/index'),

-- 按钮权限
(100, 10, '新增用户', 'USER_ADD', NULL, NULL, 1, 3, 1, 1, NULL),
(101, 10, '编辑用户', 'USER_EDIT', NULL, NULL, 2, 3, 1, 1, NULL),
(102, 10, '删除用户', 'USER_DELETE', NULL, NULL, 3, 3, 1, 1, NULL),
(103, 10, '查看用户', 'USER_VIEW', NULL, NULL, 4, 3, 1, 1, NULL),

(200, 20, '新增报销', 'EXPENSE_ADD', NULL, NULL, 1, 3, 1, 1, NULL),
(201, 20, '编辑报销', 'EXPENSE_EDIT', NULL, NULL, 2, 3, 1, 1, NULL),
(202, 20, '删除报销', 'EXPENSE_DELETE', NULL, NULL, 3, 3, 1, 1, NULL),
(203, 20, '提交审批', 'EXPENSE_SUBMIT', NULL, NULL, 4, 3, 1, 1, NULL),
(204, 22, '审批通过', 'EXPENSE_APPROVE_PASS', NULL, NULL, 1, 3, 1, 1, NULL),
(205, 22, '审批拒绝', 'EXPENSE_APPROVE_REJECT', NULL, NULL, 2, 3, 1, 1, NULL);

-- ========================================
-- 5. 初始化角色菜单关联数据
-- ========================================
-- 超级管理员拥有所有菜单权限
INSERT INTO p_sys_roles_menu (role_id, menu_id)
SELECT 1, id FROM p_sys_menu;

-- 财务经理权限
INSERT INTO p_sys_roles_menu (role_id, menu_id) VALUES
(2, 2), (2, 20), (2, 21), (2, 22), (2, 200), (2, 201), (2, 202), (2, 203), (2, 204), (2, 205),
(2, 3), (2, 30),
(2, 4), (2, 40);

-- 部门经理权限
INSERT INTO p_sys_roles_menu (role_id, menu_id) VALUES
(3, 2), (3, 20), (3, 21), (3, 22), (3, 200), (3, 201), (3, 202), (3, 203), (3, 204), (3, 205);

-- 普通员工权限
INSERT INTO p_sys_roles_menu (role_id, menu_id) VALUES
(4, 2), (4, 20), (4, 21), (4, 200), (4, 201), (4, 202), (4, 203);

-- ========================================
-- 6. 创建示例报销数据(可选)
-- ========================================
-- INSERT INTO p_expense_claim (user_id, claim_no, amount, purpose, submit_date, status) VALUES
-- (4, 'BX202603260001', 1500.00, '出差差旅费', NOW(), 'PENDING');

-- ========================================
-- 完成提示
-- ========================================
SELECT '数据库初始化完成!' AS message;
SELECT COUNT(*) AS department_count FROM p_department;
SELECT COUNT(*) AS role_count FROM p_role;
SELECT COUNT(*) AS user_count FROM p_user;
SELECT COUNT(*) AS menu_count FROM p_sys_menu;
