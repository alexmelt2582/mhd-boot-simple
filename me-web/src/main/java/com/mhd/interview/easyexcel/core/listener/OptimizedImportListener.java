package com.mhd.interview.easyexcel.core.listener;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.mhd.interview.easyexcel.core.exception.EasyExcelValidateException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import com.mhd.interview.common.util.validation.ValidationUtils;
import com.mhd.interview.easyexcel.core.config.ImportConfig;
import com.mhd.interview.easyexcel.core.config.ValidationError;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 优化后的导入监听器
 * 提供更好的性能和错误处理机制
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@Slf4j
public class OptimizedImportListener<T> extends AnalysisEventListener<T> {

    private final Validator validator;
    private final ImportConfig<T> config;
    private final List<T> batchData = new ArrayList<>();
    @Getter
    private int count = 0;
    private final List<ValidationError> errors = new ArrayList<>();

    public OptimizedImportListener(Validator validator, ImportConfig<T> config) {
        this.validator = validator;
        this.config = config;
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        if (config.getSkipRows() == null) {
            config.setSkipRows(1);
        }
        int rowIndex = context.readRowHolder().getRowIndex() + config.getSkipRows();
        String sheetName = getSheetName(context);
        // JSR-303验证
        if (!validateWithJsr303(data, sheetName, rowIndex)) {
            return;
        }
        // 自定义业务验证
        if (!validateWithCustomValidator(data, sheetName, rowIndex)) {
            return;
        }
        // 验证通过，添加到批处理列表
        batchData.add(data);
        // 达到批处理大小时，执行批处理
        if (batchData.size() >= config.getBatchSize()) {
            // 如果存在校验错误，直接抛出异常
            throwIfErrorsExist();
            processBatch();
            // 处理数据之后，还存在错误信息，抛出异常
            throwIfErrorsExist();

        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 如果存在校验错误，直接抛出异常
        throwIfErrorsExist();
        // 处理剩余的数据
        if (!batchData.isEmpty()) {
            processBatch();
        }
        // 处理数据之后，还存在错误信息，抛出异常
        throwIfErrorsExist();
    }

    /**
     * JSR-303验证
     */
    private boolean validateWithJsr303(T data, String sheetName, int rowIndex) {
        try {
            ValidationUtils.validate(validator, data);
            return true;
        } catch (ConstraintViolationException e) {
            Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
            for (ConstraintViolation<?> violation : violations) {
                errors.add(ValidationError.builder()
                        .sheetName(sheetName)
                        .rowIndex(rowIndex)
                        .fieldName(violation.getPropertyPath().toString())
                        .message(violation.getMessage())
                        .errorValue(violation.getInvalidValue())
                        .errorType(ValidationError.ErrorType.VALIDATION_ERROR)
                        .build());
            }
            return false;
        } catch (Exception e) {
            log.error("数据验证异常: {}", e.getMessage(), e);
            errors.add(ValidationError.builder()
                    .sheetName(sheetName)
                    .rowIndex(rowIndex)
                    .message("数据验证异常: " + e.getMessage())
                    .errorType(ValidationError.ErrorType.SYSTEM_ERROR)
                    .build());
            return false;
        }
    }

    /**
     * 自定义业务验证
     */
    private boolean validateWithCustomValidator(T data, String sheetName, int rowIndex) {
        if (config.getDataValidator() == null) {
            return true;
        }
        try {
            List<ValidationError> validationErrors = config.getDataValidator()
                    .validate(data, sheetName, rowIndex);
            if (CollUtil.isNotEmpty(validationErrors)) {
                errors.addAll(validationErrors);
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("自定义验证异常: {}", e.getMessage(), e);
            errors.add(ValidationError.builder()
                    .sheetName(sheetName)
                    .rowIndex(rowIndex)
                    .message("自定义验证异常: " + e.getMessage())
                    .errorType(ValidationError.ErrorType.SYSTEM_ERROR)
                    .build());
            return false;
        }
    }

    /**
     * 批处理数据
     */
    private void processBatch() {
        if (batchData.isEmpty()) {
            return;
        }
        try {
            config.getDataProcessor().process(new ArrayList<>(batchData));
            count = count + batchData.size();
            log.debug("批处理完成，处理数据量: {}", batchData.size());
        } catch (Exception e) {
            log.error("批处理失败: {}", e.getMessage(), e);
            errors.add(ValidationError.builder()
                    .message("数据验证异常: " + e.getMessage())
                    .errorType(ValidationError.ErrorType.SYSTEM_ERROR)
                    .build());
        } finally {
            batchData.clear();
        }
    }

    /**
     * 获取Sheet名称
     */
    private String getSheetName(AnalysisContext context) {
        try {
            return context.readSheetHolder().getSheetName();
        } catch (Exception e) {
            return "Unknown Sheet";
        }
    }

    private void throwIfErrorsExist() {
        if (CollUtil.isNotEmpty(errors)) {
            throw new EasyExcelValidateException("数据校验失败", errors);
        }
    }
}
