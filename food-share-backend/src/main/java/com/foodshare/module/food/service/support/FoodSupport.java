package com.foodshare.module.food.service.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.ResultCode;
import com.foodshare.module.category.entity.Category;
import com.foodshare.module.category.mapper.CategoryMapper;
import com.foodshare.module.collect.entity.CollectRecord;
import com.foodshare.module.collect.mapper.CollectRecordMapper;
import com.foodshare.module.comment.entity.Comment;
import com.foodshare.module.food.dto.FoodIngredientItem;
import com.foodshare.module.food.dto.FoodStepItem;
import com.foodshare.module.food.dto.SaveFoodRequest;
import com.foodshare.module.food.entity.Food;
import com.foodshare.module.food.entity.FoodImage;
import com.foodshare.module.food.mapper.FoodImageMapper;
import com.foodshare.module.food.mapper.FoodMapper;
import com.foodshare.module.food.vo.FoodDetailVO;
import com.foodshare.module.food.vo.FoodSummaryVO;
import com.foodshare.module.like.entity.LikeRecord;
import com.foodshare.module.like.mapper.LikeRecordMapper;
import com.foodshare.module.user.entity.User;
import com.foodshare.module.user.mapper.UserMapper;
import com.foodshare.utils.StringUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class FoodSupport {

    private final FoodMapper foodMapper;
    private final FoodImageMapper foodImageMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final CollectRecordMapper collectRecordMapper;
    private final LikeRecordMapper likeRecordMapper;
    private final com.foodshare.module.comment.mapper.CommentMapper commentMapper;
    private final ObjectMapper objectMapper;

    public FoodSupport(
        FoodMapper foodMapper,
        FoodImageMapper foodImageMapper,
        CategoryMapper categoryMapper,
        UserMapper userMapper,
        CollectRecordMapper collectRecordMapper,
        LikeRecordMapper likeRecordMapper,
        com.foodshare.module.comment.mapper.CommentMapper commentMapper,
        ObjectMapper objectMapper
    ) {
        this.foodMapper = foodMapper;
        this.foodImageMapper = foodImageMapper;
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
        this.collectRecordMapper = collectRecordMapper;
        this.likeRecordMapper = likeRecordMapper;
        this.commentMapper = commentMapper;
        this.objectMapper = objectMapper;
    }

    public Food getRequiredFood(Long id) {
        Food food = foodMapper.selectById(id);
        if (food == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "食品不存在");
        }
        return food;
    }

    public void ensureCategoryExists(Long categoryId) {
        if (categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "分类不存在");
        }
    }

    public void applySaveRequest(Food food, SaveFoodRequest request) {
        food.setCategoryId(request.getCategoryId());
        food.setTitle(request.getTitle());
        food.setCover(request.getCover());
        food.setDescription(request.getDescription());
        food.setCookTime(request.getCookTime());
        food.setDifficulty(request.getDifficulty() == null ? Constants.FoodDifficulty.DEFAULT : request.getDifficulty());
        food.setTags(request.getTags());
        food.setIngredients(writeJson(request.getIngredients()));
        food.setContent(writeJson(request.getSteps()));
    }

    public void replaceFoodImages(Long foodId, List<FoodStepItem> steps) {
        foodImageMapper.delete(new LambdaQueryWrapper<FoodImage>().eq(FoodImage::getFoodId, foodId));
        if (steps == null) {
            return;
        }
        int sort = Constants.Defaults.ZERO;
        for (FoodStepItem step : steps) {
            if (StringUtil.isBlank(step.getImg())) {
                continue;
            }
            FoodImage foodImage = new FoodImage();
            foodImage.setFoodId(foodId);
            foodImage.setUrl(step.getImg());
            foodImage.setSort(sort++);
            foodImageMapper.insert(foodImage);
        }
    }

    public void removeFood(Long foodId) {
        foodImageMapper.delete(new LambdaQueryWrapper<FoodImage>().eq(FoodImage::getFoodId, foodId));
        collectRecordMapper.delete(new LambdaQueryWrapper<CollectRecord>().eq(CollectRecord::getFoodId, foodId));
        likeRecordMapper.delete(new LambdaQueryWrapper<LikeRecord>()
            .eq(LikeRecord::getTargetId, foodId)
            .eq(LikeRecord::getTargetType, Constants.LikeTargetType.FOOD));
        commentMapper.delete(new LambdaQueryWrapper<Comment>().eq(Comment::getFoodId, foodId));
        foodMapper.deleteById(foodId);
    }

    public void adjustUserFoodCount(Long userId, int delta) {
        updateCounter(userId, "food_count", delta);
    }

    public void incrementFoodField(Long foodId, String field, int delta) {
        String operator = delta >= Constants.Defaults.ZERO ? "+" : "-";
        int value = Math.abs(delta);
        LambdaUpdateWrapper<Food> wrapper = new LambdaUpdateWrapper<Food>().eq(Food::getId, foodId);
        wrapper.setSql(field + " = GREATEST(IFNULL(" + field + ", " + Constants.Defaults.ZERO + ") " + operator + " " + value + ", " + Constants.Defaults.ZERO + ")");
        foodMapper.update(null, wrapper);
    }

    public boolean hasFoodLike(Long foodId, Long userId) {
        return likeRecordMapper.selectCount(new LambdaQueryWrapper<LikeRecord>()
            .eq(LikeRecord::getUserId, userId)
            .eq(LikeRecord::getTargetId, foodId)
            .eq(LikeRecord::getTargetType, Constants.LikeTargetType.FOOD)) > Constants.Defaults.ZERO;
    }

    public boolean hasCollected(Long foodId, Long userId) {
        return collectRecordMapper.selectCount(new LambdaQueryWrapper<CollectRecord>()
            .eq(CollectRecord::getUserId, userId)
            .eq(CollectRecord::getFoodId, foodId)) > Constants.Defaults.ZERO;
    }

    public FoodDetailVO buildDetailVO(Food food, Long currentUserId) {
        FoodDetailVO detailVO = new FoodDetailVO();
        BeanUtils.copyProperties(food, detailVO);
        User user = userMapper.selectById(food.getUserId());
        Category category = categoryMapper.selectById(food.getCategoryId());
        detailVO.setUserNickname(user == null ? "用户已注销" : user.getNickname());
        detailVO.setUserAvatar(user == null ? null : user.getAvatar());
        detailVO.setCategoryName(category == null ? "未分类" : category.getName());
        detailVO.setImages(foodImageMapper.selectList(new LambdaQueryWrapper<FoodImage>()
                .eq(FoodImage::getFoodId, food.getId())
                .orderByAsc(FoodImage::getSort)
                .orderByAsc(FoodImage::getId))
            .stream()
            .map(FoodImage::getUrl)
            .toList());
        detailVO.setIngredients(readList(food.getIngredients(), new TypeReference<List<FoodIngredientItem>>() { }));
        detailVO.setSteps(readList(food.getContent(), new TypeReference<List<FoodStepItem>>() { }));
        detailVO.setLiked(currentUserId != null && hasFoodLike(food.getId(), currentUserId));
        detailVO.setCollected(currentUserId != null && hasCollected(food.getId(), currentUserId));
        return detailVO;
    }

    public List<FoodSummaryVO> toSummaryList(List<Food> foods) {
        if (foods.isEmpty()) {
            return List.of();
        }
        Map<Long, User> userMap = userMapper.selectBatchIds(foods.stream().map(Food::getUserId).distinct().toList()).stream()
            .collect(Collectors.toMap(User::getId, Function.identity()));
        Map<Long, Category> categoryMap = categoryMapper.selectBatchIds(foods.stream().map(Food::getCategoryId).distinct().toList()).stream()
            .collect(Collectors.toMap(Category::getId, Function.identity()));
        List<FoodSummaryVO> result = new ArrayList<>();
        for (Food food : foods) {
            FoodSummaryVO summaryVO = new FoodSummaryVO();
            BeanUtils.copyProperties(food, summaryVO);
            User user = userMap.get(food.getUserId());
            Category category = categoryMap.get(food.getCategoryId());
            summaryVO.setUserNickname(user == null ? "用户已注销" : user.getNickname());
            summaryVO.setUserAvatar(user == null ? null : user.getAvatar());
            summaryVO.setCategoryName(category == null ? "未分类" : category.getName());
            result.add(summaryVO);
        }
        return result;
    }

    private void updateCounter(Long userId, String field, int delta) {
        String operator = delta >= Constants.Defaults.ZERO ? "+" : "-";
        int value = Math.abs(delta);
        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<User>().eq(User::getId, userId);
        wrapper.setSql(field + " = GREATEST(IFNULL(" + field + ", " + Constants.Defaults.ZERO + ") " + operator + " " + value + ", " + Constants.Defaults.ZERO + ")");
        userMapper.update(null, wrapper);
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value == null ? Collections.emptyList() : value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ResultCode.ERROR, "数据序列化失败");
        }
    }

    private <T> List<T> readList(String value, TypeReference<List<T>> typeReference) {
        if (StringUtil.isBlank(value)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(value, typeReference);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ResultCode.ERROR, "数据反序列化失败");
        }
    }
}

