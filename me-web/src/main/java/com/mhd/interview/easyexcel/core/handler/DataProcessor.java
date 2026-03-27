package com.mhd.interview.easyexcel.core.handler;

import java.util.List;

/**
 * 数据处理器接口
 * 用于处理验证通过的数据
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@FunctionalInterface
public interface DataProcessor<T> {

    /**
     * 处理数据列表
     *
     * @param dataList 要处理的数据列表
     * @throws Exception 处理过程中可能抛出的异常
     */
    void process(List<T> dataList) throws Exception;
}
