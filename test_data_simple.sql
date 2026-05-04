-- 简化测试数据脚本
-- 请先在前端注册以下账号：
-- 用户名: zhangsan, 密码: 123456, 昵称: 张三, 手机: 13800138001
-- 用户名: lisi, 密码: 123456, 昵称: 李四, 手机: 13800138002
-- 用户名: wangwu, 密码: 123456, 昵称: 王五, 手机: 13800138003

-- 然后运行此脚本插入商品数据
USE campus_trade;

-- 假设注册后的用户ID分别是 2, 3, 4
-- 如果不是，请根据实际ID修改下面的user_id

-- 数码产品（分类ID=1）
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(2, 1, 'iPhone 13 Pro 256G', '9成新，无磕碰，电池健康度95%，配原装充电器和数据线。因换新机出售。', '["/uploads/phone.jpg"]', 3999.00, 1, 'ON_SALE', 156),
(2, 1, '小米笔记本Pro 14', '用了一年，i5处理器，16G内存，512G固态。性能良好，适合办公学习。', '["/uploads/laptop.jpg"]', 3200.00, 1, 'ON_SALE', 89),
(3, 1, 'AirPods Pro 2代', '全新未拆封，抽奖所得，已有耳机不需要。支持主动降噪。', '["/uploads/airpods.jpg"]', 1499.00, 0, 'ON_SALE', 234),
(2, 1, 'iPad Air 5 64G', '8成新，屏幕完美无划痕，配妙控键盘和Apple Pencil 2。', '["/uploads/ipad.jpg"]', 3500.00, 1, 'ON_SALE', 178);

-- 图书教材（分类ID=2）
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(3, 2, '高等数学教材（上下册）', '同济大学第七版，9成新，无笔记无划线。', '["/uploads/math.jpg"]', 35.00, 1, 'ON_SALE', 67),
(3, 2, '英语四级真题详解', '星火英语，2024版，只做了一套题，其他全新。', '["/uploads/english.jpg"]', 20.00, 0, 'ON_SALE', 45),
(2, 2, '数据结构与算法分析', 'C语言描述，经典教材，有少量笔记标注。', '["/uploads/algorithm.jpg"]', 28.00, 1, 'ON_SALE', 92),
(4, 2, '线性代数辅导讲义', '李永乐考研数学，全新未使用。', '["/uploads/linear.jpg"]', 25.00, 0, 'ON_SALE', 38);

-- 生活用品（分类ID=3）
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(4, 3, '宿舍小风扇', 'USB充电，静音设计，夏天必备。用了一个夏天，功能正常。', '["/uploads/fan.jpg"]', 15.00, 1, 'ON_SALE', 56),
(2, 3, '台灯护眼灯', '飞利浦品牌，三档调光，保护视力。毕业清仓。', '["/uploads/lamp.jpg"]', 80.00, 1, 'ON_SALE', 123),
(3, 3, '保温杯', '膳魔师，500ml，保温效果好，9成新。', '["/uploads/cup.jpg"]', 60.00, 0, 'ON_SALE', 78),
(4, 3, '床上小桌板', '可折叠，适合在床上用笔记本或吃饭。', '["/uploads/table.jpg"]', 25.00, 1, 'ON_SALE', 34);

-- 服装鞋包（分类ID=4）
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(2, 4, 'Nike运动鞋 42码', '正品，穿过3次，几乎全新。黑白配色，百搭。', '["/uploads/nike.jpg"]', 280.00, 1, 'ON_SALE', 145),
(3, 4, '双肩包', 'Adidas三叶草，容量大，适合装书和电脑。', '["/uploads/bag.jpg"]', 120.00, 1, 'ON_SALE', 89),
(4, 4, '冬季羽绒服', '优衣库，M码，深蓝色，保暖效果好。', '["/uploads/coat.jpg"]', 200.00, 1, 'ON_SALE', 67),
(2, 4, '帆布鞋 39码', '匡威经典款，女款，白色，8成新。', '["/uploads/shoes.jpg"]', 150.00, 0, 'ON_SALE', 98);

-- 运动器材（分类ID=5）
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(4, 5, '篮球', 'Spalding斯伯丁，室内外两用，9成新。', '["/uploads/basketball.jpg"]', 80.00, 1, 'ON_SALE', 112),
(3, 5, '瑜伽垫', 'Keep品牌，10mm加厚，带收纳袋。', '["/uploads/yoga.jpg"]', 45.00, 1, 'ON_SALE', 56),
(2, 5, '哑铃一对', '5kg*2，可调节重量，适合宿舍健身。', '["/uploads/dumbbell.jpg"]', 60.00, 0, 'ON_SALE', 78),
(4, 5, '羽毛球拍', 'YONEX尤尼克斯，碳素材质，配球包。', '["/uploads/badminton.jpg"]', 180.00, 1, 'ON_SALE', 134);

-- 其他（分类ID=6）
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(2, 6, '自行车', '捷安特山地车，7成新，骑行流畅。毕业甩卖。', '["/uploads/bike.jpg"]', 350.00, 1, 'ON_SALE', 189),
(3, 6, '吉他', '民谣吉他，41寸，适合初学者，配教材和调音器。', '["/uploads/guitar.jpg"]', 280.00, 1, 'ON_SALE', 145),
(4, 6, '多肉植物', '5盆打包出售，好养活，装饰宿舍。', '["/uploads/plant.jpg"]', 30.00, 0, 'ON_SALE', 67),
(2, 6, '电动剃须刀', '飞利浦，全身水洗，充电式。', '["/uploads/shaver.jpg"]', 120.00, 1, 'ON_SALE', 89);

-- 插入轮播图（使用占位图）
INSERT INTO `carousel` (`image_url`, `link_url`, `sort`, `status`) VALUES
('/uploads/banner1.jpg', '/', 1, 1),
('/uploads/banner2.jpg', '/', 2, 1),
('/uploads/banner3.jpg', '/', 3, 1);

-- 插入公告
INSERT INTO `announcement` (`title`, `content`) VALUES
('欢迎使用校园闲置交易平台', '让闲置流动起来，让资源更好地利用！'),
('交易安全提示', '请在校园内当面交易，注意保护个人信息安全。'),
('平台使用规范', '禁止发布违规商品，文明交易，诚信为本。');
