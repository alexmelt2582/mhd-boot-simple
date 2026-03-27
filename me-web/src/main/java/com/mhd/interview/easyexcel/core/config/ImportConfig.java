package com.mhd.interview.easyexcel.core.config;

import com.mhd.interview.easyexcel.core.handler.DataProcessor;
import lombok.Builder;
import lombok.Data;
import com.mhd.interview.easyexcel.core.handler.DataValidator;

/**
 * 统一的导入配置类
 * 简化原有的多个配置类，提供更清晰的配置接口
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@Data
@Builder
public class ImportConfig<T> {

    /**
     * 数据模型类
     */
    private Class<T> modelClass;

    /**
     * Sheet名称（可选，用于多Sheet导入时区分）
     */
    private String sheetName;

    /**
     * Sheet索引（默认为0，即第一个Sheet）
     */
    @Builder.Default
    private Integer sheetIndex = 0;

    /**
     * 数据验证器（自定义业务验证逻辑）
     */
    private DataValidator<T> dataValidator;

    /**
     * 数据处理器（处理验证通过的数据）
     */
    private DataProcessor<T> dataProcessor;

    /**
     * 是否启用表头验证
     */
    @Builder.Default
    private Boolean enableHeaderValidation = false;

    /**
     * 跳过的行数（默认跳过表头1行）
     */
    @Builder.Default
    private Integer skipRows = 1;

    /**
     * 批处理大小（默认1000条数据批量处理一次）
     */
    @Builder.Default
    private Integer batchSize = 1000;
}
