package com.foodshare.module.category.controller;

import com.foodshare.common.R;
import com.foodshare.module.category.service.CategoryService;
import com.foodshare.module.category.vo.CategoryVO;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/list")
    public R<List<CategoryVO>> listCategories() {
        return R.success(categoryService.listEnabledCategories());
    }
}