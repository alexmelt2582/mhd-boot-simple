package com.mhd.interview.common.responsedata;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回对象
 *
 * @author zhao-hao-dong
 **/
@Getter
@Setter
@ToString
@AllArgsConstructor
public class PageResponse<T> implements Serializable {
    /**
     * 分页数据
     */
    private List<T> list;
    /**
     * 分页中数据总数
     */
    private Long total;
}