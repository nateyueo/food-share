# 🍜 基于 Java 的食品分享平台 — AI 执行项目总策划

> **本文档面向 AI 代理执行**。你是项目的全栈开发者，请严格按照本文档的架构、数据库设计、模块划分、接口规范完整实现所有代码。不要省略任何模块，不要自行简化功能。

---

目前这台主机的环境配置如下：



 系统:

  - Windows 11

  Java / Maven:

  - 默认 Java: 17

  - JAVA_HOME: C:\Program Files\Microsoft\jdk-17.0.18.8-hotspot

  - java.exe: C:\Program Files\Microsoft\jdk-17.0.18.8-hotspot\bin\java.exe

    

  - Java 版本: openjdk 17.0.18 LTS

  - E:\JDK\apache-maven-3.9.12-bin\apache-maven-3.9.12

  - E:\JDK\apache-maven-3.9.12-bin\apache-maven-3.9.12\bin\mvn.cmd

  - Maven 版本: 3.9.12

  补充:

  - 机器里还有旧版 Java 8:
  - E:\JDK\jdk1.8.0_65\bin\java.exe
  - 以及旧的maven 3.3.9
  - 但当前默认环境是 Java 17，写新项目优先按 Java 17 使用。

  Node / npm:

  - node.exe: C:\Program Files\nodejs\node.exe
  - npm.cmd: C:\Program Files\nodejs\npm.cmd
  - Node 版本: v22.16.0
  - npm 版本: 11.4.2

  Docker:

  - docker.exe: C:\Program Files\Docker\Docker\resources\bin\docker.exe
  - docker-compose.exe: C:\Program Files\Docker\Docker\resources\bin\docker-compose.exe
  - Docker 版本: 29.2.0
  - Docker Compose 版本: v5.0.2

  Spring / Vue 说明:

  - Spring Boot 不是全局单独安装目录的用法，通常由 Maven 依赖管理。
  - Vue 不是全局单独安装目录的用法，通常由 npm 依赖管理。
  - 这台机器已经具备运行 Spring Boot 项目所需的 Java + Maven。
  - 这台机器已经具备运行 Vue / Vite 项目所需的 Node + npm。

  Redis:

  - 本机可通过 Docker 使用 Redis



## 一、项目概述

| 项目名称 | 基于 Java 的食品分享平台（FoodShare） |
|----------|--------------------------------------|
| 学生姓名 | 石力玮 |
| 技术栈   | Spring Boot 3 + Vue 3 + MySQL 8 + Redis 7 + MyBatis-Plus |
| 部署方式 | 前后端分离，后端 Jar 包 + 前端 Nginx 静态部署 |
| 参考项目 | 见第二节 |

### 项目目标
构建一个集食谱分享、美食评价、社区交流于一体的综合性食品分享平台，支持：
- 用户注册/登录/个人中心
- 食品/食谱内容发布与管理
- 分类浏览与关键词搜索
- 点赞、收藏、评论互动
- 管理员后台审核与数据统计

---

## 二、参考项目（GitHub 借鉴）

以下项目供 AI 参考实现思路，不直接复制代码：

| 项目 | 地址 | 借鉴点 |
|------|------|--------|
| sky-take-out | https://github.com/shuhongfan/sky-take-out | 后端分层架构、JWT鉴权、OSS文件上传 |
| hmdp (黑马点评) | https://github.com/YuDaChao/hmdp | Redis缓存方案、点赞/收藏实现 |
| ruoyi-vue | https://github.com/yangzongzhuan/RuoYi-Vue | 管理后台权限设计、代码生成器思路 |
| vue3-elm | https://github.com/bailicangdu/vue3-elm | Vue3 前端结构、组件拆分方式 |

---

## 三、系统架构

### 3.1 整体架构图（文字描述，请 AI 按此实现）

