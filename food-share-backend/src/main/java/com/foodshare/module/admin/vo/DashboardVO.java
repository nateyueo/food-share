package com.foodshare.module.admin.vo;

import java.util.List;
import lombok.Data;

@Data
public class DashboardVO {

    private Long userCount;
    private Long foodCount;
    private Long pendingFoodCount;
    private Long todayNewUsers;
    private Long todayNewFoods;
    private List<Long> recentPublishCounts;
}