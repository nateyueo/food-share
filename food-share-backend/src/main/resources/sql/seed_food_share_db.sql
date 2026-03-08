SET NAMES utf8mb4;

USE `food_share_db`;

START TRANSACTION;

SET @avatar_admin := 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80';
SET @avatar_alice := 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80';
SET @avatar_bob := 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=400&q=80';
SET @avatar_charlie := 'https://images.unsplash.com/photo-1504257432389-52343af06ae3?auto=format&fit=crop&w=400&q=80';
SET @avatar_daisy := 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=400&q=80';

SET @cover_pasta := 'https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?auto=format&fit=crop&w=1200&q=80';
SET @cover_muffin := 'https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=1200&q=80';
SET @cover_drink := 'https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?auto=format&fit=crop&w=1200&q=80';
SET @cover_salad := 'https://images.unsplash.com/photo-1546793665-c74683f339c1?auto=format&fit=crop&w=1200&q=80';
SET @cover_soup := 'https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=1200&q=80';
SET @cover_eggplant := 'https://images.unsplash.com/photo-1512058564366-18510be2db19?auto=format&fit=crop&w=1200&q=80';

INSERT INTO `user` (
  `username`, `password`, `nickname`, `avatar`, `email`, `phone`, `age`, `gender`,
  `bio`, `role`, `status`, `food_count`, `follow_count`, `fans_count`,
  `create_time`, `update_time`
)
VALUES
  ('admin', MD5('admin123456'), '系统管理员', @avatar_admin, 'admin@foodshare.local', '13800000001', 28, 1,
   '负责平台审核、分类管理和全站内容维护。', 1, 1, 0, 0, 0, NOW() - INTERVAL 30 DAY, NOW() - INTERVAL 1 DAY),
  ('alice', MD5('alice123456'), '小艾', @avatar_alice, 'alice@qq.com', '13800000002', 22, 2,
   '偏爱快手家常菜，也喜欢把食谱整理得很清楚。', 0, 1, 0, 0, 0, NOW() - INTERVAL 20 DAY, NOW() - INTERVAL 1 DAY),
  ('bob', MD5('bob123456'), '阿博', @avatar_bob, 'bob@qq.com', '13800000003', 24, 1,
   '热衷烘焙和摆盘，喜欢研究甜点口感。', 0, 1, 0, 0, 0, NOW() - INTERVAL 18 DAY, NOW() - INTERVAL 1 DAY),
  ('charlie', MD5('charlie123456'), '小晨', @avatar_charlie, 'charlie@qq.com', '13800000004', 23, 1,
   '喜欢清爽饮品和低负担料理，做法尽量简单。', 0, 1, 0, 0, 0, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 1 DAY),
  ('daisy', MD5('daisy123456'), '小黛', @avatar_daisy, 'daisy@qq.com', '13800000005', 21, 2,
   '减脂轻食爱好者，常分享高蛋白和轻卡搭配。', 0, 1, 0, 0, 0, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 1 DAY)
ON DUPLICATE KEY UPDATE
  `password` = VALUES(`password`),
  `nickname` = VALUES(`nickname`),
  `avatar` = VALUES(`avatar`),
  `email` = VALUES(`email`),
  `phone` = VALUES(`phone`),
  `age` = VALUES(`age`),
  `gender` = VALUES(`gender`),
  `bio` = VALUES(`bio`),
  `role` = VALUES(`role`),
  `status` = VALUES(`status`),
  `update_time` = NOW();

UPDATE `user`
SET `email` = CONCAT(`id`, `id`, `id`, '@qq.com')
WHERE `email` IS NULL OR TRIM(`email`) = '';

INSERT INTO `category` (`name`, `icon`, `sort_order`, `status`, `parent_id`, `created_at`)
SELECT '家常菜', @cover_pasta, 90, 1, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `name` = '家常菜');

INSERT INTO `category` (`name`, `icon`, `sort_order`, `status`, `parent_id`, `created_at`)
SELECT '烘焙甜点', @cover_muffin, 80, 1, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `name` = '烘焙甜点');

