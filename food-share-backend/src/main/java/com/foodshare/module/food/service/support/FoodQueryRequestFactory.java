package com.foodshare.module.food.service.support;

import com.foodshare.module.food.dto.FoodQueryRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class FoodQueryRequestFactory {

    public FoodQueryRequest copyWithStatus(FoodQueryRequest source, Integer status) {
        FoodQueryRequest request = new FoodQueryRequest();
        if (source != null) {
            BeanUtils.copyProperties(source, request);
        }
        request.setStatus(status);
        return request;
    }

    public FoodQueryRequest forUser(Long userId, long pageNum, long pageSize) {
        FoodQueryRequest request = new FoodQueryRequest();
        request.setUserId(userId);
        request.setPageNum(pageNum);
        request.setPageSize(pageSize);
        return request;
    }
}
