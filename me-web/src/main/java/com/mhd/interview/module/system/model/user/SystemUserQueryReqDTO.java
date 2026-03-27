package com.mhd.interview.module.system.model.user;

import lombok.Data;
import com.mhd.interview.common.responsedata.SortableParam;
import com.mhd.interview.common.util.validation.inarray.InArray;
import com.mhd.interview.common.enums.CommonStatusEnum;

import java.io.Serializable;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemUserQueryReqDTO extends SortableParam implements Serializable {
    private String username;
    private String nickName;
    private String remark;
    private String email;
    private String mobile;
    private Integer gender;
    @InArray(arrayClass = CommonStatusEnum.class, message = "状态值不合法")
    private Integer status;
    private String loginIp;
}
