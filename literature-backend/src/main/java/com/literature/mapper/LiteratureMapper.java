package com.literature.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.literature.entity.Literature;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文学作品Mapper接口
 */
@Mapper
public interface LiteratureMapper extends BaseMapper<Literature> {
}
