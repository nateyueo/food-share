# FoodShare 项目报告

> 报告依据：`E:\code\project_text3` 当前工作区实际代码、配置文件与 SQL 脚本  
> 生成时间：2026-03-06  
> 分析角色：软件架构师 / 代码审查视角  

## 1. 项目概述

### 1.1 项目名称、定位与核心目标

- 项目名称：`FoodShare` 食谱分享平台
- 项目定位：一个面向普通用户与管理员的内容型社区平台，核心场景是“发布食谱 - 审核上线 - 浏览互动 - 关注作者 - 后台治理”。
- 核心目标：
  - 支持用户注册、登录、个人资料维护
  - 支持用户发布食谱、上传图片、编辑和删除自己的作品
  - 支持点赞、收藏、评论、关注作者、消息通知等社区互动
  - 支持管理员审核食谱、下架内容、管理用户、管理分类、查看数据看板

### 1.2 解决的业务问题

当前代码要解决的业务问题主要有 5 类：

1. 内容沉淀问题  
   用户可以把食谱内容、食材、步骤图片沉淀为结构化数据，而不是仅靠纯文本或聊天记录传播。

2. 内容发现问题  
   平台提供首页热门、列表筛选、搜索、分类导航、推荐入口，帮助用户快速发现内容。

3. 社区互动问题  
   通过点赞、收藏、评论、关注作者、通知等机制，增强内容消费后的二次互动。

4. 内容治理问题  
   新发布食谱默认进入待审核状态，管理员可审核通过、拒绝或下架，降低违规或低质量内容直接暴露给普通用户的风险。

5. 运营与后台管理问题  
   管理后台提供看板、食谱管理、分类管理、用户管理、评论管理，支撑平台基础运营。

### 1.3 整体技术架构图

```mermaid
graph TD
    A[Vue 3 前端] -->|Axios / JSON / Multipart| B[Spring Boot 3 API]
    A -->|静态资源访问 /files/**| B
    B --> C[JwtInterceptor 鉴权]
    B --> D[Controller 层]
    D --> E[Service 层]
    E --> F[Support/Notification 辅助层]
    E --> G[MyBatis-Plus Mapper]
    G --> H[(MySQL 8.x)]
    B --> I[RedisTemplate / StringRedisTemplate]
    I --> J[(Redis 7 目标环境)]
    B --> K[FileUtil 上传目录]
    K --> L[本地文件系统 uploads]
```

## 2. 技术栈详细说明

### 2.1 后端技术栈与核心依赖

后端工程：`food-share-backend/pom.xml`  
父版本：`Spring Boot 3.3.7`  
JDK：`17`

| 依赖 | 版本 | 作用 |
| --- | --- | --- |
| `spring-boot-starter-web` | 跟随 Boot 3.3.7 | 提供 MVC、内嵌 Tomcat、REST 接口能力 |
| `spring-boot-starter-validation` | 跟随 Boot 3.3.7 | 提供 Jakarta Validation，用于 DTO 参数校验 |
| `spring-boot-starter-data-redis` | 跟随 Boot 3.3.7 | 提供 RedisTemplate、StringRedisTemplate 等 Redis 访问能力 |
| `mybatis-plus-spring-boot3-starter` | `3.5.7` | 提供 BaseMapper、LambdaQueryWrapper、分页插件等 ORM 能力 |
| `mysql-connector-j` | `8.0.33` | JDBC 驱动，代码层面明确面向 MySQL 8 系列 |
| `jackson-databind` | 跟随 Boot | JSON 序列化与反序列化 |
| `jackson-datatype-jsr310` | 跟随 Boot | 支持 `LocalDateTime` 等 Java 8+ 时间类型 |
| `jjwt-api` | `0.12.6` | JWT Token 创建与解析 API |
| `jjwt-impl` | `0.12.6` | JWT 运行时实现 |
| `jjwt-jackson` | `0.12.6` | JWT Claims 与 Jackson 集成 |
| `commons-io` | `2.16.1` | 文件扩展名处理等 IO 工具 |
| `knife4j-openapi3-jakarta-spring-boot-starter` | `4.5.0` | OpenAPI / Swagger 文档增强 |
| `lombok` | `1.18.36` | 减少 Java 样板代码 |
| `spring-boot-starter-test` | 跟随 Boot | 测试依赖 |

### 2.2 前端技术栈与核心依赖

前端工程：`food-share-frontend/package.json`

| 依赖 | 版本 | 作用 |
| --- | --- | --- |
| `vue` | `^3.5.25` | 前端核心框架 |
| `vue-router` | `^5.0.3` | 路由管理，负责页面切换与权限拦截 |
| `pinia` | `^3.0.4` | 状态管理，当前主要用于用户信息与 Token 持久化 |
| `axios` | `^1.13.6` | HTTP 请求库，封装统一请求与响应拦截 |
| `element-plus` | `^2.13.3` | UI 组件库 |
| `@element-plus/icons-vue` | `^2.3.2` | Element Plus 图标组件 |
| `vite` | `^7.3.1` | 构建工具与开发服务器 |
| `@vitejs/plugin-vue` | `^6.0.2` | Vite 的 Vue 单文件组件支持 |

### 2.3 Redis 使用场景与版本

- 代码接入方式：`spring-boot-starter-data-redis`
- 目标环境：项目上下文约定为 `Redis 7`
- 实际代码现状：
  - 已实现 `RedisConfig`，提供统一 `RedisTemplate<String, Object>`
  - 已实现 `RedisUtil`，封装 `set/get/delete/increment/set 集合操作`
  - 已实现 `TokenKeyUtil`，定义 `user:token:{userId}` 风格 key
  - 但经过代码检索，**当前业务代码并未实际调用 `RedisUtil` 或 `TokenKeyUtil`**