INSERT INTO `category` (`name`, `icon`, `sort_order`, `status`, `parent_id`, `created_at`)
SELECT '饮品', @cover_drink, 70, 1, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `name` = '饮品');

INSERT INTO `category` (`name`, `icon`, `sort_order`, `status`, `parent_id`, `created_at`)
SELECT '减脂轻食', @cover_salad, 60, 1, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `name` = '减脂轻食');

INSERT INTO `category` (`name`, `icon`, `sort_order`, `status`, `parent_id`, `created_at`)
SELECT '汤羹粥品', @cover_soup, 50, 1, 0, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `name` = '汤羹粥品');

SET @admin_id := (SELECT `id` FROM `user` WHERE `username` = 'admin' LIMIT 1);
SET @alice_id := (SELECT `id` FROM `user` WHERE `username` = 'alice' LIMIT 1);
SET @bob_id := (SELECT `id` FROM `user` WHERE `username` = 'bob' LIMIT 1);
SET @charlie_id := (SELECT `id` FROM `user` WHERE `username` = 'charlie' LIMIT 1);
SET @daisy_id := (SELECT `id` FROM `user` WHERE `username` = 'daisy' LIMIT 1);

SET @cat_home := (SELECT `id` FROM `category` WHERE `name` = '家常菜' LIMIT 1);
SET @cat_baking := (SELECT `id` FROM `category` WHERE `name` = '烘焙甜点' LIMIT 1);
SET @cat_drink := (SELECT `id` FROM `category` WHERE `name` = '饮品' LIMIT 1);
SET @cat_light := (SELECT `id` FROM `category` WHERE `name` = '减脂轻食' LIMIT 1);
SET @cat_soup := (SELECT `id` FROM `category` WHERE `name` = '汤羹粥品' LIMIT 1);

INSERT INTO `food` (
  `user_id`, `category_id`, `title`, `cover`, `description`, `content`, `ingredients`,
  `cook_time`, `difficulty`, `view_count`, `like_count`, `collect_count`, `comment_count`,
  `status`, `is_top`, `tags`, `create_time`, `update_time`
)
SELECT
  @alice_id, @cat_home, '家常番茄意面', @cover_pasta,
  '酸甜开胃，步骤简单，适合工作日快速做一餐。',
  '[{"img":"https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?auto=format&fit=crop&w=1200&q=80","desc":"番茄炒软后加入少量清水煮出酱汁。"},{"img":"https://images.unsplash.com/photo-1555949258-eb67b1ef0ceb?auto=format&fit=crop&w=1200&q=80","desc":"意面煮至八分熟后拌入酱汁，再撒少量黑胡椒。"}]',
  '[{"name":"意面","amount":"180g"},{"name":"番茄","amount":"2个"},{"name":"鸡蛋","amount":"2个"},{"name":"番茄酱","amount":"1勺"}]',
  20, 1, 168, 0, 0, 0, 1, 1, '家常菜,快手,意面', NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 1 DAY
WHERE @alice_id IS NOT NULL AND @cat_home IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food` WHERE `title` = '家常番茄意面');

INSERT INTO `food` (
  `user_id`, `category_id`, `title`, `cover`, `description`, `content`, `ingredients`,
  `cook_time`, `difficulty`, `view_count`, `like_count`, `collect_count`, `comment_count`,
  `status`, `is_top`, `tags`, `create_time`, `update_time`
)
SELECT
  @bob_id, @cat_baking, '双倍巧克力麦芬', @cover_muffin,
  '口感扎实湿润，适合下午茶和周末烘焙。',
  '[{"img":"https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=1200&q=80","desc":"先混合粉类和可可粉，再加入鸡蛋和牛奶。"},{"img":"https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=1200&q=80","desc":"装模后放入烤箱，表面撒巧克力豆。"}]',
  '[{"name":"低筋面粉","amount":"180g"},{"name":"可可粉","amount":"20g"},{"name":"鸡蛋","amount":"2个"},{"name":"牛奶","amount":"120ml"}]',
  35, 2, 126, 0, 0, 0, 1, 0, '烘焙甜点,麦芬,巧克力', NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 1 DAY
WHERE @bob_id IS NOT NULL AND @cat_baking IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food` WHERE `title` = '双倍巧克力麦芬');

