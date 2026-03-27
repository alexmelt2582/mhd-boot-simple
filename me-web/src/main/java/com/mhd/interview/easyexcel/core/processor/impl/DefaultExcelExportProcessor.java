package com.mhd.interview.easyexcel.core.processor.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.mhd.interview.easyexcel.core.config.ExportConfig;
import com.mhd.interview.easyexcel.core.processor.ExcelExportProcessor;
import com.mhd.interview.easyexcel.core.style.DefaultExcelStyleProvider;
import com.mhd.interview.easyexcel.core.util.ExcelResponseUtils;
import lombok.extern.slf4j.Slf4j;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

/**
 * 默认Excel导出处理器实现
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@Slf4j
public class DefaultExcelExportProcessor implements ExcelExportProcessor {

    private static final String EXCEL_SUFFIX = ".xlsx";
    private static final String CSV_SUFFIX = ".csv";
    private final ExecutorService executorService = Executors.newFixedThreadPool(
            10
    );

    @Override
    public <T> void exportSingleSheet(HttpServletResponse response, ExportConfig<T> config, String fileName) {
        validateResponse(response);
        validateExportConfig(config);
        validateFileName(fileName, EXCEL_SUFFIX);
        long startTime = System.currentTimeMillis();
        List<T> data = getData(config);
        String fullFileName = fileName + EXCEL_SUFFIX;
        try (ExcelWriter excelWriter = createExcelWriter(response)) {
            WriteSheet writeSheet = createWriteSheet(config, 0);
            excelWriter.write(data, writeSheet);
            ExcelResponseUtils.setExcelResponse(response, fullFileName);
            long processTime = System.currentTimeMillis() - startTime;
            log.info("单Sheet Excel导出完成 - 文件名: {}, 数据量: {}, 耗时: {}ms",
                    fullFileName, data.size(), processTime);
        } catch (IOException e) {
            log.error("Excel导出失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "Excel导出失败");
        }
    }

    @Override
    public void exportMultipleSheets(HttpServletResponse response, List<ExportConfig<?>> configs, String fileName) {
        if (CollUtil.isEmpty(configs)) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "导出配置不能为空");
        }
        validateResponse(response);
        configs.forEach(this::validateExportConfig);
        validateFileName(fileName, EXCEL_SUFFIX);
        long startTime = System.currentTimeMillis();
        String fullFileName = fileName + EXCEL_SUFFIX;
        try (ExcelWriter excelWriter = createExcelWriter(response)) {
            for (int i = 0; i < configs.size(); i++) {
                ExportConfig<?> config = configs.get(i);
                List<?> data = getData(config);
                WriteSheet writeSheet = createWriteSheet(config, i);
                excelWriter.write(data, writeSheet);
            }
            ExcelResponseUtils.setExcelResponse(response, fullFileName);
            long processTime = System.currentTimeMillis() - startTime;
            log.info("多Sheet Excel导出完成 - 文件名: {}, Sheet数量: {}, 耗时: {}ms",
                    fullFileName, configs.size(), processTime);
        } catch (IOException e) {
            log.error("Excel导出失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "Excel导出失败");
        }
    }

    @Override
    public <T> void exportToCsv(HttpServletResponse response, ExportConfig<T> config, String fileName) {
        validateResponse(response);
        validateExportConfig(config);
        validateFileName(fileName, CSV_SUFFIX);
        long startTime = System.currentTimeMillis();
        List<T> data = getData(config);
        String fullFileName = fileName + CSV_SUFFIX;
        try (ExcelWriter excelWriter = createCsvWriter(response)) {
            WriteSheet writeSheet = EasyExcel.writerSheet()
                    .head(config.getModelClass())
                    .build();
            excelWriter.write(data, writeSheet);
            ExcelResponseUtils.setCsvResponse(response, fullFileName);
            long processTime = System.currentTimeMillis() - startTime;
            log.info("CSV导出完成 - 文件名: {}, 数据量: {}, 耗时: {}ms",
                    fullFileName, data.size(), processTime);
        } catch (IOException e) {
            log.error("CSV导出失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "CSV导出失败");
        }
    }

    @Override
    public <T> void exportLargeDataAsync(HttpServletResponse response, ExportConfig<T> config, String fileName) {
        // 对于超大数据量导出
        validateResponse(response);
        validateAsyncExportConfig(config);
        validateFileName(fileName, EXCEL_SUFFIX);
        long startTime = System.currentTimeMillis();
        String fullFileName = fileName + EXCEL_SUFFIX;
        try (ExcelWriter excelWriter = createExcelWriter(response)) {
            if (config.getTotalCount() <= config.getPageSize()) {
                // 数据量小，直接导出
                List<T> data = config.getDataProvider().getData(1, config.getTotalCount().intValue());
                WriteSheet writeSheet = createWriteSheet(config, 0);
                excelWriter.write(data, writeSheet);
            } else {
                // 大数据量，分页异步导出
                exportMultiPageDataAsync(excelWriter, config);
            }
            ExcelResponseUtils.setExcelResponse(response, fullFileName);
            long processTime = System.currentTimeMillis() - startTime;
            log.info("异步Excel导出完成 - 文件名: {}, 总数据量: {}, 耗时: {}ms",
                    fullFileName, config.getTotalCount(), processTime);
        } catch (IOException e) {
            log.error("异步Excel导出失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "异步Excel导出失败");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("异步导出被中断: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "异步导出被中断");
        }
    }

    /**
     * 异步分页导出多页数据
     */
    private <T> void exportMultiPageDataAsync(ExcelWriter excelWriter, ExportConfig<T> config)
            throws InterruptedException {
        long totalCount = config.getTotalCount();
        int pageSize = config.getPageSize();
        int maxRowsPerSheet = config.getMaxRowsPerSheet();
        // 计算分页参数
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        int totalSheets = (int) Math.ceil((double) totalCount / maxRowsPerSheet);
        log.info("开始异步导出 - 总数据量: {}, 总页数: {}, 总Sheet数: {}", totalCount, totalPages, totalSheets);
        // 使用ConcurrentHashMap确保线程安全
        ConcurrentHashMap<Integer, List<T>> pageDataMap = new ConcurrentHashMap<>();
        // 异步获取所有分页数据
        List<CompletableFuture<Void>> dataFutures = new ArrayList<>();
        for (int pageNum = 1; pageNum <= totalPages; pageNum++) {
            final int currentPage = pageNum;
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                try {
                    List<T> pageData = config.getDataProvider().getData(currentPage, pageSize);
                    pageDataMap.put(currentPage, pageData);
                    log.debug("获取第{}页数据完成，数据量: {}", currentPage, pageData.size());
                } catch (Exception e) {
                    log.error("获取第{}页数据失败: {}", currentPage, e.getMessage(), e);
                    pageDataMap.put(currentPage, new ArrayList<>());
                }
            }, executorService);
            dataFutures.add(future);
        }
        CountDownLatch countDownLatch = new CountDownLatch(1);
        // 单线程顺序写入
        new Thread(() -> {
            try {
                // 按Sheet顺序写入数据
                writeDataToSheets(excelWriter, config, pageDataMap, totalPages, maxRowsPerSheet);
            } finally {
                countDownLatch.countDown();
            }
        }).start();
        // 等待所有数据获取完成
        CompletableFuture.allOf(dataFutures.toArray(new CompletableFuture[0])).join();
        countDownLatch.await();
    }

    /**
     * 将数据写入到Sheet中
     */
    private <T> void writeDataToSheets(ExcelWriter excelWriter, ExportConfig<T> config,
                                       ConcurrentHashMap<Integer, List<T>> pageDataMap,
                                       int totalPages, int maxRowsPerSheet) {
        int currentSheetIndex = 0;
        int currentSheetRowCount = 0;
        List<T> currentSheetData = new ArrayList<>();
        // 按页码顺序处理数据
        for (int pageNum = 1; pageNum <= totalPages; pageNum++) {
            while (!pageDataMap.containsKey(pageNum)) {
                try {
                    Thread.sleep(1000); // 等待数据加载
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.error("线程被中断: {}", e.getMessage(), e);
                    return;
                }
            }
            List<T> pageData = pageDataMap.remove(pageNum);
            if (pageData == null) {
                continue;
            }
            for (T item : pageData) {
                currentSheetData.add(item);
                currentSheetRowCount++;
                // 如果当前Sheet达到最大行数，写入数据并开始新Sheet
                if (currentSheetRowCount >= maxRowsPerSheet) {
                    writeSheetData(excelWriter, config, currentSheetData, currentSheetIndex);
                    // 重置计数器和数据
                    currentSheetIndex++;
                    currentSheetRowCount = 0;
                    currentSheetData = new ArrayList<>();
                }
            }
        }
        // 写入最后一个Sheet的剩余数据
        if (!currentSheetData.isEmpty()) {
            // 如果剩余的数据大于一页，则继续拆分
            if (currentSheetData.size() > maxRowsPerSheet) {
                int totalFullSheets = (int) Math.ceil((double) currentSheetData.size() / maxRowsPerSheet);
                for (int i = 0; i < totalFullSheets; i++) {
                    int start = i * maxRowsPerSheet;
                    int end = Math.min(start + maxRowsPerSheet, currentSheetData.size());
                    List<T> subList = currentSheetData.subList(start, end);
                    writeSheetData(excelWriter, config, subList, currentSheetIndex + i);
                }
            } else {
                // 如果剩余数据不足一页，直接写入
                writeSheetData(excelWriter, config, currentSheetData, currentSheetIndex);
            }
        }
    }

    /**
     * 写入单个Sheet的数据
     */
    private <T> void writeSheetData(ExcelWriter excelWriter, ExportConfig<T> config,
                                    List<T> data, int sheetIndex) {
        String sheetName = config.getSheetName();
        if (sheetIndex > 0) {
            sheetName = sheetName + "_" + (sheetIndex + 1);
        }
        WriteSheet writeSheet = EasyExcel.writerSheet(sheetIndex, sheetName)
                .head(config.getModelClass())
                .registerWriteHandler(createStyleStrategy(config))
                .build();

        excelWriter.write(data, writeSheet);
        log.info("写入Sheet[{}]完成，数据量: {}", sheetName, data.size());
    }

    /**
     * 获取数据
     */
    private <T> List<T> getData(ExportConfig<T> config) {
        if (CollUtil.isNotEmpty(config.getData())) {
            return config.getData();
        }
        if (config.getDataProvider() != null) {
            // 对于小数据量，直接获取第一页数据
            return config.getDataProvider().getData(1, config.getPageSize());
        }
        return Collections.emptyList();
    }

    /**
     * 创建Excel写入器
     */
    private ExcelWriter createExcelWriter(HttpServletResponse response) throws IOException {
        return EasyExcel.write(response.getOutputStream())
                .excelType(ExcelTypeEnum.XLSX)
                .build();
    }

    /**
     * 创建CSV写入器
     */
    private ExcelWriter createCsvWriter(HttpServletResponse response) throws IOException {
        return EasyExcel.write(response.getOutputStream())
                .excelType(ExcelTypeEnum.CSV)
                .build();
    }

    /**
     * 创建写入Sheet
     */
    private <T> WriteSheet createWriteSheet(ExportConfig<T> config, int sheetIndex) {
        HorizontalCellStyleStrategy styleStrategy = createStyleStrategy(config);
        return EasyExcel.writerSheet(sheetIndex, config.getSheetName())
                .head(config.getModelClass())
                .registerWriteHandler(styleStrategy)
                .build();
    }

    /**
     * 创建样式策略
     */
    private <T> HorizontalCellStyleStrategy createStyleStrategy(ExportConfig<T> config) {
        if (config.getUseDefaultStyle() && config.getStyleProvider() == null) {
            DefaultExcelStyleProvider defaultProvider = new DefaultExcelStyleProvider();
            return new HorizontalCellStyleStrategy(
                    defaultProvider.getHeaderStyle(),
                    defaultProvider.getContentStyle()
            );
        }
        if (config.getStyleProvider() != null) {
            return new HorizontalCellStyleStrategy(
                    config.getStyleProvider().getHeaderStyle(),
                    config.getStyleProvider().getContentStyle()
            );
        }
        // 不使用任何样式
        return new HorizontalCellStyleStrategy();
    }

    /**
     * 验证导出参数
     */
    private void validateResponse(HttpServletResponse response) {
        if (response == null) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "HTTP响应对象不能为空");
        }
    }

    /**
     * 验证导出配置
     */
    private void validateExportConfig(ExportConfig<?> config) {
        if (config == null) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "导出配置不能为空");
        }
        if (config.getModelClass() == null) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "数据模型类不能为空");
        }
        if (StrUtil.isBlank(config.getSheetName())) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "Sheet名称不能为空");
        }
    }

    /**
     * 验证异步导出配置
     */
    private void validateAsyncExportConfig(ExportConfig<?> config) {
        validateExportConfig(config);
        if (config.getDataProvider() == null) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "数据提供器不能为空");
        }
        if (config.getTotalCount() == null || config.getTotalCount() <= 0) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "数据总量必须大于0");
        }
    }

    /**
     * 验证文件名
     */
    private void validateFileName(String fileName, String expectedSuffix) {
        if (StrUtil.isBlank(fileName)) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "文件名不能为空");
        } else if (fileName.contains(expectedSuffix)) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "文件名不能包含后缀: " + expectedSuffix);
        }
        //else if (!fileName.matches("^[a-zA-Z0-9_]+$")) {
        //    throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "文件名只能包含字母、数字、下划线");
        //}
    }
}
