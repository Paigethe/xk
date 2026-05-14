package com.literature.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.literature.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评论实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("comment")
public class Comment extends BaseEntity {

    /**
     * 作品ID
     */
    private Long literatureId;

    /**
     * 评论用户ID
     */
    private Long userId;

    /**
     * 父评论ID（回复）
     */
    private Long parentId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 点赞次数
     */
    private Integer likeCount;

    /**
     * 状态：0-已删除，1-正常
     */
    private Integer status;

    /**
     * 用户昵称（不持久化）
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String userNickname;

    /**
     * 用户名（用于前端显示，不持久化）
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String userName;

    /**
     * 用户头像（不持久化）
     */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String userAvatar;
}