结论：Redis 已接入但业务缓存尚未真正落地。

### 2.4 数据库类型及版本

- 数据库类型：MySQL
- JDBC 驱动版本：`8.0.33`
- SQL 设计目标：MySQL 8.x
- 当前开发配置：`localhost:3307/food_share_db`
- 需要注意：`User.java` 已有 `age` 字段，但 `init_food_share_db.sql` 缺失该列，需额外执行 `sql/alter_user_add_age.sql`

## 3. 项目目录结构分析

### 3.1 目录树

```text
E:\code\project_text3
├─.codex
│  └─skills
│      └─error-postmortem-checklist
├─.docker
├─food-share-backend
│  └─src\main
│      ├─java\com\foodshare
│      │  ├─common
│      │  ├─config
│      │  ├─interceptor
│      │  ├─module
│      │  │  ├─admin
│      │  │  ├─category
│      │  │  ├─collect
│      │  │  ├─comment
│      │  │  ├─food
│      │  │  ├─like
│      │  │  └─user
│      │  ├─security
│      │  └─utils
│      └─resources
│          ├─application.yml
│          ├─application-dev.yml
│          └─sql
├─food-share-frontend
│  ├─vite.config.js
│  └─src
│      ├─api
│      ├─components
│      ├─router
│      ├─stores
│      └─views
│          ├─admin
│          ├─food
│          ├─home
│          └─user
├─mysql-data
├─AGENTS.md
├─FIXES_APPLIED.md
├─food-share-platform-plan.md
└─update_network_images.sql
```

### 3.2 目录职责说明

| 目录 / 包 | 职责 |
| --- | --- |
| `food-share-backend/src/main/java/com/foodshare/common` | 全局常量、统一返回、分页模型、异常模型与通知抽象 |
| `food-share-backend/src/main/java/com/foodshare/config` | Spring Boot 配置类：Web、JWT、Jackson、Redis、MyBatis、Swagger |
| `food-share-backend/src/main/java/com/foodshare/interceptor` | JWT 鉴权拦截器 |
| `food-share-backend/src/main/java/com/foodshare/security` | 自定义鉴权注解、上下文持有器 |
| `food-share-backend/src/main/java/com/foodshare/module/*` | 按业务域拆分的后端模块 |
| `food-share-backend/src/main/java/com/foodshare/utils` | 文件、JWT、MD5、Redis 等工具 |
| `food-share-backend/src/main/resources/sql` | 数据库初始化与补丁脚本 |
| `food-share-frontend/src/api` | 前端接口层 |
| `food-share-frontend/src/router` | 路由与权限守卫 |
| `food-share-frontend/src/stores` | Pinia 状态管理 |
| `food-share-frontend/src/components` | 可复用 UI 组件 |
| `food-share-frontend/src/views/*` | 具体业务页面 |
## 4. 后端功能模块详解（Spring Boot）

### 4.1 基础支撑层

#### 4.1.1 Config 类分析

| 类 | 职责 | 核心点 |
| --- | --- | --- |
| `JacksonConfig` | 定义全局 `ObjectMapper` | 开启 `SNAKE_CASE`，支持 `LocalDateTime` |
| `JwtConfig` | 绑定 `jwt.*` 配置 | 包含 `secret` 与 `expiration` |
| `MybatisPlusConfig` | 注册 MyBatis-Plus 拦截器 | 启用 `PaginationInnerInterceptor(DbType.MYSQL)` |
| `RedisConfig` | 配置 RedisTemplate 序列化 | key 用字符串序列化，value 用 Jackson JSON |
| `SwaggerConfig` | 生成 OpenAPI 文档 | 当前描述字符串存在乱码问题 |
| `WebMvcConfig` | Web 层统一配置 | 全局 CORS、JWT 拦截器注册、`/files/**` 映射到本地上传目录 |

关键实现片段：

```java
@Override
public void addResourceHandlers(ResourceHandlerRegistry registry) {
    String resolvedPath = uploadPath.replace("\\", "/");
    if (!resolvedPath.endsWith("/")) {
        resolvedPath = resolvedPath + "/";
    }
    registry.addResourceHandler(accessPath + "**")
        .addResourceLocations("file:" + resolvedPath);
}
```

#### 4.1.2 鉴权与异常处理

| 类 | 职责 | 核心点 |
| --- | --- | --- |
| `JwtInterceptor` | 解析 Bearer Token，识别登录/管理员权限 | 放行 `OPTIONS`，支持 `@LoginRequired` 与 `@AdminRequired` |
| `AuthContext` | ThreadLocal 保存当前登录用户 | 请求结束后清理 |
| `AuthUser` | 当前登录用户只保留 `userId`、`role` | 供业务层读取 |
| `LoginRequired` | 声明接口必须登录 | 控制器方法级注解 |
| `AdminRequired` | 声明接口必须管理员 | 控制器或类级注解 |
| `GlobalExceptionHandler` | 统一异常返回 | 处理业务异常、校验异常、绑定异常与未知异常 |
| `R` | 统一 API 返回结构 | `code/message/data` |
| `ResultCode` | 全局状态码枚举 | 当前中文消息存在乱码问题 |
| `BusinessException` | 业务异常载体 | 携带 `ResultCode` |

关键实现片段：

```java
if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
    return true;
}
boolean loginRequired = hasAnnotation(handlerMethod, LoginRequired.class)
    || hasAnnotation(handlerMethod, AdminRequired.class);
boolean adminRequired = hasAnnotation(handlerMethod, AdminRequired.class);
```

