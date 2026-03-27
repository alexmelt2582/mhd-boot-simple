package com.mhd.interview.module.system.model.menu;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemMenuVO implements Serializable {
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
    private Long creator;
    private LocalDateTime createTime;
    private Long updater;
    private LocalDateTime updateTime;
    private List<SystemMenuVO> children;
}