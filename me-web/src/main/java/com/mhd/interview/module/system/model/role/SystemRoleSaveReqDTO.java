package com.mhd.interview.module.system.model.role;

import lombok.Data;
import com.mhd.interview.common.util.validation.group.AddGroup;
import com.mhd.interview.common.util.validation.group.UpdateGroup;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import java.io.Serializable;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemRoleSaveReqDTO implements Serializable {
    @Null(groups = AddGroup.class, message = "ID必须为空")
    @NotNull(groups = UpdateGroup.class, message = "ID不能为空")
    private Long id;
    private String name;
    private Set<Long> menuIds;
}