#### 4.1.3 工具类与公共通知

| 类 | 职责 | 说明 |
| --- | --- | --- |
| `JwtUtil` | 生成与解析 JWT | Claims 中写入 `userId`、`role` |
| `MD5Util` | 密码 MD5 加密 | 当前为弱加密方案 |
| `StringUtil` | 字符串空值判断 | 用于服务层输入处理 |
| `FileUtil` | 文件保存到本地目录 | 自动创建目录，返回 `/files/...` 访问路径 |
| `RedisUtil` | Redis 常见操作封装 | 当前未被业务层实际使用 |
| `TokenKeyUtil` | Token Key 规则封装 | 当前未被业务层实际使用 |
| `NotificationCommand` | 通知命令对象 | 统一构造通知数据 |
| `NotificationFactory/Impl` | 把命令对象转为 `Notification` 实体 | 填充未读状态 |
| `NotificationService/Impl` | 通知创建服务 | 支持 `skipIfSelf` |

### 4.2 用户模块 `module.user`

| 类 | 类型 | 职责 |
| --- | --- | --- |
| `UserController` | Controller | 用户注册、登录、资料维护、头像上传、关注关系管理 |
| `UserService` | Service 接口 | 定义用户业务能力 |
| `UserServiceImpl` | Service 实现 | 实现注册、登录、关注、资料更新等核心流程 |
| `UserSupport` | Support | 用户查询、唯一性校验、计数器更新、VO 映射 |
| `UserMapper` | Mapper | `user` 表访问 |
| `FollowMapper` | Mapper | `follow` 表访问 |
| `User` | Entity | 用户实体 |
| `Follow` | Entity | 关注关系实体 |
| `RegisterRequest` | DTO | 注册请求 |
| `LoginRequest` | DTO | 登录请求 |
| `ChangePasswordRequest` | DTO | 修改密码请求 |
| `UpdateUserInfoRequest` | DTO | 更新个人资料请求 |
| `LoginVO` | VO | 登录返回：Token + 用户信息 |
| `UserInfoVO` | VO | 当前用户详情 |
| `UserProfileVO` | VO | 用户主页信息 |
| `SimpleUserVO` | VO | 轻量用户信息 |

#### 用户接口与逻辑

| 方法 | 路径 | 参数 | 返回 |
| --- | --- | --- | --- |
| `POST` | `/api/user/register` | `RegisterRequest` | `R<UserInfoVO>` |
| `POST` | `/api/user/login` | `LoginRequest` | `R<LoginVO>` |
| `POST` | `/api/user/logout` | Bearer Token | `R<Void>` |
| `GET` | `/api/user/info` | Bearer Token | `R<UserInfoVO>` |
| `PUT` | `/api/user/info` | `UpdateUserInfoRequest` | `R<UserInfoVO>` |
| `PUT` | `/api/user/password` | `ChangePasswordRequest` | `R<Void>` |
| `POST` | `/api/user/avatar` | `multipart file` | `R<String>` |
| `GET` | `/api/user/{id}/profile` | 路径参数 `id` | `R<UserProfileVO>` |
| `POST` | `/api/user/follow/{id}` | 路径参数 `id` | `R<Boolean>` |
| `GET` | `/api/user/followers` | 无 | `R<List<SimpleUserVO>>` |
| `GET` | `/api/user/followings` | 无 | `R<List<SimpleUserVO>>` |
| `GET` | `/api/user/list` | `pageNum,pageSize` | `R<PageResult<SimpleUserVO>>` |

核心逻辑：

- 注册会校验两次密码一致与用户名唯一，默认角色普通用户、状态启用。
- 登录会校验 MD5 密码与账号状态，成功后签发 JWT。
- 更新资料支持昵称、邮箱、手机号、年龄、性别、简介。
- 关注逻辑禁止自己关注自己，并同步维护 `follow_count` 与 `fans_count`。

### 4.3 食谱模块 `module.food`

| 类 | 类型 | 职责 |
| --- | --- | --- |
| `FoodController` | Controller | 食谱列表、详情、发布、编辑、删除、我的作品、我的收藏、图片上传 |
| `FoodService` | Service 接口 | 定义食谱领域能力 |
| `FoodServiceImpl` | Service 实现 | 食谱查询、发布审核流、统计字段更新、收藏列表装配 |
| `FoodSupport` | Support | 食谱实体读写辅助、JSON 序列化、明细/摘要装配、级联删除 |
| `FoodQueryRequestFactory` | Support | 构造查询参数对象 |
| `FoodMapper` | Mapper | `food` 表访问 |
| `FoodImageMapper` | Mapper | `food_image` 表访问 |
| `Food` | Entity | 食谱主表实体 |
| `FoodImage` | Entity | 食谱步骤图片表实体 |
| `SaveFoodRequest` | DTO | 发布/更新食谱请求 |
| `FoodQueryRequest` | DTO | 食谱分页查询请求 |
| `FoodIngredientItem` | DTO | 食材项 |
| `FoodStepItem` | DTO | 步骤项 |
| `FoodSummaryVO` | VO | 食谱摘要 |
| `FoodDetailVO` | VO | 食谱详情 |

#### 食谱接口与逻辑