```
┌─────────────────────────────────────────────────────┐
│                    前端 (Vue 3)                       │
│   用户端 H5/PC    +    管理员后台                     │
│   Vue3 + Vite + Element-Plus + Pinia + Axios         │
└───────────────────┬─────────────────────────────────┘
                    │ HTTP/REST API
                    ▼
┌─────────────────────────────────────────────────────┐
│              后端 Spring Boot 3                       │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐  │
│  │ 用户模块  │ │ 食品模块  │ │ 互动模块  │ │管理模块│  │
│  │  User    │ │   Food   │ │ Interact │ │ Admin  │  │
│  └──────────┘ └──────────┘ └──────────┘ └────────┘  │
│  ┌─────────────────────────────────────────────────┐ │
│  │        公共层: JWT + 统一返回 + 全局异常          │ │
│  └─────────────────────────────────────────────────┘ │
└───────────┬──────────────────────┬──────────────────┘
            │                      │
     ┌──────▼──────┐        ┌──────▼──────┐
     │   MySQL 8   │        │   Redis 7   │
     │  主数据存储  │        │  缓存/限流   │
     └─────────────┘        └─────────────┘
                                    │
                             ┌──────▼──────┐
                             │  本地/OSS   │
                             │  图片存储   │
                             └─────────────┘
```

### 3.2 后端项目结构

```
food-share-backend/
├── src/main/java/com/foodshare/
│   ├── FoodShareApplication.java          # 启动类
│   ├── common/
│   │   ├── R.java                         # 统一返回结果
│   │   ├── ResultCode.java                # 状态码枚举
│   │   ├── GlobalExceptionHandler.java    # 全局异常
│   │   └── PageResult.java                # 分页结果封装
│   ├── config/
│   │   ├── MybatisPlusConfig.java         # MP分页插件
│   │   ├── RedisConfig.java               # Redis序列化配置
│   │   ├── SwaggerConfig.java             # 接口文档
│   │   ├── WebMvcConfig.java              # 跨域配置
│   │   └── JwtConfig.java                 # JWT配置
│   ├── interceptor/
│   │   └── JwtInterceptor.java            # JWT拦截器
│   ├── utils/
│   │   ├── JwtUtil.java                   # JWT工具类
│   │   ├── RedisUtil.java                 # Redis工具类
│   │   ├── FileUtil.java                  # 文件上传工具
│   │   └── MD5Util.java                   # 密码加密
│   ├── module/
│   │   ├── user/
│   │   │   ├── controller/UserController.java
│   │   │   ├── service/UserService.java
│   │   │   ├── service/impl/UserServiceImpl.java
│   │   │   ├── mapper/UserMapper.java
│   │   │   ├── entity/User.java
│   │   │   └── dto/ vo/                   # 请求/响应对象
│   │   ├── food/
│   │   │   ├── controller/FoodController.java
│   │   │   ├── service/FoodService.java
│   │   │   ├── service/impl/FoodServiceImpl.java
│   │   │   ├── mapper/FoodMapper.java
│   │   │   ├── entity/Food.java
│   │   │   └── dto/ vo/
│   │   ├── category/
│   │   │   └── (同上结构)
│   │   ├── comment/
│   │   │   └── (同上结构)
│   │   ├── like/
│   │   │   └── (同上结构)
│   │   ├── collect/
│   │   │   └── (同上结构)
│   │   └── admin/
│   │       └── (同上结构)
│   └── mapper/xml/                        # MyBatis XML映射文件
├── src/main/resources/
│   ├── application.yml                    # 主配置
│   ├── application-dev.yml                # 开发环境
│   └── mapper/                            # XML SQL文件
└── pom.xml
```

### 3.3 前端项目结构

