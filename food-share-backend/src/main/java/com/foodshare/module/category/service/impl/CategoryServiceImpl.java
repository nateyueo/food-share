package com.foodshare.module.category.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.ResultCode;
import com.foodshare.module.admin.dto.SaveCategoryRequest;
import com.foodshare.module.category.entity.Category;
import com.foodshare.module.category.mapper.CategoryMapper;
import com.foodshare.module.category.service.CategoryService;
import com.foodshare.module.category.vo.CategoryVO;
import com.foodshare.module.food.entity.Food;
import com.foodshare.module.food.mapper.FoodMapper;
import com.foodshare.utils.CacheKeyUtil;
import com.foodshare.utils.RedisUtil;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private static final TypeReference<List<CategoryVO>> CATEGORY_LIST_TYPE = new TypeReference<>() { };

    private final CategoryMapper categoryMapper;
    private final FoodMapper foodMapper;
    private final RedisUtil redisUtil;

    public CategoryServiceImpl(
        CategoryMapper categoryMapper,
        FoodMapper foodMapper,
        RedisUtil redisUtil
    ) {
        this.categoryMapper = categoryMapper;
        this.foodMapper = foodMapper;
        this.redisUtil = redisUtil;
    }

    @Override
    public List<CategoryVO> listEnabledCategories() {
        return getOrLoadCategories(
            CacheKeyUtil.enabledCategories(),
            new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, Constants.CategoryStatus.ACTIVE)
                .orderByDesc(Category::getSort)
                .orderByAsc(Category::getId)
        );
    }

    @Override
    public List<CategoryVO> listAllCategories() {
        return getOrLoadCategories(
            CacheKeyUtil.allCategories(),
            new LambdaQueryWrapper<Category>()
                .orderByDesc(Category::getSort)
                .orderByAsc(Category::getId)
        );
    }

    @Override
    @Transactional
    public CategoryVO createCategory(SaveCategoryRequest request) {
        ensureNameAvailable(request.getName(), null);
        Category category = new Category();
        applyRequest(category, request);
        categoryMapper.insert(category);
        evictCategoryCaches();
        return toVO(category);
    }

    @Override
    @Transactional
    public CategoryVO updateCategory(Long id, SaveCategoryRequest request) {
        Category category = getRequiredCategory(id);
        ensureNameAvailable(request.getName(), id);
        applyRequest(category, request);
        categoryMapper.updateById(category);
        evictCategoryCaches();
        return toVO(category);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        getRequiredCategory(id);
        long foodCount = foodMapper.selectCount(new LambdaQueryWrapper<Food>().eq(Food::getCategoryId, id));
        if (foodCount > Constants.Defaults.ZERO) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该分类下存在食谱，无法删除");
        }
        categoryMapper.deleteById(id);
        evictCategoryCaches();
    }

    private List<CategoryVO> getOrLoadCategories(String key, LambdaQueryWrapper<Category> wrapper) {
        List<CategoryVO> cached = redisUtil.getObject(key, CATEGORY_LIST_TYPE);
        if (cached != null) {
            return cached;
        }
        List<CategoryVO> categoryList = categoryMapper.selectList(wrapper).stream().map(this::toVO).toList();
        redisUtil.setObject(key, categoryList, buildCategoryTtl());
        return categoryList;
    }

    private Category getRequiredCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "分类不存在");
        }
        return category;
    }

    private void ensureNameAvailable(String name, Long currentId) {
        Category existing = categoryMapper.selectOne(new LambdaQueryWrapper<Category>()
            .eq(Category::getName, name)
            .last("limit " + Constants.Defaults.ONE));
        if (existing != null && !Objects.equals(existing.getId(), currentId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "分类名称已存在");
        }
    }

    private void applyRequest(Category category, SaveCategoryRequest request) {
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setSort(request.getSort() == null ? Constants.Defaults.ZERO : request.getSort());
        category.setStatus(request.getStatus() == null ? Constants.CategoryStatus.ACTIVE : request.getStatus());
        category.setParentId(request.getParentId() == null ? Constants.ParentId.ROOT : request.getParentId());
    }

    private CategoryVO toVO(Category category) {
        CategoryVO categoryVO = new CategoryVO();
        BeanUtils.copyProperties(category, categoryVO);
        return categoryVO;
    }

    private Duration buildCategoryTtl() {
        return Duration.ofMinutes(Constants.Cache.CATEGORY_TTL_MINUTES);
    }

    private void evictCategoryCaches() {
        redisUtil.deleteAll(CacheKeyUtil.enabledCategories(), CacheKeyUtil.allCategories());
    }
}