| 方法 | 路径 | 参数 | 返回 |
| --- | --- | --- | --- |
| `GET` | `/api/food/list` | `FoodQueryRequest` | `R<PageResult<FoodSummaryVO>>` |
| `GET` | `/api/food/hot` | 无 | `R<List<FoodSummaryVO>>` |
| `GET` | `/api/food/recommend` | Bearer Token | `R<List<FoodSummaryVO>>` |
| `GET` | `/api/food/search` | `FoodQueryRequest` | `R<PageResult<FoodSummaryVO>>` |
| `GET` | `/api/food/{id}` | 路径参数 `id` | `R<FoodDetailVO>` |
| `POST` | `/api/food` | `SaveFoodRequest` | `R<Long>` |
| `PUT` | `/api/food/{id}` | `SaveFoodRequest` | `R<Void>` |
| `DELETE` | `/api/food/{id}` | 路径参数 `id` | `R<Void>` |
| `GET` | `/api/food/my` | `PageQuery` | `R<PageResult<FoodSummaryVO>>` |
| `GET` | `/api/food/collected` | `PageQuery` | `R<PageResult<FoodSummaryVO>>` |
| `POST` | `/api/food/image` | `multipart file` | `R<String>` |

核心逻辑：

- 公共列表只查审核通过内容。
- 热门榜按收藏、点赞、浏览综合排序。
- 详情页会自动累加浏览量。
- 发布和编辑都把步骤、食材序列化为 JSON 存库。
- 新发布或编辑后的食谱都进入待审核状态。
- 删除食谱会级联删除图片、收藏、点赞、评论。

### 4.4 分类、收藏、点赞、评论、后台模块概述

| 模块 | 核心类 | 核心职责 |
| --- | --- | --- |
| `category` | `CategoryController/ServiceImpl/Mapper/Entity/VO` | 分类查询与后台 CRUD，删除前校验是否仍被食谱使用 |
| `collect` | `CollectController/ServiceImpl/Mapper/Entity` | 收藏切换与 `collect_count` 原子更新 |
| `like` | `LikeController/ServiceImpl/Mapper/Entity` | 食谱/评论点赞切换、计数回写、发送通知 |
| `comment` | `CommentController/NotificationController/CommentServiceImpl` | 评论树、回复、删除级联、通知列表与已读 |
| `admin` | `AdminController/AdminServiceImpl` | 看板、审核、下架、用户管理、分类管理、评论管理 |

其中：

- `CategoryServiceImpl` 使用 `LambdaQueryWrapper` 直接完成单表分类查询，不依赖 XML 自定义 SQL。
- `CollectServiceImpl`、`LikeServiceImpl`、`CommentServiceImpl` 都通过 SQL 方式保证计数不出现负数。
- `AdminServiceImpl` 直接聚合 `userMapper` 和 `foodMapper` 的统计结果，形成数据看板。
## 5. 前端功能模块详解（Vue.js）

### 5.1 路由结构

路由文件：`food-share-frontend/src/router/index.js`

| 路径 | 页面 | 权限 |
| --- | --- | --- |
| `/` | `HomePage.vue` | 公共 |
| `/login` | `Login.vue` | 公共 |
| `/register` | `Register.vue` | 公共 |
| `/food/list` | `FoodList.vue` | 公共 |
| `/food/detail/:id` | `FoodDetail.vue` | 公共 |
| `/food/publish` | `FoodPublish.vue` | 登录后可访问 |
| `/user/center` | `UserCenter.vue` | 登录后可访问 |
| `/admin/dashboard` | `Dashboard.vue` | 管理员 |
| `/admin/food` | `FoodManage.vue` | 管理员 |
| `/admin/category` | `CategoryManage.vue` | 管理员 |
| `/admin/user` | `UserManage.vue` | 管理员 |

前端路由守卫行为：

- `requiresAuth`：没有 Token 就跳转登录页
- `requiresAdmin`：非管理员回首页
- 同时根据 `meta.title` 设置页面标题

### 5.2 状态管理（Pinia）

文件：`src/stores/user.js`

| 项目 | 说明 |
| --- | --- |
| `state.user` | 当前用户信息，来源于 `localStorage.user_info` |
| `state.token` | 当前登录 Token，来源于 `localStorage.auth_token` |
| `action.setUserInfo(user, token)` | 写入内存并持久化到 `localStorage` |
| `action.logout()` | 清空用户信息和 Token |

### 5.3 API 层说明

| 文件 | 功能 | 对接后端 |
| --- | --- | --- |
| `api/request.js` | Axios 基础实例、请求/响应拦截、401 自动登出 | 全部接口 |
| `api/user.js` | 登录、注册、资料、头像、用户主页、关注、粉丝/关注列表 | 用户模块 |
| `api/food.js` | 食谱列表、详情、发布、上传图片、我的食谱、我的收藏、分类 | 食谱/分类模块 |
| `api/interact.js` | 点赞、收藏、评论 | 点赞/收藏/评论模块 |
| `api/admin.js` | 后台看板、审核、分类、用户管理 | 后台模块 |

### 5.4 页面与组件逐一分析

#### `HomePage.vue`

- 功能：首页、热门食谱、分类卡片、搜索框、登录/注册入口。
- 交互逻辑：`fetchHomeData()` 会拉取分类和热门食谱；`handleSearch()` 带关键字跳到列表页。
- 对接接口：`getCategories()`、`getHotFoods()`。

#### `FoodList.vue`

- 功能：食谱列表、分类筛选、关键字筛选、分页、排序。
- 交互逻辑：监听分类、排序和路由参数变化，重新调用 `getFoodList(params)`。
- 对接接口：`getFoodList()`、`getCategories()`。

#### `FoodDetail.vue`

- 功能：食谱详情、点赞、收藏、关注作者、评论区。
- 交互逻辑：
  - `fetchDetail()` 拉详情、作者资料和评论。
  - `toggleLike()` / `toggleCollect()` 做交互切换。
  - `handleFollow()` 关注作者，禁止自己关注自己。
  - `handleSubmitComment()` 发表评论。
