package com.mhd.interview.easyexcel.core.factory;

import com.mhd.interview.easyexcel.core.processor.ExcelExportProcessor;
import com.mhd.interview.easyexcel.core.processor.ExcelImportProcessor;
import com.mhd.interview.easyexcel.core.processor.impl.DefaultExcelExportProcessor;
import com.mhd.interview.easyexcel.core.processor.impl.DefaultExcelImportProcessor;

import jakarta.validation.Validator;

/**
 * Excel 处理器工厂类
 * 提供统一的处理器创建入口，提高代码可维护性
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
public class ExcelProcessorFactory {

    private ExcelProcessorFactory() {
        // 工厂类不允许实例化
    }

    /**
     * 创建默认的导入处理器
     *
     * @param validator JSR-303验证器
     * @return 导入处理器实例
     */
    public static ExcelImportProcessor createImportProcessor(Validator validator) {
        return new DefaultExcelImportProcessor(validator);
    }

    /**
     * 创建默认的导出处理器
     *
     * @return 导出处理器实例
     */
    public static ExcelExportProcessor createExportProcessor() {
        return new DefaultExcelExportProcessor();
    }

    /**
     * 创建异步导出处理器
     *
     * @return 异步导出处理器实例
     */
    public static ExcelExportProcessor createAsyncExportProcessor() {
        return new DefaultExcelExportProcessor();
    }
}
