package com.mhd.interview.module.system.model.log;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemLogVO implements Serializable {
    private Long id;
    private Long userId;
    private String operateDescription;
    private Integer operateType;
    private String operateModule;
    private Integer operateResult;
    private String requestMethod;
    private String requestParams;
    private String requestIp;
    private String requestAddress;
    private String requestBrowser;
    private String requestResult;
    private Long duration;
    private LocalDateTime createTime;
    private byte[] operateExceptionDetail;
}