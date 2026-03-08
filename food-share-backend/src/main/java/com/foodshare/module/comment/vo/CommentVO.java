package com.foodshare.module.comment.vo;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class CommentVO {

    private Long id;
    private Long foodId;
    private Long userId;
    private String userNickname;
    private String userAvatar;
    private Long parentId;
    private Long replyUserId;
    private String replyUserNickname;
    private String content;
    private Integer likeCount;
    private Boolean liked;
    private LocalDateTime createTime;
    private List<CommentVO> replies;
}