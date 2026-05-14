package com.literature.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 趋势数据点（用于图表）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrendPointVO {
    /** 日期 yyyy-MM-dd */
    private String date;
    /** 数值 */
    private Long count;
}
