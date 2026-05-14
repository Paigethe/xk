package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.literature.entity.Comment;
import com.literature.entity.LikeRecord;
import com.literature.entity.Literature;
import com.literature.entity.User;
import com.literature.mapper.CommentMapper;
import com.literature.mapper.LikeRecordMapper;
import com.literature.mapper.LiteratureMapper;
import com.literature.mapper.UserMapper;
import com.literature.vo.OverviewStatsVO;
import com.literature.vo.TrendPointVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理员 - 数据统计服务
 */
@Service
@RequiredArgsConstructor
public class AdminStatsService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final UserMapper userMapper;
    private final LiteratureMapper literatureMapper;
    private final CommentMapper commentMapper;
    private final LikeRecordMapper likeRecordMapper;

    /**
     * 总览统计
     */
    public OverviewStatsVO overview() {
        OverviewStatsVO vo = new OverviewStatsVO();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();

        // 用户
        vo.setTotalUsers(userMapper.selectCount(null));
        vo.setNewUsersToday(userMapper.selectCount(
                new LambdaQueryWrapper<User>().ge(User::getCreateTime, todayStart)));
        vo.setDisabledUsers(userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getStatus, 0)));

        // 作品
        vo.setTotalLiteratures(literatureMapper.selectCount(null));
        // vo.setPendingLiteratures(literatureMapper.selectCount(
        //         new LambdaQueryWrapper<Literature>().eq(Literature::getAuditStatus, "PENDING"))); // 暂时注释，待数据库迁移后启用
        vo.setPendingLiteratures(0L); // 暂时设为0
        // vo.setPublishedLiteratures(literatureMapper.selectCount(
        //         new LambdaQueryWrapper<Literature>()
        //                 .eq(Literature::getAuditStatus, "APPROVED")
        //                 .eq(Literature::getIsPublished, 1))); // 暂时注释，待数据库迁移后启用
        vo.setPublishedLiteratures(literatureMapper.selectCount(
                new LambdaQueryWrapper<Literature>().eq(Literature::getIsPublished, 1))); // 暂时只检查发布状态
        vo.setNewLiteraturesToday(literatureMapper.selectCount(
                new LambdaQueryWrapper<Literature>().ge(Literature::getCreateTime, todayStart)));

        // 评论
        vo.setTotalComments(commentMapper.selectCount(
                new LambdaQueryWrapper<Comment>().eq(Comment::getStatus, 1)));
        vo.setNewCommentsToday(commentMapper.selectCount(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getStatus, 1)
                        .ge(Comment::getCreateTime, todayStart)));

        // 点赞
        vo.setTotalLikes(likeRecordMapper.selectCount(null));

        return vo;
    }

    /**
     * 获取最近 N 天的趋势数据
     *
     * @param dimension user / literature / comment
     */
    public List<TrendPointVO> trend(String dimension, int days) {
        if (days < 1) days = 7;
        if (days > 90) days = 90;

        List<TrendPointVO> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            LocalDateTime dayStart = day.atStartOfDay();
            LocalDateTime dayEnd = day.atTime(LocalTime.MAX);
            Long count = countByDay(dimension, dayStart, dayEnd);
            result.add(new TrendPointVO(day.format(DATE_FORMATTER), count));
        }
        return result;
    }

    private Long countByDay(String dimension, LocalDateTime start, LocalDateTime end) {
        switch (dimension == null ? "" : dimension) {
            case "user":
                return userMapper.selectCount(new LambdaQueryWrapper<User>()
                        .ge(User::getCreateTime, start)
                        .le(User::getCreateTime, end));
            case "literature":
                return literatureMapper.selectCount(new LambdaQueryWrapper<Literature>()
                        .ge(Literature::getCreateTime, start)
                        .le(Literature::getCreateTime, end));
            case "comment":
                return commentMapper.selectCount(new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getStatus, 1)
                        .ge(Comment::getCreateTime, start)
                        .le(Comment::getCreateTime, end));
            case "like":
                return likeRecordMapper.selectCount(new LambdaQueryWrapper<LikeRecord>()
                        .ge(LikeRecord::getCreateTime, start)
                        .le(LikeRecord::getCreateTime, end));
            default:
                throw new RuntimeException("不支持的统计维度: " + dimension);
        }
    }

    /**
     * 热门作品 Top N（按综合热度，已通过审核的）
     */
    public List<Literature> topLiteratures(int limit) {
        LambdaQueryWrapper<Literature> wrapper = new LambdaQueryWrapper<>();
        // wrapper.eq(Literature::getAuditStatus, "APPROVED"); // 暂时注释，待数据库迁移后启用
        wrapper.orderByDesc(Literature::getLikeCount);
        wrapper.last("LIMIT " + limit);
        return literatureMapper.selectList(wrapper);
    }
}
