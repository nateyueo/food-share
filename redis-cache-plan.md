# Redis 缓存方案 B 计划

## 1. 目标

在当前已经使用 Redis 完成忘记密码 ticket 和旧 JWT 失效控制的基础上，再补一层“毕设够用”的业务缓存，提升项目完整度，但不把系统复杂化。

本轮只做 3 个缓存点：

1. 启用分类列表
2. 页面背景配置
3. 热门食谱列表

## 2. 为什么选这 3 个点

### 2.1 分类列表

- 前台首页、发布页、分类筛选都会读取
- 读多写少
- 后台分类管理更新点明确，适合做缓存 + 手动失效

### 2.2 页面背景配置

- 本质上就是站点配置
- 查询频率高，修改频率低
- 后台改完立即删缓存即可

### 2.3 热门食谱

- 首页热门区是典型热点数据
- 查询排序固定
- 能体现 Redis 在业务侧的价值

## 3. 不纳入本轮的内容

为了避免把一致性做复杂，本轮不做：

1. 食谱详情缓存
2. 搜索结果缓存
3. 用户资料缓存
4. 后台看板短缓存

原因：

- 这些数据变动更频繁
- 当前项目最近还在持续迭代这些模块
- 容易出现脏数据，调试成本高

## 4. 缓存 Key 规划

统一前缀使用 `foodshare:`

### 4.1 分类

- `foodshare:category:enabled`
- `foodshare:category:all`

### 4.2 站点背景

- `foodshare:site:backgrounds`

### 4.3 热门食谱

- `foodshare:food:hot`

## 5. TTL 规划

采用固定 TTL，简单易讲：

1. 分类缓存：30 分钟
2. 背景配置缓存：30 分钟
3. 热门食谱缓存：10 分钟

## 6. 失效策略

采用最适合当前项目的 `Cache-Aside`：

1. 读请求：
   - 先查 Redis
   - 没命中再查 MySQL
   - 查到后回写 Redis

2. 写请求：
   - 先更新 MySQL
   - 成功后删除对应 Redis key

## 7. 具体失效点

### 7.1 分类缓存失效

以下操作后删除：

1. 新增分类
2. 修改分类
3. 删除分类

同时清掉：

1. `foodshare:category:enabled`
2. `foodshare:category:all`

### 7.2 背景配置缓存失效

以下操作后删除：

1. 后台更新页面背景配置

同时清掉：

1. `foodshare:site:backgrounds`

### 7.3 热门食谱缓存失效

以下操作后删除：

1. 新建食谱
2. 修改食谱
3. 删除食谱
4. 用户下架食谱
5. 管理员审核食谱
6. 管理员强制下架食谱
7. 食谱点赞/取消点赞
8. 食谱收藏/取消收藏

同时清掉：

1. `foodshare:food:hot`

## 8. 代码改动范围

### 8.1 公共层

1. `Constants.java`
   - 新增缓存 TTL 常量

2. `RedisUtil.java`
   - 增加对象 JSON 读写能力
   - 增加批量删除 key 能力

3. `CacheKeyUtil.java`
   - 新增 Redis 业务缓存 key 生成工具

### 8.2 业务层

1. `CategoryServiceImpl.java`
   - `listEnabledCategories`
   - `listAllCategories`
   - `createCategory`
   - `updateCategory`
   - `deleteCategory`

2. `SiteConfigServiceImpl.java`
   - `listBackgroundConfigs`
   - `updateBackgroundConfig`

3. `FoodServiceImpl.java`
   - `listHotFoods`
   - 所有会影响热门数据的写操作

4. `CollectServiceImpl.java`
   - 收藏/取消收藏后清热门缓存

5. `LikeServiceImpl.java`
   - 食谱点赞/取消点赞后清热门缓存
   - 评论点赞不影响热门食谱排序，不清热门缓存

## 9. 实施顺序

1. 先补公共缓存工具
2. 再接入分类缓存
3. 再接入背景配置缓存
4. 最后接入热门食谱缓存
5. 编译验证
6. 启动验证

## 10. 预期结果

完成后，项目中的 Redis 将同时承担：

1. 忘记密码 ticket 存储
2. 密码重置后的旧 JWT 失效控制
3. 启用分类列表缓存
4. 页面背景配置缓存
5. 热门食谱缓存

这样既能体现 Redis 的实际业务使用，也不会把毕设实现复杂度拉得太高。
