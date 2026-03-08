package com.foodshare.module.comment.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateCommentRequest {

    @NotNull(message = "foodId不能为空")
    @JsonProperty("food_id")
    @JsonAlias("foodId")
    private Long foodId;

    @JsonProperty("parent_id")
    @JsonAlias("parentId")
    private Long parentId;

    @JsonProperty("reply_user_id")
    @JsonAlias("replyUserId")
    private Long replyUserId;

    @NotBlank(message = "评论内容不能为空")
    private String content;
}