-- Asset Management System Database Schema
-- MySQL 8.x

CREATE DATABASE IF NOT EXISTS asset_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE asset_management;

-- 资产类别表
CREATE TABLE IF NOT EXISTS asset_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '类别名称',
    category_code VARCHAR(20) NOT NULL COMMENT '类别代码',
    parent_id BIGINT COMMENT '父类ID',
    icon VARCHAR(255) COMMENT '图标',
    depreciation_years INT DEFAULT 5 COMMENT '折旧年限(年)',
    status INT DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category_code (category_code),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产类别表';

-- 资产表
CREATE TABLE IF NOT EXISTS asset (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    asset_code VARCHAR(50) NOT NULL UNIQUE COMMENT '资产编码',
    name VARCHAR(200) NOT NULL COMMENT '资产名称',
    category_id BIGINT NOT NULL COMMENT '资产类别ID',
    brand VARCHAR(100) COMMENT '品牌',
    model VARCHAR(100) COMMENT '型号',
    serial_number VARCHAR(100) COMMENT '序列号',
    specification TEXT COMMENT '规格说明',
    purchase_date DATE COMMENT '购入日期',
    purchase_price DECIMAL(18,2) COMMENT '购入价格',
    current_value DECIMAL(18,2) COMMENT '当前净值',
    warranty_expiry DATE COMMENT '保修到期日',
    status VARCHAR(20) NOT NULL DEFAULT 'IN_STOCK' COMMENT '资产状态: IN_STOCK/IN_USE/REPAIRING/SCRAPPED/LOST',
    location VARCHAR(200) COMMENT '存放位置',
    qr_code LONGBLOB COMMENT '二维码图片',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_asset_code (asset_code),
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    INDEX idx_purchase_date (purchase_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产表';

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    department_id BIGINT COMMENT '部门ID',
    role INT DEFAULT 1 COMMENT '角色: 1普通用户 2管理员',
    status INT DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_department_id (department_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 部门表
CREATE TABLE IF NOT EXISTS department (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '部门名称',
    code VARCHAR(50) COMMENT '部门代码',
    parent_id BIGINT COMMENT '父部门ID',
    manager_id BIGINT COMMENT '部门负责人ID',
    status INT DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_code (code),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 资产申请表
CREATE TABLE IF NOT EXISTS asset_request (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_no VARCHAR(50) NOT NULL UNIQUE COMMENT '申请单号',
    requester_id BIGINT NOT NULL COMMENT '申请人ID',
    department_id BIGINT COMMENT '部门ID',
    category VARCHAR(20) NOT NULL COMMENT '申请类别: NEW_PURCHASE/REUSE/REPLACEMENT/RETURN',
    purpose TEXT COMMENT '用途说明',
    specification TEXT COMMENT '所需配置规格(JSON)',
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '状态: DRAFT/SUBMITTED/APPROVED/REJECTED/FULFILLED/CANCELLED',
    approver_id BIGINT COMMENT '审批人ID',
    reject_reason TEXT COMMENT '驳回原因',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    submitted_at DATETIME COMMENT '提交时间',
    approved_at DATETIME COMMENT '审批时间',
    fulfilled_at DATETIME COMMENT '完成时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_request_no (request_no),
    INDEX idx_requester_id (requester_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产申请表';

-- 资产分配表
CREATE TABLE IF NOT EXISTS asset_assignment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    asset_id BIGINT NOT NULL COMMENT '资产ID',
    request_id BIGINT COMMENT '申请ID',
    user_id BIGINT NOT NULL COMMENT '使用人ID',
    department_id BIGINT COMMENT '部门ID',
    assigned_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '分配时间',
    expected_return_at DATE COMMENT '预计归还日期',
    actual_return_at DATETIME COMMENT '实际归还时间',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/RETURNED/OVERDUE',
    condition_on_assign VARCHAR(20) DEFAULT 'GOOD' COMMENT '领用时状态: EXCELLENT/GOOD/FAIR/POOR',
    condition_on_return VARCHAR(20) COMMENT '归还时状态',
    return_remark TEXT COMMENT '归还备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_asset_id (asset_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产分配表';

-- 维保记录表
CREATE TABLE IF NOT EXISTS asset_maintenance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    asset_id BIGINT NOT NULL COMMENT '资产ID',
    type VARCHAR(20) NOT NULL COMMENT '维保类型: SCHEDULED/REPAIR/UPGRADE',
    description TEXT COMMENT '维保描述',
    vendor VARCHAR(200) COMMENT '服务商',
    cost DECIMAL(18,2) COMMENT '费用',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    status VARCHAR(20) NOT NULL DEFAULT 'PLANNING' COMMENT '状态: PLANNING/IN_PROGRESS/COMPLETED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_asset_id (asset_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维保记录表';

-- 盘点任务表
CREATE TABLE IF NOT EXISTS asset_inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inventory_no VARCHAR(50) NOT NULL UNIQUE COMMENT '盘点单号',
    name VARCHAR(200) NOT NULL COMMENT '盘点任务名称',
    status VARCHAR(20) NOT NULL DEFAULT 'PLANNING' COMMENT '状态: PLANNING/IN_PROGRESS/COMPLETED',
    planned_date DATE COMMENT '计划日期',
    actual_start_date DATE COMMENT '实际开始日期',
    actual_end_date DATE COMMENT '实际结束日期',
    creator_id BIGINT COMMENT '创建人ID',
    remark TEXT COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_inventory_no (inventory_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点任务表';

-- 盘点记录表
CREATE TABLE IF NOT EXISTS asset_inventory_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inventory_id BIGINT NOT NULL COMMENT '盘点任务ID',
    asset_id BIGINT NOT NULL COMMENT '资产ID',
    expected_location VARCHAR(200) COMMENT '预期位置',
    actual_location VARCHAR(200) COMMENT '实际位置',
    status VARCHAR(20) NOT NULL COMMENT '盘点状态: MATCH/MISMATCH/MISSING/FOUND',
    remark TEXT COMMENT '备注',
    checker_id BIGINT COMMENT '盘点人ID',
    checked_at DATETIME COMMENT '盘点时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_inventory_id (inventory_id),
    INDEX idx_asset_id (asset_id),
    UNIQUE KEY uk_inventory_asset (inventory_id, asset_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点记录表';

-- 初始化数据
-- 插入默认管理员用户 (密码: admin123)
INSERT INTO user (username, password, real_name, email, role, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 'admin@example.com', 2, 1);

-- 插入默认部门
INSERT INTO department (name, code, status) VALUES 
('技术部', 'TECH', 1),
('市场部', 'MARKET', 1),
('财务部', 'FINANCE', 1),
('人事部', 'HR', 1),
('行政部', 'ADMIN', 1);

-- 插入默认资产类别
INSERT INTO asset_category (name, category_code, parent_id, icon, depreciation_years, status) VALUES 
('电脑设备', 'COMPUTER', NULL, 'computer', 5, 1),
('办公设备', 'OFFICE', NULL, 'printer', 5, 1),
('网络设备', 'NETWORK', NULL, 'router', 3, 1),
('软件授权', 'SOFTWARE', NULL, 'software', 3, 1),
('办公家具', 'FURNITURE', NULL, 'chair', 10, 1);

-- 子类别
INSERT INTO asset_category (name, category_code, parent_id, icon, depreciation_years, status) VALUES 
('台式电脑', 'DESKTOP', 1, 'desktop', 5, 1),
('笔记本电脑', 'LAPTOP', 1, 'laptop', 5, 1),
('显示器', 'MONITOR', 1, 'monitor', 5, 1),
('打印机', 'PRINTER', 2, 'printer', 5, 1),
('复印机', 'COPIER', 2, 'copier', 5, 1),
('路由器', 'ROUTER', 3, 'router', 3, 1),
('交换机', 'SWITCH', 3, 'switch', 3, 1);
