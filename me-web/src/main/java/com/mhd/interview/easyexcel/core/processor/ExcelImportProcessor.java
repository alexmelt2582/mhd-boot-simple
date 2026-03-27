package com.mhd.interview.easyexcel.core.processor;

import com.mhd.interview.easyexcel.core.config.ImportConfig;
import com.mhd.interview.easyexcel.core.config.ImportResult;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Excel 导入处理器接口
 * 定义导入操作的统一接口，支持单Sheet和多Sheet导入
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
public interface ExcelImportProcessor {

    /**
     * 导入单个Sheet页
     *
     * @param file   上传的Excel文件
     * @param config 导入配置
     * @param <T>    数据类型
     * @return 导入结果
     */
    <T> ImportResult importSingleSheet(MultipartFile file, ImportConfig<T> config);

    /**
     * 导入多个Sheet页（每个Sheet内容不同）
     *
     * @param file    上传的Excel文件
     * @param configs 导入配置列表
     * @return 导入结果列表
     */
    List<ImportResult> importMultipleSheets(MultipartFile file, List<ImportConfig<?>> configs);

    /**
     * 异步导入多个Sheet页（每个Sheet内容相同）
     * 适用于大数据量导入场景
     *
     * @param file   上传的Excel文件
     * @param config 导入配置
     * @param <T>    数据类型
     * @return 导入结果
     */
    <T> ImportResult importMultipleSheetsAsync(MultipartFile file, ImportConfig<T> config, ThreadPoolTaskExecutor threadPool);
}
