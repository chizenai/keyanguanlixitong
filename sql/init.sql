-- 创建数据库
CREATE DATABASE IF NOT EXISTS lab_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE lab_management;

-- 禁用外键检查，以便删除表
SET FOREIGN_KEY_CHECKS = 0;

-- 删除已存在的表
DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS restock_record;
DROP TABLE IF EXISTS daily_check;
DROP TABLE IF EXISTS announcement;
DROP TABLE IF EXISTS stock_alert;
DROP TABLE IF EXISTS material_log;
DROP TABLE IF EXISTS material;
DROP TABLE IF EXISTS equipment_fault;
DROP TABLE IF EXISTS equipment_booking;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS project_achievement;
DROP TABLE IF EXISTS project_progress;
DROP TABLE IF EXISTS project_member;
DROP TABLE IF EXISTS project;
DROP TABLE IF EXISTS role_permission;
DROP TABLE IF EXISTS permission;
DROP TABLE IF EXISTS user_role;
DROP TABLE IF EXISTS user;
DROP TABLE IF EXISTS role;

-- 重新启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 用户角色表
CREATE TABLE IF NOT EXISTS role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(255) COMMENT '角色描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 2. 用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status INT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 3. 用户角色关联表
CREATE TABLE IF NOT EXISTS user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 4. 权限表
CREATE TABLE IF NOT EXISTS permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) NOT NULL COMMENT '权限编码',
    resource_type VARCHAR(20) DEFAULT 'menu' COMMENT '资源类型：menu-菜单，button-按钮',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    path VARCHAR(255) COMMENT '路由路径',
    component VARCHAR(255) COMMENT '组件路径',
    icon VARCHAR(50) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 5. 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    KEY idx_role_id (role_id),
    KEY idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 6. 项目表
CREATE TABLE IF NOT EXISTS project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_name VARCHAR(200) NOT NULL COMMENT '项目名称',
    project_code VARCHAR(50) COMMENT '项目编号',
    project_type VARCHAR(50) COMMENT '项目类型',
    description TEXT COMMENT '项目描述',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    status VARCHAR(20) DEFAULT 'planning' COMMENT '状态：planning-规划中，ongoing-进行中，completed-已完成，suspended-已暂停',
    progress INT DEFAULT 0 COMMENT '进度百分比',
    manager_id BIGINT COMMENT '项目负责人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_manager_id (manager_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- 7. 项目成员表
