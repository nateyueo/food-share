package com.foodshare.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodshare.module.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}