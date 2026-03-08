package com.foodshare.module.comment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.PageQuery;
import com.foodshare.common.PageResult;
import com.foodshare.common.ResultCode;
import com.foodshare.common.notification.NotificationCommand;
import com.foodshare.common.notification.NotificationService;
import com.foodshare.module.comment.dto.CreateCommentRequest;
import com.foodshare.module.comment.entity.Comment;
import com.foodshare.module.comment.entity.Notification;
import com.foodshare.module.comment.mapper.CommentMapper;
import com.foodshare.module.comment.mapper.NotificationMapper;
import com.foodshare.module.comment.service.CommentService;
import com.foodshare.module.comment.vo.CommentVO;
import com.foodshare.module.comment.vo.NotificationVO;
import com.foodshare.module.food.entity.Food;
import com.foodshare.module.food.mapper.FoodMapper;
import com.foodshare.module.like.entity.LikeRecord;
import com.foodshare.module.like.mapper.LikeRecordMapper;
import com.foodshare.module.user.entity.User;
import com.foodshare.module.user.mapper.UserMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentServiceImpl implements CommentService {

    private static final String COMMENT_COUNT_FIELD = "comment_count";

    private final CommentMapper commentMapper;
    private final NotificationMapper notificationMapper;
    private final NotificationService notificationService;
    private final FoodMapper foodMapper;
    private final UserMapper userMapper;
    private final LikeRecordMapper likeRecordMapper;

    public CommentServiceImpl(
        CommentMapper commentMapper,
        NotificationMapper notificationMapper,
        NotificationService notificationService,
        FoodMapper foodMapper,
        UserMapper userMapper,
        LikeRecordMapper likeRecordMapper
    ) {
        this.commentMapper = commentMapper;
        this.notificationMapper = notificationMapper;
        this.notificationService = notificationService;
        this.foodMapper = foodMapper;
        this.userMapper = userMapper;
        this.likeRecordMapper = likeRecordMapper;
    }

    @Override
    public List<CommentVO> listComments(Long foodId, Long currentUserId) {
        List<Comment> comments = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
            .eq(Comment::getFoodId, foodId)
            .eq(Comment::getStatus, Constants.CommentStatus.ACTIVE)
            .orderByAsc(Comment::getCreateTime));
        return buildCommentTree(comments, currentUserId);
    }

    @Override
    @Transactional
    public CommentVO createComment(CreateCommentRequest request, Long userId) {
        Food food = foodMapper.selectById(request.getFoodId());
        if (food == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "食品不存在");
        }
        Comment parent = null;
        if (request.getParentId() != null && request.getParentId() > Constants.ParentId.ROOT) {
            parent = getRequiredComment(request.getParentId());
        }
        Comment comment = new Comment();
        comment.setFoodId(request.getFoodId());
        comment.setUserId(userId);
        comment.setParentId(parent == null ? Constants.ParentId.ROOT : parent.getId());
        comment.setReplyUserId(parent == null ? null : parent.getUserId());
        comment.setContent(request.getContent());
        comment.setLikeCount(Constants.Defaults.ZERO);
        comment.setStatus(Constants.CommentStatus.ACTIVE);
        commentMapper.insert(comment);
        adjustFoodCommentCount(request.getFoodId(), Constants.Defaults.ONE);
        if (parent == null) {
            notificationService.create(NotificationCommand.builder()
                .userId(food.getUserId())
                .senderId(userId)
                .type(Constants.NotificationType.COMMENT)
                .content("有人评论了你的食品")
                .targetId(food.getId())
                .skipIfSelf(true)
                .build());
        } else {
            notificationService.create(NotificationCommand.builder()
                .userId(parent.getUserId())
                .senderId(userId)
                .type(Constants.NotificationType.COMMENT)
                .content("有人回复了你的评论")
                .targetId(food.getId())
                .skipIfSelf(true)
                .build());
        }
        return listComments(request.getFoodId(), userId).stream()
            .flatMap(item -> flatten(item).stream())
            .filter(item -> Objects.equals(item.getId(), comment.getId()))
            .findFirst()
            .orElseThrow(() -> new BusinessException(ResultCode.ERROR, "评论创建后读取失败"));
    }

    @Override
    @Transactional
    public void deleteOwnComment(Long id, Long userId) {
        Comment comment = getRequiredComment(id);
        if (!Objects.equals(comment.getUserId(), userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能删除自己的评论");
        }
        deleteCommentCascade(comment);
    }

    @Override
    public PageResult<CommentVO> listAdminComments(PageQuery pageQuery) {
        Page<Comment> page = commentMapper.selectPage(
            new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()),
            new LambdaQueryWrapper<Comment>().orderByDesc(Comment::getCreateTime)
        );
        return PageResult.of(page, buildFlatComments(page.getRecords(), null));
    }

    @Override
    @Transactional
    public void deleteCommentByAdmin(Long id) {
        deleteCommentCascade(getRequiredComment(id));
    }

    @Override
    public PageResult<NotificationVO> listNotifications(Long userId, PageQuery pageQuery) {
        Page<Notification> page = notificationMapper.selectPage(
            new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()),
            new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreateTime)
        );
        return PageResult.of(page, toNotificationVOs(page.getRecords()));
    }

    @Override
    @Transactional
    public void markNotificationsRead(Long userId, List<Long> ids) {
        LambdaUpdateWrapper<Notification> wrapper = new LambdaUpdateWrapper<Notification>().eq(Notification::getUserId, userId);
        if (ids != null && !ids.isEmpty()) {
            wrapper.in(Notification::getId, ids);
        }
        wrapper.set(Notification::getIsRead, Constants.NotificationReadStatus.READ);
        notificationMapper.update(null, wrapper);
    }

    private List<CommentVO> buildCommentTree(List<Comment> comments, Long currentUserId) {
        List<CommentVO> commentVOs = buildFlatComments(comments, currentUserId);
        Map<Long, CommentVO> map = commentVOs.stream()
            .collect(Collectors.toMap(CommentVO::getId, Function.identity()));
        List<CommentVO> roots = new ArrayList<>();
        CommentTreeContext context = new CommentTreeContext(map, roots);
        for (CommentVO commentVO : commentVOs) {
            attachToParentOrRoot(commentVO, context);
        }
        return roots;
    }

    private void attachToParentOrRoot(CommentVO commentVO, CommentTreeContext context) {
        Long parentId = commentVO.getParentId();
        if (parentId == null || parentId == Constants.ParentId.ROOT) {
            context.roots.add(commentVO);
            return;
        }
        CommentVO parent = context.map.get(parentId);
        if (parent == null) {
            context.roots.add(commentVO);
            return;
        }
        if (parent.getReplies() == null) {
            parent.setReplies(new ArrayList<>());
        }
        parent.getReplies().add(commentVO);
    }

    private static final class CommentTreeContext {
        private final Map<Long, CommentVO> map;
        private final List<CommentVO> roots;

        private CommentTreeContext(Map<Long, CommentVO> map, List<CommentVO> roots) {
            this.map = map;
            this.roots = roots;
        }
    }

    private List<CommentVO> buildFlatComments(List<Comment> comments, Long currentUserId) {
        if (comments.isEmpty()) {
            return List.of();
        }
        Set<Long> userIds = comments.stream()
            .flatMap(item -> java.util.stream.Stream.of(item.getUserId(), item.getReplyUserId()))
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
            .collect(Collectors.toMap(User::getId, Function.identity()));
        Set<Long> likedCommentIds = currentUserId == null ? Set.of() : likeRecordMapper.selectList(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, currentUserId)
                .eq(LikeRecord::getTargetType, Constants.LikeTargetType.COMMENT))
            .stream()
            .map(LikeRecord::getTargetId)
            .collect(Collectors.toSet());
        List<CommentVO> result = new ArrayList<>();
        for (Comment comment : comments) {
            CommentVO commentVO = new CommentVO();
            BeanUtils.copyProperties(comment, commentVO);
            User user = userMap.get(comment.getUserId());
            User replyUser = userMap.get(comment.getReplyUserId());
            commentVO.setUserNickname(user == null ? "用户已注销" : user.getNickname());
            commentVO.setUserAvatar(user == null ? null : user.getAvatar());
            commentVO.setReplyUserNickname(replyUser == null ? null : replyUser.getNickname());
            commentVO.setLiked(likedCommentIds.contains(comment.getId()));
            result.add(commentVO);
        }
        return result;
    }

    private List<NotificationVO> toNotificationVOs(List<Notification> notifications) {
        if (notifications.isEmpty()) {
            return List.of();
        }
        Set<Long> senderIds = notifications.stream().map(Notification::getSenderId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, User> userMap = senderIds.isEmpty() ? Map.of() : userMapper.selectBatchIds(senderIds).stream()
            .collect(Collectors.toMap(User::getId, Function.identity()));
        List<NotificationVO> result = new ArrayList<>();
        for (Notification notification : notifications) {
            NotificationVO notificationVO = new NotificationVO();
            BeanUtils.copyProperties(notification, notificationVO);
            User sender = userMap.get(notification.getSenderId());
            notificationVO.setSenderNickname(sender == null ? null : sender.getNickname());
            notificationVO.setSenderAvatar(sender == null ? null : sender.getAvatar());
            result.add(notificationVO);
        }
        return result;
    }

    private void deleteCommentCascade(Comment comment) {
        List<Comment> related = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
            .eq(Comment::getId, comment.getId())
            .or()
            .eq(Comment::getParentId, comment.getId()));
        if (related.isEmpty()) {
            return;
        }
        List<Long> ids = related.stream().map(Comment::getId).toList();
        commentMapper.deleteBatchIds(ids);
        likeRecordMapper.delete(new LambdaQueryWrapper<LikeRecord>()
            .in(LikeRecord::getTargetId, ids)
            .eq(LikeRecord::getTargetType, Constants.LikeTargetType.COMMENT));
        adjustFoodCommentCount(comment.getFoodId(), -related.size());
    }

    private void adjustFoodCommentCount(Long foodId, int delta) {
        String operator = delta >= Constants.Defaults.ZERO ? "+" : "-";
        int value = Math.abs(delta);
        LambdaUpdateWrapper<Food> wrapper = new LambdaUpdateWrapper<Food>().eq(Food::getId, foodId);
        wrapper.setSql(COMMENT_COUNT_FIELD + " = GREATEST(IFNULL(" + COMMENT_COUNT_FIELD + ", " + Constants.Defaults.ZERO + ") " + operator + " " + value + ", " + Constants.Defaults.ZERO + ")");
        foodMapper.update(null, wrapper);
    }

    private Comment getRequiredComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在");
        }
        return comment;
    }

    private List<CommentVO> flatten(CommentVO commentVO) {
        List<CommentVO> result = new ArrayList<>();
        result.add(commentVO);
        if (commentVO.getReplies() != null) {
            for (CommentVO reply : commentVO.getReplies()) {
                result.addAll(flatten(reply));
            }
        }
        return result;
    }
}



