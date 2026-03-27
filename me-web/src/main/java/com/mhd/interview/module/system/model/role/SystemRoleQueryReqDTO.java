package com.mhd.interview.module.system.model.role;

import lombok.Data;
import com.mhd.interview.common.responsedata.SortableParam;

import java.io.Serializable;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemRoleQueryReqDTO extends SortableParam implements Serializable {
    private String name;
}
