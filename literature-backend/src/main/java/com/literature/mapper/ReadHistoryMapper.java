package com.literature.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.literature.entity.ReadHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 阅读历史Mapper接口
 */
@Mapper
public interface ReadHistoryMapper extends BaseMapper<ReadHistory> {
}
