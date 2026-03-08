package com.foodshare.module.collect.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.ResultCode;
import com.foodshare.module.collect.entity.CollectRecord;
import com.foodshare.module.collect.mapper.CollectRecordMapper;
import com.foodshare.module.collect.service.CollectService;
import com.foodshare.module.food.entity.Food;
import com.foodshare.module.food.mapper.FoodMapper;
import com.foodshare.utils.CacheKeyUtil;
import com.foodshare.utils.RedisUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CollectServiceImpl implements CollectService {

    private final CollectRecordMapper collectRecordMapper;
    private final FoodMapper foodMapper;
    private final RedisUtil redisUtil;

    public CollectServiceImpl(
        CollectRecordMapper collectRecordMapper,
        FoodMapper foodMapper,
        RedisUtil redisUtil
    ) {
        this.collectRecordMapper = collectRecordMapper;
        this.foodMapper = foodMapper;
        this.redisUtil = redisUtil;
    }

    @Override
    @Transactional
    public boolean toggleCollect(Long foodId, Long userId) {
        Food food = foodMapper.selectById(foodId);
        if (food == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "食谱不存在");
        }
        CollectRecord existing = collectRecordMapper.selectOne(new LambdaQueryWrapper<CollectRecord>()
            .eq(CollectRecord::getUserId, userId)
            .eq(CollectRecord::getFoodId, foodId)
            .last("limit " + Constants.Defaults.ONE));
        if (existing != null) {
            collectRecordMapper.deleteById(existing.getId());
            updateCollectCount(foodId, Constants.Defaults.NEGATIVE_ONE);
            evictHotFoodCache();
            return false;
        }
        CollectRecord collectRecord = new CollectRecord();
        collectRecord.setUserId(userId);
        collectRecord.setFoodId(foodId);
        collectRecordMapper.insert(collectRecord);
        updateCollectCount(foodId, Constants.Defaults.ONE);
        evictHotFoodCache();
        return true;
    }

    @Override
    public boolean hasCollected(Long foodId, Long userId) {
        return collectRecordMapper.selectCount(new LambdaQueryWrapper<CollectRecord>()
            .eq(CollectRecord::getUserId, userId)
            .eq(CollectRecord::getFoodId, foodId)) > Constants.Defaults.ZERO;
    }

    private void updateCollectCount(Long foodId, int delta) {
        String operator = delta >= Constants.Defaults.ZERO ? "+" : "-";
        int value = Math.abs(delta);
        LambdaUpdateWrapper<Food> wrapper = new LambdaUpdateWrapper<Food>().eq(Food::getId, foodId);
        wrapper.setSql("collect_count = GREATEST(IFNULL(collect_count, " + Constants.Defaults.ZERO + ") " + operator + " " + value + ", " + Constants.Defaults.ZERO + ")");
        foodMapper.update(null, wrapper);
    }

    private void evictHotFoodCache() {
        redisUtil.delete(CacheKeyUtil.hotFoods());
    }
}
