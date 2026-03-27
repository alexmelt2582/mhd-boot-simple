package com.mhd.interview.module.system.model.menu;

import lombok.Data;
import com.mhd.interview.common.responsedata.SortableParam;

import java.io.Serializable;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemMenuQueryReqDTO extends SortableParam implements Serializable {
    private String title;
}
