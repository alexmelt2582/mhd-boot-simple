package com.mhd.interview.easyexcel.core.style;

import com.alibaba.excel.write.metadata.style.WriteCellStyle;

/**
 * Excel样式提供器接口
 * 用于提供自定义的Excel样式
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
public interface ExcelStyleProvider {

    /**
     * 获取表头样式
     *
     * @return 表头单元格样式
     */
    WriteCellStyle getHeaderStyle();

    /**
     * 获取内容样式
     *
     * @return 内容单元格样式
     */
    WriteCellStyle getContentStyle();
}
