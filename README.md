# 校园闲置物品交易系统 - 启动指南

## 项目结构
```
F:\project1\
├── database.sql          # 数据库初始化脚本
├── backend\              # SpringBoot后端
└── frontend\             # Vue前端
```

## 一、数据库配置

### 1. 创建数据库
```bash
# 使用Navicat或命令行连接MySQL
mysql -u root -p
```

### 2. 导入数据库
```bash
# 在MySQL中执行
source F:/project1/database.sql;
```

或者在Navicat中：
- 右键 -> 运行SQL文件 -> 选择 `database.sql`

### 3. 验证数据
```sql
USE campus_trade;
SHOW TABLES;  -- 应该看到10张表
SELECT * FROM user;  -- 应该有一个管理员账号
SELECT * FROM category;  -- 应该有6个默认分类
```

## 二、后端启动

### 1. 进入后端目录
```bash
cd F:/project1/backend
```

### 2. 使用IDEA打开项目
- File -> Open -> 选择 `F:\project1\backend`
- 等待Maven依赖下载完成

### 3. 配置检查
确认 `src/main/resources/application.yml` 中的数据库配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_trade?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root  # 确认密码正确
```

### 4. 启动后端
- 运行 `CampusTradeApplication.java` 主类
- 或使用Maven命令：
```bash
mvn spring-boot:run
```

### 5. 验证后端
访问：http://localhost:8080
看到Whitelabel Error Page说明后端已启动

## 三、前端启动

### 1. 进入前端目录
```bash
cd F:/project1/frontend
```

### 2. 安装依赖
```bash
npm install
# 如果速度慢，使用淘宝镜像
npm install --registry=https://registry.npmmirror.com
```

### 3. 启动前端
```bash
npm run serve
```

### 4. 访问系统
浏览器打开：http://localhost:8081

## 四、测试账号

### 管理员账号
- 用户名：`admin`
- 密码：`admin123`
- 登录后会自动跳转到管理后台

### 普通用户
需要先注册，注册后自动登录

## 五、功能测试流程

### 1. 用户端测试
1. **注册登录**
   - 访问 http://localhost:8081/register
   - 填写注册信息
   - 自动跳转到首页

2. **浏览商品**
   - 首页查看轮播图和分类
   - 点击分类筛选商品
   - 使用搜索框搜索

3. **发布商品**
   - 点击"发布"按钮
   - 填写商品信息
   - 上传图片
   - 提交发布

4. **购买商品**
   - 点击商品卡片进入详情页
   - 点击"立即购买"生成订单
   - 或点击"聊一聊"与卖家沟通

5. **聊天功能**
   - 进入聊天页面
   - 发送文字消息
   - 上传图片
   - 查看在线状态

6. **个人中心**
   - 查看我的发布
   - 管理订单
   - 查看收藏
   - 编辑个人资料

### 2. 管理员测试
1. **登录管理后台**
   - 使用admin账号登录
   - 自动跳转到 /admin

2. **数据统计**
   - 查看用户总数
   - 查看商品总数
   - 查看分类统计图表

3. **用户管理**
   - 查看所有用户
   - 封号/解封用户
   - 禁止/允许用户发布

4. **内容管理**
   - 发布/编辑/删除公告
   - 上传/管理轮播图
   - 添加/编辑商品分类

5. **订单管理**
   - 查看所有订单
   - 标记异常订单

## 六、常见问题

### 1. 后端启动失败
**问题**：数据库连接失败
**解决**：
- 检查MySQL是否启动
- 确认数据库密码是否为root
- 确认数据库 `campus_trade` 已创建

**问题**：端口8080被占用
**解决**：
- 修改 `application.yml` 中的 `server.port`
- 或关闭占用8080端口的程序

### 2. 前端启动失败
**问题**：依赖安装失败
**解决**：
```bash
# 清除缓存重新安装
npm cache clean --force
npm install
```

**问题**：端口8081被占用
**解决**：
- 修改 `vue.config.js` 中的 `devServer.port`

### 3. 图片上传失败
**问题**：上传目录不存在
**解决**：
- 确保目录存在：`F:\project1\backend\src\main\resources\static\uploads\`
- 后端会自动创建，如果失败请手动创建

### 4. WebSocket连接失败
**问题**：聊天功能无法使用
**解决**：
- 确认后端已启动
- 检查浏览器控制台WebSocket连接状态
- 确认防火墙未阻止WebSocket连接

### 5. 跨域问题
**问题**：前端请求后端接口失败
**解决**：
- 后端已配置CORS，应该不会出现
- 如果出现，检查 `CorsConfig.java` 配置

## 七、开发建议

### 1. 代码修改后
- **后端**：IDEA会自动重新编译，或手动重启
- **前端**：保存后自动热更新

### 2. 数据库修改后
- 修改实体类对应字段
- MyBatis-Plus会自动映射

### 3. 新增API接口
- 后端：Controller -> Service -> Mapper
- 前端：在 `src/api/index.js` 中添加接口方法

### 4. 新增页面
- 在 `src/views/` 创建Vue组件
- 在 `src/router/index.js` 添加路由

## 八、技术栈说明

### 后端
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.3.1
- MySQL 8.0
- JWT 0.9.1
- WebSocket
- Lombok

### 前端
- Vue 3.3.4
- Vue Router 4.2.4
- Vuex 4.1.0
- Element Plus 2.3.14
- Axios 1.5.0
- ECharts 5.4.3

## 九、项目特色

1. **清新的UI设计**
   - 渐变背景
   - 流畅动画
   - 响应式布局

2. **实时聊天**
   - WebSocket实现
   - 在线状态显示
   - 消息持久化

3. **完整的权限管理**
   - JWT认证
   - 用户/管理员角色
   - 封号/禁止发布功能

4. **数据可视化**
   - ECharts图表
   - 分类统计
   - 实时数据

## 十、联系方式

如有问题，请检查：
1. 数据库是否正常运行
2. 后端控制台是否有错误信息
3. 前端浏览器控制台是否有错误
4. 网络请求是否正常（F12 -> Network）

祝使用愉快！🎉
