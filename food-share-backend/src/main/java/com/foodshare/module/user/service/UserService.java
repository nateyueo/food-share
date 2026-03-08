package com.foodshare.module.user.service;

import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.module.user.dto.ChangePasswordRequest;
import com.foodshare.module.user.dto.ForgotPasswordResetRequest;
import com.foodshare.module.user.dto.ForgotPasswordVerifyRequest;
import com.foodshare.module.user.dto.LoginRequest;
import com.foodshare.module.user.dto.RegisterRequest;
import com.foodshare.module.user.dto.UpdateUserInfoRequest;
import com.foodshare.module.user.vo.LoginVO;
import com.foodshare.module.user.vo.SimpleUserVO;
import com.foodshare.module.user.vo.UserInfoVO;
import com.foodshare.module.user.vo.UserProfileVO;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    UserInfoVO register(RegisterRequest request);

    LoginVO login(LoginRequest request);

    void logout(Long userId);

    UserInfoVO getCurrentUser(Long userId);

    UserInfoVO updateCurrentUser(Long userId, UpdateUserInfoRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);

    String createPasswordResetTicket(ForgotPasswordVerifyRequest request);

    void resetPasswordByTicket(ForgotPasswordResetRequest request);

    String uploadAvatar(Long userId, MultipartFile file);

    String importAvatar(Long userId, String imageUrl);

    UserProfileVO getProfile(Long targetUserId, Long currentUserId);

    boolean toggleFollow(Long currentUserId, Long targetUserId);

    List<SimpleUserVO> listFollowers(Long userId);

    List<SimpleUserVO> listFollowings(Long userId);

    PageResult<SimpleUserVO> pageUsers(PageQuery pageQuery);
}