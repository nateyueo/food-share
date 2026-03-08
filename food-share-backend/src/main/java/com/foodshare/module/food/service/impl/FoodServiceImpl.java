package com.foodshare.module.food.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.common.ResultCode;
import com.foodshare.common.notification.NotificationCommand;
import com.foodshare.common.notification.NotificationService;
import com.foodshare.module.collect.entity.CollectRecord;
import com.foodshare.module.collect.mapper.CollectRecordMapper;
import com.foodshare.module.food.dto.FoodQueryRequest;
import com.foodshare.module.food.dto.SaveFoodRequest;
import com.foodshare.module.food.entity.Food;
import com.foodshare.module.food.mapper.FoodMapper;
import com.foodshare.module.food.service.FoodService;
import com.foodshare.module.food.service.support.FoodQueryRequestFactory;
import com.foodshare.module.food.service.support.FoodSupport;
import com.foodshare.module.food.vo.FoodDetailVO;
import com.foodshare.module.food.vo.FoodSummaryVO;
import com.foodshare.utils.CacheKeyUtil;
import com.foodshare.utils.FileUtil;
import com.foodshare.utils.RedisUtil;
import com.foodshare.utils.StringUtil;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FoodServiceImpl implements FoodService {

    private static final String FOOD_VIEW_COUNT_FIELD = "view_count";
    private static final TypeReference<List<FoodSummaryVO>> HOT_FOOD_LIST_TYPE = new TypeReference<>() { };

    private final FoodMapper foodMapper;
    private final CollectRecordMapper collectRecordMapper;
    private final FoodSupport foodSupport;
    private final FoodQueryRequestFactory foodQueryRequestFactory;
    private final NotificationService notificationService;
    private final FileUtil fileUtil;
    private final RedisUtil redisUtil;

    public FoodServiceImpl(
        FoodMapper foodMapper,
        CollectRecordMapper collectRecordMapper,
        FoodSupport foodSupport,
        FoodQueryRequestFactory foodQueryRequestFactory,
        NotificationService notificationService,
        FileUtil fileUtil,
        RedisUtil redisUtil
    ) {
        this.foodMapper = foodMapper;
        this.collectRecordMapper = collectRecordMapper;
        this.foodSupport = foodSupport;
        this.foodQueryRequestFactory = foodQueryRequestFactory;
        this.notificationService = notificationService;
        this.fileUtil = fileUtil;
        this.redisUtil = redisUtil;
    }

    @Override
    public PageResult<FoodSummaryVO> listPublicFoods(FoodQueryRequest request) {
        return queryFoods(request, true);
    }

    @Override
    public PageResult<FoodSummaryVO> listAdminFoods(FoodQueryRequest request) {
        return queryFoods(request, false);
    }

    @Override
    public List<FoodSummaryVO> listHotFoods() {
        List<FoodSummaryVO> cached = redisUtil.getObject(CacheKeyUtil.hotFoods(), HOT_FOOD_LIST_TYPE);
        if (cached != null) {
            return cached;
        }
        List<Food> foods = foodMapper.selectList(new LambdaQueryWrapper<Food>()
            .eq(Food::getStatus, Constants.FoodStatus.APPROVED)
            .orderByDesc(Food::getIsTop)
            .orderByDesc(Food::getCollectCount)
            .orderByDesc(Food::getLikeCount)
            .orderByDesc(Food::getViewCount)
            .last("limit " + Constants.Limits.HOT_FOOD_LIMIT));
        List<FoodSummaryVO> hotFoods = foodSupport.toSummaryList(foods);
        redisUtil.setObject(CacheKeyUtil.hotFoods(), hotFoods, buildHotFoodTtl());
        return hotFoods;
    }

    @Override
    public List<FoodSummaryVO> recommendFoods(Long userId) {
        return listHotFoods();
    }

    @Override
    @Transactional
    public FoodDetailVO getFoodDetail(Long id, Long currentUserId) {
        Food food = foodSupport.getRequiredFood(id);
        if (!canViewFood(food, currentUserId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "食谱不存在");
        }
        foodSupport.incrementFoodField(id, FOOD_VIEW_COUNT_FIELD, Constants.Defaults.ONE);
        food.setViewCount(safeValue(food.getViewCount()) + Constants.Defaults.ONE);
        return foodSupport.buildDetailVO(food, currentUserId);
    }

    @Override
    @Transactional
    public Long createFood(SaveFoodRequest request, Long userId) {
        foodSupport.ensureCategoryExists(request.getCategoryId());
        Food food = new Food();
        food.setUserId(userId);
        foodSupport.applySaveRequest(food, request);
        initFoodDefaults(food);
        foodMapper.insert(food);
        foodSupport.replaceFoodImages(food.getId(), request.getSteps());
        foodSupport.adjustUserFoodCount(userId, Constants.Defaults.ONE);
        evictHotFoodCache();
        return food.getId();
    }

    @Override
    @Transactional
    public void updateFood(Long id, SaveFoodRequest request, Long userId) {
        Food food = getOwnedFood(id, userId, "只能修改自己发布的食谱");
        foodSupport.ensureCategoryExists(request.getCategoryId());
        foodSupport.applySaveRequest(food, request);
        food.setStatus(Constants.FoodStatus.PENDING);
        foodMapper.updateById(food);
        foodSupport.replaceFoodImages(food.getId(), request.getSteps());
        evictHotFoodCache();
    }

    @Override
    @Transactional
    public void deleteFood(Long id, Long userId) {
        getOwnedFood(id, userId, "只能删除自己发布的食谱");
        foodSupport.removeFood(id);
        foodSupport.adjustUserFoodCount(userId, Constants.Defaults.NEGATIVE_ONE);
        evictHotFoodCache();
    }

    @Override
    @Transactional
    public void offShelfFood(Long id, Long userId) {
        Food food = getOwnedFood(id, userId, "只能下架自己发布的食谱");
        if (Objects.equals(food.getStatus(), Constants.FoodStatus.OFF_SHELF)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该食谱已下架");
        }
        if (!Objects.equals(food.getStatus(), Constants.FoodStatus.APPROVED)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "当前状态不支持下架");
        }
        food.setStatus(Constants.FoodStatus.OFF_SHELF);
        foodMapper.updateById(food);
        evictHotFoodCache();
    }

    @Override
    public PageResult<FoodSummaryVO> listMyFoods(Long userId, PageQuery pageQuery) {
        FoodQueryRequest request = foodQueryRequestFactory.forUser(userId, pageQuery.getPageNum(), pageQuery.getPageSize());
        return queryFoods(request, false);
    }

    @Override
    public PageResult<FoodSummaryVO> listCollectedFoods(Long userId, PageQuery pageQuery) {
        Page<CollectRecord> page = collectRecordMapper.selectPage(
            new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()),
            new LambdaQueryWrapper<CollectRecord>()
                .eq(CollectRecord::getUserId, userId)
                .orderByDesc(CollectRecord::getCreateTime)
        );
        List<Long> foodIds = page.getRecords().stream().map(CollectRecord::getFoodId).toList();
        if (foodIds.isEmpty()) {
            return PageResult.of(page, List.of());
        }
        List<Food> foods = mapCollectedFoods(foodIds);
        return PageResult.of(page, foodSupport.toSummaryList(foods));
    }

    @Override
    public String uploadFoodImage(MultipartFile file) {
        return fileUtil.save(file, "food");
    }

    @Override
    @Transactional
    public void auditFood(Long id, Integer status, String reason) {
        Food food = foodSupport.getRequiredFood(id);
        if (!List.of(Constants.FoodStatus.APPROVED, Constants.FoodStatus.REJECTED).contains(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "审核状态不合法");
        }
        food.setStatus(status);
        foodMapper.updateById(food);
        notificationService.create(NotificationCommand.builder()
            .userId(food.getUserId())
            .senderId(null)
            .type(Constants.NotificationType.AUDIT)
            .content(buildAuditMessage(status, reason))
            .targetId(food.getId())
            .skipIfSelf(false)
            .build());
        evictHotFoodCache();
    }

    @Override
    @Transactional
    public void forceOffShelf(Long id) {
        Food food = foodSupport.getRequiredFood(id);
        food.setStatus(Constants.FoodStatus.OFF_SHELF);
        foodMapper.updateById(food);
        notificationService.create(NotificationCommand.builder()
            .userId(food.getUserId())
            .senderId(null)
            .type(Constants.NotificationType.AUDIT)
            .content("你的食谱已被管理员下架")
            .targetId(food.getId())
            .skipIfSelf(false)
            .build());
        evictHotFoodCache();
    }

    private PageResult<FoodSummaryVO> queryFoods(FoodQueryRequest request, boolean publicOnly) {
        Page<Food> page = foodMapper.selectPage(
            new Page<>(request.getPageNum(), request.getPageSize()),
            buildFoodQuery(request, publicOnly)
        );
        return PageResult.of(page, foodSupport.toSummaryList(page.getRecords()));
    }

    private LambdaQueryWrapper<Food> buildFoodQuery(FoodQueryRequest request, boolean publicOnly) {
        LambdaQueryWrapper<Food> wrapper = new LambdaQueryWrapper<>();
        if (publicOnly) {
            wrapper.eq(Food::getStatus, Constants.FoodStatus.APPROVED);
        } else if (request.getStatus() != null) {
            wrapper.eq(Food::getStatus, request.getStatus());
        }
        if (request.getUserId() != null) {
            wrapper.eq(Food::getUserId, request.getUserId());
        }
        if (request.getCategoryId() != null) {
            wrapper.eq(Food::getCategoryId, request.getCategoryId());
        }
        if (!StringUtil.isBlank(request.getKeyword())) {
            wrapper.and(query -> query.like(Food::getTitle, request.getKeyword()).or().like(Food::getDescription, request.getKeyword()));
        }
        if ("hot".equalsIgnoreCase(request.getSort())) {
            return wrapper.orderByDesc(Food::getCollectCount)
                .orderByDesc(Food::getLikeCount)
                .orderByDesc(Food::getViewCount)
                .orderByDesc(Food::getCreateTime);
        }
        return wrapper.orderByDesc(Food::getIsTop).orderByDesc(Food::getCreateTime);
    }

    private boolean canViewFood(Food food, Long currentUserId) {
        return Integer.valueOf(Constants.FoodStatus.APPROVED).equals(food.getStatus())
            || Objects.equals(food.getUserId(), currentUserId);
    }

    private void initFoodDefaults(Food food) {
        food.setViewCount(Constants.Defaults.ZERO);
        food.setLikeCount(Constants.Defaults.ZERO);
        food.setCollectCount(Constants.Defaults.ZERO);
        food.setCommentCount(Constants.Defaults.ZERO);
        food.setStatus(Constants.FoodStatus.PENDING);
        food.setIsTop(Constants.Defaults.ZERO);
    }

    private Food getOwnedFood(Long id, Long userId, String message) {
        Food food = foodSupport.getRequiredFood(id);
        if (!Objects.equals(food.getUserId(), userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, message);
        }
        return food;
    }

    private List<Food> mapCollectedFoods(List<Long> foodIds) {
        Map<Long, Food> foodMap = foodMapper.selectBatchIds(foodIds).stream()
            .collect(Collectors.toMap(Food::getId, Function.identity()));
        List<Food> foods = new ArrayList<>();
        for (Long foodId : foodIds) {
            Food food = foodMap.get(foodId);
            if (food != null) {
                foods.add(food);
            }
        }
        return foods;
    }

    private String buildAuditMessage(Integer status, String reason) {
        if (Objects.equals(status, Constants.FoodStatus.APPROVED)) {
            return "你的食谱已通过审核";
        }
        if (StringUtil.isBlank(reason)) {
            return "你的食谱审核未通过";
        }
        return "你的食谱审核未通过，原因：" + reason;
    }

    private int safeValue(Integer value) {
        return value == null ? Constants.Defaults.ZERO : value;
    }

    private Duration buildHotFoodTtl() {
        return Duration.ofMinutes(Constants.Cache.HOT_FOOD_TTL_MINUTES);
    }

    private void evictHotFoodCache() {
        redisUtil.delete(CacheKeyUtil.hotFoods());
    }
}