```
food-share-frontend/
├── src/
│   ├── main.js
│   ├── App.vue
│   ├── router/index.js                    # 路由配置
│   ├── stores/                            # Pinia状态管理
│   │   ├── user.js                        # 用户状态
│   │   └── app.js                         # 全局状态
│   ├── api/                               # 接口封装
│   │   ├── request.js                     # axios封装（含JWT）
│   │   ├── user.js
│   │   ├── food.js
│   │   └── admin.js
│   ├── views/
│   │   ├── home/HomePage.vue              # 首页
│   │   ├── food/
│   │   │   ├── FoodList.vue               # 食品列表
│   │   │   ├── FoodDetail.vue             # 食品详情
│   │   │   └── FoodPublish.vue            # 发布食品
│   │   ├── user/
│   │   │   ├── Login.vue
│   │   │   ├── Register.vue
│   │   │   └── UserCenter.vue             # 个人中心
│   │   └── admin/
│   │       ├── Dashboard.vue              # 数据看板
│   │       ├── FoodManage.vue             # 食品审核
│   │       └── UserManage.vue             # 用户管理
│   └── components/
│       ├── FoodCard.vue                   # 食品卡片组件
│       ├── CommentList.vue                # 评论组件
│       └── ImageUpload.vue                # 图片上传组件
├── vite.config.js
└── package.json
```

---

## 四、数据库设计（MySQL 8）

> **数据库名**：`food_share_db`
> **字符集**：`utf8mb4`
> **排序规则**：`utf8mb4_unicode_ci`

### 4.1 完整建表 SQL

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS food_share_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE food_share_db;

-- ============================================================
-- 1. 用户表
-- ============================================================
CREATE TABLE `user` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`     VARCHAR(32)  NOT NULL COMMENT '用户名',
  `password`     VARCHAR(64)  NOT NULL COMMENT '密码(MD5加密)',
  `nickname`     VARCHAR(32)  DEFAULT NULL COMMENT '昵称',
  `avatar`       VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `email`        VARCHAR(64)  DEFAULT NULL COMMENT '邮箱',
  `phone`        VARCHAR(16)  DEFAULT NULL COMMENT '手机号',
  `gender`       TINYINT      DEFAULT 0 COMMENT '性别:0未知 1男 2女',
  `bio`          VARCHAR(200) DEFAULT NULL COMMENT '个人简介',
  `role`         TINYINT      NOT NULL DEFAULT 0 COMMENT '角色:0普通用户 1管理员',
  `status`       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0禁用 1正常',
  `food_count`   INT          DEFAULT 0 COMMENT '发布食品数',
  `follow_count` INT          DEFAULT 0 COMMENT '关注数',
  `fans_count`   INT          DEFAULT 0 COMMENT '粉丝数',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB COMMENT='用户表';

-- ============================================================
-- 2. 食品分类表
-- ============================================================
CREATE TABLE `category` (
  `id`          INT          NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name`        VARCHAR(32)  NOT NULL COMMENT '分类名称',
  `icon`        VARCHAR(255) DEFAULT NULL COMMENT '分类图标URL',
  `sort`        INT          DEFAULT 0 COMMENT '排序权重(越大越靠前)',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0禁用 1启用',
  `parent_id`   INT          DEFAULT 0 COMMENT '父分类ID,0为顶级',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='食品分类表';

