package com.foodshare.module.user.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.common.ResultCode;
import com.foodshare.common.notification.NotificationCommand;
import com.foodshare.common.notification.NotificationService;
import com.foodshare.module.user.dto.ChangePasswordRequest;
import com.foodshare.module.user.dto.ForgotPasswordResetRequest;
import com.foodshare.module.user.dto.ForgotPasswordVerifyRequest;
import com.foodshare.module.user.dto.LoginRequest;
import com.foodshare.module.user.dto.RegisterRequest;
import com.foodshare.module.user.dto.UpdateUserInfoRequest;
import com.foodshare.module.user.entity.Follow;
import com.foodshare.module.user.entity.User;
import com.foodshare.module.user.mapper.FollowMapper;
import com.foodshare.module.user.mapper.UserMapper;
import com.foodshare.module.user.service.UserService;
import com.foodshare.module.user.service.support.UserSupport;
import com.foodshare.module.user.vo.LoginVO;
import com.foodshare.module.user.vo.SimpleUserVO;
import com.foodshare.module.user.vo.UserInfoVO;
import com.foodshare.module.user.vo.UserProfileVO;
import com.foodshare.utils.FileUtil;
import com.foodshare.utils.JwtUtil;
import com.foodshare.utils.MD5Util;
import com.foodshare.utils.RedisUtil;
import com.foodshare.utils.RemoteImageDownloader;
import com.foodshare.utils.StringUtil;
import com.foodshare.utils.TokenKeyUtil;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserServiceImpl implements UserService {

    private static final String FOLLOW_COUNT_FIELD = "follow_count";
    private static final String FANS_COUNT_FIELD = "fans_count";
    private static final String AVATAR_FOLDER = "avatar";
    private static final String IMPORT_FOLDER = "avatar-import";
    private static final String TICKET_SEPARATOR = ":";
    private static final String EMAIL_MARK = "@";

    private final UserMapper userMapper;
    private final FollowMapper followMapper;
    private final NotificationService notificationService;
    private final JwtUtil jwtUtil;
    private final FileUtil fileUtil;
    private final UserSupport userSupport;
    private final RemoteImageDownloader remoteImageDownloader;
    private final RedisUtil redisUtil;

    public UserServiceImpl(
        UserMapper userMapper,
        FollowMapper followMapper,
        NotificationService notificationService,
        JwtUtil jwtUtil,
        FileUtil fileUtil,
        UserSupport userSupport,
        RemoteImageDownloader remoteImageDownloader,
        RedisUtil redisUtil
    ) {
        this.userMapper = userMapper;
        this.followMapper = followMapper;
        this.notificationService = notificationService;
        this.jwtUtil = jwtUtil;
        this.fileUtil = fileUtil;
        this.userSupport = userSupport;
        this.remoteImageDownloader = remoteImageDownloader;
        this.redisUtil = redisUtil;
    }

    @Override
    @Transactional
    public UserInfoVO register(RegisterRequest request) {
        validatePasswordPair(request.getPassword(), request.getConfirmPassword(), "两次输入的密码不一致");
        String email = normalizeRequiredEmail(request.getEmail());
        userSupport.ensureUsernameAvailable(request.getUsername(), null);
        userSupport.ensureEmailAvailable(email, null);
        User user = buildNewUser(request, email);
        userMapper.insert(user);
        return userSupport.toUserInfo(user);
    }

    @Override
    public LoginVO login(LoginRequest request) {
        User user = userSupport.getUserByUsername(request.getUsername());
        if (user == null || !Objects.equals(user.getPassword(), MD5Util.encrypt(request.getPassword()))) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名或密码错误");
        }
        if (!Integer.valueOf(Constants.UserStatus.ACTIVE).equals(user.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(jwtUtil.createToken(user.getId(), user.getRole()));
        loginVO.setUser(userSupport.toUserInfo(user));
        return loginVO;
    }

    @Override
    public void logout(Long userId) {
        // JWT-only auth: no server-side token invalidation.
    }

    @Override
    public UserInfoVO getCurrentUser(Long userId) {
        return userSupport.toUserInfo(userSupport.getRequiredUser(userId));
    }

    @Override
    @Transactional
    public UserInfoVO updateCurrentUser(Long userId, UpdateUserInfoRequest request) {
        User user = userSupport.getRequiredUser(userId);
        applyProfileUpdates(user, request, userId);
        userMapper.updateById(user);
        return userSupport.toUserInfo(user);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userSupport.getRequiredUser(userId);
        validateOldPassword(user, request.getOldPassword());
        user.setPassword(MD5Util.encrypt(request.getNewPassword()));
        userMapper.updateById(user);
        markTokensInvalidAfterReset(user.getId());
    }

    @Override
    public String createPasswordResetTicket(ForgotPasswordVerifyRequest request) {
        String email = normalizeRequiredEmail(request.getEmail());
        User user = userSupport.getUserByUsernameAndEmail(request.getUsername(), email);
        if (user == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名和邮箱不匹配");
        }
        String ticket = buildResetTicketValue(user.getUsername());
        redisUtil.set(buildResetTicketKey(user.getUsername()), ticket, buildTicketDuration());
        return ticket;
    }

    @Override
    @Transactional
    public void resetPasswordByTicket(ForgotPasswordResetRequest request) {
        validatePasswordPair(request.getNewPassword(), request.getConfirmPassword(), "两次输入的新密码不一致");
        User user = getUserByTicket(request.getResetTicket());
        user.setPassword(MD5Util.encrypt(request.getNewPassword()));
        userMapper.updateById(user);
        redisUtil.delete(buildResetTicketKey(user.getUsername()));
        markTokensInvalidAfterReset(user.getId());
    }

    @Override
    @Transactional
    public String uploadAvatar(Long userId, MultipartFile file) {
        User user = userSupport.getRequiredUser(userId);
        String avatar = fileUtil.save(file, AVATAR_FOLDER);
        user.setAvatar(avatar);
        userMapper.updateById(user);
        return avatar;
    }

    @Override
    public String importAvatar(Long userId, String imageUrl) {
        userSupport.getRequiredUser(userId);
        RemoteImageDownloader.RemoteImage remoteImage = remoteImageDownloader.download(imageUrl);
        return fileUtil.saveBytes(remoteImage.bytes(), IMPORT_FOLDER, remoteImage.extension());
    }

    @Override
    public UserProfileVO getProfile(Long targetUserId, Long currentUserId) {
        User user = userSupport.getRequiredUser(targetUserId);
        UserProfileVO profileVO = new UserProfileVO();
        BeanUtils.copyProperties(user, profileVO);
        profileVO.setFollowed(currentUserId != null && userSupport.hasFollow(currentUserId, targetUserId));
        return profileVO;
    }

    @Override
    @Transactional
    public boolean toggleFollow(Long currentUserId, Long targetUserId) {
        if (Objects.equals(currentUserId, targetUserId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "不能关注自己");
        }
        userSupport.getRequiredUser(targetUserId);
        Follow follow = userSupport.findFollow(currentUserId, targetUserId);
        if (follow != null) {
            followMapper.deleteById(follow.getId());
            adjustFollowCounters(currentUserId, targetUserId, Constants.Defaults.NEGATIVE_ONE);
            return false;
        }
        Follow newFollow = new Follow();
        newFollow.setUserId(currentUserId);
        newFollow.setFollowUserId(targetUserId);
        followMapper.insert(newFollow);
        adjustFollowCounters(currentUserId, targetUserId, Constants.Defaults.ONE);
        createFollowNotification(currentUserId, targetUserId);
        return true;
    }

    @Override
    public List<SimpleUserVO> listFollowers(Long userId) {
        List<Follow> follows = followMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Follow>()
            .eq(Follow::getFollowUserId, userId)
            .orderByDesc(Follow::getCreateTime));
        return userSupport.mapUsers(follows.stream().map(Follow::getUserId).toList());
    }

    @Override
    public List<SimpleUserVO> listFollowings(Long userId) {
        List<Follow> follows = followMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Follow>()
            .eq(Follow::getUserId, userId)
            .orderByDesc(Follow::getCreateTime));
        return userSupport.mapUsers(follows.stream().map(Follow::getFollowUserId).toList());
    }

    @Override
    public PageResult<SimpleUserVO> pageUsers(PageQuery pageQuery) {
        Page<User> page = userMapper.selectPage(
            new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()),
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>().orderByDesc(User::getCreateTime)
        );
        List<SimpleUserVO> records = page.getRecords().stream().map(userSupport::toSimpleUser).toList();
        return PageResult.of(page, records);
    }

    private User buildNewUser(RegisterRequest request, String email) {
        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setEmail(email);
        user.setPassword(MD5Util.encrypt(request.getPassword()));
        user.setNickname(resolveNickname(request));
        user.setRole(Constants.UserRole.NORMAL);
        user.setStatus(Constants.UserStatus.ACTIVE);
        user.setFoodCount(Constants.Defaults.ZERO);
        user.setFollowCount(Constants.Defaults.ZERO);
        user.setFansCount(Constants.Defaults.ZERO);
        return user;
    }

    private String resolveNickname(RegisterRequest request) {
        return StringUtil.isBlank(request.getNickname()) ? request.getUsername().trim() : request.getNickname().trim();
    }

    private String normalizeRequiredEmail(String email) {
        String normalized = email == null ? "" : email.trim();
        if (normalized.isEmpty() || !normalized.contains(EMAIL_MARK)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "邮箱格式不正确");
        }
        return normalized;
    }

    private void applyProfileUpdates(User user, UpdateUserInfoRequest request, Long userId) {
        if (!StringUtil.isBlank(request.getEmail())) {
            String email = normalizeRequiredEmail(request.getEmail());
            userSupport.ensureEmailAvailable(email, userId);
            user.setEmail(email);
        }
        if (!StringUtil.isBlank(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (!StringUtil.isBlank(request.getPhone())) {
            user.setPhone(request.getPhone());
        }
        if (!StringUtil.isBlank(request.getBio())) {
            user.setBio(request.getBio());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getAge() != null) {
            user.setAge(request.getAge());
        }
    }

    private void validateOldPassword(User user, String oldPassword) {
        if (!Objects.equals(user.getPassword(), MD5Util.encrypt(oldPassword))) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "旧密码不正确");
        }
    }

    private void validatePasswordPair(String password, String confirmPassword, String message) {
        if (!Objects.equals(password, confirmPassword)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, message);
        }
    }

    private User getUserByTicket(String resetTicket) {
        String username = resolveUsernameFromTicket(resetTicket);
        String savedTicket = redisUtil.get(buildResetTicketKey(username));
        if (!Objects.equals(savedTicket, resetTicket)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "重置凭证已失效，请重新验证账号信息");
        }
        User user = userSupport.getUserByUsername(username);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    private String resolveUsernameFromTicket(String resetTicket) {
        int separatorIndex = resetTicket.indexOf(TICKET_SEPARATOR);
        if (separatorIndex <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "重置凭证格式错误");
        }
        return resetTicket.substring(0, separatorIndex);
    }

    private String buildResetTicketValue(String username) {
        return username + TICKET_SEPARATOR + UUID.randomUUID().toString().replace("-", "");
    }

    private String buildResetTicketKey(String username) {
        return TokenKeyUtil.buildPasswordResetTicketKey(username);
    }

    private Duration buildTicketDuration() {
        return Duration.ofMinutes(Constants.Security.PASSWORD_RESET_TICKET_TTL_MINUTES);
    }

    private void markTokensInvalidAfterReset(Long userId) {
        redisUtil.set(
            TokenKeyUtil.buildPasswordResetInvalidAfterKey(userId),
            String.valueOf(Instant.now().toEpochMilli()),
            Duration.ofDays(Constants.Security.PASSWORD_RESET_INVALID_AFTER_TTL_DAYS)
        );
    }

    private void adjustFollowCounters(Long currentUserId, Long targetUserId, int delta) {
        userSupport.adjustCounter(currentUserId, FOLLOW_COUNT_FIELD, delta);
        userSupport.adjustCounter(targetUserId, FANS_COUNT_FIELD, delta);
    }

    private void createFollowNotification(Long currentUserId, Long targetUserId) {
        notificationService.create(NotificationCommand.builder()
            .userId(targetUserId)
            .senderId(currentUserId)
            .type(Constants.NotificationType.FOLLOW)
            .content("有新用户关注了你")
            .targetId(currentUserId)
            .skipIfSelf(true)
            .build());
    }
}