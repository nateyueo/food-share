package com.foodshare.module.admin.controller;

import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.common.R;
import com.foodshare.module.admin.dto.AuditFoodRequest;
import com.foodshare.module.admin.dto.SaveCategoryRequest;
import com.foodshare.module.admin.dto.UpdateUserStatusRequest;
import com.foodshare.module.admin.service.AdminService;
import com.foodshare.module.admin.vo.AdminUserVO;
import com.foodshare.module.admin.vo.DashboardVO;
import com.foodshare.module.category.vo.CategoryVO;
import com.foodshare.module.comment.vo.CommentVO;
import com.foodshare.module.food.dto.FoodQueryRequest;
import com.foodshare.module.food.vo.FoodSummaryVO;
import com.foodshare.security.AdminRequired;
import com.foodshare.utils.FileUtil;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@AdminRequired
@Validated
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final FileUtil fileUtil;

    public AdminController(AdminService adminService, FileUtil fileUtil) {
        this.adminService = adminService;
        this.fileUtil = fileUtil;
    }

    @GetMapping("/dashboard")
    public R<DashboardVO> dashboard() {
        return R.success(adminService.getDashboard());
    }

    @GetMapping("/food/pending")
    public R<PageResult<FoodSummaryVO>> pendingFoods(FoodQueryRequest request) {
        return R.success(adminService.listPendingFoods(request));
    }

    @GetMapping("/food/list")
    public R<PageResult<FoodSummaryVO>> foodList(FoodQueryRequest request) {
        return R.success(adminService.listFoods(request));
    }

    @PutMapping("/food/{id}/audit")
    public R<Void> auditFood(@PathVariable Long id, @Valid @RequestBody AuditFoodRequest request) {
        adminService.auditFood(id, request);
        return R.success();
    }

    @DeleteMapping("/food/{id}")
    public R<Void> deleteFood(@PathVariable Long id) {
        adminService.forceDeleteFood(id);
        return R.success();
    }

    @GetMapping("/user/list")
    public R<PageResult<AdminUserVO>> users(PageQuery pageQuery) {
        return R.success(adminService.listUsers(pageQuery));
    }

    @PutMapping("/user/{id}/status")
    public R<Void> updateUserStatus(@PathVariable Long id, @Valid @RequestBody UpdateUserStatusRequest request) {
        adminService.updateUserStatus(id, request);
        return R.success();
    }

    @GetMapping("/category/list")
    public R<List<CategoryVO>> categories() {
        return R.success(adminService.listCategories());
    }

    @PostMapping("/category")
    public R<CategoryVO> createCategory(@Valid @RequestBody SaveCategoryRequest request) {
        return R.success(adminService.createCategory(request));
    }

    @PostMapping(value = "/category/icon", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> uploadCategoryIcon(@RequestParam("file") MultipartFile file) {
        return R.success(fileUtil.save(file, "category"));
    }

    @PutMapping("/category/{id}")
    public R<CategoryVO> updateCategory(@PathVariable Long id, @Valid @RequestBody SaveCategoryRequest request) {
        return R.success(adminService.updateCategory(id, request));
    }

    @DeleteMapping("/category/{id}")
    public R<Void> deleteCategory(@PathVariable Long id) {
        adminService.deleteCategory(id);
        return R.success();
    }

    @GetMapping("/comment/list")
    public R<PageResult<CommentVO>> comments(PageQuery pageQuery) {
        return R.success(adminService.listComments(pageQuery));
    }

    @DeleteMapping("/comment/{id}")
    public R<Void> deleteComment(@PathVariable Long id) {
        adminService.deleteComment(id);
        return R.success();
    }
}