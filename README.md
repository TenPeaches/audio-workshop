# 音频工坊 (AudioWorkshop)

一个基于SpringBoot的智能音频文件分析与管理系统，提供音频文件上传、在线播放、搜索、重命名等功能。

## 技术栈

**后端**：Spring Boot 2.7.18 + MyBatis + MySQL 8.0 + JWT + BCrypt  
**前端**：HTML5 + CSS3 + JavaScript (ES6+) + Fetch API  
**测试**：JUnit 5 + RestAssured + Allure

## 核心功能

- 🎵 音频文件上传（支持点击和拖拽）
- 🔐 用户认证（JWT + BCrypt + 图形验证码）
- 🎧 在线播放（支持MP3、WAV、FLAC等格式）
- 🔍 实时搜索（关键词模糊匹配）
- 📄 分页查询
- ✏️ 文件管理（重命名、删除）
- 🛡️ 安全机制（权限控制、参数校验、异常处理）
- 🧪 接口测试（RestAssured + Allure报告）

## 快速开始

### 环境要求
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+

### 运行步骤
```bash
# 1. 创建数据库
执行 src/main/resources/db/schema.sql

# 2. 修改配置
修改 application.yml 中的数据库连接信息（默认：root/1234）

# 3. 运行项目
mvn spring-boot:run

# 4. 访问
http://localhost:8080
```

## API接口

### 用户相关
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/info` - 获取用户信息
- `GET /api/captcha/generate` - 获取验证码

### 音频文件相关
- `POST /api/audio/upload` - 上传音频文件
- `GET /api/audio/list` - 获取文件列表（分页）
- `GET /api/audio/{id}` - 获取文件详情
- `GET /api/audio/{id}/play` - 播放音频文件
- `PUT /api/audio/{id}/rename` - 重命名文件
- `DELETE /api/audio/{id}` - 删除文件

## 测试说明

### 测试覆盖
- **BaseTest**：基础测试类，提供共享环境
- **UserControllerTest**：用户接口测试
- **AudioFileControllerTest**：音频文件接口测试
- **CaptchaControllerTest**：验证码接口测试

### 运行测试
```bash
# 运行测试
mvn test

# 生成Allure报告
allure serve ./target/surefire-reports/
```

## 技术亮点

1. **MP3格式检测**：通过文件头魔数（Magic Number）准确判断
2. **统一异常处理**：@RestControllerAdvice实现全局异常处理
3. **自定义认证注解**：@RequireAuth注解实现接口权限控制
4. **文件去重机制**：基于MD5值实现文件去重
5. **在线音频播放**：支持多种格式，自动设置Content-Type
6. **实时搜索**：前端关键词模糊搜索，实时过滤
7. **拖拽上传**：支持文件拖拽，提供视觉反馈
8. **分页查询**：MySQL LIMIT分页，前端分页控件
9. **接口自动化测试**：RestAssured + JUnit 5，覆盖所有场景

## 项目结构

```
audio-workshop/
├── src/main/java/com/audio/workshop/
│   ├── annotation/          # 自定义注解
│   ├── common/              # 通用类
│   ├── config/              # 配置类
│   ├── controller/          # 控制器层
│   ├── entity/              # 实体类
│   ├── exception/           # 异常类
│   ├── interceptor/         # 拦截器
│   ├── mapper/              # Mapper接口
│   ├── service/             # 服务层
│   └── util/                # 工具类
├── src/main/resources/
│   ├── mapper/              # MyBatis XML
│   ├── db/                  # 数据库脚本
│   ├── static/              # 静态资源
│   └── application.yml      # 配置文件
└── src/test/                # 测试代码
```

## 注意事项

1. 确保MySQL服务已启动
2. 文件上传路径：`D:/code/audio-workshop/uploads`
3. JWT Token有效期：24小时
4. 支持的文件格式：MP3、WAV、FLAC、OGG、M4A等
5. 文件大小限制：100MB
6. 运行测试前确保测试数据库已创建
