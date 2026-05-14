package com.literature.vo;

import lombok.Data;

/**
 * 管理后台 - 总览统计 VO
 */
@Data
public class OverviewStatsVO {

    /** 总用户数 */
    private Long totalUsers;
    /** 今日新增用户 */
    private Long newUsersToday;
    /** 禁用用户数 */
    private Long disabledUsers;

    /** 总作品数（含全部状态） */
    private Long totalLiteratures;
    /** 待审核作品数 */
    private Long pendingLiteratures;
    /** 已发布作品数（已通过审核） */
    private Long publishedLiteratures;
    /** 今日新增作品 */
    private Long newLiteraturesToday;

    /** 总评论数 */
    private Long totalComments;
    /** 今日新增评论 */
    private Long newCommentsToday;

    /** 总点赞数 */
    private Long totalLikes;
}
