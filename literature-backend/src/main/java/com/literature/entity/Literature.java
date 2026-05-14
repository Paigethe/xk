package com.literature.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.literature.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 文学作品实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("literature")
public class Literature extends BaseEntity {

    /**
     * 作品标题
     */
    private String title;

    /**
     * 作者
     */
    private String author;

    /**
     * 类型：CLASSIC-经典，ORIGINAL-原创
     */
    private String type;

    /**
     * 分类：小说、诗歌、散文等
     */
    private String category;

    /**
     * 封面图片URL
     */
    private String coverImage;

    /**
     * 作品简介
     */
    private String description;

    /**
     * 作品内容
     */
    private String content;

    /**
     * 标签，逗号分隔
     */
    private String tags;

    /**
     * 创建者ID
     */
    private Long creatorId;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 点赞次数
     */
    private Integer likeCount;

    /**
     * 评论次数
     */
    private Integer commentCount;

    /**
     * 是否发布：0-草稿，1-已发布
     */
    private Integer isPublished;

    /**
     * 审核状态：PENDING-待审核，APPROVED-已通过，REJECTED-已拒绝
     */
    // private String auditStatus; // 暂时注释，待数据库迁移后启用

    /**
     * 审核拒绝原因（允许更新为 null）
     */
    // @TableField(updateStrategy = FieldStrategy.IGNORED)
    // private String rejectReason; // 暂时注释，待数据库迁移后启用

    /**
     * 审核人ID（允许更新为 null）
     */
    // @TableField(updateStrategy = FieldStrategy.IGNORED)
    // private Long auditorId; // 暂时注释，待数据库迁移后启用

    /**
     * 审核时间（允许更新为 null）
     */
    // @TableField(updateStrategy = FieldStrategy.IGNORED)
    // @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    // private LocalDateTime auditTime; // 暂时注释，待数据库迁移后启用

    /**
     * 是否连载：0-否，1-是
     */
    private Integer isSerial;

    /**
     * 连载章节序号
     */
    private Integer serialIndex;

    /**
     * 父作品ID（连载作品关联）
     */
    private Long parentId;

    /**
     * 创建者昵称（不持久化）
     */
    @TableField(exist = false)
    private String creatorNickname;
}
