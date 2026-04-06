-- 创建岗位表
CREATE TABLE IF NOT EXISTS p_post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '岗位ID',
    post_code VARCHAR(50) NOT NULL COMMENT '岗位代码',
    post_name VARCHAR(100) NOT NULL COMMENT '岗位名称',
    description VARCHAR(500) COMMENT '岗位描述',
    status VARCHAR(20) DEFAULT 'ENABLED' COMMENT '状态: ENABLED-启用, DISABLED-禁用',
    create_user_id BIGINT COMMENT '创建人ID',
    create_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_user_id BIGINT COMMENT '更新人ID',
    update_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_post_code (post_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

-- 插入示例岗位数据
INSERT INTO p_post (post_code, post_name, description, status, create_user_id, create_date) VALUES
('POST001', '部门经理', '部门负责人，审批部门内所有报销单据', 'ENABLED', 1, NOW()),
('POST002', '财务主管', '财务部门主管，审批财务相关单据', 'ENABLED', 1, NOW()),
('POST003', '总经理', '公司总经理，审批大额报销单据', 'ENABLED', 1, NOW()),
('POST004', '人事主管', '人事部门主管，审批人事相关单据', 'ENABLED', 1, NOW()),
('POST005', '项目经理', '项目负责人，审批项目相关报销', 'ENABLED', 1, NOW());