- 对接接口：`getFoodDetail()`、`getUserProfile()`、`toggleFollow()`、`toggleLikeFood()`、`toggleCollectFood()`、`getComments()`、`postComment()`。
- 代码风险：模板使用了 `Collection` / `CollectionFilled`，但脚本未导入对应图标。

#### `FoodPublish.vue`

- 功能：发布食谱、维护食材数组、封面图片上传、封面 URL 输入。
- 交互逻辑：
  - `buildIngredients()` / `buildSteps()` 负责把表单转为后端 DTO 结构。
  - `handleCoverUpload()` 调用上传接口返回本地文件 URL。
  - `applyCoverUrl()` 支持直接使用网络图片。
  - `handlePublish()` 组装 `SaveFoodRequest` 并提交。
- 对接接口：`publishFood()`、`uploadFoodImage()`、`getCategories()`。

#### `Login.vue`

- 功能：登录页。
- 交互逻辑：提交用户名密码，成功后把 `user` 与 `token` 写入 Pinia。
- 对接接口：`login()`。

#### `Register.vue`

- 功能：注册页。
- 交互逻辑：前端先校验两次密码一致，再调用后端注册。
- 对接接口：`register()`。

#### `UserCenter.vue`

- 目标功能：我的发布、我的收藏、资料编辑、我的关注、我的粉丝、互关和取消关注。
- 当前对接接口：`getMyFoods()`、`getCollectedFoods()`、`toggleCollectFood()`、`updateUserInfo()`、`getFollowers()`、`getFollowings()`、`toggleFollow()`。
- 现状问题：文件中存在明显乱码和模板破损痕迹，统计区域仍写死为静态值，属于当前前端质量风险点。

#### `AdminLayout.vue`

- 功能：后台整体布局，左侧菜单 + 右侧内容区域。
- 菜单项：数据看板、食谱管理、分类管理、用户管理。

#### `Dashboard.vue`

- 功能：展示总用户数、总食谱数、待审核数、今日新增、最近 7 天发布趋势图。
- 对接接口：`getDashboardStats()`。

#### `FoodManage.vue`

- 功能：后台食谱列表、审核通过/拒绝、下架。
- 对接接口：`getAdminFoodList()`、`auditFood()`、`deleteFood()`。

#### `CategoryManage.vue`

- 功能：后台分类增删改查、父级分类设置、图标本地上传、URL 图标。
- 对接接口：`getCategoryList()`、`createCategory()`、`updateCategory()`、`deleteCategory()`、`/api/admin/category/icon`。

#### `UserManage.vue`

- 目标功能：后台用户分页、启用/禁用、详情查看。
- 对接接口：`getUserList()`、`updateUserStatus()`。
- 现状问题：存在较多乱码和模板损坏痕迹，当前源码可维护性较差。

#### `FoodCard.vue`

- 功能：通用食谱卡片。
- 特点：支持默认跳转详情页，也支持父组件自定义点击行为。

## 6. Redis 缓存机制详解

### 6.1 当前缓存策略

基于实际代码，当前项目并没有真正落地的业务缓存策略。

- 已有 Redis 基础设施：`RedisConfig`、`RedisUtil`、`TokenKeyUtil`
- 业务层实际使用：**无**
- 当前真实架构状态：**所有业务数据主要直接走 MySQL**

### 6.2 Key 命名规则与 TTL

当前代码中只看到预设，没有被实际消费：

| 项目 | 现状 |
| --- | --- |
| Key 命名规则 | `user:token:{userId}` |
| TTL 常量 | `Constants.Security.TOKEN_TTL_DAYS = 7` |
| 实际缓存数据 | 无 |
| 实际过期时间设置 | 无 |

### 6.3 缓存击穿、穿透、雪崩防护

当前代码中未发现以下机制已落地：

- 空值缓存
- 布隆过滤器
- 热点 Key 互斥锁
- 随机过期时间
- 多级缓存

因此这部分在报告中必须如实写成：Redis 已接入，但缓存机制尚未真正实现。

## 7. 数据库设计

### 7.1 表结构总览

数据库脚本：`food-share-backend/src/main/resources/sql/init_food_share_db.sql`

| 表名 | 用途 |
| --- | --- |
| `user` | 用户主表 |
| `category` | 分类表 |
| `food` | 食谱主表 |
| `food_image` | 食谱步骤图片表 |
| `collect_record` | 收藏关系表 |
| `like_record` | 点赞记录表 |
| `follow` | 关注关系表 |
| `comment` | 评论表 |
| `notification` | 通知表 |

### 7.2 重点字段说明

#### `user`

- 关键字段：`username`、`password`、`nickname`、`avatar`、`email`、`phone`、`gender`、`bio`、`role`、`status`、`food_count`、`follow_count`、`fans_count`。
- 结构问题：Java 实体包含 `age` 字段，但初始化 SQL 缺失，需补丁脚本修正。

#### `food`

- 关键字段：`user_id`、`category_id`、`title`、`cover`、`description`、`content`、`ingredients`、`cook_time`、`difficulty`、`view_count`、`like_count`、`collect_count`、`comment_count`、`status`、`is_top`、`tags`。
- 说明：`content` 与 `ingredients` 均存 JSON 字符串。

#### `comment`

- 关键字段：`food_id`、`user_id`、`parent_id`、`reply_user_id`、`content`、`like_count`、`status`。
- 说明：通过 `parent_id` 形成评论树。

### 7.3 ER 图

