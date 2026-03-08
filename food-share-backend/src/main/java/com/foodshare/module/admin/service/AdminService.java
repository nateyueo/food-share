package com.foodshare.module.admin.service;

import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.module.admin.dto.AuditFoodRequest;
import com.foodshare.module.admin.dto.SaveCategoryRequest;
import com.foodshare.module.admin.dto.UpdateUserStatusRequest;
import com.foodshare.module.admin.vo.AdminUserVO;
import com.foodshare.module.admin.vo.DashboardVO;
import com.foodshare.module.category.vo.CategoryVO;
import com.foodshare.module.comment.vo.CommentVO;
import com.foodshare.module.food.dto.FoodQueryRequest;
import com.foodshare.module.food.vo.FoodSummaryVO;

public interface AdminService {

    DashboardVO getDashboard();

    PageResult<FoodSummaryVO> listPendingFoods(FoodQueryRequest request);

    PageResult<FoodSummaryVO> listFoods(FoodQueryRequest request);

    void auditFood(Long id, AuditFoodRequest request);

    void forceDeleteFood(Long id);

    PageResult<AdminUserVO> listUsers(PageQuery pageQuery);

    void updateUserStatus(Long id, UpdateUserStatusRequest request);

    java.util.List<CategoryVO> listCategories();

    CategoryVO createCategory(SaveCategoryRequest request);

    CategoryVO updateCategory(Long id, SaveCategoryRequest request);

    void deleteCategory(Long id);

    PageResult<CommentVO> listComments(PageQuery pageQuery);

    void deleteComment(Long id);
}