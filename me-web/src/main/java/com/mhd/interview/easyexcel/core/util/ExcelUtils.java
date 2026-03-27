package com.mhd.interview.easyexcel.core.util;

import com.mhd.interview.easyexcel.core.config.ExportConfig;
import com.mhd.interview.easyexcel.core.config.ImportConfig;
import com.mhd.interview.easyexcel.core.config.ImportResult;
import com.mhd.interview.easyexcel.core.factory.ExcelProcessorFactory;
import com.mhd.interview.easyexcel.core.processor.ExcelExportProcessor;
import com.mhd.interview.easyexcel.core.processor.ExcelImportProcessor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Validator;
import java.util.List;

/**
 * Excel操作工具类
 * 提供简化的API接口，隐藏复杂的内部实现
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
public class ExcelUtils {

    private ExcelUtils() {
        // 工具类不允许实例化
    }

    // ==================== 导入相关方法 ====================

    /**
     * 简单Excel导入（单Sheet）
     *
     * @param validator JSR-303验证器
     * @param file      Excel文件
     * @param config    导入配置
     * @param <T>       数据类型
     * @return 导入结果
     */
    public static <T> ImportResult importExcel(Validator validator, MultipartFile file,
                                               ImportConfig<T> config) {
        ExcelImportProcessor processor = ExcelProcessorFactory.createImportProcessor(validator);
        return processor.importSingleSheet(file, config);
    }

    /**
     * 多Sheet导入（每个Sheet内容不同）
     *
     * @param validator JSR-303验证器
     * @param file      Excel文件
     * @param configs   导入配置列表
     * @return 导入结果列表
     */
    public static List<ImportResult> importMultipleSheets(Validator validator, MultipartFile file,
                                            List<ImportConfig<?>> configs) {
        ExcelImportProcessor processor = ExcelProcessorFactory.createImportProcessor(validator);
        return processor.importMultipleSheets(file, configs);
    }

    /**
     * 异步多Sheet导入（每个Sheet内容相同）
     *
     * @param validator JSR-303验证器
     * @param file      Excel文件
     * @param config    导入配置
     * @param <T>       数据类型
     * @return 导入结果
     */
    public static <T> ImportResult importMultipleSheetsAsync(Validator validator, MultipartFile file,
                                                             ImportConfig<T> config, ThreadPoolTaskExecutor threadPool) {
        ExcelImportProcessor processor = ExcelProcessorFactory.createImportProcessor(validator);
        return processor.importMultipleSheetsAsync(file, config, threadPool);
    }

    // ==================== 导出相关方法 ====================

    /**
     * 简单Excel导出（单Sheet）
     *
     * @param response HTTP响应对象
     * @param config   导出配置
     * @param fileName 文件名（不含扩展名）
     * @param <T>      数据类型
     */
    public static <T> void exportExcel(HttpServletResponse response, ExportConfig<T> config, String fileName) {
        ExcelExportProcessor processor = ExcelProcessorFactory.createExportProcessor();
        processor.exportSingleSheet(response, config, fileName);
    }

    /**
     * 多Sheet导出
     *
     * @param response HTTP响应对象
     * @param configs  导出配置列表
     * @param fileName 文件名（不含扩展名）
     */
    public static void exportMultipleSheets(HttpServletResponse response, List<ExportConfig<?>> configs,
                                            String fileName) {
        ExcelExportProcessor processor = ExcelProcessorFactory.createExportProcessor();
        processor.exportMultipleSheets(response, configs, fileName);
    }

    /**
     * CSV导出
     *
     * @param response   HTTP响应对象
     * @param data       要导出的数据
     * @param modelClass 数据模型类
     * @param fileName   文件名（不含扩展名）
     * @param <T>        数据类型
     */
    public static <T> void exportCsv(HttpServletResponse response, List<T> data,
                                     Class<T> modelClass, String fileName) {
        ExportConfig<T> config = ExportConfig.<T>builder()
                .modelClass(modelClass)
                .data(data)
                .sheetName("Data") // CSV不需要Sheet名，但配置中要求非空
                .build();

        ExcelExportProcessor processor = ExcelProcessorFactory.createExportProcessor();
        processor.exportToCsv(response, config, fileName);
    }

    /**
     * 大数据量异步导出
     *
     * @param response HTTP响应对象
     * @param config   导出配置
     * @param fileName 文件名（不含扩展名）
     * @param <T>      数据类型
     */
    public static <T> void exportLargeDataAsync(HttpServletResponse response, ExportConfig<T> config, String fileName) {
        ExcelExportProcessor processor = ExcelProcessorFactory.createAsyncExportProcessor();
        processor.exportLargeDataAsync(response, config, fileName);
    }
}
