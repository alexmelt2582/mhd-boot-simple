package com.mhd.interview.easyexcel.core.config;

import lombok.Builder;
import lombok.Data;

/**
 * 导入结果类
 * 封装导入操作的结果信息
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@Data
@Builder
public class ImportResult {
    /**
     * 总处理行数
     */
    private Integer totalRows;

    /**
     * 处理耗时（毫秒）
     */
    private Long processTime;
}
