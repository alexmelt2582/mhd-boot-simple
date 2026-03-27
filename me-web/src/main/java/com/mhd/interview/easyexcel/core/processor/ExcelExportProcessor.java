package com.mhd.interview.easyexcel.core.processor;

import com.mhd.interview.easyexcel.core.config.ExportConfig;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * Excel 导出处理器接口
 * 定义导出操作的统一接口，支持多种导出场景
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
public interface ExcelExportProcessor {

    /**
     * 导出到单个Sheet页
     *
     * @param response HTTP响应对象
     * @param config   导出配置
     * @param fileName 文件名（不包含扩展名）
     * @param <T>      数据类型
     */
    <T> void exportSingleSheet(HttpServletResponse response, ExportConfig<T> config, String fileName);

    /**
     * 导出到多个Sheet页
     *
     * @param response HTTP响应对象
     * @param configs  导出配置列表
     * @param fileName 文件名（不包含扩展名）
     */
    void exportMultipleSheets(HttpServletResponse response, List<ExportConfig<?>> configs, String fileName);

    /**
     * 导出到CSV文件
     *
     * @param response HTTP响应对象
     * @param config   导出配置
     * @param fileName 文件名（不包含扩展名）
     * @param <T>      数据类型
     */
    <T> void exportToCsv(HttpServletResponse response, ExportConfig<T> config, String fileName);

    /**
     * 异步分页导出大数据量
     * 将单表数据分页导出到多个Sheet页
     *
     * @param response HTTP响应对象
     * @param config   导出配置
     * @param fileName 文件名（不包含扩展名）
     * @param <T>      数据类型
     */
    <T> void exportLargeDataAsync(HttpServletResponse response, ExportConfig<T> config, String fileName);
}
