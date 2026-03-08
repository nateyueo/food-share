package com.foodshare.module.comment.service;

import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.module.comment.dto.CreateCommentRequest;
import com.foodshare.module.comment.vo.CommentVO;
import com.foodshare.module.comment.vo.NotificationVO;
import java.util.List;

public interface CommentService {

    List<CommentVO> listComments(Long foodId, Long currentUserId);

    CommentVO createComment(CreateCommentRequest request, Long userId);

    void deleteOwnComment(Long id, Long userId);

    PageResult<CommentVO> listAdminComments(PageQuery pageQuery);

    void deleteCommentByAdmin(Long id);

    PageResult<NotificationVO> listNotifications(Long userId, PageQuery pageQuery);

    void markNotificationsRead(Long userId, List<Long> ids);
}
