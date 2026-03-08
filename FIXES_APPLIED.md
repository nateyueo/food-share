# 修复总结 / Fixes Applied

## 已修复的问题 / Issues Fixed

### 1. ✅ 数据库编码问题 (Database Encoding Issue)
**问题**: 分类显示乱码 (Category garbled text)
**原因**: application-dev.yml 使用 `characterEncoding=utf8` 而不是 `utf8mb4`
**修复**:
- 文件: `food-share-backend/src/main/resources/application-dev.yml`
- 改为: `characterEncoding=utf8mb4`

### 2. ✅ 图片上传功能 (Image Upload)
**问题**: 无法上传图片
**原因**:
- 前端响应处理错误 (axios 拦截器已解包数据)
- 缺少上传目录
- 缺少图标导入

**修复**:
- 文件: `food-share-frontend/src/views/food/FoodPublish.vue`
  - 修正响应处理: `form.cover = url` (不是 `res.url`)
  - 添加图标导入: `Plus, Delete`
- 创建目录: `food-share-backend/uploads/food/` 和 `uploads/avatar/`

### 3. ✅ 登录响应处理 (Login Response Handling)
**问题**: 登录后重复调用 getUserInfo
**原因**: 后端已返回完整的 LoginVO (包含 token 和 user)
**修复**:
- 文件: `food-share-frontend/src/views/user/Login.vue`
- 直接使用: `loginRes.user` 和 `loginRes.token`
- 添加图标导入: `Bowl`

### 4. ✅ 缺失的图标导入 (Missing Icon Imports)
**修复的文件**:
- `food-share-frontend/src/views/user/Login.vue` - 添加 `Bowl`
- `food-share-frontend/src/views/food/FoodList.vue` - 添加 `Bowl`
- `food-share-frontend/src/views/food/FoodDetail.vue` - 添加 `ArrowLeft, Star, StarFilled`
- `food-share-frontend/src/views/home/HomePage.vue` - 添加 `Bowl`
- `food-share-frontend/src/views/admin/AdminLayout.vue` - 添加 `Bowl, DataLine, Files, User`
- `food-share-frontend/src/views/admin/Dashboard.vue` - 添加 `User, Files, Clock, Plus`

### 5. ✅ 环境配置 (Environment Configuration)
**问题**: 缺少前端环境配置文件
**修复**:
- 创建文件: `food-share-frontend/.env.development`
- 内容: `VITE_API_BASE_URL=http://localhost:8080/api`

## 如何测试 / How to Test

### 启动后端 (Start Backend)
```bash
cd food-share-backend
mvn spring-boot:run
```

### 启动前端 (Start Frontend)
```bash
cd food-share-frontend
npm install
npm run dev
```

### 测试功能 (Test Features)
1. ✅ 访问首页，检查分类是否正常显示中文
2. ✅ 注册/登录账号
3. ✅ 发布食品，上传封面图片
4. ✅ 查看食品详情，测试点赞/收藏功能
5. ✅ 管理员登录 (admin/admin123)，审核食品

## 注意事项 / Notes

1. **数据库**: 确保 MySQL 已启动，端口 3307，密码 root123456
2. **Redis**: 如需缓存功能，确保 Redis 已启动，端口 6379
3. **首次运行**: 执行 SQL 初始化脚本
   ```bash
   mysql -u root -p < food-share-backend/src/main/resources/sql/init_food_share_db.sql
   mysql -u root -p < food-share-backend/src/main/resources/sql/seed_food_share_db.sql
   ```

## 已知限制 / Known Limitations

1. 图片存储使用本地文件系统 (./uploads/)，生产环境建议使用 OSS
2. 推荐算法目前仅返回热门食品，未实现个性化推荐
3. 评论功能支持二级回复，但前端可能需要进一步完善 UI

---
修复时间: 2026-03-05
