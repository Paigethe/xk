package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.literature.entity.LikeRecord;
import com.literature.mapper.LikeRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 点赞记录服务实现类
 */
@Service
@RequiredArgsConstructor
public class LikeRecordService extends ServiceImpl<LikeRecordMapper, LikeRecord> {

    /**
     * 点赞或取消点赞
     */
    @Transactional
    public boolean toggleLike(Long userId, Long targetId, String targetType) {
        // 查询是否已点赞
        LambdaQueryWrapper<LikeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LikeRecord::getUserId, userId)
                .eq(LikeRecord::getTargetId, targetId)
                .eq(LikeRecord::getTargetType, targetType);

        LikeRecord existRecord = getOne(wrapper);

        if (existRecord != null) {
            // 已存在记录，删除（取消点赞）
            removeById(existRecord.getId());
            return false; // 取消点赞
        } else {
            // 不存在记录，添加（点赞）
            LikeRecord likeRecord = new LikeRecord();
            likeRecord.setUserId(userId);
            likeRecord.setTargetId(targetId);
            likeRecord.setTargetType(targetType);
            save(likeRecord);
            return true; // 点赞成功
        }
    }

    /**
     * 检查是否已点赞
     */
    public boolean hasLiked(Long userId, Long targetId, String targetType) {
        LambdaQueryWrapper<LikeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LikeRecord::getUserId, userId)
                .eq(LikeRecord::getTargetId, targetId)
                .eq(LikeRecord::getTargetType, targetType);

        return count(wrapper) > 0;
    }

    /**
     * 获取点赞数量
     */
    public long getLikeCount(Long targetId, String targetType) {
        LambdaQueryWrapper<LikeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LikeRecord::getTargetId, targetId)
                .eq(LikeRecord::getTargetType, targetType);

        return count(wrapper);
    }
}
