package com.foodshare.module.user.service.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.ResultCode;
import com.foodshare.module.user.entity.Follow;
import com.foodshare.module.user.entity.User;
import com.foodshare.module.user.mapper.FollowMapper;
import com.foodshare.module.user.mapper.UserMapper;
import com.foodshare.module.user.vo.SimpleUserVO;
import com.foodshare.module.user.vo.UserInfoVO;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class UserSupport {

    private final UserMapper userMapper;
    private final FollowMapper followMapper;

    public UserSupport(UserMapper userMapper, FollowMapper followMapper) {
        this.userMapper = userMapper;
        this.followMapper = followMapper;
    }

    public User getUserByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username).last("limit " + Constants.Defaults.ONE));
    }

    public User getUserByUsernameAndEmail(String username, String email) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getUsername, username)
            .eq(User::getEmail, email)
            .last("limit " + Constants.Defaults.ONE));
    }

    public User getRequiredUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    public void ensureUsernameAvailable(String username, Long currentUserId) {
        User existing = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username).last("limit " + Constants.Defaults.ONE));
        if (existing != null && !Objects.equals(existing.getId(), currentUserId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名已存在");
        }
    }

    public void ensureEmailAvailable(String email, Long currentUserId) {
        User existing = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email).last("limit " + Constants.Defaults.ONE));
        if (existing != null && !Objects.equals(existing.getId(), currentUserId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "邮箱已被使用");
        }
    }

    public void adjustCounter(Long userId, String field, int delta) {
        String operator = delta >= Constants.Defaults.ZERO ? "+" : "-";
        int value = Math.abs(delta);
        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<User>().eq(User::getId, userId);
        wrapper.setSql(field + " = GREATEST(IFNULL(" + field + ", " + Constants.Defaults.ZERO + ") " + operator + " " + value + ", " + Constants.Defaults.ZERO + ")");
        userMapper.update(null, wrapper);
    }

    public Follow findFollow(Long userId, Long targetUserId) {
        return followMapper.selectOne(new LambdaQueryWrapper<Follow>()
            .eq(Follow::getUserId, userId)
            .eq(Follow::getFollowUserId, targetUserId)
            .last("limit " + Constants.Defaults.ONE));
    }

    public boolean hasFollow(Long userId, Long targetUserId) {
        return findFollow(userId, targetUserId) != null;
    }

    public List<SimpleUserVO> mapUsers(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return List.of();
        }
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getId, Function.identity()));
        List<SimpleUserVO> result = new ArrayList<>();
        for (Long userId : userIds) {
            User user = userMap.get(userId);
            if (user != null) {
                result.add(toSimpleUser(user));
            }
        }
        return result;
    }

    public UserInfoVO toUserInfo(User user) {
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfoVO);
        return userInfoVO;
    }

    public SimpleUserVO toSimpleUser(User user) {
        SimpleUserVO simpleUserVO = new SimpleUserVO();
        BeanUtils.copyProperties(user, simpleUserVO);
        return simpleUserVO;
    }
}