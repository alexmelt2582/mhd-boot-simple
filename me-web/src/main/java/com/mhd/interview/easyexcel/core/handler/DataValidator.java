package com.mhd.interview.easyexcel.core.handler;

import com.mhd.interview.easyexcel.core.config.ValidationError;

import java.util.List;

/**
 * 数据验证器接口
 * 用于自定义业务验证逻辑
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@FunctionalInterface
public interface DataValidator<T> {

    /**
     * 验证单行数据
     *
     * @param data      要验证的数据
     * @param sheetName Sheet名称
     * @param rowIndex  行号
     * @return 验证错误列表，如果验证通过返回空列表
     */
    List<ValidationError> validate(T data, String sheetName, Integer rowIndex);
}
