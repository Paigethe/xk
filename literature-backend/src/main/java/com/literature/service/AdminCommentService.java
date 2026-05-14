package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.literature.entity.Comment;
import com.literature.entity.Literature;
import com.literature.entity.User;
import com.literature.mapper.CommentMapper;
import com.literature.mapper.LiteratureMapper;
import com.literature.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员 - 评论管理服务
 */
@Service
@RequiredArgsConstructor
public class AdminCommentService {

    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final LiteratureMapper literatureMapper;

    /**
     * 分页查询全站评论（含已删除的）
     */
    public Page<Comment> listComments(Integer page, Integer size, String keyword, Integer status) {
        Page<Comment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Comment::getContent, keyword);
        }
        if (status != null) {
            wrapper.eq(Comment::getStatus, status);
        }
        wrapper.orderByDesc(Comment::getCreateTime);

        Page<Comment> result = commentMapper.selectPage(pageParam, wrapper);

        // 关联用户和作品信息
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            List<Long> userIds = result.getRecords().stream()
                    .map(Comment::getUserId).distinct().collect(Collectors.toList());
            List<Long> litIds = result.getRecords().stream()
                    .map(Comment::getLiteratureId).distinct().collect(Collectors.toList());

            Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
            Map<Long, Literature> litMap = literatureMapper.selectBatchIds(litIds).stream()
                    .collect(Collectors.toMap(Literature::getId, l -> l));

            result.getRecords().forEach(c -> {
                User u = userMap.get(c.getUserId());
                if (u != null) {
                    String name = u.getNickname() != null ? u.getNickname() : u.getUsername();
                    c.setUserName(name);
                    c.setUserNickname(name);
                    c.setUserAvatar(u.getAvatar());
                }
                // 把作品标题放到评论对象里方便前端展示（用 transient 字段借位）
                // 这里选择在 VO 层处理更优，此处暂不侵入实体
            });
        }

        return result;
    }

    /**
     * 管理员硬删除评论（彻底删除记录，并减少作品评论数）
     */
    @Transactional
    public void hardDelete(Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        commentMapper.deleteById(commentId);

        Literature literature = literatureMapper.selectById(comment.getLiteratureId());
        if (literature != null && comment.getStatus() != null && comment.getStatus() == 1) {
            int count = literature.getCommentCount() == null ? 0 : literature.getCommentCount();
            if (count > 0) {
                literature.setCommentCount(count - 1);
                literatureMapper.updateById(literature);
            }
        }
    }
}