INSERT INTO `food` (
  `user_id`, `category_id`, `title`, `cover`, `description`, `content`, `ingredients`,
  `cook_time`, `difficulty`, `view_count`, `like_count`, `collect_count`, `comment_count`,
  `status`, `is_top`, `tags`, `create_time`, `update_time`
)
SELECT
  @charlie_id, @cat_drink, '青柠气泡饮', @cover_drink,
  '清爽解腻，适合夏天聚会，当前作为待审核示例。',
  '[{"img":"https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?auto=format&fit=crop&w=1200&q=80","desc":"青柠切片压出香气。"},{"img":"https://images.unsplash.com/photo-1470337458703-46ad1756a187?auto=format&fit=crop&w=1200&q=80","desc":"加入气泡水和冰块，最后点缀薄荷叶。"}]',
  '[{"name":"青柠","amount":"1个"},{"name":"气泡水","amount":"300ml"},{"name":"薄荷叶","amount":"少量"}]',
  8, 1, 46, 0, 0, 0, 0, 0, '饮品,清爽,低糖', NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 1 DAY
WHERE @charlie_id IS NOT NULL AND @cat_drink IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food` WHERE `title` = '青柠气泡饮');

INSERT INTO `food` (
  `user_id`, `category_id`, `title`, `cover`, `description`, `content`, `ingredients`,
  `cook_time`, `difficulty`, `view_count`, `like_count`, `collect_count`, `comment_count`,
  `status`, `is_top`, `tags`, `create_time`, `update_time`
)
SELECT
  @daisy_id, @cat_light, '鸡胸肉凯撒沙拉', @cover_salad,
  '高蛋白低负担，适合作为健身期的午餐选择。',
  '[{"img":"https://images.unsplash.com/photo-1546793665-c74683f339c1?auto=format&fit=crop&w=1200&q=80","desc":"鸡胸肉提前煎熟切片。"},{"img":"https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=1200&q=80","desc":"生菜、番茄和鸡胸肉拌匀后淋上酱汁。"}]',
  '[{"name":"鸡胸肉","amount":"150g"},{"name":"生菜","amount":"100g"},{"name":"小番茄","amount":"8颗"},{"name":"凯撒酱","amount":"2勺"}]',
  18, 1, 95, 0, 0, 0, 1, 0, '减脂轻食,高蛋白,沙拉', NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 1 DAY
WHERE @daisy_id IS NOT NULL AND @cat_light IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food` WHERE `title` = '鸡胸肉凯撒沙拉');

INSERT INTO `food` (
  `user_id`, `category_id`, `title`, `cover`, `description`, `content`, `ingredients`,
  `cook_time`, `difficulty`, `view_count`, `like_count`, `collect_count`, `comment_count`,
  `status`, `is_top`, `tags`, `create_time`, `update_time`
)
SELECT
  @alice_id, @cat_soup, '南瓜小米浓汤', @cover_soup,
  '口感细腻，适合早餐或晚餐，当前作为审核未通过示例。',
  '[{"img":"https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=1200&q=80","desc":"南瓜蒸熟后与小米一起煮软。"},{"img":"https://images.unsplash.com/photo-1476718406336-bb5a9690ee2a?auto=format&fit=crop&w=1200&q=80","desc":"破壁机打细后小火再煮两分钟。"}]',
  '[{"name":"南瓜","amount":"200g"},{"name":"小米","amount":"80g"},{"name":"清水","amount":"800ml"}]',
  30, 1, 36, 0, 0, 0, 2, 0, '汤羹粥品,早餐,暖胃', NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 2 DAY
