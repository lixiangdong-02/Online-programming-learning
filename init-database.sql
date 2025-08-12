-- 创建数据库
CREATE DATABASE IF NOT EXISTS ai_learning_assistant CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 使用数据库
USE ai_learning_assistant;

-- 创建用户表
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `register_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `last_login` datetime NULL DEFAULT NULL,
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- 插入测试用户
INSERT INTO `users` (`username`, `password`, `email`, `register_time`, `is_deleted`) VALUES
('admin', 'admin123', 'admin@example.com', NOW(), 0),
('testuser', 'testpass', 'test@example.com', NOW(), 0)
ON DUPLICATE KEY UPDATE `password` = VALUES(`password`);

-- 显示表结构
DESCRIBE users;

-- 显示测试数据
SELECT * FROM users; 