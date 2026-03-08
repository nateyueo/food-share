package com.foodshare.module.category.service;

import com.foodshare.module.admin.dto.SaveCategoryRequest;
import com.foodshare.module.category.vo.CategoryVO;
import java.util.List;

public interface CategoryService {

    List<CategoryVO> listEnabledCategories();

    List<CategoryVO> listAllCategories();

    CategoryVO createCategory(SaveCategoryRequest request);

    CategoryVO updateCategory(Long id, SaveCategoryRequest request);

    void deleteCategory(Long id);
}