WHERE @alice_id IS NOT NULL AND @cat_soup IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food` WHERE `title` = '南瓜小米浓汤');

INSERT INTO `food` (
  `user_id`, `category_id`, `title`, `cover`, `description`, `content`, `ingredients`,
  `cook_time`, `difficulty`, `view_count`, `like_count`, `collect_count`, `comment_count`,
  `status`, `is_top`, `tags`, `create_time`, `update_time`
)
SELECT
  @bob_id, @cat_home, '家常红烧茄子', @cover_eggplant,
  '下饭又入味，当前作为用户主动下架示例。',
  '[{"img":"https://images.unsplash.com/photo-1512058564366-18510be2db19?auto=format&fit=crop&w=1200&q=80","desc":"茄子切条后少油煎软。"},{"img":"https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=1200&q=80","desc":"加入蒜末和酱汁翻炒均匀即可。"}]',
  '[{"name":"茄子","amount":"2根"},{"name":"蒜末","amount":"1勺"},{"name":"生抽","amount":"2勺"},{"name":"蚝油","amount":"1勺"}]',
  22, 1, 58, 0, 0, 0, 3, 0, '家常菜,下饭,茄子', NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 1 DAY
WHERE @bob_id IS NOT NULL AND @cat_home IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food` WHERE `title` = '家常红烧茄子');

SET @food_1 := (SELECT `id` FROM `food` WHERE `title` = '家常番茄意面' LIMIT 1);
SET @food_2 := (SELECT `id` FROM `food` WHERE `title` = '双倍巧克力麦芬' LIMIT 1);
SET @food_3 := (SELECT `id` FROM `food` WHERE `title` = '青柠气泡饮' LIMIT 1);
SET @food_4 := (SELECT `id` FROM `food` WHERE `title` = '鸡胸肉凯撒沙拉' LIMIT 1);
SET @food_5 := (SELECT `id` FROM `food` WHERE `title` = '南瓜小米浓汤' LIMIT 1);
SET @food_6 := (SELECT `id` FROM `food` WHERE `title` = '家常红烧茄子' LIMIT 1);

INSERT INTO `food_image` (`food_id`, `url`, `sort`)
SELECT @food_1, @cover_pasta, 1
WHERE @food_1 IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food_image` WHERE `food_id` = @food_1 AND `sort` = 1);

INSERT INTO `food_image` (`food_id`, `url`, `sort`)
SELECT @food_1, 'https://images.unsplash.com/photo-1555949258-eb67b1ef0ceb?auto=format&fit=crop&w=1200&q=80', 2
WHERE @food_1 IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food_image` WHERE `food_id` = @food_1 AND `sort` = 2);

INSERT INTO `food_image` (`food_id`, `url`, `sort`)
SELECT @food_2, @cover_muffin, 1
WHERE @food_2 IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food_image` WHERE `food_id` = @food_2 AND `sort` = 1);

INSERT INTO `food_image` (`food_id`, `url`, `sort`)
SELECT @food_3, @cover_drink, 1
WHERE @food_3 IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food_image` WHERE `food_id` = @food_3 AND `sort` = 1);

INSERT INTO `food_image` (`food_id`, `url`, `sort`)
SELECT @food_4, @cover_salad, 1
WHERE @food_4 IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food_image` WHERE `food_id` = @food_4 AND `sort` = 1);

INSERT INTO `food_image` (`food_id`, `url`, `sort`)
SELECT @food_5, @cover_soup, 1
WHERE @food_5 IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food_image` WHERE `food_id` = @food_5 AND `sort` = 1);

INSERT INTO `food_image` (`food_id`, `url`, `sort`)
SELECT @food_6, @cover_eggplant, 1
WHERE @food_6 IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `food_image` WHERE `food_id` = @food_6 AND `sort` = 1);

INSERT IGNORE INTO `collect_record` (`user_id`, `food_id`, `create_time`)
SELECT @bob_id, @food_1, NOW() - INTERVAL 2 DAY
WHERE @bob_id IS NOT NULL AND @food_1 IS NOT NULL
UNION ALL
SELECT @charlie_id, @food_1, NOW() - INTERVAL 1 DAY
WHERE @charlie_id IS NOT NULL AND @food_1 IS NOT NULL
UNION ALL
SELECT @alice_id, @food_2, NOW() - INTERVAL 12 HOUR
WHERE @alice_id IS NOT NULL AND @food_2 IS NOT NULL
UNION ALL
SELECT @daisy_id, @food_4, NOW() - INTERVAL 6 HOUR
WHERE @daisy_id IS NOT NULL AND @food_4 IS NOT NULL;

