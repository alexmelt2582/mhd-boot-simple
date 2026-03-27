package com.mhd.interview.module.system.model.log;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;
import com.mhd.interview.common.util.date.DateUtils;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemLogExcelDTO implements Serializable {
    @ExcelProperty(value = "ID")
    private Long id;
    @ExcelProperty(value = "用户ID")
    private Long userId;
    @ExcelProperty(value = "操作模块")
    private String operateModule;
    @ExcelProperty(value = "操作描述")
    private String operateDescription;
    @ExcelProperty(value = "操作类型")
    private String operateType;
    @ExcelProperty(value = "操作结果")
    private String operateResult;
    @ExcelProperty(value = "请求方法")
    private String requestMethod;
    @ExcelProperty(value = "请求参数")
    private String requestParams;
    @ExcelProperty(value = "请求IP")
    private String requestIp;
    @ExcelProperty(value = "请求地址")
    private String requestAddress;
    @ExcelProperty(value = "请求浏览器")
    private String requestBrowser;
    @ExcelProperty(value = "请求结果")
    private String requestResult;
    @ExcelProperty(value = "请求耗时")
    private Long duration;
    @ExcelProperty(value = "创建时间")
    @DateTimeFormat(value = DateUtils.STANDARD_PATTERN_19)
    private LocalDateTime createTime;
    @ExcelProperty(value = "操作异常信息")
    private byte[] operateExceptionDetail;
}