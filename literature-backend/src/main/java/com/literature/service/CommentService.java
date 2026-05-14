package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.literature.entity.Comment;
import com.literature.entity.Literature;
import com.literature.entity.Message;
import com.literature.entity.User;
import com.literature.mapper.CommentMapper;
import com.literature.mapper.LiteratureMapper;
import com.literature.mapper.MessageMapper;
import com.literature.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论服务实现类
 */
@Service
@RequiredArgsConstructor
public class CommentService extends ServiceImpl<CommentMapper, Comment> {

    private final LiteratureMapper literatureMapper;
    private final MessageMapper messageMapper;
    private final UserMapper userMapper;

    /**
     * 分页查询评论列表
     */
    public Page<Comment> getCommentList(Integer page, Integer size, Long literatureId) {
        Page<Comment> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getLiteratureId, literatureId);
        wrapper.eq(Comment::getStatus, 1);
        wrapper.isNull(Comment::getParentId); // 只查询顶级评论
        wrapper.orderByDesc(Comment::getCreateTime);

        Page<Comment> result = page(pageParam, wrapper);

        // 填充用户信息
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            List<Long> userIds = result.getRecords().stream()
                    .map(Comment::getUserId)
                    .distinct()
                    .collect(Collectors.toList());

            if (!userIds.isEmpty()) {
                List<User> users = userMapper.selectBatchIds(userIds);
                Map<Long, User> userMap = users.stream()
                        .collect(Collectors.toMap(User::getId, u -> u));

                result.getRecords().forEach(comment -> {
                    User user = userMap.get(comment.getUserId());
                    if (user != null) {
                        String displayName = user.getNickname() != null ? user.getNickname() : user.getUsername();
                        comment.setUserNickname(displayName);
                        comment.setUserName(displayName);
                        comment.setUserAvatar(user.getAvatar());
                    }
                });
            }
        }

        return result;
    }

    /**
     * 获取评论的回复列表
     */
    public List<Comment> getReplies(Long parentId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getParentId, parentId);
        wrapper.eq(Comment::getStatus, 1);
        wrapper.orderByAsc(Comment::getCreateTime);

        return list(wrapper);
    }

    /**
     * 添加评论
     */
    @Transactional(rollbackFor = Exception.class)
    public void addComment(Comment comment) {
        // 验证作品是否存在
        Literature literature = literatureMapper.selectById(comment.getLiteratureId());
        if (literature == null) {
            throw new RuntimeException("作品不存在");
        }

        // 保存评论
        save(comment);

        // 更新作品评论数
        literature.setCommentCount(literature.getCommentCount() + 1);
        literatureMapper.updateById(literature);

        // 如果是回复评论，发送消息给被回复的用户
        if (comment.getParentId() != null) {
            Comment parentComment = getById(comment.getParentId());
            if (parentComment != null && !parentComment.getUserId().equals(comment.getUserId())) {
                Message message = new Message();
                message.setSenderId(comment.getUserId());
                message.setReceiverId(parentComment.getUserId());
                message.setType("COMMENT");
                message.setTitle("收到新的回复");
                message.setContent(comment.getContent());
                message.setTargetId(comment.getId());
                message.setIsRead(0);
                messageMapper.insert(message);
            }
        } else {
            // 如果是对作品的评论，发送消息给作品创建者
            if (!literature.getCreatorId().equals(comment.getUserId())) {
                Message message = new Message();
                message.setSenderId(comment.getUserId());
                message.setReceiverId(literature.getCreatorId());
                message.setType("COMMENT");
                message.setTitle("作品收到新评论");
                message.setContent(comment.getContent());
                message.setTargetId(comment.getId());
                message.setIsRead(0);
                messageMapper.insert(message);
            }
        }
    }

    /**
     * 删除评论（带权限校验：评论者或管理员）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id, Long userId, String role) {
        Comment comment = getById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        boolean isOwner = comment.getUserId().equals(userId);
        boolean isAdmin = "ADMIN".equals(role);
        if (!isOwner && !isAdmin) {
            throw new com.literature.common.exception.ForbiddenException("只能删除自己的评论");
        }

        // 逻辑删除
        comment.setStatus(0);
        updateById(comment);

        // 更新作品评论数
        Literature literature = literatureMapper.selectById(comment.getLiteratureId());
        if (literature != null && literature.getCommentCount() > 0) {
            literature.setCommentCount(literature.getCommentCount() - 1);
            literatureMapper.updateById(literature);
        }
    }
}
