package com.mhd.interview.common.responsedata;

import java.util.List;

/**
 * 分页查询结果工具类
 *
 * @author zhao-hao-dong
 **/
public class PageResultUtils {
    private PageResultUtils() {
    }

    public static <T> PageResponse<T> success(List<T> data, Long total) {
        return new PageResponse<T>(data, total);
    }

}