```mermaid
erDiagram
    USER ||--o{ FOOD : publishes
    USER ||--o{ COLLECT_RECORD : collects
    USER ||--o{ LIKE_RECORD : likes
    USER ||--o{ FOLLOW : follows
    USER ||--o{ FOLLOW : followed_by
    USER ||--o{ COMMENT : writes
    USER ||--o{ NOTIFICATION : receives

    CATEGORY ||--o{ FOOD : classifies
    FOOD ||--o{ FOOD_IMAGE : has
    FOOD ||--o{ COLLECT_RECORD : collected_by
    FOOD ||--o{ COMMENT : has
    COMMENT ||--o{ COMMENT : replies
```
## 8. 接口总览（API 文档）

| 模块 | 方法 | 路径 | 描述 | 请求参数 | 返回值 |
| --- | --- | --- | --- | --- | --- |
| 用户 | POST | `/api/user/register` | 注册 | `username,password,confirm_password,nickname` | `UserInfoVO` |
| 用户 | POST | `/api/user/login` | 登录 | `username,password` | `LoginVO(token,user)` |
| 用户 | POST | `/api/user/logout` | 登出 | Bearer Token | `null` |
| 用户 | GET | `/api/user/info` | 获取当前用户 | Bearer Token | `UserInfoVO` |
| 用户 | PUT | `/api/user/info` | 更新资料 | `nickname,email,phone,age,gender,bio` | `UserInfoVO` |
| 用户 | PUT | `/api/user/password` | 修改密码 | `oldPassword,newPassword` | `null` |
| 用户 | POST | `/api/user/avatar` | 上传头像 | multipart `file` | 头像 URL |
| 用户 | GET | `/api/user/{id}/profile` | 用户主页 | 路径参数 `id` | `UserProfileVO` |
| 用户 | POST | `/api/user/follow/{id}` | 关注/取消关注 | 路径参数 `id` | `Boolean` |
| 用户 | GET | `/api/user/followers` | 我的粉丝 | 无 | `List<SimpleUserVO>` |
| 用户 | GET | `/api/user/followings` | 我的关注 | 无 | `List<SimpleUserVO>` |
| 用户 | GET | `/api/user/list` | 用户分页 | `pageNum,pageSize` | `PageResult<SimpleUserVO>` |
| 食谱 | GET | `/api/food/list` | 食谱分页列表 | `pageNum,pageSize,categoryId,keyword,sort` | `PageResult<FoodSummaryVO>` |
| 食谱 | GET | `/api/food/hot` | 热门食谱 | 无 | `List<FoodSummaryVO>` |
| 食谱 | GET | `/api/food/recommend` | 推荐食谱 | Bearer Token | `List<FoodSummaryVO>` |
| 食谱 | GET | `/api/food/search` | 搜索食谱 | `FoodQueryRequest` | `PageResult<FoodSummaryVO>` |
| 食谱 | GET | `/api/food/{id}` | 食谱详情 | 路径参数 `id` | `FoodDetailVO` |
| 食谱 | POST | `/api/food` | 发布食谱 | `SaveFoodRequest` | 食谱 ID |
| 食谱 | PUT | `/api/food/{id}` | 编辑食谱 | `SaveFoodRequest` | `null` |
| 食谱 | DELETE | `/api/food/{id}` | 删除食谱 | 路径参数 `id` | `null` |
| 食谱 | GET | `/api/food/my` | 我的食谱 | `pageNum,pageSize` | `PageResult<FoodSummaryVO>` |
| 食谱 | GET | `/api/food/collected` | 我的收藏 | `pageNum,pageSize` | `PageResult<FoodSummaryVO>` |
| 食谱 | POST | `/api/food/image` | 上传食谱图片 | multipart `file` | 图片 URL |
| 分类 | GET | `/api/category/list` | 前台分类列表 | 无 | `List<CategoryVO>` |
| 收藏 | POST | `/api/collect/{foodId}` | 收藏/取消收藏 | 路径参数 `foodId` | `Boolean` |
| 点赞 | POST | `/api/like/food/{id}` | 点赞/取消点赞食谱 | 路径参数 `id` | `Boolean` |
| 点赞 | POST | `/api/like/comment/{id}` | 点赞/取消点赞评论 | 路径参数 `id` | `Boolean` |
| 评论 | GET | `/api/comment/{foodId}` | 评论树列表 | 路径参数 `foodId` | `List<CommentVO>` |
| 评论 | POST | `/api/comment` | 发表评论 | `foodId,parentId,replyUserId,content` | `CommentVO` |
| 评论 | DELETE | `/api/comment/{id}` | 删除自己的评论 | 路径参数 `id` | `null` |
| 通知 | GET | `/api/notification/list` | 通知分页 | `pageNum,pageSize` | `PageResult<NotificationVO>` |
| 通知 | PUT | `/api/notification/read` | 标记已读 | `ids` 可选 | `null` |
| 后台 | GET | `/api/admin/dashboard` | 数据看板 | 无 | `DashboardVO` |
| 后台 | GET | `/api/admin/food/pending` | 待审核食谱 | `FoodQueryRequest` | `PageResult<FoodSummaryVO>` |
| 后台 | GET | `/api/admin/food/list` | 全量食谱 | `FoodQueryRequest` | `PageResult<FoodSummaryVO>` |
| 后台 | PUT | `/api/admin/food/{id}/audit` | 审核食谱 | `status,reason` | `null` |
| 后台 | DELETE | `/api/admin/food/{id}` | 下架食谱 | 路径参数 `id` | `null` |
| 后台 | GET | `/api/admin/user/list` | 用户分页 | `pageNum,pageSize` | `PageResult<AdminUserVO>` |
| 后台 | PUT | `/api/admin/user/{id}/status` | 启用/禁用用户 | `status` | `null` |
| 后台 | GET | `/api/admin/category/list` | 全量分类 | 无 | `List<CategoryVO>` |
| 后台 | POST | `/api/admin/category` | 新增分类 | `SaveCategoryRequest` | `CategoryVO` |
| 后台 | POST | `/api/admin/category/icon` | 上传分类图标 | multipart `file` | 图片 URL |
| 后台 | PUT | `/api/admin/category/{id}` | 编辑分类 | `SaveCategoryRequest` | `CategoryVO` |
| 后台 | DELETE | `/api/admin/category/{id}` | 删除分类 | 路径参数 `id` | `null` |
| 后台 | GET | `/api/admin/comment/list` | 评论分页 | `pageNum,pageSize` | `PageResult<CommentVO>` |
| 后台 | DELETE | `/api/admin/comment/{id}` | 删除评论 | 路径参数 `id` | `null` |

