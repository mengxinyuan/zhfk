-- ========================================
-- 费用控制系统数据库初始化脚本
-- 数据库: zhfkdb
-- 创建时间: 2026-03-26
-- ========================================

USE zhfkdb;

-- ========================================
-- 1. 创建部门表 p_department
-- ========================================
DROP TABLE IF EXISTS p_department;
CREATE TABLE p_department (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '部门ID',
    name VARCHAR(100) NOT NULL COMMENT '部门名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    code VARCHAR(50) COMMENT '部门编码',
    description VARCHAR(500) COMMENT '部门描述',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id),
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- ========================================
-- 2. 创建角色表 p_role
-- ========================================
DROP TABLE IF EXISTS p_role;
CREATE TABLE p_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    name VARCHAR(100) NOT NULL COMMENT '角色名称',
    code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(500) COMMENT '角色描述',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ========================================
-- 3. 创建用户表 p_user
-- ========================================
DROP TABLE IF EXISTS p_user;
CREATE TABLE p_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    department_id BIGINT COMMENT '部门ID',
    role_id BIGINT COMMENT '角色ID',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    status INT DEFAULT 1 COMMENT '状态: 1-启用, 0-禁用',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    INDEX idx_department_id (department_id),
    INDEX idx_role_id (role_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ========================================
-- 4. 创建附件表 p_attachment
-- ========================================
DROP TABLE IF EXISTS p_attachment;
CREATE TABLE p_attachment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '附件ID',
    file_name VARCHAR(255) NOT NULL COMMENT '文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小(字节)',
    file_type VARCHAR(50) COMMENT '文件类型',
    module_type VARCHAR(50) COMMENT '模块类型',
    module_id BIGINT COMMENT '模块ID',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_module (module_type, module_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='附件表';

-- ========================================
-- 5. 创建报销申请表 p_expense_claim
-- ========================================
DROP TABLE IF EXISTS p_expense_claim;
CREATE TABLE p_expense_claim (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '报销申请ID',
    user_id BIGINT NOT NULL COMMENT '申请人ID',
    claim_no VARCHAR(50) NOT NULL COMMENT '报销单号',
    amount DECIMAL(15,2) NOT NULL COMMENT '报销金额',
    purpose VARCHAR(500) COMMENT '报销用途',
    submit_date DATETIME COMMENT '提交日期',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态: DRAFT-草稿, PENDING-待审批, APPROVED-已通过, REJECTED-已拒绝',
    remark VARCHAR(500) COMMENT '备注',
    approve_date DATETIME COMMENT '审批日期',
    approver_id BIGINT COMMENT '审批人ID',
    attachment_id BIGINT COMMENT '附件ID',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_claim_no (claim_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_submit_date (submit_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销申请表';

-- ========================================
-- 6. 创建报销明细表 p_expense_item
-- ========================================
DROP TABLE IF EXISTS p_expense_item;
CREATE TABLE p_expense_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '报销明细ID',
    claim_id BIGINT NOT NULL COMMENT '报销申请ID',
    item_type VARCHAR(50) COMMENT '费用类型',
    amount DECIMAL(15,2) NOT NULL COMMENT '金额',
    expense_date DATE COMMENT '费用日期',
    description VARCHAR(500) COMMENT '说明',
    attachment_id BIGINT COMMENT '附件ID',
    invoice_no VARCHAR(50) COMMENT '发票号码',
    invoice_code VARCHAR(50) COMMENT '发票代码',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_claim_id (claim_id),
    INDEX idx_expense_date (expense_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销明细表';

-- ========================================
-- 7. 创建合同表 p_contract
-- ========================================
DROP TABLE IF EXISTS p_contract;
CREATE TABLE p_contract (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '合同ID',
    contract_no VARCHAR(50) NOT NULL COMMENT '合同编号',
    name VARCHAR(200) NOT NULL COMMENT '合同名称',
    amount DECIMAL(15,2) COMMENT '合同金额',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE-有效, EXPIRED-过期, TERMINATED-终止',
    description VARCHAR(500) COMMENT '合同描述',
    attachment_id BIGINT COMMENT '附件ID',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_contract_no (contract_no),
    INDEX idx_status (status),
    INDEX idx_start_date (start_date),
    INDEX idx_end_date (end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同表';

-- ========================================
-- 8. 创建发票表 p_invoice
-- ========================================
DROP TABLE IF EXISTS p_invoice;
CREATE TABLE p_invoice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '发票ID',
    invoice_no VARCHAR(50) NOT NULL COMMENT '发票号码',
    invoice_code VARCHAR(50) COMMENT '发票代码',
    invoice_date DATE COMMENT '开票日期',
    amount DECIMAL(15,2) NOT NULL COMMENT '金额',
    seller VARCHAR(200) COMMENT '销售方',
    buyer VARCHAR(200) COMMENT '购买方',
    status VARCHAR(20) DEFAULT 'UNUSED' COMMENT '状态: UNUSED-未使用, USED-已使用',
    attachment_id BIGINT COMMENT '附件ID',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_invoice_no (invoice_no),
    INDEX idx_invoice_date (invoice_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票表';

-- ========================================
-- 9. 创建审批流程表 p_approval_process
-- ========================================
DROP TABLE IF EXISTS p_approval_process;
CREATE TABLE p_approval_process (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '审批流程ID',
    claim_id BIGINT NOT NULL COMMENT '报销申请ID',
    approver_id BIGINT NOT NULL COMMENT '审批人ID',
    status VARCHAR(20) COMMENT '审批状态: PENDING-待审批, APPROVED-已通过, REJECTED-已拒绝',
    process_date DATETIME COMMENT '审批日期',
    comment VARCHAR(500) COMMENT '审批意见',
    step INT COMMENT '审批步骤',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_claim_id (claim_id),
    INDEX idx_approver_id (approver_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程表';

-- ========================================
-- 10. 创建系统菜单表 p_sys_menu
-- ========================================
DROP TABLE IF EXISTS p_sys_menu;
CREATE TABLE p_sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    name VARCHAR(100) NOT NULL COMMENT '菜单名称',
    code VARCHAR(50) COMMENT '菜单编码',
    path VARCHAR(200) COMMENT '路由路径',
    icon VARCHAR(100) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    type INT DEFAULT 1 COMMENT '类型: 1-目录, 2-菜单, 3-按钮',
    visible INT DEFAULT 1 COMMENT '是否可见: 1-是, 0-否',
    status INT DEFAULT 1 COMMENT '状态: 1-启用, 0-禁用',
    component VARCHAR(200) COMMENT '组件路径',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id),
    INDEX idx_code (code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统菜单表';

-- ========================================
-- 11. 创建角色菜单关联表 p_sys_roles_menu
-- ========================================
DROP TABLE IF EXISTS p_sys_roles_menu;
CREATE TABLE p_sys_roles_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_role_id (role_id),
    INDEX idx_menu_id (menu_id),
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ========================================
-- 12. 创建工作流表 p_workflow
-- ========================================
DROP TABLE IF EXISTS p_workflow;
CREATE TABLE p_workflow (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '工作流ID',
    workflow_code VARCHAR(50) NOT NULL COMMENT '工作流代码',
    workflow_name VARCHAR(100) NOT NULL COMMENT '工作流名称',
    description VARCHAR(500) COMMENT '工作流描述',
    status VARCHAR(20) DEFAULT 'ENABLED' COMMENT '状态: ENABLED-启用, DISABLED-禁用',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_workflow_code (workflow_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流表';

-- ========================================
-- 13. 创建工作流节点表 p_workflow_node
-- ========================================
DROP TABLE IF EXISTS p_workflow_node;
CREATE TABLE p_workflow_node (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '工作流节点ID',
    workflow_id BIGINT NOT NULL COMMENT '工作流ID',
    node_name VARCHAR(100) NOT NULL COMMENT '节点名称',
    node_order INT NOT NULL COMMENT '节点顺序',
    approver_type VARCHAR(20) NOT NULL COMMENT '审批人类型: user-用户, department-部门, role-角色, post-岗位',
    approver_id BIGINT NOT NULL COMMENT '审批人ID',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_workflow_id (workflow_id),
    INDEX idx_node_order (node_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流节点表';