INSERT IGNORE INTO `follow` (`user_id`, `follow_user_id`, `create_time`)
SELECT @alice_id, @bob_id, NOW() - INTERVAL 9 DAY
WHERE @alice_id IS NOT NULL AND @bob_id IS NOT NULL
UNION ALL
SELECT @bob_id, @alice_id, NOW() - INTERVAL 8 DAY
WHERE @bob_id IS NOT NULL AND @alice_id IS NOT NULL
UNION ALL
SELECT @charlie_id, @alice_id, NOW() - INTERVAL 5 DAY
WHERE @charlie_id IS NOT NULL AND @alice_id IS NOT NULL
UNION ALL
SELECT @daisy_id, @alice_id, NOW() - INTERVAL 3 DAY
WHERE @daisy_id IS NOT NULL AND @alice_id IS NOT NULL;

INSERT INTO `comment` (
  `food_id`, `user_id`, `parent_id`, `reply_user_id`, `content`,
  `like_count`, `status`, `create_time`, `update_time`
)
SELECT
  @food_1, @bob_id, 0, NULL, '这个番茄意面配色很好看，步骤也清楚，我周末就试试。',
  0, 1, NOW() - INTERVAL 30 HOUR, NOW() - INTERVAL 30 HOUR
WHERE @food_1 IS NOT NULL AND @bob_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `comment`
    WHERE `food_id` = @food_1 AND `user_id` = @bob_id
      AND `content` = '这个番茄意面配色很好看，步骤也清楚，我周末就试试。'
  );

SET @comment_1 := (
  SELECT `id` FROM `comment`
  WHERE `food_id` = @food_1 AND `user_id` = @bob_id
    AND `content` = '这个番茄意面配色很好看，步骤也清楚，我周末就试试。'
  LIMIT 1
);

INSERT INTO `comment` (
  `food_id`, `user_id`, `parent_id`, `reply_user_id`, `content`,
  `like_count`, `status`, `create_time`, `update_time`
)
SELECT
  @food_1, @alice_id, @comment_1, @bob_id, '谢谢喜欢，面条煮到八分熟再拌酱会更入味。',
  0, 1, NOW() - INTERVAL 28 HOUR, NOW() - INTERVAL 28 HOUR
WHERE @food_1 IS NOT NULL AND @alice_id IS NOT NULL AND @comment_1 IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `comment`
    WHERE `food_id` = @food_1 AND `user_id` = @alice_id
      AND `parent_id` = @comment_1
      AND `content` = '谢谢喜欢，面条煮到八分熟再拌酱会更入味。'
  );

INSERT INTO `comment` (
  `food_id`, `user_id`, `parent_id`, `reply_user_id`, `content`,
  `like_count`, `status`, `create_time`, `update_time`
)
SELECT
  @food_2, @daisy_id, 0, NULL, '这个麦芬看起来很扎实，适合配无糖咖啡。',
  0, 1, NOW() - INTERVAL 18 HOUR, NOW() - INTERVAL 18 HOUR
WHERE @food_2 IS NOT NULL AND @daisy_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `comment`
    WHERE `food_id` = @food_2 AND `user_id` = @daisy_id
      AND `content` = '这个麦芬看起来很扎实，适合配无糖咖啡。'
  );

INSERT INTO `comment` (
  `food_id`, `user_id`, `parent_id`, `reply_user_id`, `content`,
  `like_count`, `status`, `create_time`, `update_time`
)
SELECT
  @food_4, @charlie_id, 0, NULL, '高蛋白这点很棒，晚餐照着做应该刚好。',
  0, 1, NOW() - INTERVAL 10 HOUR, NOW() - INTERVAL 10 HOUR
WHERE @food_4 IS NOT NULL AND @charlie_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `comment`
    WHERE `food_id` = @food_4 AND `user_id` = @charlie_id
      AND `content` = '高蛋白这点很棒，晚餐照着做应该刚好。'
  );