## 9. 安全机制

### 9.1 认证与授权方案

当前项目使用的是：

- `JWT + 自定义拦截器`
- 未使用 Spring Security
- 未使用 OAuth2

认证流程：

1. 登录成功后由后端生成 JWT。
2. 前端把 Token 存入 `localStorage`。
3. Axios 请求拦截器自动注入 `Authorization: Bearer <token>`。
4. `JwtInterceptor` 解析 Token 并写入 `AuthContext`。

### 9.2 权限控制粒度

| 粒度 | 实现方式 | 说明 |
| --- | --- | --- |
| 未登录 / 已登录 | `@LoginRequired` | 登录后才能访问个人中心、发布、互动接口 |
| 普通用户 / 管理员 | `@AdminRequired` | 管理后台整组接口受管理员权限保护 |
| 作者权限 | Service 层判断 | 例如只能编辑/删除自己的食谱、删除自己的评论 |

### 9.3 数据校验策略

使用 `jakarta.validation`：

- `@NotBlank`
- `@NotNull`
- `@Size`
- `@Min`
- `@Max`

典型场景：

- 注册用户名、密码、确认密码必填
- 发布食谱要求标题和分类必填
- 评论要求 `foodId` 与 `content` 必填
- 用户资料 `age` 限制在 `0~150`

### 9.4 当前安全风险

1. 密码采用 `MD5`，不适合生产环境。  
2. `jwt.secret` 直接写在配置文件。  
3. `spring.datasource.password` 直接写在配置文件。  
4. CORS 策略较宽：`allowedOriginPatterns("*") + allowCredentials(true)`。  
5. 登出不做服务端 Token 失效，当前是纯 JWT 无状态方案。

## 10. 核心业务流程

### 10.1 用户登录流程

```mermaid
flowchart TD
    A[用户提交用户名密码] --> B[UserController.login]
    B --> C[UserServiceImpl.login]
    C --> D[按用户名查 user]
    D --> E{密码正确且状态正常?}
    E -- 否 --> F[抛出业务异常]
    E -- 是 --> G[JwtUtil.createToken]
    G --> H[返回 token + user 信息]
    H --> I[前端写入 Pinia 和 localStorage]
```

### 10.2 发布食谱与审核流程

```mermaid
flowchart TD
    A[用户填写食谱并提交] --> B[FoodController.create]
    B --> C[FoodServiceImpl.createFood]
    C --> D[校验分类存在]
    D --> E[保存 food 主表]
    E --> F[保存 food_image]
    F --> G[用户作品数 +1]
    G --> H[状态设为 PENDING]
    H --> I[管理员查看待审核列表]
    I --> J[AdminController.auditFood]
    J --> K[FoodServiceImpl.auditFood]
    K --> L{通过还是拒绝}
    L -- 通过 --> M[状态 = APPROVED]
    L -- 拒绝 --> N[状态 = REJECTED]
    M --> O[发送审核通知]
    N --> O
```

### 10.3 点赞 / 评论 / 关注通知流程

```mermaid
flowchart TD
    A[用户执行点赞/评论/关注] --> B[对应 Controller]
    B --> C[对应 Service]
    C --> D[写入 like_record/comment/follow]
    D --> E[更新 food/comment/user 计数]
    E --> F[构造 NotificationCommand]
    F --> G[NotificationServiceImpl.create]
    G --> H{是否自己给自己触发?}
    H -- 是 --> I[skipIfSelf 跳过]
    H -- 否 --> J[NotificationMapper.insert]
```
## 11. 项目亮点与技术难点

### 11.1 技术亮点

1. 领域拆分清晰：后端按 `user / food / comment / like / collect / category / admin` 进行模块化组织。  
2. 统一响应与异常处理：使用 `R`、`ResultCode`、`GlobalExceptionHandler`。  
3. 食谱内容采用结构化 JSON 存储：食材与步骤均为结构化列表。  
4. 社区互动链路完整：已实现点赞、收藏、评论、关注作者、通知提醒。  
5. 后台治理链路完整：有审核、下架、分类管理、用户管理、数据看板。  
6. 图片上传链路完整：前后端都支持图片上传，并暴露 `/files/**` 访问路径。

### 11.2 技术难点及解决方案

#### 难点 1：食谱步骤与图片的结构化存储

解决方案：

- `SaveFoodRequest` 接收 `ingredients` 与 `steps`
- `FoodSupport.writeJson()` 把结构化对象序列化为 JSON 存表
- `FoodSupport.readList()` 在详情查询时再反序列化出来

#### 难点 2：互动计数一致性

解决方案：

- 收藏、点赞、评论、关注等操作都使用数据库原子更新 SQL
- 通过 `GREATEST(IFNULL(field, 0) +/- delta, 0)` 防止负数

#### 难点 3：评论树构建

解决方案：

- 先查询平铺评论
- 再通过 `parentId` 构建树
- 同时补齐用户信息与点赞状态

