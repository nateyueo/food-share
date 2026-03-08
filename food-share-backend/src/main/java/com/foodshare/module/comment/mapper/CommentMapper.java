package com.foodshare.module.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodshare.module.comment.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}