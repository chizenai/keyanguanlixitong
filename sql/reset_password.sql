-- 重置所有用户密码为 123456
-- 使用正确的BCrypt加密格式

USE lab_management;

-- 更新密码为 BCrypt 加密的 "123456"
UPDATE user SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH' WHERE id = 1;
UPDATE user SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH' WHERE id = 2;
UPDATE user SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH' WHERE id = 3;

-- 验证更新结果
SELECT id, username, real_name, LEFT(password, 30) as password_preview FROM user;