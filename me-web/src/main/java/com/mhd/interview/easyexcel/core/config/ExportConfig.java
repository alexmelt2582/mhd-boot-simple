package com.mhd.interview.easyexcel.core.config;

import com.mhd.interview.easyexcel.core.handler.DataProvider;
import com.mhd.interview.easyexcel.core.style.ExcelStyleProvider;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 统一的导出配置类
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@Data
@Builder
public class ExportConfig<T> {

    /**
     * 数据模型类
     */
    private Class<T> modelClass;

    /**
     * Sheet名称
     */
    private String sheetName;

    /**
     * 直接提供的数据列表（小数据量场景）
     */
    private List<T> data;

    /**
     * 数据提供器（大数据量场景，支持分页获取）
     */
    private DataProvider<T> dataProvider;

    /**
     * 每个Sheet页最大行数（大数据量导出时使用）
     */
    @Builder.Default
    private Integer maxRowsPerSheet = 10_0000;

    /**
     * 每次查询的数据量（分页查询时使用）
     */
    @Builder.Default
    private Integer pageSize = 1_0000;

    /**
     * 样式提供器
     */
    private ExcelStyleProvider styleProvider;

    /**
     * 是否使用默认样式
     */
    @Builder.Default
    private Boolean useDefaultStyle = true;

    /**
     * 数据总量（大数据量导出时需要提供，用于计算分页）
     */
    private Long totalCount;
}
