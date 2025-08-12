# 前后端连接测试说明

## 已修复的问题

1. **跨域问题**: 添加了 `CorsConfig.java` 配置类
2. **代理配置**: 在 `vite.config.js` 中添加了代理配置
3. **请求工具**: 创建了 `request.js` 统一处理API请求
4. **API路径**: 修正了前端API请求路径

## 测试步骤

### 1. 启动后端服务
```bash
cd back
mvn spring-boot:run
```
后端将在 http://localhost:8080 启动

### 2. 启动前端服务
```bash
cd front_demo
npm run dev
```
前端将在 http://localhost:5173 启动

### 3. 测试连接
1. 访问 http://localhost:5173
2. 点击"测试连接"按钮
3. 查看测试结果

### 4. 测试登录注册
1. 访问 http://localhost:5173/user/login
2. 尝试注册新用户
3. 尝试登录

## 配置说明

### 后端配置
- 端口: 8080
- 数据库: MySQL (ai_learning_assistant)
- CORS: 已配置允许所有来源

### 前端配置
- 端口: 5173 (默认)
- 代理: /api -> http://localhost:8080
- 请求工具: 统一使用 request.js

## 可能的问题排查

1. **后端启动失败**: 检查数据库连接配置
2. **前端无法访问**: 检查代理配置和端口
3. **CORS错误**: 确认后端CORS配置已生效
4. **数据库连接**: 确保MySQL服务运行且数据库存在 