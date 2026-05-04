-- 方案：通过注册创建管理员账号
USE campus_trade;

-- 步骤1: 先删除旧的admin账号（如果存在）
DELETE FROM `user` WHERE username = 'admin';

-- 步骤2: 请在前端注册一个账号
-- 用户名: admintest
-- 密码: 123456
-- 昵称: 测试管理员
-- 手机: 13900000000

-- 步骤3: 注册完成后，运行下面的SQL将该账号改为管理员
-- UPDATE `user` SET username = 'admin', role = 'ADMIN' WHERE username = 'admintest';

-- 或者，如果你想保留admintest账号，可以直接把它设为管理员
-- UPDATE `user` SET role = 'ADMIN' WHERE username = 'admintest';
