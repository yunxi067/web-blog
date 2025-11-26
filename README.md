# Demo - 个人云空间系统

一个基于 Spring MVC + MyBatis 的个人云存储 Web 应用，提供文件存储、分享和社交功能。

## 技术栈

| 类别 | 技术 |
|------|------|
| 后端框架 | Spring MVC 6.1.6 |
| 持久层 | MyBatis 3.5.16 |
| 数据库 | MySQL |
| 连接池 | HikariCP 5.1.0 |
| 视图层 | JSP + JSTL |
| 构建工具 | Maven |
| JDK 版本 | Java 11+ |

## 功能模块

### 用户模块
- 用户注册与登录
- 个人信息管理
- 身份认证过滤

### 空间模块
- 个人存储空间管理
- 空间容量扩容申请
- 空间信息展示

### 文件模块
- 文件上传与下载
- 文件管理（增删改查）
- 文件在线预览
- 文件公开分享

### 社交模块
- 用户关注/取消关注
- 关注列表查看
- 发现公开文件
- 热门内容浏览

### 通知模块
- 系统通知
- 消息列表

### 管理后台
- 管理员仪表盘
- 扩容申请审批

## 项目结构

```
src/main/java/com/itzhihao/demo/
├── controller/          # 控制器层
│   ├── advice/          # 全局异常处理
│   ├── AdminController.java
│   ├── ExploreController.java
│   ├── FileController.java
│   ├── FollowController.java
│   ├── HomeController.java
│   ├── HotController.java
│   ├── NotificationController.java
│   ├── SpaceApplyController.java
│   ├── SpaceController.java
│   └── UserController.java
├── filter/              # 过滤器
│   └── AuthFilter.java
├── mapper/              # MyBatis Mapper 接口
├── model/               # 实体类
├── service/             # 业务逻辑层
│   ├── impl/            # 服务实现
│   └── exception/       # 自定义异常
```

## 快速开始

### 环境要求
- JDK 11 或更高版本
- Maven 3.6+
- MySQL 8.0+
- Tomcat 10+ (支持 Jakarta EE)

### 配置数据库
1. 创建 MySQL 数据库
2. 修改 `src/main/resources/` 中的数据库配置

### 构建与运行
```bash
# 编译项目
mvn clean compile

# 打包
mvn package

# 部署 WAR 包到 Tomcat
```

### 访问地址
- 首页: `http://localhost:8080/demo/`
- 登录: `http://localhost:8080/demo/user/login`
- 注册: `http://localhost:8080/demo/user/register`

## 许可证

MIT License