SET @comment_2 := (
  SELECT `id` FROM `comment`
  WHERE `food_id` = @food_2 AND `user_id` = @daisy_id
    AND `content` = '这个麦芬看起来很扎实，适合配无糖咖啡。'
  LIMIT 1
);

INSERT IGNORE INTO `like_record` (`user_id`, `target_id`, `target_type`, `create_time`)
SELECT @bob_id, @food_1, 1, NOW() - INTERVAL 20 HOUR
WHERE @bob_id IS NOT NULL AND @food_1 IS NOT NULL
UNION ALL
SELECT @charlie_id, @food_1, 1, NOW() - INTERVAL 16 HOUR
WHERE @charlie_id IS NOT NULL AND @food_1 IS NOT NULL
UNION ALL
SELECT @daisy_id, @food_1, 1, NOW() - INTERVAL 8 HOUR
WHERE @daisy_id IS NOT NULL AND @food_1 IS NOT NULL
UNION ALL
SELECT @alice_id, @food_2, 1, NOW() - INTERVAL 7 HOUR
WHERE @alice_id IS NOT NULL AND @food_2 IS NOT NULL
UNION ALL
SELECT @alice_id, @comment_2, 2, NOW() - INTERVAL 6 HOUR
WHERE @alice_id IS NOT NULL AND @comment_2 IS NOT NULL;

INSERT INTO `notification` (
  `user_id`, `sender_id`, `type`, `content`, `target_id`, `is_read`, `create_time`
)
SELECT
  @alice_id, @bob_id, 3, '阿博关注了你，快去看看他的主页吧。', @bob_id, 0, NOW() - INTERVAL 8 DAY
WHERE @alice_id IS NOT NULL AND @bob_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `notification`
    WHERE `user_id` = @alice_id AND `sender_id` = @bob_id AND `type` = 3
      AND `content` = '阿博关注了你，快去看看他的主页吧。'
  );

INSERT INTO `notification` (
  `user_id`, `sender_id`, `type`, `content`, `target_id`, `is_read`, `create_time`
)
SELECT
  @alice_id, @bob_id, 2, '阿博评论了你的食谱《家常番茄意面》。', @food_1, 0, NOW() - INTERVAL 30 HOUR
WHERE @alice_id IS NOT NULL AND @bob_id IS NOT NULL AND @food_1 IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `notification`
    WHERE `user_id` = @alice_id AND `sender_id` = @bob_id AND `type` = 2
      AND `target_id` = @food_1
  );

INSERT INTO `notification` (
  `user_id`, `sender_id`, `type`, `content`, `target_id`, `is_read`, `create_time`
)
SELECT
  @alice_id, @admin_id, 4, '你的食谱《南瓜小米浓汤》未通过审核，请调整描述后重新提交。', @food_5, 0, NOW() - INTERVAL 2 DAY
WHERE @alice_id IS NOT NULL AND @admin_id IS NOT NULL AND @food_5 IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM `notification`
    WHERE `user_id` = @alice_id AND `sender_id` = @admin_id AND `type` = 4
      AND `target_id` = @food_5
  );

UPDATE `comment` c
SET `like_count` = (
  SELECT COUNT(*)
  FROM `like_record` lr
  WHERE lr.`target_type` = 2 AND lr.`target_id` = c.`id`
);

UPDATE `food` f
SET `collect_count` = (
      SELECT COUNT(*) FROM `collect_record` cr WHERE cr.`food_id` = f.`id`
    ),
    `like_count` = (
      SELECT COUNT(*) FROM `like_record` lr WHERE lr.`target_type` = 1 AND lr.`target_id` = f.`id`
    ),
    `comment_count` = (
      SELECT COUNT(*) FROM `comment` c WHERE c.`food_id` = f.`id` AND c.`status` = 1
    );

UPDATE `user` u
SET `food_count` = (
      SELECT COUNT(*) FROM `food` f WHERE f.`user_id` = u.`id`
    ),
    `follow_count` = (
      SELECT COUNT(*) FROM `follow` fo WHERE fo.`user_id` = u.`id`
    ),
    `fans_count` = (
      SELECT COUNT(*) FROM `follow` fo WHERE fo.`follow_user_id` = u.`id`
    );

COMMIT;
