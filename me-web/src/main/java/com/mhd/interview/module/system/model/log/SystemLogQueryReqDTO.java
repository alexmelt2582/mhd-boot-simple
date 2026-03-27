package com.mhd.interview.module.system.model.log;

import lombok.Data;
import com.mhd.interview.common.responsedata.SortableParam;

import java.io.Serializable;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemLogQueryReqDTO extends SortableParam implements Serializable {
    private String operateModule;
    private String operateDescription;
    private String requestIp;
    private Integer operateResult;
}
