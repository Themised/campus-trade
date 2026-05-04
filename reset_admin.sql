-- 重置管理员密码
USE campus_trade;

-- 删除旧的管理员账号
DELETE FROM `user` WHERE username = 'admin';

-- 插入新的管理员账号
-- 用户名: admin
-- 密码: admin123
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`, `can_publish`) VALUES
('admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '管理员', 'ADMIN', 'NORMAL', 1);

-- 验证插入结果
SELECT id, username, nickname, role FROM `user` WHERE username = 'admin';
