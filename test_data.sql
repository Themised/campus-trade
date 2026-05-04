-- 测试数据脚本
USE campus_trade;

-- 插入测试用户（密码都是：123456）
INSERT INTO `user` (`username`, `password`, `nickname`, `phone`, `email`, `role`, `status`, `can_publish`, `intro`) VALUES
('zhangsan', '$2a$10$YQ0JZ5Z5Z5Z5Z5Z5Z5Z5ZuN5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z', '张三', '13800138001', 'zhangsan@campus.com', 'USER', 'NORMAL', 1, '大三学生，喜欢数码产品'),
('lisi', '$2a$10$YQ0JZ5Z5Z5Z5Z5Z5Z5Z5ZuN5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z', '李四', '13800138002', 'lisi@campus.com', 'USER', 'NORMAL', 1, '爱读书的文艺青年'),
('wangwu', '$2a$10$YQ0JZ5Z5Z5Z5Z5Z5Z5Z5ZuN5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z5Z', '王五', '13800138003', 'wangwu@campus.com', 'USER', 'NORMAL', 1, '运动达人，篮球爱好者');

-- 插入测试商品
-- 数码产品
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(2, 1, 'iPhone 13 Pro 256G', '9成新，无磕碰，电池健康度95%，配原装充电器和数据线。因换新机出售。', '["https://picsum.photos/400/400?random=1"]', 3999.00, 1, 'ON_SALE', 156),
(2, 1, '小米笔记本Pro 14', '用了一年，i5处理器，16G内存，512G固态。性能良好，适合办公学习。', '["https://picsum.photos/400/400?random=2"]', 3200.00, 1, 'ON_SALE', 89),
(3, 1, 'AirPods Pro 2代', '全新未拆封，抽奖所得，已有耳机不需要。支持主动降噪。', '["https://picsum.photos/400/400?random=3"]', 1499.00, 0, 'ON_SALE', 234),
(2, 1, 'iPad Air 5 64G', '8成新，屏幕完美无划痕，配妙控键盘和Apple Pencil 2。', '["https://picsum.photos/400/400?random=4"]', 3500.00, 1, 'ON_SALE', 178);

-- 图书教材
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(3, 2, '高等数学教材（上下册）', '同济大学第七版，9成新，无笔记无划线。', '["https://picsum.photos/400/400?random=5"]', 35.00, 1, 'ON_SALE', 67),
(3, 2, '英语四级真题详解', '星火英语，2024版，只做了一套题，其他全新。', '["https://picsum.photos/400/400?random=6"]', 20.00, 0, 'ON_SALE', 45),
(2, 2, '数据结构与算法分析', 'C语言描述，经典教材，有少量笔记标注。', '["https://picsum.photos/400/400?random=7"]', 28.00, 1, 'ON_SALE', 92),
(4, 2, '线性代数辅导讲义', '李永乐考研数学，全新未使用。', '["https://picsum.photos/400/400?random=8"]', 25.00, 0, 'ON_SALE', 38);

-- 生活用品
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(4, 3, '宿舍小风扇', 'USB充电，静音设计，夏天必备。用了一个夏天，功能正常。', '["https://picsum.photos/400/400?random=9"]', 15.00, 1, 'ON_SALE', 56),
(2, 3, '台灯护眼灯', '飞利浦品牌，三档调光，保护视力。毕业清仓。', '["https://picsum.photos/400/400?random=10"]', 80.00, 1, 'ON_SALE', 123),
(3, 3, '保温杯', '膳魔师，500ml，保温效果好，9成新。', '["https://picsum.photos/400/400?random=11"]', 60.00, 0, 'ON_SALE', 78),
(4, 3, '床上小桌板', '可折叠，适合在床上用笔记本或吃饭。', '["https://picsum.photos/400/400?random=12"]', 25.00, 1, 'ON_SALE', 34);

-- 服装鞋包
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(2, 4, 'Nike运动鞋 42码', '正品，穿过3次，几乎全新。黑白配色，百搭。', '["https://picsum.photos/400/400?random=13"]', 280.00, 1, 'ON_SALE', 145),
(3, 4, '双肩包', 'Adidas三叶草，容量大，适合装书和电脑。', '["https://picsum.photos/400/400?random=14"]', 120.00, 1, 'ON_SALE', 89),
(4, 4, '冬季羽绒服', '优衣库，M码，深蓝色，保暖效果好。', '["https://picsum.photos/400/400?random=15"]', 200.00, 1, 'ON_SALE', 67),
(2, 4, '帆布鞋 39码', '匡威经典款，女款，白色，8成新。', '["https://picsum.photos/400/400?random=16"]', 150.00, 0, 'ON_SALE', 98);

-- 运动器材
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(4, 5, '篮球', 'Spalding斯伯丁，室内外两用，9成新。', '["https://picsum.photos/400/400?random=17"]', 80.00, 1, 'ON_SALE', 112),
(3, 5, '瑜伽垫', 'Keep品牌，10mm加厚，带收纳袋。', '["https://picsum.photos/400/400?random=18"]', 45.00, 1, 'ON_SALE', 56),
(2, 5, '哑铃一对', '5kg*2，可调节重量，适合宿舍健身。', '["https://picsum.photos/400/400?random=19"]', 60.00, 0, 'ON_SALE', 78),
(4, 5, '羽毛球拍', 'YONEX尤尼克斯，碳素材质，配球包。', '["https://picsum.photos/400/400?random=20"]', 180.00, 1, 'ON_SALE', 134);

-- 其他
INSERT INTO `product` (`user_id`, `category_id`, `title`, `description`, `images`, `price`, `bargain`, `status`, `view_count`) VALUES
(2, 6, '自行车', '捷安特山地车，7成新，骑行流畅。毕业甩卖。', '["https://picsum.photos/400/400?random=21"]', 350.00, 1, 'ON_SALE', 189),
(3, 6, '吉他', '民谣吉他，41寸，适合初学者，配教材和调音器。', '["https://picsum.photos/400/400?random=22"]', 280.00, 1, 'ON_SALE', 145),
(4, 6, '多肉植物', '5盆打包出售，好养活，装饰宿舍。', '["https://picsum.photos/400/400?random=23"]', 30.00, 0, 'ON_SALE', 67),
(2, 6, '电动剃须刀', '飞利浦，全身水洗，充电式。', '["https://picsum.photos/400/400?random=24"]', 120.00, 1, 'ON_SALE', 89);

-- 插入轮播图
INSERT INTO `carousel` (`image_url`, `link_url`, `sort`, `status`) VALUES
('https://picsum.photos/1200/360?random=100', '/', 1, 1),
('https://picsum.photos/1200/360?random=101', '/', 2, 1),
('https://picsum.photos/1200/360?random=102', '/', 3, 1);

-- 插入公告
INSERT INTO `announcement` (`title`, `content`) VALUES
('欢迎使用校园闲置交易平台', '让闲置流动起来，让资源更好地利用！'),
('交易安全提示', '请在校园内当面交易，注意保护个人信息安全。'),
('平台使用规范', '禁止发布违规商品，文明交易，诚信为本。');
