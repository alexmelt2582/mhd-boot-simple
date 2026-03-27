package com.mhd.interview.module.system.model.log;

import lombok.Data;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemLogSaveReqDTO implements Serializable {
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    private String operateDescription;
    @NotNull(message = "操作类型不能为空")
    @Digits(integer = 1, fraction = 0, message = "操作类型格式错误")
    private Integer operateType;
    private String operateModule;
    @NotNull(message = "操作结果不能为空")
    @Digits(integer = 1, fraction = 0, message = "操作结果格式错误")
    private Integer operateResult;
    private String requestMethod;
    private String requestParams;
    private String requestIp;
    private String requestAddress;
    private String requestBrowser;
    private String requestResult;
    private Long duration;
    private byte[] operateExceptionDetail;
}