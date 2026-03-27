package com.mhd.interview.module.system.model.menu;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemMenuBuildVO implements Serializable {
    private Long id;
    private Long parentId;
    private String title;
    private Integer type;
    private Integer sort;
    private String path;
    private String name;
    private String component;
    private Boolean hidden;
    private String redirect;
    private String icon;
    private Boolean alwaysShow;
    private Boolean isIframe;
    private Boolean isBreadcrumb;
    private Boolean isKeepAlive;
    private Boolean isAffix;
    private String permission;
    private List<SystemMenuBuildVO> children;
}
