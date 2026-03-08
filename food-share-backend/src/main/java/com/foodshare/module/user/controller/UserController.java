package com.foodshare.module.user.controller;

import com.foodshare.common.Constants;
import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.common.R;
import com.foodshare.module.user.dto.ChangePasswordRequest;
import com.foodshare.module.user.dto.ForgotPasswordResetRequest;
import com.foodshare.module.user.dto.ForgotPasswordVerifyRequest;
import com.foodshare.module.user.dto.ImportAvatarRequest;
import com.foodshare.module.user.dto.LoginRequest;
import com.foodshare.module.user.dto.RegisterRequest;
import com.foodshare.module.user.dto.UpdateUserInfoRequest;
import com.foodshare.module.user.service.UserService;
import com.foodshare.module.user.vo.LoginVO;
import com.foodshare.module.user.vo.SimpleUserVO;
import com.foodshare.module.user.vo.UserInfoVO;
import com.foodshare.module.user.vo.UserProfileVO;
import com.foodshare.security.AuthContext;
import com.foodshare.security.LoginRequired;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public R<UserInfoVO> register(@Valid @RequestBody RegisterRequest request) {
        return R.success(userService.register(request));
    }

    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return R.success(userService.login(request));
    }

    @PostMapping("/password/forgot/verify")
    public R<String> verifyForgotPassword(@Valid @RequestBody ForgotPasswordVerifyRequest request) {
        return R.success(userService.createPasswordResetTicket(request));
    }

    @PostMapping("/password/forgot/reset")
    public R<Void> resetForgotPassword(@Valid @RequestBody ForgotPasswordResetRequest request) {
        userService.resetPasswordByTicket(request);
        return R.success();
    }

    @LoginRequired
    @PostMapping("/logout")
    public R<Void> logout() {
        userService.logout(AuthContext.getUserId());
        return R.success();
    }

    @LoginRequired
    @GetMapping("/info")
    public R<UserInfoVO> getCurrentUser() {
        return R.success(userService.getCurrentUser(AuthContext.getUserId()));
    }

    @LoginRequired
    @PutMapping("/info")
    public R<UserInfoVO> updateCurrentUser(@Valid @RequestBody UpdateUserInfoRequest request) {
        return R.success(userService.updateCurrentUser(AuthContext.getUserId(), request));
    }

    @LoginRequired
    @PutMapping("/password")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(AuthContext.getUserId(), request);
        return R.success();
    }

    @LoginRequired
    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        return R.success(userService.uploadAvatar(AuthContext.getUserId(), file));
    }

    @LoginRequired
    @PostMapping("/avatar/import")
    public R<String> importAvatar(@Valid @RequestBody ImportAvatarRequest request) {
        return R.success(userService.importAvatar(AuthContext.getUserId(), request.getUrl()));
    }

    @GetMapping("/{id}/profile")
    public R<UserProfileVO> getProfile(@PathVariable Long id) {
        Long currentUserId = AuthContext.get() == null ? null : AuthContext.get().userId();
        return R.success(userService.getProfile(id, currentUserId));
    }

    @LoginRequired
    @PostMapping("/follow/{id}")
    public R<Boolean> toggleFollow(@PathVariable Long id) {
        return R.success(userService.toggleFollow(AuthContext.getUserId(), id));
    }

    @LoginRequired
    @GetMapping("/followers")
    public R<java.util.List<SimpleUserVO>> listFollowers() {
        return R.success(userService.listFollowers(AuthContext.getUserId()));
    }

    @LoginRequired
    @GetMapping("/followings")
    public R<java.util.List<SimpleUserVO>> listFollowings() {
        return R.success(userService.listFollowings(AuthContext.getUserId()));
    }

    @LoginRequired
    @GetMapping("/list")
    public R<PageResult<SimpleUserVO>> pageUsers(
        @RequestParam(defaultValue = Constants.Pagination.DEFAULT_PAGE_NUM_STR) long pageNum,
        @RequestParam(defaultValue = Constants.Pagination.DEFAULT_PAGE_SIZE_STR) long pageSize
    ) {
        PageQuery pageQuery = new PageQuery();
        pageQuery.setPageNum(pageNum);
        pageQuery.setPageSize(pageSize);
        return R.success(userService.pageUsers(pageQuery));
    }
}