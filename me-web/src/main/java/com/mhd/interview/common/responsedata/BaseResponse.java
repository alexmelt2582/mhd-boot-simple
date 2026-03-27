package com.mhd.interview.common.responsedata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * 通用返回类，设置为 final，值字典翻译的时候存在问题
 *
 * @author zhao-hao-dong
 **/
@Data
@AllArgsConstructor
public class BaseResponse<T> implements Serializable {
    private String code;
    private T data;
    private String message;
}
