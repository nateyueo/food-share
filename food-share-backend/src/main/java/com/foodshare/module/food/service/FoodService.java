package com.foodshare.module.food.service;

import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.module.food.dto.FoodQueryRequest;
import com.foodshare.module.food.dto.SaveFoodRequest;
import com.foodshare.module.food.vo.FoodDetailVO;
import com.foodshare.module.food.vo.FoodSummaryVO;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface FoodService {

    PageResult<FoodSummaryVO> listPublicFoods(FoodQueryRequest request);

    PageResult<FoodSummaryVO> listAdminFoods(FoodQueryRequest request);

    List<FoodSummaryVO> listHotFoods();

    List<FoodSummaryVO> recommendFoods(Long userId);

    FoodDetailVO getFoodDetail(Long id, Long currentUserId);

    Long createFood(SaveFoodRequest request, Long userId);

    void updateFood(Long id, SaveFoodRequest request, Long userId);

    void deleteFood(Long id, Long userId);

    void offShelfFood(Long id, Long userId);

    PageResult<FoodSummaryVO> listMyFoods(Long userId, PageQuery pageQuery);

    PageResult<FoodSummaryVO> listCollectedFoods(Long userId, PageQuery pageQuery);

    String uploadFoodImage(MultipartFile file);

    void auditFood(Long id, Integer status, String reason);

    void forceOffShelf(Long id);
}