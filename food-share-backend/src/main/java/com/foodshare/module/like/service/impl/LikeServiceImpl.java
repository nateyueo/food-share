package com.foodshare.module.like.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.ResultCode;
import com.foodshare.common.notification.NotificationCommand;
import com.foodshare.common.notification.NotificationService;
import com.foodshare.module.comment.entity.Comment;
import com.foodshare.module.comment.mapper.CommentMapper;
import com.foodshare.module.food.entity.Food;
import com.foodshare.module.food.mapper.FoodMapper;
import com.foodshare.module.like.entity.LikeRecord;
import com.foodshare.module.like.mapper.LikeRecordMapper;
import com.foodshare.module.like.service.LikeService;
import com.foodshare.utils.CacheKeyUtil;
import com.foodshare.utils.RedisUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeServiceImpl implements LikeService {

    private final LikeRecordMapper likeRecordMapper;
    private final FoodMapper foodMapper;
    private final CommentMapper commentMapper;
    private final NotificationService notificationService;
    private final RedisUtil redisUtil;

    public LikeServiceImpl(
        LikeRecordMapper likeRecordMapper,
        FoodMapper foodMapper,
        CommentMapper commentMapper,
        NotificationService notificationService,
        RedisUtil redisUtil
    ) {
        this.likeRecordMapper = likeRecordMapper;
        this.foodMapper = foodMapper;
        this.commentMapper = commentMapper;
        this.notificationService = notificationService;
        this.redisUtil = redisUtil;
    }

    @Override
    @Transactional
    public boolean toggleFoodLike(Long foodId, Long userId) {
        Food food = foodMapper.selectById(foodId);
        if (food == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "食谱不存在");
        }
        LikeRecord existing = getLike(userId, foodId, Constants.LikeTargetType.FOOD);
        if (existing != null) {
            likeRecordMapper.deleteById(existing.getId());
            updateFoodLikeCount(foodId, Constants.Defaults.NEGATIVE_ONE);
            evictHotFoodCache();
            return false;
        }
        LikeRecord likeRecord = new LikeRecord();
        likeRecord.setUserId(userId);
        likeRecord.setTargetId(foodId);
        likeRecord.setTargetType(Constants.LikeTargetType.FOOD);
        likeRecordMapper.insert(likeRecord);
        updateFoodLikeCount(foodId, Constants.Defaults.ONE);
        notificationService.create(NotificationCommand.builder()
            .userId(food.getUserId())
            .senderId(userId)
            .type(Constants.NotificationType.LIKE)
            .content("有人点赞了你的食谱")
            .targetId(foodId)
            .skipIfSelf(true)
            .build());
        evictHotFoodCache();
        return true;
    }

    @Override
    @Transactional
    public boolean toggleCommentLike(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在");
        }
        LikeRecord existing = getLike(userId, commentId, Constants.LikeTargetType.COMMENT);
        if (existing != null) {
            likeRecordMapper.deleteById(existing.getId());
            updateCommentLikeCount(commentId, Constants.Defaults.NEGATIVE_ONE);
            return false;
        }
        LikeRecord likeRecord = new LikeRecord();
        likeRecord.setUserId(userId);
        likeRecord.setTargetId(commentId);
        likeRecord.setTargetType(Constants.LikeTargetType.COMMENT);
        likeRecordMapper.insert(likeRecord);
        updateCommentLikeCount(commentId, Constants.Defaults.ONE);
        notificationService.create(NotificationCommand.builder()
            .userId(comment.getUserId())
            .senderId(userId)
            .type(Constants.NotificationType.LIKE)
            .content("有人点赞了你的评论")
            .targetId(comment.getFoodId())
            .skipIfSelf(true)
            .build());
        return true;
    }

    @Override
    public boolean hasFoodLike(Long foodId, Long userId) {
        return getLike(userId, foodId, Constants.LikeTargetType.FOOD) != null;
    }

    @Override
    public boolean hasCommentLike(Long commentId, Long userId) {
        return getLike(userId, commentId, Constants.LikeTargetType.COMMENT) != null;
    }

    private LikeRecord getLike(Long userId, Long targetId, int type) {
        return likeRecordMapper.selectOne(new LambdaQueryWrapper<LikeRecord>()
            .eq(LikeRecord::getUserId, userId)
            .eq(LikeRecord::getTargetId, targetId)
            .eq(LikeRecord::getTargetType, type)
            .last("limit " + Constants.Defaults.ONE));
    }

    private void updateFoodLikeCount(Long foodId, int delta) {
        LambdaUpdateWrapper<Food> wrapper = new LambdaUpdateWrapper<Food>().eq(Food::getId, foodId);
        applyDelta(wrapper, "like_count", delta);
        foodMapper.update(null, wrapper);
    }

    private void updateCommentLikeCount(Long commentId, int delta) {
        LambdaUpdateWrapper<Comment> wrapper = new LambdaUpdateWrapper<Comment>().eq(Comment::getId, commentId);
        applyDelta(wrapper, "like_count", delta);
        commentMapper.update(null, wrapper);
    }

    private <T> void applyDelta(LambdaUpdateWrapper<T> wrapper, String field, int delta) {
        String operator = delta >= Constants.Defaults.ZERO ? "+" : "-";
        int value = Math.abs(delta);
        wrapper.setSql(field + " = GREATEST(IFNULL(" + field + ", " + Constants.Defaults.ZERO + ") " + operator + " " + value + ", " + Constants.Defaults.ZERO + ")");
    }

    private void evictHotFoodCache() {
        redisUtil.delete(CacheKeyUtil.hotFoods());
    }
}