-- ============================================================
-- 3. 食品/食谱主表
-- ============================================================
CREATE TABLE `food` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '食品ID',
  `user_id`       BIGINT       NOT NULL COMMENT '发布者ID',
  `category_id`   INT          NOT NULL COMMENT '分类ID',
  `title`         VARCHAR(100) NOT NULL COMMENT '标题',
  `cover`         VARCHAR(255) DEFAULT NULL COMMENT '封面图URL',
  `description`   VARCHAR(500) DEFAULT NULL COMMENT '简介',
  `content`       TEXT         DEFAULT NULL COMMENT '详细内容/做法',
  `ingredients`   TEXT         DEFAULT NULL COMMENT '食材(JSON格式)',
  `cook_time`     INT          DEFAULT NULL COMMENT '烹饪时长(分钟)',
  `difficulty`    TINYINT      DEFAULT 1 COMMENT '难度:1简单 2中等 3困难',
  `view_count`    INT          DEFAULT 0 COMMENT '浏览量',
  `like_count`    INT          DEFAULT 0 COMMENT '点赞数',
  `collect_count` INT          DEFAULT 0 COMMENT '收藏数',
  `comment_count` INT          DEFAULT 0 COMMENT '评论数',
  `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态:0待审核 1已发布 2已拒绝 3已下架',
  `is_top`        TINYINT      DEFAULT 0 COMMENT '是否置顶:0否 1是',
  `tags`          VARCHAR(255) DEFAULT NULL COMMENT '标签(逗号分隔)',
  `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`),
  FULLTEXT KEY `ft_title_desc` (`title`, `description`) WITH PARSER ngram
) ENGINE=InnoDB COMMENT='食品/食谱表';

-- ============================================================
-- 4. 食品图片表（一个食品可多张图片）
-- ============================================================
CREATE TABLE `food_image` (
  `id`        BIGINT       NOT NULL AUTO_INCREMENT,
  `food_id`   BIGINT       NOT NULL COMMENT '关联食品ID',
  `url`       VARCHAR(255) NOT NULL COMMENT '图片URL',
  `sort`      INT          DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`id`),
  KEY `idx_food_id` (`food_id`)
) ENGINE=InnoDB COMMENT='食品图片表';

-- ============================================================
-- 5. 评论表（支持二级评论）
-- ============================================================
CREATE TABLE `comment` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `food_id`     BIGINT       NOT NULL COMMENT '食品ID',
  `user_id`     BIGINT       NOT NULL COMMENT '评论者ID',
  `parent_id`   BIGINT       DEFAULT 0 COMMENT '父评论ID,0为顶级评论',
  `reply_user_id` BIGINT     DEFAULT NULL COMMENT '被回复的用户ID',
  `content`     VARCHAR(500) NOT NULL COMMENT '评论内容',
  `like_count`  INT          DEFAULT 0 COMMENT '点赞数',
  `status`      TINYINT      DEFAULT 1 COMMENT '状态:0隐藏 1正常',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_food_id` (`food_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB COMMENT='评论表';

-- ============================================================
-- 6. 点赞表（食品点赞 + 评论点赞）
-- ============================================================
CREATE TABLE `like_record` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT   NOT NULL COMMENT '点赞用户ID',
  `target_id`   BIGINT   NOT NULL COMMENT '目标ID(食品ID或评论ID)',
  `target_type` TINYINT  NOT NULL COMMENT '目标类型:1食品 2评论',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`, `target_id`, `target_type`)
) ENGINE=InnoDB COMMENT='点赞记录表';

-- ============================================================
-- 7. 收藏表
-- ============================================================
CREATE TABLE `collect_record` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT   NOT NULL COMMENT '收藏用户ID',
  `food_id`     BIGINT   NOT NULL COMMENT '食品ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_food` (`user_id`, `food_id`)
) ENGINE=InnoDB COMMENT='收藏记录表';

