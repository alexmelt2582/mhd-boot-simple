package com.mhd.interview.easyexcel.core.listener;

import com.alibaba.excel.context.AnalysisContext;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import com.mhd.interview.easyexcel.core.config.ImportConfig;

import jakarta.validation.Validator;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 支持中断的导入监听器
 * 继承自OptimizedImportListener，添加中断检查功能
 *
 * @author zhao-hao-dong
 * @since 2025-07-07
 */
@Slf4j
public class InterruptibleImportListener<T> extends OptimizedImportListener<T> {

    private final AtomicBoolean shouldStop;
    /**
     * 是否被中断
     */
    @Getter
    private volatile boolean interrupted = false;

    public InterruptibleImportListener(Validator validator, ImportConfig<T> config, AtomicBoolean shouldStop) {
        super(validator, config);
        this.shouldStop = shouldStop;
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        // 检查是否需要中断
        if (shouldStop.get() || Thread.currentThread().isInterrupted()) {
            interrupted = true;
            log.debug("检测到中断信号，停止处理数据. Sheet: {}, Row: {}",
                    context.readSheetHolder().getSheetName(), context.readRowHolder().getRowIndex());
            return;
        }
        // 调用父类的处理逻辑
        super.invoke(data, context);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (interrupted) {
            log.info("Sheet {} 因中断信号未完全处理完成", context.readSheetHolder().getSheetName());
            return;
        }
        // 调用父类的完成处理逻辑
        super.doAfterAllAnalysed(context);
    }

}
