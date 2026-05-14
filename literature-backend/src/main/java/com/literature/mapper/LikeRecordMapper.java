package com.literature.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.literature.entity.LikeRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 点赞记录Mapper接口
 */
@Mapper
public interface LikeRecordMapper extends BaseMapper<LikeRecord> {
}