-- ============================================================
-- 8. 关注表
-- ============================================================
CREATE TABLE `follow` (
  `id`            BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT   NOT NULL COMMENT '关注者ID',
  `follow_user_id` BIGINT  NOT NULL COMMENT '被关注者ID',
  `create_time`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_follow` (`user_id`, `follow_user_id`)
) ENGINE=InnoDB COMMENT='关注关系表';

-- ============================================================
-- 9. 通知消息表
-- ============================================================
CREATE TABLE `notification` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT       NOT NULL COMMENT '接收通知的用户ID',
  `sender_id`   BIGINT       DEFAULT NULL COMMENT '发送者ID',
  `type`        TINYINT      NOT NULL COMMENT '类型:1点赞 2评论 3关注 4系统通知',
  `content`     VARCHAR(255) DEFAULT NULL COMMENT '通知内容',
  `target_id`   BIGINT       DEFAULT NULL COMMENT '关联目标ID',
  `is_read`     TINYINT      DEFAULT 0 COMMENT '是否已读:0未读 1已读',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB COMMENT='通知消息表';

-- ============================================================
-- 10. 管理员操作日志表
-- ============================================================
CREATE TABLE `admin_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `admin_id`    BIGINT       NOT NULL COMMENT '操作管理员ID',
  `action`      VARCHAR(64)  NOT NULL COMMENT '操作类型',
  `target_id`   BIGINT       DEFAULT NULL COMMENT '操作目标ID',
  `target_type` VARCHAR(32)  DEFAULT NULL COMMENT '目标类型',
  `detail`      VARCHAR(500) DEFAULT NULL COMMENT '操作详情',
  `ip`          VARCHAR(32)  DEFAULT NULL COMMENT '操作IP',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='管理员操作日志';

-- ============================================================
-- 初始化数据
-- ============================================================
INSERT INTO `category` (`name`, `icon`, `sort`) VALUES
('川菜', '/icons/sichuan.png', 100),
('粤菜', '/icons/cantonese.png', 90),
('家常菜', '/icons/homestyle.png', 80),
('烘焙甜点', '/icons/baking.png', 70),
('早餐', '/icons/breakfast.png', 60),
('减脂餐', '/icons/diet.png', 50),
('饮品', '/icons/drinks.png', 40),
('异国料理', '/icons/foreign.png', 30);

-- 初始管理员账号(密码: admin123 的MD5)
INSERT INTO `user` (`username`, `password`, `nickname`, `role`) VALUES
('admin', '0192023a7bbd73250516f069df18b500', '平台管理员', 1);
```

### 4.2 核心实体关系说明

```
user (1) ──── (N) food          # 一个用户发布多个食品
food (1) ──── (N) food_image    # 一个食品多张图片
food (1) ──── (N) comment       # 一个食品多条评论
comment (1) ── (N) comment      # 评论支持二级回复
user (N) ──── (N) food          # 用户收藏/点赞食品 (通过中间表)
user (N) ──── (N) user          # 用户互相关注 (通过follow表)
```

---

## 五、Redis 缓存设计

| Key 格式 | 类型 | 过期时间 | 用途 |
|----------|------|----------|------|
| `user:token:{userId}` | String | 7天 | JWT Token存储 |
| `user:info:{userId}` | Hash | 30分钟 | 用户信息缓存 |
| `food:detail:{foodId}` | String(JSON) | 10分钟 | 食品详情缓存 |
| `food:hot:list` | String(JSON) | 5分钟 | 热门食品列表 |
| `food:category:{categoryId}` | String(JSON) | 10分钟 | 分类食品列表 |
| `like:food:{foodId}` | Set | 永久 | 食品点赞用户集合 |
| `collect:user:{userId}` | Set | 永久 | 用户收藏食品集合 |
| `view:food:{foodId}` | String | 1天 | 浏览量计数器 |
| `rate:limit:{ip}` | String | 1分钟 | 接口限流 |
| `captcha:{uuid}` | String | 5分钟 | 验证码 |

### Redis 使用策略

```
1. 点赞/收藏：先写 Redis Set，异步定时同步到 MySQL（每5分钟）
2. 浏览量：Redis 计数器累加，每100次或定时同步到 MySQL
3. 食品详情：旁路缓存模式（Cache Aside），先查缓存，未命中查DB后写入缓存
4. 热榜：定时任务每10分钟重新计算热门食品写入缓存
5. 登录限流：同一IP 1分钟内超过10次登录请求则返回429
```

---

## 六、API 接口规范

### 6.1 统一返回格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { }
}
```

状态码规范：200成功、400参数错误、401未登录、403无权限、404不存在、500服务器错误

### 6.2 用户模块接口

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| POST | `/api/user/register` | 公开 | 用户注册 |
| POST | `/api/user/login` | 公开 | 用户登录，返回JWT |
| POST | `/api/user/logout` | 登录 | 退出登录 |
| GET  | `/api/user/info` | 登录 | 获取当前用户信息 |
| PUT  | `/api/user/info` | 登录 | 修改个人信息 |
| PUT  | `/api/user/password` | 登录 | 修改密码 |
| POST | `/api/user/avatar` | 登录 | 上传头像 |
| GET  | `/api/user/{id}/profile` | 公开 | 查看他人主页 |
| POST | `/api/user/follow/{id}` | 登录 | 关注/取关用户 |
| GET  | `/api/user/followers` | 登录 | 我的粉丝列表 |
| GET  | `/api/user/followings` | 登录 | 我的关注列表 |

### 6.3 食品模块接口

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET  | `/api/food/list` | 公开 | 食品列表（分页+筛选+排序） |
| GET  | `/api/food/hot` | 公开 | 热门食品 Top10 |
| GET  | `/api/food/recommend` | 登录 | 个性化推荐 |
| GET  | `/api/food/search` | 公开 | 关键词搜索 |
| GET  | `/api/food/{id}` | 公开 | 食品详情 |
| POST | `/api/food` | 登录 | 发布食品 |
| PUT  | `/api/food/{id}` | 登录 | 修改食品（仅作者） |
| DELETE | `/api/food/{id}` | 登录 | 删除食品（仅作者） |
| GET  | `/api/food/my` | 登录 | 我发布的食品 |
| GET  | `/api/food/collected` | 登录 | 我收藏的食品 |
| POST | `/api/food/image` | 登录 | 上传食品图片 |

### 6.4 互动模块接口

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| POST | `/api/like/food/{id}` | 登录 | 点赞/取消点赞食品 |
| POST | `/api/like/comment/{id}` | 登录 | 点赞/取消点赞评论 |
| POST | `/api/collect/{foodId}` | 登录 | 收藏/取消收藏 |
| GET  | `/api/comment/{foodId}` | 公开 | 获取食品评论列表 |
| POST | `/api/comment` | 登录 | 发表评论/回复 |
| DELETE | `/api/comment/{id}` | 登录 | 删除自己的评论 |
| GET  | `/api/notification/list` | 登录 | 消息通知列表 |
| PUT  | `/api/notification/read` | 登录 | 标记消息已读 |

### 6.5 分类模块接口

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET  | `/api/category/list` | 公开 | 所有分类列表 |

### 6.6 管理员接口（前缀 /api/admin，需管理员角色）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET  | `/api/admin/dashboard` | 统计数据（用户数、食品数、今日新增等） |
| GET  | `/api/admin/food/pending` | 待审核食品列表 |
| PUT  | `/api/admin/food/{id}/audit` | 审核食品（通过/拒绝） |
| GET  | `/api/admin/food/list` | 所有食品管理 |
| DELETE | `/api/admin/food/{id}` | 强制下架食品 |
| GET  | `/api/admin/user/list` | 用户列表 |
| PUT  | `/api/admin/user/{id}/status` | 禁用/启用用户 |
| GET  | `/api/admin/category/list` | 分类管理列表 |
| POST | `/api/admin/category` | 新增分类 |
| PUT  | `/api/admin/category/{id}` | 修改分类 |
| DELETE | `/api/admin/category/{id}` | 删除分类 |
| GET  | `/api/admin/comment/list` | 评论管理 |
| DELETE | `/api/admin/comment/{id}` | 删除违规评论 |

---

## 七、核心功能实现要点

### 7.1 JWT 鉴权流程

```
1. 用户登录 → 验证用户名密码 → 生成JWT（含userId、role、过期时间）
2. Token 同时存入 Redis（key: user:token:{userId}）用于主动失效
3. 每次请求携带 Header: Authorization: Bearer {token}
4. JwtInterceptor 拦截器：解析Token → 查Redis验证有效性 → 注入ThreadLocal
5. 注解 @LoginRequired 标记需要登录的接口
6. 注解 @AdminRequired 标记需要管理员的接口
```

### 7.2 食品发布流程

```
1. 前端上传封面图和多张步骤图 → 返回图片URL
2. 提交食品表单（标题、分类、食材JSON、步骤内容、标签等）
3. 后端保存food表（status=0 待审核）+ food_image表
4. 通知管理员有新内容待审核
5. 管理员审核通过 → status=1 → 食品对外可见
6. 审核拒绝 → status=2 → 通知作者原因
```

### 7.3 点赞实现（Redis + 异步持久化）

```java
// 点赞核心逻辑（伪代码）
public boolean toggleLike(Long userId, Long foodId) {
    String key = "like:food:" + foodId;
    Boolean isLiked = redisUtil.sIsMember(key, userId);
    if (isLiked) {
        redisUtil.sRemove(key, userId);   // 取消点赞
        return false;
    } else {
        redisUtil.sAdd(key, userId);       // 添加点赞
        return true;
    }
    // 定时任务每5分钟将Redis数据同步到MySQL
}
```

### 7.4 搜索功能

```
方案：MySQL 全文索引（FULLTEXT）
- food表已对 title、description 建立 ngram 全文索引
- 搜索SQL：SELECT * FROM food WHERE MATCH(title, description) AGAINST(#{keyword} IN BOOLEAN MODE)
- 同时支持分类筛选、难度筛选、时间/热度排序
- 关键词高亮：前端 JS 实现文字高亮替换
```

### 7.5 热门推荐算法

```
热度分 = view_count * 0.1 + like_count * 2 + collect_count * 3 + comment_count * 1.5
定时任务每10分钟重新计算，结果缓存到 Redis（food:hot:list）
```

---

## 八、技术选型与依赖

### 8.1 后端依赖（pom.xml 核心）

```xml
<dependencies>
    <!-- Spring Boot -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- MyBatis-Plus -->
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-boot-starter</artifactId>
        <version>3.5.5</version>
    </dependency>
    
    <!-- MySQL -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
    </dependency>
    
    <!-- Redis -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    
    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.12.3</version>
    </dependency>
    
    <!-- 文件上传 -->
    <dependency>
        <groupId>commons-io</groupId>
        <artifactId>commons-io</artifactId>
        <version>2.15.1</version>
    </dependency>
    
    <!-- Swagger文档 -->
    <dependency>
        <groupId>com.github.xiaoymin</groupId>
        <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
        <version>4.4.0</version>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- Hutool工具包 -->
    <dependency>
        <groupId>cn.hutool</groupId>
        <artifactId>hutool-all</artifactId>
        <version>5.8.25</version>
    </dependency>
</dependencies>
```

### 8.2 前端依赖（package.json 核心）

```json
{
  "dependencies": {
    "vue": "^3.4.0",
    "vue-router": "^4.3.0",
    "pinia": "^2.1.0",
    "axios": "^1.6.0",
    "element-plus": "^2.6.0",
    "@element-plus/icons-vue": "^2.3.0"
  },
  "devDependencies": {
    "vite": "^5.0.0",
    "@vitejs/plugin-vue": "^5.0.0"
  }
}
```

### 8.3 application.yml 配置

```yaml
server:
  port: 8080

spring:
  application:
    name: food-share
  datasource:
    url: jdbc:mysql://localhost:3306/food_share_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
  redis:
    host: ${REDIS_HOST:localhost}
    port: 6379
    password:
    database: 0
    timeout: 3000ms
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 50MB

mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

# JWT配置
jwt:
  secret: FoodShare2024SecretKeyForJWTTokenGeneration
  expiration: 604800  # 7天（秒）

# 文件上传路径
file:
  upload-path: ./uploads/
  access-path: /files/
```

---

## 九、前端页面清单与路由

```javascript
// router/index.js
const routes = [
  { path: '/', component: () => import('@/views/home/HomePage.vue') },
  { path: '/login', component: () => import('@/views/user/Login.vue') },
  { path: '/register', component: () => import('@/views/user/Register.vue') },
  { path: '/food/list', component: () => import('@/views/food/FoodList.vue') },
  { path: '/food/detail/:id', component: () => import('@/views/food/FoodDetail.vue') },
  { path: '/food/publish', component: () => import('@/views/food/FoodPublish.vue'), meta: { requiresAuth: true } },
  { path: '/user/center', component: () => import('@/views/user/UserCenter.vue'), meta: { requiresAuth: true } },
  { path: '/user/:id', component: () => import('@/views/user/UserProfile.vue') },
  // 管理后台（嵌套路由）
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAdmin: true },
    children: [
      { path: 'dashboard', component: () => import('@/views/admin/Dashboard.vue') },
      { path: 'food', component: () => import('@/views/admin/FoodManage.vue') },
      { path: 'user', component: () => import('@/views/admin/UserManage.vue') },
      { path: 'category', component: () => import('@/views/admin/CategoryManage.vue') },
      { path: 'comment', component: () => import('@/views/admin/CommentManage.vue') },
    ]
  }
]
```

---

## 十、AI 执行任务清单

> **AI：请按照以下顺序依次完成所有任务，每个任务完成后告知进度。**

### Phase 1：后端基础框架
- [ ] 1. 创建 Spring Boot 3 项目，配置 pom.xml 所有依赖
- [ ] 2. 配置 application.yml（开发/生产环境分离）
- [ ] 3. 实现统一返回类 R.java、ResultCode.java、GlobalExceptionHandler.java
- [ ] 4. 配置 Redis（RedisConfig.java + RedisUtil.java）
- [ ] 5. 实现 JWT 工具类 + 拦截器 + 自定义注解
- [ ] 6. 配置 MyBatis-Plus（分页插件、逻辑删除）
- [ ] 7. 配置跨域 WebMvcConfig.java
- [ ] 8. 实现文件上传接口 FileUtil.java + FileController.java

### Phase 2：后端核心模块
- [ ] 9. 用户模块：注册、登录、个人信息CRUD、关注功能
- [ ] 10. 分类模块：分类列表接口
- [ ] 11. 食品模块：发布、列表分页、详情、搜索、我的食品
- [ ] 12. 互动模块：点赞（Redis）、收藏（Redis）、评论（二级）
- [ ] 13. 通知模块：消息列表、已读标记
- [ ] 14. 管理模块：Dashboard统计、食品审核、用户管理、分类管理

### Phase 3：定时任务
- [ ] 15. 点赞数据 Redis → MySQL 同步（每5分钟）
- [ ] 16. 浏览量 Redis → MySQL 同步（每10分钟）
- [ ] 17. 热门食品排行计算（每10分钟）

### Phase 4：前端
- [ ] 18. 创建 Vue3 + Vite 项目，配置路由、Pinia、Axios拦截器
- [ ] 19. 封装所有 API 请求函数（api/ 目录）
- [ ] 20. 首页（热门推荐 + 分类入口 + 最新发布）
- [ ] 21. 食品列表页（分类筛选 + 搜索 + 排序 + 分页）
- [ ] 22. 食品详情页（图片轮播 + 食材 + 步骤 + 评论区 + 点赞收藏）
- [ ] 23. 发布食品页（富文本/步骤编辑 + 图片上传 + 分类选择）
- [ ] 24. 个人中心（我的发布 + 我的收藏 + 修改信息）
- [ ] 25. 登录/注册页面
- [ ] 26. 管理后台（侧边栏布局 + 所有管理页面）

### Phase 5：测试与优化
- [ ] 27. 接口联调测试（前后端全流程）
- [ ] 28. Redis 缓存验证
- [ ] 29. 图片上传测试
- [ ] 30. 管理后台功能测试

---

## 十一、注意事项与规范

1. **所有密码**使用 MD5 + salt 加密存储，禁止明文
2. **文件上传**限制类型（jpg/png/webp）和大小（单张 ≤ 5MB）
3. **SQL 防注入**：全部使用 MyBatis-Plus 或参数化查询，禁止字符串拼接
4. **接口权限**：所有写操作接口必须验证 JWT，管理接口验证 admin 角色
5. **前端路由守卫**：未登录访问需登录页面时，跳转登录并保存来源路径
6. **跨域配置**：开发环境前端 5173 → 后端 8080，生产环境同域部署
7. **代码规范**：Java 遵循阿里巴巴开发规范，Vue 组件使用 `<script setup>` 语法
8. **注释要求**：所有 public 方法需写 JavaDoc，复杂逻辑需行内注释
9. **分页默认值**：pageNum 默认 1，pageSize 默认 10，最大不超过 50

---

*文档版本: v1.0 | 生成时间: 2025 | 项目: 基于Java的食品分享平台*
