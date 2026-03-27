package com.mhd.interview.module.system.model.menu;

import lombok.Data;
import com.mhd.interview.common.util.validation.group.AddGroup;
import com.mhd.interview.common.util.validation.group.UpdateGroup;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import java.io.Serializable;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemMenuSaveReqDTO implements Serializable {
    @Null(groups = AddGroup.class, message = "ID必须为空")
    @NotNull(groups = UpdateGroup.class, message = "ID不能为空")
    private Long id;
    private Long parentId;
    private String title;
    private Integer type;
    private Integer sort;
    private String path;
    private String name;
    private String component;
    private Integer hidden;
    private String icon;
    private Integer alwaysShow;
    private Integer isIframe;
    private Integer isBreadcrumb;
    private Integer isKeepAlive;
    private Integer isAffix;
    private String permission;
}