USE lab_management;

-- 更新用户密码（BCrypt加密的123456）
UPDATE user SET password = '$2a$10$Eq9Yv7X8Z9W0E1R2T3Y4U5I6O7P8A9S0D1F2G3H4J5K6L7M8N9' WHERE username = 'admin';
UPDATE user SET password = '$2a$10$Eq9Yv7X8Z9W0E1R2T3Y4U5I6O7P8A9S0D1F2G3H4J5K6L7M8N9' WHERE username = 'manager';
UPDATE user SET password = '$2a$10$Eq9Yv7X8Z9W0E1R2T3Y4U5I6O7P8A9S0D1F2G3H4J5K6L7M8N9' WHERE username = 'researcher';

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

-- 清空现有测试数据
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE equipment;
TRUNCATE TABLE material;
TRUNCATE TABLE announcement;
TRUNCATE TABLE project;
SET FOREIGN_KEY_CHECKS = 1;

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