#### 难点 4：后台看板统计

解决方案：

- `AdminServiceImpl.getDashboard()` 直接统计数据库
- 最近 7 日发布量通过循环按天统计生成数组

### 11.3 当前明显问题与技术债

1. Redis 已接入但未真正用于缓存。  
2. SQL 初始化脚本与 Java 实体存在结构漂移：`age` 字段需要补丁。  
3. 多处中文字符串存在乱码，影响后端消息、SQL 种子数据和部分前端页面。  
4. 个别前端页面仍有编译/运行风险：如 `FoodDetail.vue` 图标导入缺失，`UserCenter.vue`、`UserManage.vue` 存在模板损坏痕迹。  
5. 密码算法与敏感配置不适合生产环境。

## 12. 部署说明

### 12.1 环境要求

| 组件 | 要求 |
| --- | --- |
| JDK | 17 |
| Maven | 3.9.x |
| Node.js | 能正常运行 Vite 7 与 npm |
| MySQL | 8.x |
| Redis | 7.x 目标环境 |

### 12.2 启动步骤

#### 后端

1. 确保 MySQL 与 Redis 可访问。  
2. 检查 `application-dev.yml` 中数据源、Redis、上传目录配置。  
3. 新库可依赖 `spring.sql.init.mode=always` 自动初始化。  
4. 老库需额外执行：

```sql
ALTER TABLE `user`
  ADD COLUMN `age` int DEFAULT NULL AFTER `phone`;
```

5. 启动后端：

```bash
mvn spring-boot:run
```

#### 前端

1. 安装依赖

```bash
npm install
```

2. 启动开发环境

```bash
npm run dev
```

3. 前端默认通过 Vite 代理访问 `http://localhost:9000`

### 12.3 配置项说明

#### `application.yml`

| 配置项 | 含义 |
| --- | --- |
| `server.port` | 后端服务端口，当前为 9000 |
| `spring.application.name` | Spring 应用名 |
| `spring.profiles.active` | 激活环境，当前为 `dev` |
| `spring.servlet.multipart.max-file-size` | 单文件上传上限 |
| `spring.servlet.multipart.max-request-size` | 单次请求总上传上限 |
| `mybatis-plus.configuration.map-underscore-to-camel-case` | 下划线字段自动映射驼峰属性 |
| `mybatis-plus.global-config.banner` | 关闭 MyBatis-Plus Banner |
| `jwt.secret` | JWT 签名密钥 |
| `jwt.expiration` | JWT 有效期，单位秒 |
| `file.upload-path` | 本地上传根目录 |
| `file.access-path` | 对外访问文件的 URL 前缀 |

#### `application-dev.yml`

| 配置项 | 含义 |
| --- | --- |
| `spring.datasource.url` | MySQL 连接串，当前连接 `localhost:3307/food_share_db` |
| `spring.datasource.username` | MySQL 用户名 |
| `spring.datasource.password` | MySQL 密码 |
| `spring.datasource.driver-class-name` | MySQL JDBC 驱动类 |
| `spring.data.redis.host` | Redis 主机 |
| `spring.data.redis.port` | Redis 端口 |
| `spring.data.redis.database` | Redis DB 索引 |
| `spring.data.redis.timeout` | Redis 连接超时 |
| `spring.sql.init.mode` | 是否启动时执行 SQL 脚本 |
| `spring.sql.init.encoding` | 初始化 SQL 编码 |
| `spring.sql.init.schema-locations` | 建表脚本位置 |
| `spring.sql.init.data-locations` | 种子数据脚本位置 |
| `knife4j.enable` | 是否启用 Knife4j |
| `file.upload-path` | 开发环境上传目录 |
| `file.access-path` | 开发环境文件访问前缀 |

## 附录：关键实现代码摘录

### A. JWT 生成

```java
public String createToken(Long userId, Integer role) {
    Instant now = Instant.now();
    Instant expireAt = now.plusSeconds(jwtConfig.getExpiration());
    return Jwts.builder()
        .subject(String.valueOf(userId))
        .claim("userId", userId)
        .claim("role", role)
        .issuedAt(Date.from(now))
        .expiration(Date.from(expireAt))
        .signWith(getSecretKey())
        .compact();
}
```

### B. 食谱详情组装

```java
detailVO.setImages(foodImageMapper.selectList(new LambdaQueryWrapper<FoodImage>()
        .eq(FoodImage::getFoodId, food.getId())
        .orderByAsc(FoodImage::getSort)
        .orderByAsc(FoodImage::getId))
    .stream()
    .map(FoodImage::getUrl)
    .toList());
detailVO.setIngredients(readList(food.getIngredients(), new TypeReference<List<FoodIngredientItem>>() { }));
detailVO.setSteps(readList(food.getContent(), new TypeReference<List<FoodStepItem>>() { }));
```

### C. 通知跳过“自己给自己发消息”

```java
if (command.isSkipIfSelf() && Objects.equals(command.getUserId(), command.getSenderId())) {
    return;
}
notificationMapper.insert(notificationFactory.create(command));
```

## 总结

从实际代码看，`FoodShare` 已经具备一个食谱社区平台的主干能力：

- 前台有内容浏览、搜索、分类、详情、点赞、收藏、评论、关注、发布
- 后台有审核、下架、分类管理、用户管理、数据看板
- 后端模块划分清晰，业务边界明确

但同时，当前项目也明确存在三类需要继续收敛的问题：

1. 编码/乱码与个别前端模板损坏问题。
2. 数据库脚本与实体结构漂移问题。
3. Redis 与安全能力“接入了但还没真正用好”的问题。
