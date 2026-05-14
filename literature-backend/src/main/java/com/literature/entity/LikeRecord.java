package com.literature.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 点赞记录实体
 */
@Data
@TableName("like_record")
public class LikeRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 目标ID（如作品ID）
     */
    private Long targetId;

    /**
     * 目标类型（LITERATURE-作品，COMMENT-评论）
     */
    private String targetType;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
