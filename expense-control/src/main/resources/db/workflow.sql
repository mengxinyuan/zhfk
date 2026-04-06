-- 创建工作流表
CREATE TABLE IF NOT EXISTS p_workflow (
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

-- 创建工作流节点表
CREATE TABLE IF NOT EXISTS p_workflow_node (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '工作流节点ID',
    workflow_id BIGINT NOT NULL COMMENT '工作流ID',
    node_name VARCHAR(100) NOT NULL COMMENT '节点名称',
    node_order INT NOT NULL COMMENT '节点顺序',
    department_id BIGINT COMMENT '部门ID',
    role_id BIGINT COMMENT '角色ID',
    post_id BIGINT COMMENT '岗位ID',
    user_id BIGINT COMMENT '用户ID',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_workflow_id (workflow_id),
    INDEX idx_node_order (node_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流节点表';
