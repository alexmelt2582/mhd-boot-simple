package com.mhd.interview.easyexcel.core.processor.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelReader;
import com.alibaba.excel.read.metadata.ReadSheet;
import com.mhd.interview.easyexcel.core.config.ImportConfig;
import com.mhd.interview.easyexcel.core.config.ImportResult;
import com.mhd.interview.easyexcel.core.config.ValidationError;
import com.mhd.interview.easyexcel.core.exception.EasyExcelValidateException;
import com.mhd.interview.easyexcel.core.listener.InterruptibleImportListener;
import com.mhd.interview.easyexcel.core.listener.OptimizedImportListener;
import com.mhd.interview.easyexcel.core.processor.ExcelImportProcessor;
import lombok.extern.slf4j.Slf4j;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 默认Excel导入处理器实现
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@Slf4j
public class DefaultExcelImportProcessor implements ExcelImportProcessor {

    private final Validator validator;

    public DefaultExcelImportProcessor(Validator validator) {
        this.validator = validator;
    }

    @Override
    public <T> ImportResult importSingleSheet(MultipartFile file, ImportConfig<T> config) {
        validateFile(file);
        validateConfig(config);
        long startTime = System.currentTimeMillis();
        try (InputStream inputStream = file.getInputStream()) {
            OptimizedImportListener<T> listener = new OptimizedImportListener<>(
                    validator, config
            );
            try (ExcelReader excelReader = EasyExcel.read(inputStream).build()) {
                ReadSheet readSheet = EasyExcel.readSheet(config.getSheetIndex())
                        .head(config.getModelClass())
                        .registerReadListener(listener)
                        .build();
                excelReader.read(readSheet);
            }
            long processTime = System.currentTimeMillis() - startTime;
            return buildImportResult(listener.getCount(), processTime);
        } catch (IOException e) {
            log.error("Excel文件读取失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_IMPORT_ERROR, "Excel文件读取失败");
        }
    }

    @Override
    public List<ImportResult> importMultipleSheets(MultipartFile file, List<ImportConfig<?>> configs) {
        validateFile(file);
        if (CollUtil.isEmpty(configs)) {
            throw new BusinessException(ErrorCodeEnum.FILE_IMPORT_ERROR, "导入配置不能为空");
        }
        configs.forEach(this::validateConfig);
        List<ImportResult> results = new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            try (ExcelReader excelReader = EasyExcel.read(inputStream).build()) {
                for (int i = 0; i < configs.size(); i++) {
                    ImportConfig<?> config = configs.get(i);
                    long startTime = System.currentTimeMillis();
                    OptimizedImportListener<?> listener = new OptimizedImportListener<>(
                            validator, config
                    );
                    ReadSheet readSheet = EasyExcel.readSheet(i)
                            .head(config.getModelClass())
                            .registerReadListener(listener)
                            .build();
                    excelReader.read(readSheet);
                    long processTime = System.currentTimeMillis() - startTime;
                    results.add(buildImportResult(listener.getCount(), processTime));
                }
            }
        } catch (IOException e) {
            log.error("Excel文件读取失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_IMPORT_ERROR, "Excel文件读取失败");
        }

        return results;
    }

    @Override
    public <T> ImportResult importMultipleSheetsAsync(MultipartFile file, ImportConfig<T> config, ThreadPoolTaskExecutor threadPool) {
        validateFile(file);
        validateConfig(config);
        long startTime = System.currentTimeMillis();
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        AtomicInteger count = new AtomicInteger();
        // 使用原子布尔值来标记是否有任务失败，用于协调线程间的终止
        AtomicBoolean hasError = new AtomicBoolean(false);
        // 存储第一个异常
        AtomicReference<Exception> firstException = new AtomicReference<>();
        // 先获取Sheet数量
        int sheetCount;
        try (InputStream inputStream = file.getInputStream()) {
            try (ExcelReader excelReader = EasyExcel.read(inputStream).build()) {
                sheetCount = excelReader.excelExecutor().sheetList().size();
            }
        } catch (IOException e) {
            log.error("Excel文件读取失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_IMPORT_ERROR, "Excel文件读取失败");
        }
        log.info("开始异步处理 {} 个Sheet", sheetCount);
        for (int i = 0; i < sheetCount; i++) {
            final int sheetIndex = i;
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                // 在开始处理前检查是否有其他线程已经失败
                if (hasError.get()) {
                    log.debug("Sheet {} 跳过处理，因为其他线程已失败", sheetIndex);
                    return;
                }
                try {
                    log.debug("开始处理 Sheet {}", sheetIndex);
                    // 每个线程创建独立的ExcelReader实例
                    try (InputStream threadInputStream = file.getInputStream()) {
                        try (ExcelReader threadExcelReader = EasyExcel.read(threadInputStream).build()) {
                            InterruptibleImportListener<T> listener = new InterruptibleImportListener<>(
                                    validator, config, hasError
                            );
                            ReadSheet readSheet = EasyExcel.readSheet(sheetIndex)
                                    .head(config.getModelClass())
                                    .registerReadListener(listener)
                                    .build();
                            threadExcelReader.read(readSheet);
                            // 检查是否被中断
                            if (listener.isInterrupted()) {
                                log.info("Sheet {} 处理被中断", sheetIndex);
                                return;
                            }
                            // 只有在没有错误的情况下才更新计数
                            if (!hasError.get()) {
                                count.addAndGet(listener.getCount());
                                log.debug("Sheet {} 处理完成，处理行数: {}", sheetIndex, listener.getCount());
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("Sheet {} 处理失败: {}", sheetIndex, e.getMessage(), e);
                    // 标记有错误发生，其他线程会检查这个标志
                    hasError.set(true);
                    // 保存第一个异常
                    firstException.compareAndSet(null, e);
                    // 根据异常类型决定如何处理
                    if (e instanceof EasyExcelValidateException) {
                        throw (EasyExcelValidateException) e;
                    } else {
                        ValidationError error = ValidationError.builder()
                                .sheetName("Sheet" + (sheetIndex + 1))
                                .message("Sheet处理失败: " + e.getMessage())
                                .errorType(ValidationError.ErrorType.SYSTEM_ERROR)
                                .build();
                        throw new EasyExcelValidateException("Sheet处理失败", List.of(error));
                    }
                }
            }, threadPool);
            futures.add(future);
        }
        // 等待所有异步任务完成或第一个任务失败
        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        } catch (Exception e) {
            log.error("多线程处理过程中发生异常: {}", e.getMessage(), e);
            // 取消所有未完成的任务
            cancelRemainingTasks(futures);
            // 抛出第一个捕获的异常
            Exception originalException = firstException.get();
            if (originalException instanceof EasyExcelValidateException) {
                throw (EasyExcelValidateException) originalException;
            } else if (originalException instanceof RuntimeException) {
                throw (RuntimeException) originalException;
            } else if (originalException != null) {
                throw new BusinessException(ErrorCodeEnum.FILE_IMPORT_ERROR,
                        "Excel导入失败: " + originalException.getMessage());
            } else {
                throw new BusinessException(ErrorCodeEnum.FILE_IMPORT_ERROR, "Excel导入过程中发生未知错误");
            }
        }
        long processTime = System.currentTimeMillis() - startTime;
        return buildImportResult(count.get(), processTime);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCodeEnum.FILE_IMPORT_ERROR, "文件不能为空");
        }
        String filename = file.getOriginalFilename();
        if (StrUtil.isBlank(filename) || !filename.toLowerCase().endsWith(".xlsx")) {
            throw new BusinessException(ErrorCodeEnum.FILE_IMPORT_ERROR, "仅支持.xlsx格式的Excel文件");
        }
    }

    /**
     * 验证参数
     */
    private void validateConfig(ImportConfig<?> config) {
        if (config.getModelClass() == null) {
            throw new BusinessException(ErrorCodeEnum.FILE_IMPORT_ERROR, "数据模型类不能为空");
        }
        if (config.getDataProcessor() == null) {
            throw new BusinessException(ErrorCodeEnum.FILE_IMPORT_ERROR, "数据处理器不能为空");
        }
    }

    /**
     * 取消剩余的未完成任务
     */
    private void cancelRemainingTasks(List<CompletableFuture<Void>> futures) {
        log.info("开始取消剩余的未完成任务...");
        int cancelCount = 0;
        for (CompletableFuture<Void> future : futures) {
            if (!future.isDone()) {
                boolean cancelled = future.cancel(true);
                if (cancelled) {
                    cancelCount++;
                }
            }
        }
        log.info("已取消 {} 个未完成的任务", cancelCount);
    }

    /**
     * 构建导入结果
     */
    private <T> ImportResult buildImportResult(int totalRows, long processTime) {
        log.info("导入完成，总行数: {}, 处理时间: {} ms", totalRows, processTime);
        return ImportResult.builder()
                .totalRows(totalRows)
                .processTime(processTime)
                .build();
    }
}
