# 🤖 AI 智能问答助手

基于 Spring Boot 3.2 + 智谱AI API 构建的智能问答系统，支持流式输出、JWT 用户认证、对话历史记录和 Redis 限流。

## ✨ 功能特性

| 功能 | 描述 |
|------|------|
| 🔐 用户认证 | JWT Token 登录/注册，BCrypt 密码加密 |
| 💬 智能问答 | 集成智谱AI GLM-4-Flash 模型 |
| ⚡ 流式输出 | SSE 技术实现打字机效果 |
| 📝 对话历史 | MySQL 存储，用户数据隔离 |
| 🚦 限流控制 | Redis 实现，每分钟限制5次请求 |

## 🛠 技术栈

| 技术 | 版本 |
|------|------|
| Spring Boot | 3.2.0 |
| MyBatis-Plus | 3.5.7 |
| MySQL | 8.0+ |
| Redis | 7.x |
| JWT | 0.11.5 |

## 📋 前置要求

- JDK 17+
- MySQL 8.0+
- Redis 7.x

## 🚀 快速启动

### 1. 克隆项目

```bash
git clone https://github.com/GAO-2333/ai-chat-assistant.git
cd ai-chat-assistant
2. 创建数据库
sql
CREATE DATABASE ai_assistant;
USE ai_assistant;

CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE chat_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);
3. 配置文件
创建 src/main/resources/application.properties：

properties
server.port=8081

zhipu.api.key=你的API_Key
zhipu.api.url=https://open.bigmodel.cn/api/paas/v4/chat/completions
zhipu.model=glm-4-flash

spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/ai_assistant?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8
spring.datasource.username=root
spring.datasource.password=你的MySQL密码

spring.data.redis.host=localhost
spring.data.redis.port=6379
4. 启动 Redis
bash
redis-server
5. 运行项目
bash
mvn spring-boot:run
📖 API 文档
用户模块
方法	路径	描述
POST	/api/user/register	用户注册
POST	/api/user/login	用户登录
对话模块
请求头需携带 Token：Authorization: Bearer <你的token>

方法	路径	描述
POST	/api/chat	发送消息（同步）
GET	/api/chat/stream	发送消息（流式）
GET	/api/chat/history	查询历史记录
📁 项目结构
text
src/main/java/com/example/API_demo/
├── controller/     # 控制器
├── service/        # 业务逻辑
├── mapper/         # 数据访问
├── entity/         # 实体类
├── interceptor/    # 拦截器
├── config/         # 配置类
├── utils/          # 工具类
└── annotation/     # 自定义注解
📝 技术亮点
流式输出：SSE 技术实现打字机效果

JWT 认证：无状态认证

数据隔离：用户只能查看自己的对话

Redis 限流：防止 API 滥用

BCrypt 加密：密码安全存储

👨‍💻 作者
GAO-2333