CREATE TABLE IF NOT EXISTS project_member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL COMMENT '项目ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_in_project VARCHAR(50) COMMENT '项目中角色',
    join_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_project_user (project_id, user_id),
    KEY idx_project_id (project_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目成员表';

-- 8. 项目进度表
CREATE TABLE IF NOT EXISTS project_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL COMMENT '项目ID',
    progress_content TEXT COMMENT '进度内容',
    progress_date DATE COMMENT '进度日期',
    progress_percent INT DEFAULT 0 COMMENT '本次进度百分比',
    reporter_id BIGINT COMMENT '汇报人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目进度表';

-- 9. 项目成果表
CREATE TABLE IF NOT EXISTS project_achievement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL COMMENT '项目ID',
    achievement_name VARCHAR(200) NOT NULL COMMENT '成果名称',
    achievement_type VARCHAR(50) COMMENT '成果类型：论文、专利、软件著作权等',
    description TEXT COMMENT '成果描述',
    file_path VARCHAR(255) COMMENT '文件路径',
    publish_date DATE COMMENT '发布日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目成果表';

-- 10. 设备表
CREATE TABLE IF NOT EXISTS equipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    equipment_name VARCHAR(200) NOT NULL COMMENT '设备名称',
    equipment_code VARCHAR(50) COMMENT '设备编号',
    equipment_type VARCHAR(50) COMMENT '设备类型',
    model VARCHAR(100) COMMENT '型号',
    specification VARCHAR(255) COMMENT '规格',
    manufacturer VARCHAR(200) COMMENT '生产厂家',
    purchase_date DATE COMMENT '采购日期',
    purchase_price DECIMAL(12,2) COMMENT '采购价格',
    location VARCHAR(200) COMMENT '存放位置',
    status VARCHAR(20) DEFAULT 'available' COMMENT '状态：available-可用，in_use-使用中，maintenance-维修中，scrapped-已报废',
    description TEXT COMMENT '设备描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

-- 11. 设备预约表
CREATE TABLE IF NOT EXISTS equipment_booking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    equipment_id BIGINT NOT NULL COMMENT '设备ID',
    user_id BIGINT NOT NULL COMMENT '预约用户ID',
    purpose TEXT COMMENT '使用目的',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待审核，approved-已批准，rejected-已拒绝，cancelled-已取消',
    approve_time DATETIME COMMENT '审核时间',
    approve_user_id BIGINT COMMENT '审核人ID',
    reject_reason TEXT COMMENT '拒绝原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_equipment_id (equipment_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备预约表';

-- 12. 设备故障报修表
CREATE TABLE IF NOT EXISTS equipment_fault (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    equipment_id BIGINT NOT NULL COMMENT '设备ID',
    reporter_id BIGINT NOT NULL COMMENT '报修人ID',
    fault_description TEXT NOT NULL COMMENT '故障描述',
    report_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报修时间',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待处理，processing-处理中，repaired-已修复，cannot_repair-无法修复',
    handler_id BIGINT COMMENT '处理人ID',
    handle_time DATETIME COMMENT '处理时间',
    handle_result TEXT COMMENT '处理结果',
    cost DECIMAL(12,2) COMMENT '维修费用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_equipment_id (equipment_id),
    KEY idx_reporter_id (reporter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备故障报修表';

-- 13. 材料表
CREATE TABLE IF NOT EXISTS material (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    material_name VARCHAR(200) NOT NULL COMMENT '材料名称',
    material_code VARCHAR(50) COMMENT '材料编号',
    material_type VARCHAR(50) COMMENT '材料类型',
    specification VARCHAR(255) COMMENT '规格',
    unit VARCHAR(20) COMMENT '单位',
    stock_quantity INT DEFAULT 0 COMMENT '库存数量',
    min_stock INT DEFAULT 10 COMMENT '最低库存（提醒阈值）',
    max_stock INT DEFAULT 100 COMMENT '最高库存',
    is_hazardous TINYINT DEFAULT 0 COMMENT '是否危化品：0-否，1-是',
    hazardous_level VARCHAR(20) COMMENT '危化品等级',
    storage_condition VARCHAR(255) COMMENT '存储条件',
    description TEXT COMMENT '材料描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='材料表';

-- 14. 材料出入库记录表
CREATE TABLE IF NOT EXISTS material_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    material_id BIGINT NOT NULL COMMENT '材料ID',
    operation_type VARCHAR(20) NOT NULL COMMENT '操作类型：in-入库，out-出库',
    quantity INT NOT NULL COMMENT '数量',
    before_quantity INT COMMENT '操作前数量',
    after_quantity INT COMMENT '操作后数量',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    purpose TEXT COMMENT '用途（出库时）',
    supplier VARCHAR(200) COMMENT '供应商（入库时）',
    batch_no VARCHAR(50) COMMENT '批次号',
    remark TEXT COMMENT '备注',
    KEY idx_material_id (material_id),
    KEY idx_operator_id (operator_id),
    KEY idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='材料出入库记录表';

-- 15. 库存提醒表
CREATE TABLE IF NOT EXISTS stock_alert (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    material_id BIGINT NOT NULL COMMENT '材料ID',
    alert_type VARCHAR(20) NOT NULL COMMENT '提醒类型：low_stock-库存不足，hazardous-危化品提醒',
    alert_message TEXT COMMENT '提醒消息',
    alert_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提醒时间',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读：0-否，1-是',
    read_time DATETIME COMMENT '阅读时间',
    handler_id BIGINT COMMENT '处理人ID',
    handle_time DATETIME COMMENT '处理时间',
    handle_result TEXT COMMENT '处理结果',
    KEY idx_material_id (material_id),
    KEY idx_alert_time (alert_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存提醒表';

-- 16. 公告表
CREATE TABLE IF NOT EXISTS announcement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告内容',
    author_id BIGINT NOT NULL COMMENT '发布人ID',
    publish_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    expire_time DATETIME COMMENT '过期时间',
    priority VARCHAR(20) DEFAULT 'normal' COMMENT '优先级：high-高，normal-普通，low-低',
    status VARCHAR(20) DEFAULT 'published' COMMENT '状态：draft-草稿，published-已发布，expired-已过期',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_author_id (author_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 17. 日常检查表
CREATE TABLE IF NOT EXISTS daily_check (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_date DATE NOT NULL COMMENT '检查日期',
    checker_id BIGINT NOT NULL COMMENT '检查人ID',
    check_type VARCHAR(50) COMMENT '检查类型',
    check_content TEXT COMMENT '检查内容',
    check_result VARCHAR(20) DEFAULT 'normal' COMMENT '检查结果：normal-正常，abnormal-异常',
    abnormal_description TEXT COMMENT '异常描述',
    handle_measure TEXT COMMENT '处理措施',
    handle_status VARCHAR(20) DEFAULT 'pending' COMMENT '处理状态：pending-待处理，processing-处理中，completed-已完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_check_date (check_date),
    KEY idx_checker_id (checker_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日常检查表';

-- 18. 补货记录表
CREATE TABLE IF NOT EXISTS restock_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    material_id BIGINT NOT NULL COMMENT '材料ID',
    restock_quantity INT NOT NULL COMMENT '补货数量',
    restock_date DATE COMMENT '补货日期',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    supplier VARCHAR(200) COMMENT '供应商',
    unit_price DECIMAL(12,2) COMMENT '单价',
    total_price DECIMAL(12,2) COMMENT '总价',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_material_id (material_id),
    KEY idx_operator_id (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='补货记录表';

-- 19. 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT COMMENT '操作人ID',
    username VARCHAR(50) COMMENT '操作人用户名',
    operation_module VARCHAR(100) COMMENT '操作模块',
    operation_type VARCHAR(50) COMMENT '操作类型',
    operation_content TEXT COMMENT '操作内容',
    request_method VARCHAR(10) COMMENT '请求方法',
    request_url VARCHAR(255) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    spend_time BIGINT COMMENT '耗时（毫秒）',
    KEY idx_user_id (user_id),
    KEY idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 初始化数据
-- 插入角色
INSERT INTO role (role_name, role_code, description) VALUES 
('超级管理员', 'admin', '拥有系统所有权限'),
('实验室管理员', 'lab_manager', '负责实验室日常管理'),
('研究员', 'researcher', '科研项目参与人员'),
('普通用户', 'user', '普通注册用户');

-- 插入默认管理员用户（密码：123456，使用BCrypt加密）
INSERT INTO user (username, password, real_name, email, phone, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 'admin@lab.com', '13800138000', 1),
('manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张管理员', 'manager@lab.com', '13800138001', 1),
('researcher', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '李研究员', 'researcher@lab.com', '13800138002', 1);

-- 插入用户角色关联
INSERT INTO user_role (user_id, role_id) VALUES 
(1, 1),
(2, 2),
(3, 3);

-- 插入权限
INSERT INTO permission (permission_name, permission_code, resource_type, parent_id, path, component, icon, sort) VALUES 
('系统管理', 'system', 'menu', 0, '/system', 'Layout', 'el-icon-setting', 1),
('用户管理', 'system:user', 'menu', 1, '/system/user', 'system/user/index', 'el-icon-user', 1),
('角色管理', 'system:role', 'menu', 1, '/system/role', 'system/role/index', 'el-icon-s-custom', 2),
('权限管理', 'system:permission', 'menu', 1, '/system/permission', 'system/permission/index', 'el-icon-key', 3),

('项目管理', 'project', 'menu', 0, '/project', 'Layout', 'el-icon-document', 2),
('项目列表', 'project:list', 'menu', 5, '/project/list', 'project/list/index', 'el-icon-s-order', 1),
('项目进度', 'project:progress', 'menu', 5, '/project/progress', 'project/progress/index', 'el-icon-s-data', 2),
('项目成果', 'project:achievement', 'menu', 5, '/project/achievement', 'project/achievement/index', 'el-icon-trophy', 3),

('设备管理', 'equipment', 'menu', 0, '/equipment', 'Layout', 'el-icon-cpu', 3),
('设备列表', 'equipment:list', 'menu', 9, '/equipment/list', 'equipment/list/index', 'el-icon-s-grid', 1),
('设备预约', 'equipment:booking', 'menu', 9, '/equipment/booking', 'equipment/booking/index', 'el-icon-date', 2),
('设备维修', 'equipment:repair', 'menu', 9, '/equipment/repair', 'equipment/repair/index', 'el-icon-wrench', 3),

('材料管理', 'material', 'menu', 0, '/material', 'Layout', 'el-icon-goods', 4),
('材料列表', 'material:list', 'menu', 13, '/material/list', 'material/list/index', 'el-icon-s-marketing', 1),
('出入库记录', 'material:log', 'menu', 13, '/material/log', 'material/log/index', 'el-icon-s-operation', 2),
('库存提醒', 'material:alert', 'menu', 13, '/material/alert', 'material/alert/index', 'el-icon-warning', 3),

('公告管理', 'announcement', 'menu', 0, '/announcement', 'Layout', 'el-icon-bell', 5),
('公告列表', 'announcement:list', 'menu', 17, '/announcement/list', 'announcement/list/index', 'el-icon-s-promotion', 1),

('日常管理', 'daily', 'menu', 0, '/daily', 'Layout', 'el-icon-clipboard', 6),
('日常检查', 'daily:check', 'menu', 19, '/daily/check', 'daily/check/index', 'el-icon-search', 1),
('补货记录', 'daily:restock', 'menu', 19, '/daily/restock', 'daily/restock/index', 'el-icon-refresh', 2),

('数据统计', 'statistics', 'menu', 0, '/statistics', 'Layout', 'el-icon-pie-chart', 7),
('耗材统计', 'statistics:material', 'menu', 22, '/statistics/material', 'statistics/material/index', 'el-icon-s-marketing', 1),
('实验室统计', 'statistics:lab', 'menu', 22, '/statistics/lab', 'statistics/lab/index', 'el-icon-office-building', 2),
('大屏展示', 'statistics:dashboard', 'menu', 22, '/statistics/dashboard', 'statistics/dashboard/index', 'el-icon-monitor', 3),

('日志管理', 'log', 'menu', 0, '/log', 'Layout', 'el-icon-notebook-2', 8),
('操作日志', 'log:operation', 'menu', 26, '/log/operation', 'log/operation/index', 'el-icon-document', 1);

-- 插入角色权限关联（管理员拥有所有权限）
INSERT INTO role_permission (role_id, permission_id)
SELECT 1, id FROM permission;

-- 实验室管理员权限
INSERT INTO role_permission (role_id, permission_id) VALUES 
(2, 5), (2, 6), (2, 7), (2, 8),
(2, 9), (2, 10), (2, 11), (2, 12),
(2, 13), (2, 14), (2, 15), (2, 16),
(2, 17), (2, 18),
(2, 19), (2, 20), (2, 21),
(2, 22), (2, 23), (2, 24), (2, 25),
(2, 26), (2, 27);

-- 研究员权限
INSERT INTO role_permission (role_id, permission_id) VALUES 
(3, 5), (3, 6), (3, 7), (3, 8),
(3, 9), (3, 10), (3, 11), (3, 12),
(3, 13), (3, 14), (3, 15),
(3, 17), (3, 18),
(3, 22), (3, 23), (3, 24), (3, 25);

-- 普通用户权限
INSERT INTO role_permission (role_id, permission_id) VALUES 
(4, 9), (4, 10), (4, 11),
(4, 17), (4, 18);

-- 插入一些测试数据
-- 插入设备
INSERT INTO equipment (equipment_name, equipment_code, equipment_type, model, specification, manufacturer, purchase_date, purchase_price, location, status, description) VALUES 
('高效液相色谱仪', 'EQP-2024-001', '分析仪器', 'Agilent 1260', '四元泵+DAD检测器', '安捷伦科技', '2024-01-15', 250000.00, '分析室A-01', 'available', '用于化合物分离分析'),
('气相色谱仪', 'EQP-2024-002', '分析仪器', 'Shimadzu GC-2010', 'FID检测器', '岛津制作所', '2024-02-20', 180000.00, '分析室A-02', 'available', '用于挥发性有机物分析'),
('紫外可见分光光度计', 'EQP-2024-003', '分析仪器', 'PerkinElmer Lambda 365', '190-1100nm', '珀金埃尔默', '2024-03-10', 85000.00, '分析室B-01', 'available', '用于物质定量分析'),
('电子天平', 'EQP-2024-004', '称量仪器', 'Mettler Toledo ME204E', '0.1mg精度', '梅特勒托利多', '2024-01-05', 12000.00, '称量室-01', 'available', '精密称量用'),
('恒温培养箱', 'EQP-2024-005', '培养设备', 'Thermo Scientific 3111', 'CO2培养箱', '赛默飞世尔', '2024-02-28', 45000.00, '培养室-01', 'available', '细胞培养用');

-- 插入材料
INSERT INTO material (material_name, material_code, material_type, specification, unit, stock_quantity, min_stock, max_stock, is_hazardous, hazardous_level, storage_condition, description) VALUES 
('乙醇', 'MAT-2024-001', '有机溶剂', '分析纯 500ml', '瓶', 50, 20, 200, 1, '易燃', '阴凉通风处，远离火源', '常用有机溶剂'),
('甲醇', 'MAT-2024-002', '有机溶剂', '色谱纯 4L', '瓶', 15, 10, 50, 1, '有毒', '阴凉通风处', 'HPLC流动相用'),
('乙腈', 'MAT-2024-003', '有机溶剂', '色谱纯 4L', '瓶', 8, 10, 40, 1, '有毒', '阴凉通风处', 'HPLC流动相用'),
('磷酸盐缓冲液', 'MAT-2024-004', '缓冲试剂', 'pH 7.4 0.01M', '瓶', 25, 10, 100, 0, NULL, '4℃冷藏', '常用缓冲液'),
('一次性手套', 'MAT-2024-005', '防护用品', '中号 无粉', '盒', 30, 20, 100, 0, NULL, '干燥通风处', '实验防护用'),
('移液枪头', 'MAT-2024-006', '实验耗材', '1000ul', '盒', 12, 10, 50, 0, NULL, '干燥处', '移液枪配套使用'),
('离心管', 'MAT-2024-007', '实验耗材', '1.5ml', '包', 20, 15, 100, 0, NULL, '干燥处', '样品离心用'),
('浓硫酸', 'MAT-2024-008', '化学试剂', '分析纯 98%', '瓶', 5, 3, 10, 1, '强腐蚀', '阴凉通风处，单独存放', '强腐蚀性试剂');

-- 插入公告
INSERT INTO announcement (title, content, author_id, priority) VALUES 
('关于实验室安全检查的通知', '为确保实验室安全，定于本周五下午2:00进行全实验室安全检查，请各实验室提前做好准备工作。', 1, 'high'),
('新设备培训通知', '新购置的高效液相色谱仪已安装调试完成，定于下周三上午9:00在分析室A进行设备操作培训，请相关人员准时参加。', 2, 'normal'),
('假期实验室安排', '国庆假期期间，实验室将安排值班人员，如需使用设备请提前预约。祝大家节日快乐！', 1, 'low');

-- 插入项目
INSERT INTO project (project_name, project_code, project_type, description, start_date, end_date, status, progress, manager_id) VALUES 
('新型抗癌药物的合成与活性研究', 'PRJ-2024-001', '国家级项目', '本项目旨在合成一系列新型靶向抗癌药物，并对其体外抗肿瘤活性进行评价。', '2024-01-01', '2026-12-31', 'ongoing', 35, 3),
('环境中微塑料的检测方法研究', 'PRJ-2024-002', '省部级项目', '开发高效的微塑料分离检测方法，用于环境水样中微塑料的定性定量分析。', '2024-03-01', '2025-12-31', 'ongoing', 20, 3),
('天然产物中活性成分的分离纯化', 'PRJ-2024-003', '横向项目', '从药用植物中分离纯化具有生物活性的天然化合物，为新药开发提供先导化合物。', '2024-02-15', '2024-12-31', 'completed', 100, 2);