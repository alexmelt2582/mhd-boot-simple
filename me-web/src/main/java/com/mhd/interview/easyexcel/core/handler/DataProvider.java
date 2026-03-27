package com.mhd.interview.easyexcel.core.handler;

import java.util.List;

/**
 * 数据提供器接口
 * 用于分页获取大数据量导出数据
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@FunctionalInterface
public interface DataProvider<T> {

    /**
     * 分页获取数据
     *
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页大小
     * @return 当前页数据列表
     */
    List<T> getData(Integer pageNum, Integer pageSize);
}
