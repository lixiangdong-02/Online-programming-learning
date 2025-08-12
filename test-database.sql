-- 测试数据库连接和表结构
USE ai_learning_assistant;

-- 检查表是否存在
SHOW TABLES;

-- 检查users表结构
DESCRIBE users;

-- 检查是否有数据
SELECT COUNT(*) as user_count FROM users;

-- 检查测试用户
SELECT * FROM users WHERE username IN ('admin', 'testuser');

-- 测试插入新用户
INSERT INTO users (username, password, email, register_time, is_deleted) 
VALUES ('test_insert', 'test123', 'test@test.com', NOW(), 0);

-- 验证插入
SELECT * FROM users WHERE username = 'test_insert';

-- 清理测试数据
DELETE FROM users WHERE username = 'test_insert'; 