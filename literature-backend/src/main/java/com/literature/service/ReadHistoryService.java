package com.literature.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.literature.entity.ReadHistory;
import com.literature.mapper.ReadHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 阅读历史服务实现类
 */
@Service
@RequiredArgsConstructor
public class ReadHistoryService extends ServiceImpl<ReadHistoryMapper, ReadHistory> {

    /**
     * 保存或更新阅读进度
     */
    @Transactional
    public void saveOrUpdateProgress(Long userId, Long literatureId, Integer progress, Integer readDuration) {
        // 查询是否已有阅读记录
        LambdaQueryWrapper<ReadHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReadHistory::getUserId, userId)
                .eq(ReadHistory::getLiteratureId, literatureId);

        ReadHistory existHistory = getOne(wrapper);

        if (existHistory != null) {
            // 更新阅读进度
            if (progress != null) {
                existHistory.setReadProgress(progress);
            }
            updateById(existHistory);
        } else {
            // 创建新的阅读记录
            ReadHistory readHistory = new ReadHistory();
            readHistory.setUserId(userId);
            readHistory.setLiteratureId(literatureId);
            readHistory.setReadProgress(progress != null ? progress : 0);
            save(readHistory);
        }
    }

    /**
     * 获取用户的阅读历史列表
     */
    public List<ReadHistory> getUserReadHistory(Long userId) {
        LambdaQueryWrapper<ReadHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReadHistory::getUserId, userId)
                .orderByDesc(ReadHistory::getUpdateTime);

        return list(wrapper);
    }

    /**
     * 获取用户对某作品的阅读进度
     */
    public ReadHistory getReadProgress(Long userId, Long literatureId) {
        LambdaQueryWrapper<ReadHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReadHistory::getUserId, userId)
                .eq(ReadHistory::getLiteratureId, literatureId);

        return getOne(wrapper);
    }

    /**
     * 删除阅读历史
     */
    public void deleteReadHistory(Long userId, Long literatureId) {
        LambdaQueryWrapper<ReadHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReadHistory::getUserId, userId)
                .eq(ReadHistory::getLiteratureId, literatureId);

        remove(wrapper);
    }
}
