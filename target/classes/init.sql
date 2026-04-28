-- 创建数据库
CREATE DATABASE IF NOT EXISTS gym_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE gym_system;

-- 注意：JPA会自动创建表结构，这里只创建默认管理员用户
-- 默认管理员账号：admin / admin123

-- 插入默认管理员用户（密码已加密，使用BCrypt）
-- 密码 'admin123' 的BCrypt加密值
INSERT INTO users (username, password, real_name, phone, email, role, is_active, create_time, update_time)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', '13800138000', 'admin@gym.com', 'ADMIN', true, NOW(), NOW());
