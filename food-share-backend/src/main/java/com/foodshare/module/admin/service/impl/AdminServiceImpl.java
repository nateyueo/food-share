package com.foodshare.module.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.common.ResultCode;
import com.foodshare.module.admin.dto.AuditFoodRequest;
import com.foodshare.module.admin.dto.SaveCategoryRequest;
import com.foodshare.module.admin.dto.UpdateUserStatusRequest;
import com.foodshare.module.admin.service.AdminService;
import com.foodshare.module.admin.vo.AdminUserVO;
import com.foodshare.module.admin.vo.DashboardVO;
import com.foodshare.module.category.service.CategoryService;
import com.foodshare.module.category.vo.CategoryVO;
import com.foodshare.module.comment.service.CommentService;
import com.foodshare.module.comment.vo.CommentVO;
import com.foodshare.module.food.dto.FoodQueryRequest;
import com.foodshare.module.food.entity.Food;
import com.foodshare.module.food.mapper.FoodMapper;
import com.foodshare.module.food.service.FoodService;
import com.foodshare.module.food.service.support.FoodQueryRequestFactory;
import com.foodshare.module.food.vo.FoodSummaryVO;
import com.foodshare.module.user.entity.User;
import com.foodshare.module.user.mapper.UserMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminServiceImpl implements AdminService {

    private final FoodService foodService;
    private final FoodMapper foodMapper;
    private final UserMapper userMapper;
    private final CategoryService categoryService;
    private final CommentService commentService;
    private final FoodQueryRequestFactory foodQueryRequestFactory;

    public AdminServiceImpl(
        FoodService foodService,
        FoodMapper foodMapper,
        UserMapper userMapper,
        CategoryService categoryService,
        CommentService commentService,
        FoodQueryRequestFactory foodQueryRequestFactory
    ) {
        this.foodService = foodService;
        this.foodMapper = foodMapper;
        this.userMapper = userMapper;
        this.categoryService = categoryService;
        this.commentService = commentService;
        this.foodQueryRequestFactory = foodQueryRequestFactory;
    }

    @Override
    public DashboardVO getDashboard() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        DashboardVO dashboardVO = new DashboardVO();
        dashboardVO.setUserCount(userMapper.selectCount(null));
        dashboardVO.setFoodCount(foodMapper.selectCount(null));
        dashboardVO.setPendingFoodCount(foodMapper.selectCount(new LambdaQueryWrapper<Food>().eq(Food::getStatus, Constants.FoodStatus.PENDING)));
        dashboardVO.setTodayNewUsers(userMapper.selectCount(new LambdaQueryWrapper<User>().ge(User::getCreateTime, todayStart)));
        dashboardVO.setTodayNewFoods(foodMapper.selectCount(new LambdaQueryWrapper<Food>().ge(Food::getCreateTime, todayStart)));
        dashboardVO.setRecentPublishCounts(buildRecentPublishCounts());
        return dashboardVO;
    }

    @Override
    public PageResult<FoodSummaryVO> listPendingFoods(FoodQueryRequest request) {
        return foodService.listAdminFoods(foodQueryRequestFactory.copyWithStatus(request, Constants.FoodStatus.PENDING));
    }

    @Override
    public PageResult<FoodSummaryVO> listFoods(FoodQueryRequest request) {
        return foodService.listAdminFoods(request);
    }

    @Override
    @Transactional
    public void auditFood(Long id, AuditFoodRequest request) {
        foodService.auditFood(id, request.getStatus(), request.getReason());
    }

    @Override
    @Transactional
    public void forceDeleteFood(Long id) {
        foodService.forceOffShelf(id);
    }

    @Override
    public PageResult<AdminUserVO> listUsers(PageQuery pageQuery) {
        Page<User> page = userMapper.selectPage(
            new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()),
            new LambdaQueryWrapper<>()
        );
        List<AdminUserVO> records = page.getRecords().stream().map(this::toAdminUser).toList();
        return PageResult.of(page, records);
    }

    @Override
    @Transactional
    public void updateUserStatus(Long id, UpdateUserStatusRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        user.setStatus(request.getStatus());
        userMapper.updateById(user);
    }

    @Override
    public List<CategoryVO> listCategories() {
        return categoryService.listAllCategories();
    }

    @Override
    @Transactional
    public CategoryVO createCategory(SaveCategoryRequest request) {
        return categoryService.createCategory(request);
    }

    @Override
    @Transactional
    public CategoryVO updateCategory(Long id, SaveCategoryRequest request) {
        return categoryService.updateCategory(id, request);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        categoryService.deleteCategory(id);
    }

    @Override
    public PageResult<CommentVO> listComments(PageQuery pageQuery) {
        return commentService.listAdminComments(pageQuery);
    }

    @Override
    @Transactional
    public void deleteComment(Long id) {
        commentService.deleteCommentByAdmin(id);
    }

    private AdminUserVO toAdminUser(User user) {
        AdminUserVO adminUserVO = new AdminUserVO();
        BeanUtils.copyProperties(user, adminUserVO);
        return adminUserVO;
    }

    private List<Long> buildRecentPublishCounts() {
        List<Long> result = new ArrayList<>();
        for (int offset = Constants.Limits.DASHBOARD_DAYS - Constants.Defaults.ONE; offset >= Constants.Defaults.ZERO; offset--) {
            LocalDate day = LocalDate.now().minusDays(offset);
            LocalDateTime start = day.atStartOfDay();
            LocalDateTime end = day.plusDays(Constants.Defaults.ONE).atStartOfDay();
            long count = foodMapper.selectCount(new LambdaQueryWrapper<Food>()
                .ge(Food::getCreateTime, start)
                .lt(Food::getCreateTime, end));
            result.add(count);
        }
        return result;
    }
}